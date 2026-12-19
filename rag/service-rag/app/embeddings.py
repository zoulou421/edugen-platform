"""
app/embeddings.py
-----------------
Génération des embeddings vectoriels (768 dimensions) 100% en local et gratuitement
avec sentence-transformers (modèle multilingue français/anglais).
Compatible directement avec la colonne pgvector vector(768).
"""

from functools import lru_cache
from typing import List
from sentence_transformers import SentenceTransformer

# Modèle multilingue (français, anglais, etc.) produisant des vecteurs de 768 dimensions
LOCAL_EMBEDDING_MODEL = "sentence-transformers/paraphrase-multilingual-mpnet-base-v2"


@lru_cache(maxsize=1)
def _get_model() -> SentenceTransformer:
    """
    Charge le modèle d'embedding une seule fois en mémoire (mise en cache).
    Le premier appel télécharge le modèle (~1 Go) puis le réutilise instantanément.
    """
    return SentenceTransformer(LOCAL_EMBEDDING_MODEL)


def embed_text(text: str) -> List[float]:
    """
    Transforme un texte unique en vecteur flottant normalisé de 768 dimensions.
    """
    model = _get_model()
    vector = model.encode(text, normalize_embeddings=True)
    return vector.tolist()


def embed_batch(texts: List[str]) -> List[List[float]]:
    """
    Transforme une liste de fragments (chunks) en vecteurs de 768 dimensions en une seule passe.
    """
    if not texts:
        return []
    model = _get_model()
    vectors = model.encode(texts, normalize_embeddings=True)
    return [v.tolist() for v in vectors]