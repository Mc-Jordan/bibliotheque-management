
-- Fonction pour calculer automatiquement la pénalité
CREATE OR REPLACE FUNCTION calculer_penalite()
RETURNS TRIGGER AS $$
DECLARE
    jours_retard INTEGER;
    penalite_par_jour DECIMAL(10,2) := 100.00; -- 100 F CFA par jour
BEGIN
    IF NEW.date_retour_effective IS NOT NULL AND NEW.date_retour_effective > NEW.date_retour_prevue THEN
        jours_retard := NEW.date_retour_effective - NEW.date_retour_prevue;
        NEW.penalite := jours_retard * penalite_par_jour;
        NEW.statut := 'TERMINE';
    END IF;
    RETURN NEW;
END;
$$ LANGUAGE plpgsql;

-- Trigger pour calculer la pénalité automatiquement
CREATE TRIGGER trigger_calculer_penalite
    BEFORE UPDATE ON emprunts
    FOR EACH ROW
    WHEN (NEW.date_retour_effective IS NOT NULL AND OLD.date_retour_effective IS NULL)
    EXECUTE FUNCTION calculer_penalite();

-- Fonction pour logger les actions importantes
CREATE OR REPLACE FUNCTION log_action()
RETURNS TRIGGER AS $$
BEGIN
    IF TG_OP = 'INSERT' THEN
        INSERT INTO logs_activites (type_action, description, table_concernee, id_enregistrement)
        VALUES (TG_OP, 'Nouvel enregistrement', TG_TABLE_NAME, NEW.id);
    ELSIF TG_OP = 'UPDATE' THEN
        INSERT INTO logs_activites (type_action, description, table_concernee, id_enregistrement)
        VALUES (TG_OP, 'Modification d''enregistrement', TG_TABLE_NAME, NEW.id);
    ELSIF TG_OP = 'DELETE' THEN
        INSERT INTO logs_activites (type_action, description, table_concernee, id_enregistrement)
        VALUES (TG_OP, 'Suppression d''enregistrement', TG_TABLE_NAME, OLD.id);
    END IF;
    RETURN NULL;
END;
$$ LANGUAGE plpgsql;

-- Triggers pour logger les actions sur les tables principales
CREATE TRIGGER trigger_log_livres
    AFTER INSERT OR UPDATE OR DELETE ON livres
    FOR EACH ROW EXECUTE FUNCTION log_action();

CREATE TRIGGER trigger_log_membres
    AFTER INSERT OR UPDATE OR DELETE ON membres
    FOR EACH ROW EXECUTE FUNCTION log_action();

CREATE TRIGGER trigger_log_emprunts
    AFTER INSERT OR UPDATE OR DELETE ON emprunts
    FOR EACH ROW EXECUTE FUNCTION log_action();

-- ============================================================================
-- MESSAGES DE CONFIRMATION
-- ============================================================================

DO $$
BEGIN
    RAISE NOTICE '✓ Base de données créée avec succès';
    RAISE NOTICE '✓ Tables créées : livres, membres, emprunts, reservations, logs_activites';
    RAISE NOTICE '✓ Index créés pour optimiser les performances';
    RAISE NOTICE '✓ Vues créées pour faciliter les requêtes';
    RAISE NOTICE '✓ Triggers créés pour automatiser les calculs';
    RAISE NOTICE '  ';
    RAISE NOTICE 'Vous pouvez maintenant exécuter seed.sql pour insérer des données de test';
END $$;