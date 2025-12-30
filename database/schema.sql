-- ============================================================================
-- SCRIPT DE CRÉATION DE LA BASE DE DONNÉES
-- Système de Gestion de Bibliothèque
-- PostgreSQL 12+
-- ============================================================================

-- Supprimer la base si elle existe déjà (ATTENTION : supprime toutes les données)
-- DROP DATABASE IF EXISTS bibliotheque_db;

-- Création de la base de données
CREATE DATABASE bibliotheque_db
    WITH
    ENCODING = 'UTF8'
    LC_COLLATE = 'French_France.1252'
    LC_CTYPE = 'French_France.1252'
    TEMPLATE = template0;

-- Se connecter à la base de données
\c bibliotheque_db;

-- ============================================================================
-- CRÉATION DES TABLES
-- ============================================================================

-- Table des livres
CREATE TABLE livres (
    id SERIAL PRIMARY KEY,
    titre VARCHAR(200) NOT NULL,
    auteur VARCHAR(100) NOT NULL,
    categorie VARCHAR(50) NOT NULL,
    nombre_exemplaires INTEGER DEFAULT 1 CHECK (nombre_exemplaires >= 0),
    exemplaires_disponibles INTEGER DEFAULT 1 CHECK (exemplaires_disponibles >= 0),
    date_ajout TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    -- Contrainte pour s'assurer que disponibles <= total
    CONSTRAINT check_exemplaires_coherence
        CHECK (exemplaires_disponibles <= nombre_exemplaires)
);

-- Table des membres
CREATE TABLE membres (
    id SERIAL PRIMARY KEY,
    nom VARCHAR(100) NOT NULL,
    prenom VARCHAR(100) NOT NULL,
    email VARCHAR(150) UNIQUE NOT NULL,
    adhesion_date DATE DEFAULT CURRENT_DATE,
    actif BOOLEAN DEFAULT TRUE,
    total_penalites DECIMAL(10,2) DEFAULT 0.00 CHECK (total_penalites >= 0),
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    date_modification TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- Table des emprunts
CREATE TABLE emprunts (
    id SERIAL PRIMARY KEY,
    membre_id INTEGER NOT NULL,
    livre_id INTEGER NOT NULL,
    date_emprunt DATE NOT NULL DEFAULT CURRENT_DATE,
    date_retour_prevue DATE NOT NULL,
    date_retour_effective DATE,
    penalite DECIMAL(10,2) DEFAULT 0.00 CHECK (penalite >= 0),
    statut VARCHAR(20) DEFAULT 'EN_COURS' CHECK (statut IN ('EN_COURS', 'TERMINE', 'EN_RETARD')),
    date_creation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,

    -- Clés étrangères avec cascade
    FOREIGN KEY (membre_id) REFERENCES membres(id) ON DELETE CASCADE,
    FOREIGN KEY (livre_id) REFERENCES livres(id) ON DELETE CASCADE,

    -- Contrainte : date retour prévue après date emprunt
    CONSTRAINT check_dates_coherence
        CHECK (date_retour_prevue > date_emprunt),

    -- Contrainte : si retour effectif, il doit être après emprunt
    CONSTRAINT check_retour_effectif
        CHECK (date_retour_effective IS NULL OR date_retour_effective >= date_emprunt)
);

-- Table des réservations (fonctionnalité bonus)
CREATE TABLE reservations (
    id SERIAL PRIMARY KEY,
    membre_id INTEGER NOT NULL,
    livre_id INTEGER NOT NULL,
    date_reservation TIMESTAMP DEFAULT CURRENT_TIMESTAMP,
    statut VARCHAR(20) DEFAULT 'ACTIVE' CHECK (statut IN ('ACTIVE', 'ANNULEE', 'HONOREE')),
    date_expiration TIMESTAMP DEFAULT (CURRENT_TIMESTAMP + INTERVAL '7 days'),

    FOREIGN KEY (membre_id) REFERENCES membres(id) ON DELETE CASCADE,
    FOREIGN KEY (livre_id) REFERENCES livres(id) ON DELETE CASCADE
);

-- Table de logs pour l'historique des actions (fonctionnalité bonus)
CREATE TABLE logs_activites (
    id SERIAL PRIMARY KEY,
    type_action VARCHAR(50) NOT NULL,
    description TEXT,
    table_concernee VARCHAR(50),
    id_enregistrement INTEGER,
    utilisateur VARCHAR(100),
    date_action TIMESTAMP DEFAULT CURRENT_TIMESTAMP
);

-- ============================================================================
-- CRÉATION DES INDEX POUR OPTIMISER LES PERFORMANCES
-- ============================================================================

-- Index pour améliorer les recherches de livres
CREATE INDEX idx_livres_titre ON livres(titre);
CREATE INDEX idx_livres_auteur ON livres(auteur);
CREATE INDEX idx_livres_categorie ON livres(categorie);
CREATE INDEX idx_livres_disponibilite ON livres(exemplaires_disponibles) WHERE exemplaires_disponibles > 0;

-- Index pour les membres
CREATE INDEX idx_membres_nom ON membres(nom);
CREATE INDEX idx_membres_prenom ON membres(prenom);
CREATE INDEX idx_membres_email ON membres(email);
CREATE INDEX idx_membres_actif ON membres(actif) WHERE actif = TRUE;

-- Index pour les emprunts
CREATE INDEX idx_emprunts_membre ON emprunts(membre_id);
CREATE INDEX idx_emprunts_livre ON emprunts(livre_id);
CREATE INDEX idx_emprunts_statut ON emprunts(statut);
CREATE INDEX idx_emprunts_date_retour ON emprunts(date_retour_prevue) WHERE statut = 'EN_COURS';
CREATE INDEX idx_emprunts_en_retard ON emprunts(date_retour_prevue, statut)
    WHERE statut = 'EN_COURS' AND date_retour_prevue < CURRENT_DATE;

-- ============================================================================
-- CRÉATION DES VUES POUR FACILITER LES REQUÊTES COURANTES
-- ============================================================================

-- Vue des emprunts en cours avec détails
CREATE OR REPLACE VIEW vue_emprunts_en_cours AS
SELECT
    e.id AS emprunt_id,
    e.date_emprunt,
    e.date_retour_prevue,
    e.penalite,
    m.id AS membre_id,
    m.nom || ' ' || m.prenom AS membre_nom_complet,
    m.email AS membre_email,
    l.id AS livre_id,
    l.titre AS livre_titre,
    l.auteur AS livre_auteur,
    CASE
        WHEN e.date_retour_prevue < CURRENT_DATE THEN TRUE
        ELSE FALSE
    END AS en_retard,
    CASE
        WHEN e.date_retour_prevue < CURRENT_DATE
        THEN (CURRENT_DATE - e.date_retour_prevue)
        ELSE 0
    END AS jours_retard
FROM emprunts e
JOIN membres m ON e.membre_id = m.id
JOIN livres l ON e.livre_id = l.id
WHERE e.statut = 'EN_COURS'
ORDER BY e.date_retour_prevue;

-- Vue des statistiques générales
CREATE OR REPLACE VIEW vue_statistiques AS
SELECT
    (SELECT COUNT(*) FROM livres) AS total_livres,
    (SELECT SUM(nombre_exemplaires) FROM livres) AS total_exemplaires,
    (SELECT SUM(exemplaires_disponibles) FROM livres) AS exemplaires_disponibles,
    (SELECT COUNT(*) FROM membres WHERE actif = TRUE) AS membres_actifs,
    (SELECT COUNT(*) FROM emprunts WHERE statut = 'EN_COURS') AS emprunts_en_cours,
    (SELECT COUNT(*) FROM emprunts WHERE statut = 'EN_COURS' AND date_retour_prevue < CURRENT_DATE) AS emprunts_en_retard;
