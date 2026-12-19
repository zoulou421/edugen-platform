from contextlib import asynccontextmanager
from fastapi import FastAPI, File, Form, HTTPException, UploadFile
from pydantic import BaseModel, Field
from app.config import settings
from app.chunker import chunk_text, extract_text_from_pdf
from app.embeddings import LOCAL_EMBEDDING_MODEL, embed_batch, embed_text
from app.db import get_rag_config, init_db, search_similar, store_chunks
from app.cache import get_cached_results, make_cache_key, set_cached_results
from app.kafka_consumer import start_consumer_thread, stop_consumer


@asynccontextmanager
async def lifespan(app: FastAPI):
    try:
        init_db()
    except Exception as exc:
        print(f"[WARN] init_db différé : {exc}")

    start_consumer_thread()
    yield
    stop_consumer()


app = FastAPI(title="EduGen - service-rag", version="1.0.0", lifespan=lifespan)


class IndexTextRequest(BaseModel):
    ressource_id: int
    titre: str = "Sans titre"
    contenu: str


class SearchRequest(BaseModel):
    query: str
    top_k: int | None = Field(default=None, ge=1, le=20)
    threshold: float | None = Field(default=None, ge=0.0, le=1.0)
    ressource_id: int | None = None


@app.get("/")
def root():
    return {
        "service": "EduGen - service-rag",
        "status": "UP",
        "version": "1.0.0",
        "documentation": "/docs",
        "health": "/health",
    }


@app.get("/health")
def health():
    cfg = get_rag_config()
    return {
        "status": "UP",
        "service": "service-rag",
        "embedding_model_active": LOCAL_EMBEDDING_MODEL,
        "embedding_model_db": cfg["modele_embedding"],
        "dimension": settings.embedding_dimension,
        "taille_fragment": cfg["taille_fragment"],
        "chevauchement": cfg["chevauchement"],
        "nb_resultats": cfg["nb_resultats"],
        "seuil_similarite": cfg["seuil_similarite"],
    }


@app.post("/index")
def index_text(req: IndexTextRequest):
    cfg = get_rag_config()
    chunks = chunk_text(
        req.contenu,
        chunk_size=cfg["taille_fragment"],
        chunk_overlap=cfg["chevauchement"],
    )
    if not chunks:
        raise HTTPException(status_code=400, detail="Le contenu est vide.")
    vectors = embed_batch(chunks)
    count = store_chunks(req.ressource_id, req.titre, chunks, vectors)
    return {
        "ressource_id": req.ressource_id,
        "titre": req.titre,
        "chunks_indexed": count,
        "taille_fragment": cfg["taille_fragment"],
        "chevauchement": cfg["chevauchement"],
    }


@app.post("/index/pdf")
async def index_pdf(
    ressource_id: int = Form(...),
    titre: str = Form("Document PDF"),
    file: UploadFile = File(...),
):
    cfg = get_rag_config()
    data = await file.read()
    text = extract_text_from_pdf(data)
    if not text:
        raise HTTPException(status_code=400, detail="Aucun texte extractible du PDF.")
    chunks = chunk_text(
        text,
        chunk_size=cfg["taille_fragment"],
        chunk_overlap=cfg["chevauchement"],
    )
    vectors = embed_batch(chunks)
    count = store_chunks(ressource_id, titre, chunks, vectors)
    return {
        "ressource_id": ressource_id,
        "titre": titre,
        "chunks_indexed": count,
        "taille_fragment": cfg["taille_fragment"],
        "chevauchement": cfg["chevauchement"],
    }


@app.post("/search")
def search(req: SearchRequest):
    cfg = get_rag_config()
    top_k = req.top_k if req.top_k is not None else cfg["nb_resultats"]
    threshold = req.threshold if req.threshold is not None else cfg["seuil_similarite"]

    cache_key = make_cache_key(req.query, top_k, threshold, req.ressource_id)
    cached = get_cached_results(cache_key)
    if cached is not None:
        return {
            "statut": "ok" if cached else "insuffisant",
            "source": "cache",
            "top_k": top_k,
            "threshold": threshold,
            "results": cached,
        }

    query_vec = embed_text(req.query)
    results = search_similar(
        query_vec,
        top_k=top_k,
        threshold=threshold,
        ressource_id=req.ressource_id,
    )
    set_cached_results(cache_key, results)
    return {
        "statut": "ok" if results else "insuffisant",
        "source": "pgvector",
        "top_k": top_k,
        "threshold": threshold,
        "results": results,
    }