import hashlib
import json
import redis
from app.config import settings

# Connexion Redis réutilisée (pattern Singleton)
_redis_client = None


def get_redis():
    """Initialise et retourne le client Redis."""
    global _redis_client
    if _redis_client is None:
        # decode_responses=True retourne des chaînes str au lieu d'octets bytes
        _redis_client = redis.Redis.from_url(settings.redis_url, decode_responses=True)
    return _redis_client


def make_cache_key(query: str, top_k: int, threshold: float, ressource_id: str | None) -> str:
    """
    Génère une clé Redis unique et déterministe à partir des paramètres de recherche.
    On utilise SHA-256 pour éviter les caractères spéciaux ou les clés trop longues.
    """
    raw = f"{query}|{top_k}|{threshold}|{ressource_id or ''}"
    digest = hashlib.sha256(raw.encode("utf-8")).hexdigest()
    return f"rag:search:{digest}"


def get_cached_results(key: str) -> list[dict] | None:
    """Tente de récupérer un résultat déjà calculé depuis Redis. Retourne None si absent ou si Redis est éteint."""
    try:
        value = get_redis().get(key)
        return json.loads(value) if value else None
    except Exception:
        # Tolérance aux pannes : si Redis est indisponible, le RAG continue simplement via pgvector
        return None


def set_cached_results(key: str, results: list[dict]) -> None:
    """Enregistre les résultats de recherche dans Redis avec une durée d'expiration (TTL)."""
    try:
        get_redis().setex(key, settings.redis_cache_ttl, json.dumps(results))
    except Exception:
        pass