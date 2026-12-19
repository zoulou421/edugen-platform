from pydantic_settings import BaseSettings, SettingsConfigDict


class Settings(BaseSettings):
    """
    Classe qui centralise et valide toutes les variables d'environnement du service.
    Si une variable existe dans le fichier .env, Pydantic l'injecte automatiquement
    en convertissant son type (str, int, float).
    """

    # Paramètres Gemini API
    gemini_api_key: str = ""
    gemini_embedding_model: str = "gemini-embedding-001"
    embedding_dimension: int = 768

    # Paramètres PostgreSQL / pgvector
    database_url: str = "postgresql://postgres:postgres@localhost:5432/edugen"

    # Paramètres Redis
    redis_url: str = "redis://localhost:6379/0"
    redis_cache_ttl: int = 3600

    # Paramètres Kafka
    kafka_bootstrap_servers: str = "localhost:9092"
    kafka_topic_ressource: str = "ressource.chargee"
    kafka_group_id: str = "service-rag-group"

    # Paramètres métier du pipeline RAG
    chunk_size: int = 500
    chunk_overlap: int = 100
    top_k: int = 5
    similarity_threshold: float = 0.60

    # Indique à Pydantic de lire le fichier ".env" et d'ignorer les variables inconnues
    model_config = SettingsConfigDict(env_file=".env", extra="ignore")


# Instance unique (singleton) importée dans tous les autres modules
settings = Settings()