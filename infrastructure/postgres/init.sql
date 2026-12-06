-- ============================================================================
-- SCRIPT D'INITIALISATION DE LA BASE DE DONNÉES EDUGEN (PostgreSQL 16)
-- Architecture : 19 tables relationnelles + extension vectorielle pgvector
-- Alignement : Diagramme de classes du Chapitre 3 (Mémoire Master ISI)
-- ============================================================================

-- Activation de l'extension pgvector pour le stockage et la recherche cosinus
CREATE EXTENSION IF NOT EXISTS vector;

-- ============================================================================
-- MODULE 1 : GESTION DES UTILISATEURS & RÔLES (service-utilisateurs)
-- Couvre les exigences : F1, F2, RF1, RF10
-- ============================================================================

-- Table centrale des comptes utilisateurs synchronisés avec Keycloak
CREATE TABLE utilisateur (
                             id SERIAL PRIMARY KEY,
                             keycloak_id VARCHAR(100) UNIQUE,          -- Identifiant UUID sub issu du JWT Keycloak
                             nom VARCHAR(100) NOT NULL,
                             prenom VARCHAR(100) NOT NULL,
                             email VARCHAR(150) UNIQUE NOT NULL,
                             statut VARCHAR(30) DEFAULT 'ACTIF',       -- Valeurs : ACTIF | SUSPENDU
                             date_creation DATE DEFAULT CURRENT_DATE
);
COMMENT ON TABLE utilisateur IS 'Comptes utilisateurs de la plateforme (Administrateurs, Enseignants, Apprenants)';

-- Référentiel des rôles RBAC
CREATE TABLE role (
                      id SERIAL PRIMARY KEY,
                      libelle VARCHAR(50) UNIQUE NOT NULL       -- ADMINISTRATEUR | ENSEIGNANT | APPRENANT
);
COMMENT ON TABLE role IS 'Rôles fonctionnels contrôlant les permissions RBAC';

-- Table d''association N-N entre utilisateurs et rôles
CREATE TABLE utilisateur_role (
                                  utilisateur_id INT NOT NULL REFERENCES utilisateur(id) ON DELETE CASCADE,
                                  role_id INT NOT NULL REFERENCES role(id) ON DELETE CASCADE,
                                  PRIMARY KEY (utilisateur_id, role_id)
);

-- ============================================================================
-- MODULE 2 : TRAÇABILITÉ & CONFIGURATION DU MOTEUR IA
-- Couvre les exigences : F13, F14, F15, RF9, RF10
-- ============================================================================

-- Journal d''audit alimenté de manière asynchrone via Kafka (topic evenements.audit)
CREATE TABLE historique (
                            id SERIAL PRIMARY KEY,
                            utilisateur_id INT REFERENCES utilisateur(id) ON DELETE SET NULL,
                            action VARCHAR(100) NOT NULL,             -- Ex: CREATION_UTILISATEUR, INDEXATION_RAG, VALIDATION_COURS
                            date_heure TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                            details TEXT                              -- Détails JSON ou description de l''opération
);
COMMENT ON TABLE historique IS 'Journal d''audit et de traçabilité des opérations système';

-- Paramètres dynamiques du pipeline RAG et des modèles Ollama
CREATE TABLE configuration_moteur_ia (
                                         id SERIAL PRIMARY KEY,
                                         utilisateur_id INT REFERENCES utilisateur(id) ON DELETE SET NULL,
                                         modele_llm VARCHAR(100) NOT NULL,         -- Ex: llama3.2, mistral
                                         modele_embedding VARCHAR(100) NOT NULL,   -- Ex: nomic-embed-text (768 dimensions)
                                         taille_fragment INT NOT NULL DEFAULT 500, -- Taille maximale d''un chunk en caractères
                                         chevauchement INT NOT NULL DEFAULT 100,   -- Overlap entre deux chunks consécutifs
                                         nb_resultats INT NOT NULL DEFAULT 5,      -- Paramètre Top-K pour la recherche vectorielle
                                         seuil_similarite FLOAT NOT NULL DEFAULT 0.65, -- Score cosinus minimum requis (0.0 à 1.0)
                                         nb_tentatives INT NOT NULL DEFAULT 2,     -- Nombre max de retries en cas d''échec de validation JSON
                                         date_mise_a_jour TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);
COMMENT ON TABLE configuration_moteur_ia IS 'Paramétrage dynamique des modèles IA et hyperparamètres RAG';

-- ============================================================================
-- MODULE 3 : ORGANISATION PÉDAGOGIQUE & CORPUS RAG
-- Couvre les exigences : F3, F4, F5, F16, CQ4, RF7
-- ============================================================================

-- Référentiel des matières enseignées à l''ISI
CREATE TABLE matiere (
                         id SERIAL PRIMARY KEY,
                         intitule VARCHAR(150) NOT NULL,
                         description TEXT
);

-- Cloisonnement des accès : affectation des enseignants et apprenants aux matières (CQ4)
CREATE TABLE utilisateur_matiere (
                                     utilisateur_id INT NOT NULL REFERENCES utilisateur(id) ON DELETE CASCADE,
                                     matiere_id INT NOT NULL REFERENCES matiere(id) ON DELETE CASCADE,
                                     PRIMARY KEY (utilisateur_id, matiere_id)
);
COMMENT ON TABLE utilisateur_matiere IS 'Cloisonnement pédagogique garantissant que le RAG ne cherche que dans les matières autorisées';

-- Métadonnées des documents sources déposés par l''administrateur
CREATE TABLE ressource_pedagogique (
                                       id SERIAL PRIMARY KEY,
                                       matiere_id INT NOT NULL REFERENCES matiere(id) ON DELETE CASCADE,
                                       titre VARCHAR(255) NOT NULL,
                                       format VARCHAR(20) NOT NULL,              -- PDF | DOCX | TXT
                                       chemin VARCHAR(500) NOT NULL,             -- Chemin de stockage local ou volume partagé
                                       statut_indexation VARCHAR(30) DEFAULT 'EN_ATTENTE' -- EN_ATTENTE | INDEXE | ERREUR
);

-- Chunks textuels et leurs représentations vectorielles (768 dimensions pour nomic-embed-text)
CREATE TABLE fragment_document (
                                   id SERIAL PRIMARY KEY,
                                   ressource_id INT NOT NULL REFERENCES ressource_pedagogique(id) ON DELETE CASCADE,
                                   contenu TEXT NOT NULL,                    -- Extrait textuel du document
                                   embedding vector(768),                    -- Vecteur dense généré par Ollama
                                   position INT NOT NULL                     -- Ordre séquentiel du fragment dans le document
);

-- Index HNSW (Hierarchical Navigable Small World) pour la recherche rapide par distance cosinus
CREATE INDEX idx_fragment_embedding ON fragment_document
    USING hnsw (embedding vector_cosine_ops);

-- ============================================================================
-- MODULE 4 : CONTENUS GÉNÉRÉS & VALIDATION PÉDAGOGIQUE
-- Couvre les exigences : F8, F9, F10, F11, F17, CQ3, RF4, RF5, RF8
-- ============================================================================

-- Super-classe (héritage par jointure) regroupant les cours et quiz générés par l''IA
CREATE TABLE contenu_genere (
                                id SERIAL PRIMARY KEY,
                                matiere_id INT NOT NULL REFERENCES matiere(id) ON DELETE CASCADE,
                                utilisateur_id INT NOT NULL REFERENCES utilisateur(id) ON DELETE CASCADE,
                                titre VARCHAR(255) NOT NULL,
                                consigne TEXT NOT NULL,                   -- Prompt / demande initiale de génération
                                date_generation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                                statut VARCHAR(30) DEFAULT 'GENERE',      -- Cycle de vie : GENERE -> VALIDE / REJETE -> PUBLIE
                                date_publication DATE
);

-- Spécialisation : Support de cours structuré généré par l''IA
CREATE TABLE cours (
                       id INT PRIMARY KEY REFERENCES contenu_genere(id) ON DELETE CASCADE,
                       contenu TEXT NOT NULL,                    -- Contenu structuré du cours (JSON / Markdown)
                       niveau VARCHAR(50)                        -- Ex: Licence 3, Master 1, Master 2
);

-- Spécialisation : Évaluation ou Quiz généré par l''IA
CREATE TABLE quiz (
                      id INT PRIMARY KEY REFERENCES contenu_genere(id) ON DELETE CASCADE,
                      type VARCHAR(30) NOT NULL DEFAULT 'QUIZ', -- QUIZ | EVALUATION
                      duree INT DEFAULT 15,                     -- Durée conseillée en minutes
                      note_max FLOAT DEFAULT 20.0
);

-- Traçabilité des sources RAG : lie chaque contenu généré aux fragments exacts utilisés
CREATE TABLE contenu_fragment (
                                  contenu_id INT NOT NULL REFERENCES contenu_genere(id) ON DELETE CASCADE,
                                  fragment_id INT NOT NULL REFERENCES fragment_document(id) ON DELETE CASCADE,
                                  PRIMARY KEY (contenu_id, fragment_id)
);

-- Historique des décisions de validation prises par les enseignants (RF8)
CREATE TABLE validation (
                            id SERIAL PRIMARY KEY,
                            contenu_id INT NOT NULL REFERENCES contenu_genere(id) ON DELETE CASCADE,
                            utilisateur_id INT NOT NULL REFERENCES utilisateur(id) ON DELETE CASCADE,
                            decision VARCHAR(30) NOT NULL,            -- VALIDE | REJETE
                            commentaire TEXT,                         -- Justification pédagogique de l''enseignant
                            date_validation TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- MODULE 5 : ÉVALUATIONS, QUESTIONS & RÉSULTATS DES APPRENANTS
-- Couvre les exigences : F12, RF6
-- ============================================================================

-- Questions composant un quiz
CREATE TABLE question (
                          id SERIAL PRIMARY KEY,
                          quiz_id INT NOT NULL REFERENCES quiz(id) ON DELETE CASCADE,
                          enonce TEXT NOT NULL,
                          type VARCHAR(30) DEFAULT 'QCM',           -- QCM | VRAI_FAUX
                          ordre INT NOT NULL
);

-- Choix de réponses possibles pour une question
CREATE TABLE reponse (
                         id SERIAL PRIMARY KEY,
                         question_id INT NOT NULL REFERENCES question(id) ON DELETE CASCADE,
                         texte VARCHAR(500) NOT NULL,
                         est_correcte BOOLEAN NOT NULL DEFAULT FALSE
);

-- Session de passage d''un quiz par un apprenant et score final calculé
CREATE TABLE resultat (
                          id SERIAL PRIMARY KEY,
                          utilisateur_id INT NOT NULL REFERENCES utilisateur(id) ON DELETE CASCADE,
                          quiz_id INT NOT NULL REFERENCES quiz(id) ON DELETE CASCADE,
                          score FLOAT NOT NULL,
                          date_realisation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
                          tentative INT DEFAULT 1
);

-- Détail des réponses soumises par l''apprenant question par question
CREATE TABLE reponse_apprenant (
                                   id SERIAL PRIMARY KEY,
                                   resultat_id INT NOT NULL REFERENCES resultat(id) ON DELETE CASCADE,
                                   question_id INT NOT NULL REFERENCES question(id) ON DELETE CASCADE,
                                   reponse_id INT REFERENCES reponse(id) ON DELETE SET NULL,
                                   reponse_libre TEXT,
                                   est_correcte BOOLEAN NOT NULL DEFAULT FALSE,
                                   points_obtenus FLOAT NOT NULL DEFAULT 0.0
);

-- ============================================================================
-- MODULE 6 : INTERACTION QUESTION-RÉPONSE (ASSISTANT RAG)
-- Couvre les exigences : F6, F7, RF2, RF3
-- ============================================================================

-- Historique conversationnel des questions posées par les apprenants et réponses sourcées
CREATE TABLE echange (
                         id SERIAL PRIMARY KEY,
                         utilisateur_id INT NOT NULL REFERENCES utilisateur(id) ON DELETE CASCADE,
                         matiere_id INT REFERENCES matiere(id) ON DELETE SET NULL,
                         question_posee TEXT NOT NULL,
                         reponse_generee TEXT NOT NULL,
                         date_echange TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Traçabilité des fragments documentaires cités à l''appui de chaque réponse RAG
CREATE TABLE echange_fragment (
                                  echange_id INT NOT NULL REFERENCES echange(id) ON DELETE CASCADE,
                                  fragment_id INT NOT NULL REFERENCES fragment_document(id) ON DELETE CASCADE,
                                  PRIMARY KEY (echange_id, fragment_id)
);

-- ============================================================================
-- JEU DE DONNÉES INITIAL (Bootstrap du système)
-- ============================================================================
INSERT INTO role (libelle) VALUES ('ADMINISTRATEUR'), ('ENSEIGNANT'), ('APPRENANT');

INSERT INTO utilisateur (nom, prenom, email, statut)
VALUES ('Admin', 'EduGen', 'admin@isi.sn', 'ACTIF');

INSERT INTO utilisateur_role (utilisateur_id, role_id) VALUES (1, 1);

INSERT INTO configuration_moteur_ia
(utilisateur_id, modele_llm, modele_embedding, taille_fragment, chevauchement, nb_resultats, seuil_similarite, nb_tentatives)
VALUES (1, 'llama3.2', 'nomic-embed-text', 600, 100, 5, 0.65, 2);