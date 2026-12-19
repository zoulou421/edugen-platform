from google import genai
from google.genai import types
from app.config import settings

# Variable globale pour réutiliser la même connexion client (pattern Singleton)
_client = None


def get_client() -> genai.Client:
    """Initialise et retourne le client officiel Google GenAI."""
    global _client
    if _client is None:
        # Vérifie que la clé API est bien définie avant tout appel réseau
        if not settings.gemini_api_key:
            raise ValueError("GEMINI_API_KEY manquante dans le fichier .env")
        _client = genai.Client(api_key=settings.gemini_api_key)
    return _client


def embed_text(text: str) -> list[float]:
    """
    Transforme un texte (question ou fragment de cours) en un vecteur numérique
    de dimension 768 (ou celle définie dans EMBEDDING_DIMENSION).
    """
    client = get_client()
    response = client.models.embed_content(
        model=settings.gemini_embedding_model,
        contents=text,
        config=types.EmbedContentConfig(
            # Force la dimension du vecteur pour qu'elle corresponde exactement à pgvector
            output_dimensionality=settings.embedding_dimension
        ),
    )
    # On extrait la liste des nombres flottants du premier (et unique) embedding retourné
    return list(response.embeddings[0].values)


def embed_batch(texts: list[str]) -> list[list[float]]:
    """
    Vectorise une liste complète de fragments de texte.
    Retourne une liste de vecteurs dans le même ordre que les textes d'entrée.
    """
    if not texts:
        return []
    return [embed_text(t) for t in texts]