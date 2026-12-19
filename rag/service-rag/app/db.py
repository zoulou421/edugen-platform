import psycopg2
from psycopg2.extras import RealDictCursor
from pgvector.psycopg2 import register_vector
from app.config import settings


def get_connection():
    """Ouvre une connexion PostgreSQL et active le support du type Python <-> vector."""
    conn = psycopg2.connect(settings.database_url)
    # Indispensable pour envoyer des listes Python [0.1, 0.2, ...] dans une colonne SQL vector
    register_vector(conn)
    return conn


def init_db() -> None:
    """
    Initialise la base de données au démarrage du service :
    - Active l'extension pgvector si elle n'existe pas encore
    - Crée la table 'fragment_document' pour stocker les chunks et leurs embeddings
    - Crée un index sur 'ressource_id' pour accélérer la suppression/recherche par cours
    """
    conn = psycopg2.connect(settings.database_url)
    try:
        with conn.cursor() as cur:
            # Active l'extension vectorielle dans PostgreSQL
            cur.execute("CREATE EXTENSION IF NOT EXISTS vector;")
            # Crée la table principale du RAG avec une colonne vector(768)
            cur.execute(
                f"""
                CREATE TABLE IF NOT EXISTS fragment_document (
                    id SERIAL PRIMARY KEY,
                    ressource_id VARCHAR(128) NOT NULL,
                    titre VARCHAR(255),
                    chunk_index INT NOT NULL,
                    contenu TEXT NOT NULL,
                    embedding vector({settings.embedding_dimension}) NOT NULL,
                    created_at TIMESTAMP DEFAULT CURRENT_TIMESTAMP
                );
                """
            )
            # Index B-tree classique pour filtrer rapidement par ressource_id
            cur.execute(
                """
                CREATE INDEX IF NOT EXISTS idx_fragment_ressource_id
                ON fragment_document (ressource_id);
                """
            )
        conn.commit()
    finally:
        # Ferme toujours la connexion, même en cas d'erreur
        conn.close()


def store_chunks(
    ressource_id: str,
    titre: str,
    chunks: list[str],
    embeddings: list[list[float]],
) -> int:
    """
    Remplace les anciens fragments d'une ressource par les nouveaux chunks vectorisés.
    Retourne le nombre total de fragments enregistrés.
    """
    if not chunks:
        return 0

    conn = get_connection()
    try:
        with conn.cursor() as cur:
            # Supprime les anciens fragments pour éviter les doublons lors d'une ré-indexation
            cur.execute(
                "DELETE FROM fragment_document WHERE ressource_id = %s;",
                (ressource_id,),
            )
            # Insère chaque fragment accompagné de son vecteur d'embedding
            for idx, (content, vector) in enumerate(zip(chunks, embeddings)):
                cur.execute(
                    """
                    INSERT INTO fragment_document (ressource_id, titre, chunk_index, contenu, embedding)
                    VALUES (%s, %s, %s, %s, %s);
                    """,
                    (ressource_id, titre, idx, content, vector),
                )
        conn.commit()
        return len(chunks)
    finally:
        conn.close()


def search_similar(
    query_embedding: list[float],
    top_k: int | None = None,
    threshold: float | None = None,
    ressource_id: str | None = None,
) -> list[dict]:
    """
    Recherche les 'top_k' fragments les plus proches sémantiquement de la question.
    Dans pgvector, l'opérateur '<=>' calcule la distance cosinus (0 = identique).
    Donc : similarité cosinus = 1 - (distance cosinus).
    """
    limit = top_k or settings.top_k
    min_score = threshold if threshold is not None else settings.similarity_threshold

    conn = get_connection()
    try:
        # RealDictCursor permet de récupérer chaque ligne sous forme de dictionnaire Python
        with conn.cursor(cursor_factory=RealDictCursor) as cur:
            if ressource_id:
                # Recherche restreinte à une seule ressource pédagogique précise
                cur.execute(
                    """
                    SELECT id, ressource_id, titre, chunk_index, contenu,
                           1 - (embedding <=> %s::vector) AS similarity
                    FROM fragment_document
                    WHERE ressource_id = %s
                    ORDER BY embedding <=> %s::vector
                    LIMIT %s;
                    """,
                    (query_embedding, ressource_id, query_embedding, limit),
                )
            else:
                # Recherche globale sur toutes les ressources indexées
                cur.execute(
                    """
                    SELECT id, ressource_id, titre, chunk_index, contenu,
                           1 - (embedding <=> %s::vector) AS similarity
                    FROM fragment_document
                    ORDER BY embedding <=> %s::vector
                    LIMIT %s;
                    """,
                    (query_embedding, query_embedding, limit),
                )
            rows = cur.fetchall()
            # Ne conserve que les fragments dont le score dépasse le seuil (ex: 0.60)
            return [dict(r) for r in rows if r["similarity"] >= min_score]
    finally:
        conn.close()