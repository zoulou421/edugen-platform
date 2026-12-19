from contextlib import asynccontextmanager
from fastapi import FastAPI, File, Form, HTTPException, UploadFile
from pydantic import BaseModel, Field
from app.config import settings
from app.chunker import chunk_text, extract_text_from_pdf
from app.embeddings import embed_batch, embed_text
from app.db import init_db, search_similar, store_chunks
from app.cache import get_cached_results, make_cache_key, set_cached_results
from app.kafka_consumer import start_consumer_thread, stop_consumer


@asynccontextmanager
async def lifespan(app: FastAPI):
    """
    Gère le cycle de vie de l'application FastAPI :
    - Avant 'yield' : actions exécutées au démarrage du serveur
    - Après 'yield' : actions exécutées à l'arrêt du serveur
    """
    try:
        # Crée l'extension pgvector et la table fragment_document si PostgreSQL est démarré
        init_db()
    except Exception as exc:
        print(f"[WARN] init_db différé : {exc}")

    # Lance l'écoute Kafka en arrière-plan
    start_consumer_thread()
    yield
    # Arrête proprement le consommateur Kafka quand on coupe FastAPI
    stop_consumer()


# Création de l'application FastAPI avec documentation Swagger automatique sur /docs
app = FastAPI(title="EduGen - service-rag", version="1.0.0", lifespan=lifespan)


class IndexTextRequest(BaseModel):
    """Schéma de validation JSON pour l'endpoint POST /index."""
    ressource_id: str
    titre: str = "Sans titre"
    contenu: str


class SearchRequest(BaseModel):
    """Schéma de validation JSON pour l'endpoint POST /search."""
    query: str
    top_k: int = Field(default=settings.top_k, ge=1, le=20)
    threshold: float = Field(default=settings.similarity_threshold, ge=0.0, le=1.0)
    ressource_id: str | None = None


@app.get("/")
def root():
    """
    Route racine du microservice.
    Évite un 404 Not Found et fournit un point d'entrée clair avec les liens utiles.
    """
    return {
        "service": "EduGen - service-rag",
        "status": "UP",
        "version": "1.0.0",
        "documentation": "/docs",
        "health": "/health",
    }


@app.get("/health")
def health():
    """Endpoint de vérification (équivalent d'Actuator /health dans Spring Boot)."""
    return {
        "status": "UP",
        "service": "service-rag",
        "embedding_model": settings.gemini_embedding_model,
        "dimension": settings.embedding_dimension,
    }


@app.post("/index")
def index_text(req: IndexTextRequest):
    """Indexe un texte brut : découpage -> vectorisation Gemini -> sauvegarde dans pgvector."""
    chunks = chunk_text(req.contenu)
    if not chunks:
        raise HTTPException(status_code=400, detail="Le contenu est vide.")
    vectors = embed_batch(chunks)
    count = store_chunks(req.ressource_id, req.titre, chunks, vectors)
    return {
        "ressource_id": req.ressource_id,
        "titre": req.titre,
        "chunks_indexed": count,
    }


@app.post("/index/pdf")
async def index_pdf(
    ressource_id: str = Form(...),
    titre: str = Form("Document PDF"),
    file: UploadFile = File(...),
):
    """Indexe un document PDF envoyé en multipart/form-data."""
    data = await file.read()
    text = extract_text_from_pdf(data)
    if not text:
        raise HTTPException(status_code=400, detail="Aucun texte extractible du PDF.")
    chunks = chunk_text(text)
    vectors = embed_batch(chunks)
    count = store_chunks(ressource_id, titre, chunks, vectors)
    return {
        "ressource_id": ressource_id,
        "titre": titre,
        "chunks_indexed": count,
    }


@app.post("/search")
def search(req: SearchRequest):
    """
    Recherche sémantique :
    1. Vérifie d'abord si la réponse est déjà en cache dans Redis.
    2. Sinon, vectorise la question via Gemini, interroge pgvector, puis met en cache.
    """
    cache_key = make_cache_key(req.query, req.top_k, req.threshold, req.ressource_id)
    cached = get_cached_results(cache_key)
    if cached is not None:
        return {"source": "cache", "results": cached}

    query_vec = embed_text(req.query)
    results = search_similar(
        query_vec,
        top_k=req.top_k,
        threshold=req.threshold,
        ressource_id=req.ressource_id,
    )
    set_cached_results(cache_key, results)
    return {"source": "pgvector", "results": results}