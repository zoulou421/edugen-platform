# Image officielle Python 3.11 légère pour réduire la taille du conteneur
FROM python:3.11-slim

# Définit le répertoire de travail à l'intérieur du conteneur
WORKDIR /app

# Copie d'abord requirements.txt pour profiter du cache Docker si les dépendances ne changent pas
COPY requirements.txt .

# Installe les bibliothèques Python sans garder le cache pip (--no-cache-dir)
RUN pip install --no-cache-dir -r requirements.txt

# Copie tout le code source du dossier app/ dans /app/app/
COPY app/ ./app/

# Documente le port d'écoute du microservice service-rag (8084)
EXPOSE 8084

# Commande lancée au démarrage du conteneur : démarre FastAPI sur toutes les interfaces (0.0.0.0)
CMD ["uvicorn", "app.main:app", "--host", "0.0.0.0", "--port", "8084"]