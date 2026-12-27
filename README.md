# EduGen — Plateforme Pédagogique Intelligente

EduGen est une plateforme pédagogique basée sur une architecture **microservices**, intégrant la **génération de contenus et de quiz assistée par IA (RAG + LLM local)**, la **correction automatique**, l'**authentification sécurisée (Keycloak)** et la **traçabilité événementielle (Kafka)**.

---
## 0. BPMN du système EDUGEN

![BPMN processus.png](BPMN%20processus.png)


## 1. Architecture Techniques microservices

![architecture techniques microservices.png](architecture%20techniques%20microservices.png)


```text
                      ┌─────────────────────────┐
                      │   Keycloak (OIDC/JWT)   │
                      └────────────┬────────────┘
                                   │
┌─────────────────┐   REST/JWT     ▼
│  Frontend Web   │ ──────► ┌──────────────────────┐
│ Angular (4200)  │         │  API Gateway (8080)  │ ◄──► Eureka (service-registration)
└─────────────────┘         │ Spring Cloud Gateway │ ◄──► service-config
                            └──────────┬───────────┘
                                       │
       ┌───────────────┬───────────────┼───────────────┬───────────────┐
       ▼               ▼               ▼               ▼               ▼
service-utilisateurs  service-pedago  service-gen   service-quiz   service-tracabilite
   (Spring Boot)      (Spring Boot)  (Spring Boot)   (Port 8086)     (Spring Boot)
                                           │               │
                                           └───────┬───────┘
                                                   ▼
                                         service-rag (Python)
                                                   │
                                      ┌────────────┴────────────┐
                                      ▼                         ▼
                               PostgreSQL + pgvector      Ollama (llama3.2)
                               + Redis (cache)            (LLM local)
```

### Bus d'événements asynchrone
- **Apache Kafka** : centralise les événements métiers et d'audit sur les topics :
  - `ressource.chargee`
  - `evenements.audit`

---

## 2. Stack Technique

### Backend & IA
- **Java / Spring Boot** (microservices métiers, REST, Validation Jakarta, OpenAPI/Swagger)
- **Spring Cloud Gateway** (point d'entrée unique sur le port `8080`)
- **Spring Cloud Config & Eureka** (configuration centralisée et découverte de services)
- **Python (`service-rag`)** (recherche sémantique de fragments pédagogiques)
- **Ollama (`llama3.2`)** (génération locale de JSON structuré pour les quiz et contenus)
- **PostgreSQL + pgvector** (base relationnelle + stockage vectoriel)
- **Redis** (cache des résultats de recherche RAG)
- **Apache Kafka** (traçabilité asynchrone)
- **Keycloak** (OAuth 2.0 / OIDC / JWT Bearer)

### Frontend
- **Angular** (Standalone Components, `HttpClient`, `FormsModule`, SCSS)
- Espaces dédiés : **Apprenant**, **Enseignant**, **Administrateur**

---

## Architecture fonctionnelle de l'application
![architecture fonctionnelle.png](architecture%20fonctionnelle.png)

## Diagramme globale de classe
![diagramme de classe globale.png](diagramme%20de%20classe%20globale.png)


## Schema de base de données
![schema BDD.png](schema%20BDD.png)

## 3. Description des Microservices

| Service | Rôle principal |
|---|---|
| `passerelle-api` (`8080`) | Point d'entrée unique, routage vers les microservices, validation JWT |
| `service-registration` | Serveur Eureka pour l'enregistrement et la découverte des services |
| `service-config` | Configuration centralisée des microservices |
| `service-utilisateurs` | Gestion des comptes utilisateurs et synchronisation avec Keycloak |
| `service-pedagogique` | Gestion des matières, contenus publiés, quiz et résultats |
| `service-generation` | Génération de contenus pédagogiques personnalisés |
| `service-rag` | Recherche vectorielle de fragments pédagogiques (`/search`) |
| `service-quiz` (`8086`) | Génération IA de quiz QCM (CQ3) et correction automatique (F12) |
| `service-tracabilite` | Consommation des événements d'audit depuis Kafka |

---

## 4. Zoom sur `service-quiz` (Port `8086`)

### Endpoints principaux
- **`POST /api/v1/quiz/generer`**
  - Interroge `service-rag` pour récupérer les fragments pertinents d'une matière sur un thème donné.
  - Construit un prompt strict et sollicite **Ollama (`llama3.2`)** en mode JSON.
  - Applique la **normalisation et validation du schéma CQ3** (jusqu'à **2 tentatives** avec journalisation détaillée).
  - Publie un événement `GENERATION_QUIZ` dans Kafka (`evenements.audit`).

- **`POST /api/v1/quiz/corriger`**
  - Compare les réponses soumises par l'apprenant avec les questions de référence (`questionsRef`).
  - Calcule le score (`score / noteMax`) et retourne le détail question par question (`reponseApprenant`, `bonneReponse`, `estCorrecte`).
  - Publie un événement `CORRECTION_QUIZ` dans Kafka (`evenements.audit`).

### Exemples de payloads JSON

#### Requête `POST /api/v1/quiz/generer`
```json
{
  "matiereId": 3,
  "theme": "Les systèmes distribués",
  "type": "QUIZ",
  "niveau": "Licence 3",
  "nbQuestions": 3
}
```

#### Requête `POST /api/v1/quiz/corriger`
```json
{
  "quizId": 1,
  "reponses": [
    { "ordre": 1, "texteSelectionne": "Améliorer la sécurité" },
    { "ordre": 2, "texteSelectionne": "Découpler les actions" }
  ],
  "questionsRef": [
    {
      "ordre": 1,
      "type": "QCM",
      "enonce": "Quel est le but principal des microservices ?",
      "reponses": [
        { "texte": "Améliorer la sécurité", "estCorrecte": true },
        { "texte": "Réduire le réseau", "estCorrecte": false }
      ]
    }
  ]
}
```

---

## 5. Frontend Angular (`frontend/`)

### Organisation principale
```text
src/app/
├── core/
│   ├── auth/                      # Gestion JWT / Keycloak
│   └── services/
│       ├── generation/            # Appels génération de contenus
│       ├── pedagogique/           # Appels matières & contenus
│       ├── quiz/                  # QuizService (genererQuiz, corrigerQuiz)
│       ├── rag/                   # Appels recherche RAG
│       ├── tracabilite/           # Historique & audit
│       └── utilisateurs/          # Gestion utilisateurs
└── features/
    ├── admin/                     # Dashboard, matières, utilisateurs, config IA, RAG
    ├── enseignant/                # Validation pédagogique
    └── apprenant/
        └── quiz/quiz-apprenant/   # Génération IA, catalogue publiés, passage & correction
```

### Fonctionnalités de l'écran `Passer un quiz` (`/apprenant/quiz`)
1. **Génération IA à la demande** : saisie de `matiereId`, `theme`, `niveau` et `nbQuestions`, appel à `POST http://localhost:8080/api/v1/quiz/generer` puis lancement immédiat du QCM.
2. **Catalogue des quiz publiés** : chargement depuis `GET http://localhost:8080/api/contenus/statut/PUBLIE`.
3. **Passage interactif du quiz** : sélection des réponses radio, validation du formulaire complet.
4. **Correction automatique et résumé** : appel à `POST http://localhost:8080/api/v1/quiz/corriger`, affichage du score, du pourcentage de réussite, du détail par question et sauvegarde du résultat.

---

## 6. Prérequis et Lancement

### Prérequis
- **Java 17+** et **Maven**
- **Node.js 18+** et **Angular CLI** (`npm install -g @angular/cli`)
- **Python 3.10+** (pour `service-rag`)
- **Docker / Docker Compose** (PostgreSQL + pgvector, Redis, Kafka, Keycloak)
- **Ollama** installé localement avec le modèle `llama3.2`

### Démarrage rapide

1. **Démarrer Ollama et vérifier le modèle :**
   ```bash
   ollama pull llama3.2
   ollama serve
   ```

2. **Démarrer l'infrastructure (PostgreSQL, Redis, Kafka, Keycloak) :**
   ```bash
   docker compose up -d
   ```

3. **Démarrer les microservices backend dans l'ordre :**
   1. `service-config`
   2. `service-registration` (Eureka)
   3. `passerelle-api` (port `8080`)
   4. `service-utilisateurs`, `service-pedagogique`, `service-rag`, `service-generation`, `service-quiz` (`8086`), `service-tracabilite`

4. **Démarrer le frontend Angular :**
   ```bash
   cd frontend
   npm install
   ng serve
   ```
   L'application est accessible sur **`http://localhost:4200`**.

---

## 7. Documentation API (Swagger)
- Swagger `service-quiz` (direct) : `http://localhost:8086/swagger-ui/index.html`
- Authentification : cliquer sur **Authorize** et renseigner un **JWT Bearer Token** valide issu de Keycloak.

---

## 8. Évolutions envisagées
- Persistance complète des quiz générés à la volée dans `service-pedagogique` (remplacement de l'identifiant temporaire `quizId: 1`).
- Enrichissement du prompt et/ou passage à un modèle Ollama plus performant pour affiner encore la pertinence pédagogique des questions.
- Ajout d'un historique détaillé des tentatives côté apprenant.