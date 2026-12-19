import json
import logging
import threading
from kafka import KafkaConsumer
from app.config import settings
from app.chunker import chunk_text
from app.embeddings import embed_batch
from app.db import store_chunks

# Logger dédié pour suivre facilement l'indexation asynchrone dans la console
logger = logging.getLogger("service-rag.kafka")
# Événement thread-safe permettant d'arrêter proprement la boucle quand FastAPI s'éteint
_stop_event = threading.Event()


def _consume_loop() -> None:
    """
    Fonction exécutée dans un thread en arrière-plan.
    Elle écoute le topic Kafka 'ressource.chargee' et indexe automatiquement chaque nouveau cours.
    """
    try:
        consumer = KafkaConsumer(
            settings.kafka_topic_ressource,
            bootstrap_servers=settings.kafka_bootstrap_servers.split(","),
            group_id=settings.kafka_group_id,
            # "earliest" lit les messages depuis le début si le groupe est nouveau
            auto_offset_reset="earliest",
            enable_auto_commit=True,
            # Désérialise automatiquement chaque message JSON reçu de Kafka en dictionnaire Python
            value_deserializer=lambda v: json.loads(v.decode("utf-8")),
        )
        logger.info("Kafka consumer connecté au topic '%s'", settings.kafka_topic_ressource)
    except Exception as exc:
        # Si Kafka n'est pas encore démarré, on log un avertissement sans bloquer l'API FastAPI
        logger.warning("Kafka indisponible au démarrage : %s", exc)
        return

    try:
        while not _stop_event.is_set():
            # Interroge Kafka pendant 1 seconde maximum pour ne pas bloquer l'arrêt du serveur
            records = consumer.poll(timeout_ms=1000)
            for messages in records.values():
                for msg in messages:
                    payload = msg.value or {}
                    # Récupère les champs attendus (tolère les variantes ressourceId/id et contenu/texte)
                    ressource_id = str(payload.get("ressourceId") or payload.get("id") or "")
                    titre = str(payload.get("titre") or "Sans titre")
                    contenu = str(payload.get("contenu") or payload.get("texte") or "")

                    # Ignore les messages incomplets
                    if not ressource_id or not contenu:
                        continue

                    try:
                        # Pipeline complet : découpage -> embeddings Gemini -> stockage pgvector
                        chunks = chunk_text(contenu)
                        vectors = embed_batch(chunks)
                        count = store_chunks(ressource_id, titre, chunks, vectors)
                        logger.info("Ressource '%s' indexée (%d fragments)", ressource_id, count)
                    except Exception as exc:
                        logger.error("Erreur indexation Kafka ressource '%s': %s", ressource_id, exc)
    finally:
        consumer.close()


def start_consumer_thread() -> threading.Thread:
    """Démarre le consommateur Kafka dans un thread daemon (se ferme automatiquement avec le processus)."""
    _stop_event.clear()
    thread = threading.Thread(target=_consume_loop, daemon=True)
    thread.start()
    return thread


def stop_consumer() -> None:
    """Signale au thread Kafka de s'arrêter proprement."""
    _stop_event.set()