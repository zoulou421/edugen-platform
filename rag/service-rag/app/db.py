"""
app/db.py
---------
Gestion de la connexion PostgreSQL + pgvector et des opérations CRUD sur
la table officielle 'fragment_document' :
  (id, ressource_id, contenu, embedding, position)
"""

from typing import List, Optional
import psycopg2
from pgvector.psycopg2 import register_vector
from app.config import settings


def get_connection():
    """Ouvre une connexion PostgreSQL et active le support du type pgvector."""
    conn = psycopg2.connect(settings.database_url)
    register_vector(conn)
    return conn


def init_db() -> None:
    """
    Vérifie l'extension pgvector et s'assure que la table fragment_document existe.
    Ne modifie pas la table si elle a déjà été créée par init.sql.
    """
    with get_connection() as conn:
        with conn.cursor() as cur:
            cur.execute("CREATE EXTENSION IF NOT EXISTS vector;")
            cur.execute(
                f"""
                CREATE TABLE IF NOT EXISTS fragment_document (
                    id SERIAL PRIMARY KEY,
                    ressource_id INTEGER NOT NULL,
                    contenu TEXT NOT NULL,
                    embedding vector({settings.embedding_dimension}),
                    position INTEGER NOT NULL
                );
                """
            )
        conn.commit()

def get_rag_config() -> dict:
    """
    Lit la dernière configuration active du moteur IA depuis la table
    officielle 'configuration_moteur_ia' (F15, Tableau 27.1 du mémoire).
    """
    with get_connection() as conn:
        with conn.cursor() as cur:
            cur.execute(
                """
                SELECT
                    modele_llm,
                    modele_embedding,
                    taille_fragment,
                    chevauchement,
                    nb_resultats,
                    seuil_similarite,
                    nb_tentatives
                FROM configuration_moteur_ia
                ORDER BY id DESC
                LIMIT 1;
                """
            )
            row = cur.fetchone()

    if row:
        return {
            "modele_llm": row[0],
            "modele_embedding": row[1],
            "taille_fragment": int(row[2]),
            "chevauchement": int(row[3]),
            "nb_resultats": int(row[4]),
            "seuil_similarite": float(row[5]),
            "nb_tentatives": int(row[6]),
        }

    # Valeurs de secours si la table configuration_moteur_ia est vide
    return {
        "modele_llm": "llama3.2",
        "modele_embedding": "sentence-transformers/paraphrase-multilingual-mpnet-base-v2",
        "taille_fragment": settings.chunk_size,
        "chevauchement": settings.chunk_overlap,
        "nb_resultats": settings.top_k,
        "seuil_similarite": settings.similarity_threshold,
        "nb_tentatives": 2,
    }

def store_chunks(
    ressource_id: int,
    titre: str,
    chunks: List[str],
    vectors: List[List[float]],
) -> int:
    """
    Supprime les anciens fragments d'une ressource puis insère les nouveaux
    dans fragment_document (ressource_id, contenu, embedding, position).
    Note : le paramètre 'titre' est conservé pour compatibilité avec main.py.
    """
    with get_connection() as conn:
        with conn.cursor() as cur:
            cur.execute(
                "DELETE FROM fragment_document WHERE ressource_id = %s;",
                (ressource_id,),
            )
            for position, (chunk, vector) in enumerate(zip(chunks, vectors)):
                cur.execute(
                    """
                    INSERT INTO fragment_document (ressource_id, contenu, embedding, position)
                    VALUES (%s, %s, %s, %s);
                    """,
                    (ressource_id, chunk, vector, position),
                )
        conn.commit()
    return len(chunks)


def search_similar(
    query_vector: List[float],
    top_k: int = 5,
    threshold: float = 0.60,
    ressource_id: Optional[int] = None,
) -> List[dict]:
    """
    Recherche les fragments les plus proches sémantiquement via la similarité cosinus
    (opérateur <=> de pgvector : similarité = 1 - distance cosinus).
    """
    with get_connection() as conn:
        with conn.cursor() as cur:
            if ressource_id is not None:
                cur.execute(
                    """
                    SELECT
                        f.id,
                        f.ressource_id,
                        COALESCE(r.titre, 'Sans titre') AS titre,
                        f.position,
                        f.contenu,
                        1 - (f.embedding <=> %s::vector) AS similarity
                    FROM fragment_document f
                    LEFT JOIN ressource_pedagogique r ON r.id = f.ressource_id
                    WHERE f.ressource_id = %s
                      AND 1 - (f.embedding <=> %s::vector) >= %s
                    ORDER BY f.embedding <=> %s::vector
                    LIMIT %s;
                    """,
                    (query_vector, ressource_id, query_vector, threshold, query_vector, top_k),
                )
            else:
                cur.execute(
                    """
                    SELECT
                        f.id,
                        f.ressource_id,
                        COALESCE(r.titre, 'Sans titre') AS titre,
                        f.position,
                        f.contenu,
                        1 - (f.embedding <=> %s::vector) AS similarity
                    FROM fragment_document f
                    LEFT JOIN ressource_pedagogique r ON r.id = f.ressource_id
                    WHERE 1 - (f.embedding <=> %s::vector) >= %s
                    ORDER BY f.embedding <=> %s::vector
                    LIMIT %s;
                    """,
                    (query_vector, query_vector, threshold, query_vector, top_k),
                )
            rows = cur.fetchall()

    return [
        {
            "id": row[0],
            "ressource_id": row[1],
            "titre": row[2],
            "position": row[3],
            "contenu": row[4],
            "similarity": round(float(row[5]), 4),
        }
        for row in rows
    ]