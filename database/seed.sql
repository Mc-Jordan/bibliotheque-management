-- ============================================================================
-- SCRIPT D'INSERTION DE DONNÉES DE TEST
-- À exécuter après schema.sql
-- ============================================================================

\c bibliotheque_db;

-- Nettoyer les données existantes (optionnel)
TRUNCATE TABLE emprunts, reservations, membres, livres, logs_activites RESTART IDENTITY CASCADE;

-- ============================================================================
-- INSERTION DE LIVRES DE TEST
-- ============================================================================

INSERT INTO livres (titre, auteur, categorie, nombre_exemplaires, exemplaires_disponibles) VALUES
-- Romans classiques français
('Les Misérables', 'Victor Hugo', 'Roman Classique', 3, 3),
('Le Comte de Monte-Cristo', 'Alexandre Dumas', 'Roman d''Aventure', 2, 2),
('Madame Bovary', 'Gustave Flaubert', 'Roman Classique', 2, 2),
('L''Étranger', 'Albert Camus', 'Roman Philosophique', 2, 2),
('Le Petit Prince', 'Antoine de Saint-Exupéry', 'Conte', 5, 5),

-- Science-Fiction
('1984', 'George Orwell', 'Science-Fiction', 3, 3),
('Fondation', 'Isaac Asimov', 'Science-Fiction', 2, 2),
('Dune', 'Frank Herbert', 'Science-Fiction', 2, 2),
('Le Meilleur des mondes', 'Aldous Huxley', 'Science-Fiction', 2, 2),

-- Fantasy
('Harry Potter à l''école des sorciers', 'J.K. Rowling', 'Fantasy', 4, 4),
('Le Seigneur des Anneaux - La Communauté de l''anneau', 'J.R.R. Tolkien', 'Fantasy', 3, 3),
('Le Trône de Fer', 'George R.R. Martin', 'Fantasy', 2, 2),

-- Romans contemporains
('L''Alchimiste', 'Paulo Coelho', 'Roman Contemporain', 3, 3),
('Cent ans de solitude', 'Gabriel García Márquez', 'Roman Contemporain', 2, 2),

-- Essais et Philosophie
('Sapiens: Une brève histoire de l''humanité', 'Yuval Noah Harari', 'Essai', 2, 2),
('Le Mythe de Sisyphe', 'Albert Camus', 'Philosophie', 1, 1),

-- Développement personnel
('Les 7 habitudes des gens efficaces', 'Stephen Covey', 'Développement Personnel', 2, 2),
('L''art de la guerre', 'Sun Tzu', 'Stratégie', 1, 1),

-- Romans policiers
('Le Crime de l''Orient-Express', 'Agatha Christie', 'Policier', 2, 2),
('Millenium 1 - Les hommes qui n''aimaient pas les femmes', 'Stieg Larsson', 'Thriller', 2, 2);

-- ============================================================================
-- INSERTION DE MEMBRES DE TEST
-- ============================================================================

INSERT INTO membres (nom, prenom, email, adhesion_date, actif, total_penalites) VALUES
-- Membres actifs
('MC', 'Jordan', 'mcjordan@email.com', '2024-01-15', TRUE, 0.00),
('Franck', 'Tchana', 'francktchana@email.com', '2024-02-20', TRUE, 0.00),
('Bernard', 'Pierre', 'pierre.bernard@email.com', '2024-03-10', TRUE, 0.00),
('Garnier', 'Foche', 'foche@email.com', '2024-04-05', TRUE, 0.00),
('Fandio', 'Lucie', 'luc.fandio@email.com', '2024-05-12', TRUE, 0.00),
('Robert', 'Brice', 'brice.robert@email.com', '2024-06-08', TRUE, 0.00),
('Petit', 'Marc', 'marc.petit@email.com', '2024-07-22', TRUE, 500.00),
('Durand', 'Isabelle', 'isabelle.durand@email.com', '2024-08-15', TRUE, 0.00),
('Leroy', 'François', 'francois.leroy@email.com', '2024-09-01', TRUE, 0.00),
('Michelle', 'Claire', 'claire.michelle@email.com', '2024-10-10', TRUE, 0.00),

-- Quelques membres inactifs
('Abdou', 'Paul', 'paul.abdou@email.com', '2023-05-20', FALSE, 2000.00),
('Sama', 'billy', 'billy.sama@email.com', '2023-08-15', FALSE, 0.00);

-- ============================================================================
-- INSERTION D'EMPRUNTS DE TEST
-- ============================================================================

-- Emprunts en cours (récents)
INSERT INTO emprunts (membre_id, livre_id, date_emprunt, date_retour_prevue, statut, penalite) VALUES
(1, 1, CURRENT_DATE - INTERVAL '5 days', CURRENT_DATE + INTERVAL '9 days', 'EN_COURS', 0.00),
(2, 10, CURRENT_DATE - INTERVAL '3 days', CURRENT_DATE + INTERVAL '11 days', 'EN_COURS', 0.00),
(3, 5, CURRENT_DATE - INTERVAL '7 days', CURRENT_DATE + INTERVAL '7 days', 'EN_COURS', 0.00),
(4, 13, CURRENT_DATE - INTERVAL '2 days', CURRENT_DATE + INTERVAL '12 days', 'EN_COURS', 0.00);

-- Emprunts en retard
INSERT INTO emprunts (membre_id, livre_id, date_emprunt, date_retour_prevue, statut, penalite) VALUES
(5, 6, CURRENT_DATE - INTERVAL '20 days', CURRENT_DATE - INTERVAL '6 days', 'EN_COURS', 0.00),
(7, 15, CURRENT_DATE - INTERVAL '25 days', CURRENT_DATE - INTERVAL '11 days', 'EN_COURS', 0.00);

-- Emprunts terminés (historique)
INSERT INTO emprunts (membre_id, livre_id, date_emprunt, date_retour_prevue, date_retour_effective, statut, penalite) VALUES
(1, 3, CURRENT_DATE - INTERVAL '30 days', CURRENT_DATE - INTERVAL '16 days', CURRENT_DATE - INTERVAL '15 days', 'TERMINE', 0.00),
(2, 8, CURRENT_DATE - INTERVAL '28 days', CURRENT_DATE - INTERVAL '14 days', CURRENT_DATE - INTERVAL '13 days', 'TERMINE', 0.00),
(6, 11, CURRENT_DATE - INTERVAL '25 days', CURRENT_DATE - INTERVAL '11 days', CURRENT_DATE - INTERVAL '8 days', 'TERMINE', 300.00),
(8, 7, CURRENT_DATE - INTERVAL '22 days', CURRENT_DATE - INTERVAL '8 days', CURRENT_DATE - INTERVAL '7 days', 'TERMINE', 0.00),
(9, 14, CURRENT_DATE - INTERVAL '20 days', CURRENT_DATE - INTERVAL '6 days', CURRENT_DATE - INTERVAL '4 days', 'TERMINE', 200.00);

-- Mettre à jour les disponibilités des livres empruntés
UPDATE livres SET exemplaires_disponibles = exemplaires_disponibles - 1
WHERE id IN (1, 10, 5, 13, 6, 15);

-- Mettre à jour les pénalités des membres ayant eu des retards
UPDATE membres SET total_penalites = 300.00 WHERE id = 6;
UPDATE membres SET total_penalites = 200.00 WHERE id = 9;

-- ============================================================================
-- VÉRIFICATION DES DONNÉES INSÉRÉES
-- ============================================================================

DO $$
DECLARE
    nb_livres INTEGER;
    nb_membres INTEGER;
    nb_emprunts INTEGER;
BEGIN
    SELECT COUNT(*) INTO nb_livres FROM livres;
    SELECT COUNT(*) INTO nb_membres FROM membres;
    SELECT COUNT(*) INTO nb_emprunts FROM emprunts;

    RAISE NOTICE '  ';
    RAISE NOTICE '═══════════════════════════════════════════';
    RAISE NOTICE '  DONNÉES DE TEST INSÉRÉES AVEC SUCCÈS';
    RAISE NOTICE '═══════════════════════════════════════════';
    RAISE NOTICE '✓ % livres insérés', nb_livres;
    RAISE NOTICE '✓ % membres insérés', nb_membres;
    RAISE NOTICE '✓ % emprunts insérés', nb_emprunts;
    RAISE NOTICE '  ';
    RAISE NOTICE 'Vous pouvez maintenant lancer l''application Java';
    RAISE NOTICE '═══════════════════════════════════════════';
END $$;

-- Afficher les statistiques
SELECT * FROM vue_statistiques;