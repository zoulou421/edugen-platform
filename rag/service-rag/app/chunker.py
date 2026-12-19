from io import BytesIO
from pypdf import PdfReader
from app.config import settings


def extract_text_from_pdf(file_bytes: bytes) -> str:
    """
    Lit un fichier PDF reçu en mémoire (bytes) et concatène le texte de toutes ses pages.
    """
    # BytesIO transforme les octets bruts en un "fichier virtuel" lisible par PdfReader
    reader = PdfReader(BytesIO(file_bytes))
    # Extrait le texte de chaque page (remplace None par "" si une page est une image/vide)
    pages = [page.extract_text() or "" for page in reader.pages]
    # Assemble toutes les pages séparées par un retour à la ligne
    return "\n".join(pages).strip()


def chunk_text(
    text: str,
    chunk_size: int | None = None,
    chunk_overlap: int | None = None,
) -> list[str]:
    """
    Découpe un long texte en fragments (chunks) de taille fixe avec chevauchement (overlap).
    Exemple : si size=500 et overlap=100, on avance de 400 caractères à chaque étape.
    Cela garantit qu'une phrase coupée à la fin d'un fragment reste complète au début du suivant.
    """
    size = chunk_size or settings.chunk_size
    overlap = chunk_overlap or settings.chunk_overlap

    # Normalise les espaces multiples et retours à la ligne en un seul espace propre
    cleaned = " ".join(text.split())
    if not cleaned:
        return []

    chunks: list[str] = []
    start = 0
    length = len(cleaned)

    while start < length:
        # Calcule la position de fin du fragment courant
        end = start + size
        chunk = cleaned[start:end].strip()
        if chunk:
            chunks.append(chunk)
        # Si on a atteint ou dépassé la fin du texte, on arrête la boucle
        if end >= length:
            break
        # Avance de (size - overlap) en s'assurant d'avancer d'au moins 1 caractère
        start += max(size - overlap, 1)

    return chunks