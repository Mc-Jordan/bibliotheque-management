package com.bibliotheque.dao;

import com.bibliotheque.dao.interfaces.IEmpruntDAO;
import com.bibliotheque.models.Emprunt;
import com.bibliotheque.utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

/**
 * Data Access Object pour la gestion des emprunts
 * Gère toutes les opérations d'emprunt et de retour
 *
 * @author Jordan Nandjo
 * @version 1.0
 */
public class EmpruntDAO implements IEmpruntDAO {

    /**
     * Enregistre un nouvel emprunt dans la base de données
     *
     * @param emprunt L'emprunt à ajouter
     * @return true si l'ajout a réussi
     */
    @Override
    public boolean ajouter(Emprunt emprunt) {
        String sql = "INSERT INTO emprunts (membre_id, livre_id, date_emprunt, date_retour_prevue, statut, penalite) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, emprunt.getMembreId());
            stmt.setInt(2, emprunt.getLivreId());
            stmt.setDate(3, Date.valueOf(emprunt.getDateEmprunt()));
            stmt.setDate(4, Date.valueOf(emprunt.getDateRetourPrevue()));
            stmt.setString(5, emprunt.getStatut());
            stmt.setBigDecimal(6, emprunt.getPenalite());

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    emprunt.setId(rs.getInt(1));
                    System.out.println("✓ Emprunt enregistré avec succès. ID: " + emprunt.getId());
                }
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de l'enregistrement de l'emprunt: " + e.getMessage());
        }

        return false;
    }

    /**
     * Modifie un emprunt existant
     *
     * @param emprunt L'emprunt avec les nouvelles informations
     * @return true si la modification a réussi
     */
    @Override
    public boolean modifier(Emprunt emprunt) {
        String sql = "UPDATE emprunts SET date_retour_effective = ?, penalite = ?, statut = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            if (emprunt.getDateRetourEffective() != null) {
                stmt.setDate(1, Date.valueOf(emprunt.getDateRetourEffective()));
            } else {
                stmt.setNull(1, Types.DATE);
            }

            stmt.setBigDecimal(2, emprunt.getPenalite());
            stmt.setString(3, emprunt.getStatut());
            stmt.setInt(4, emprunt.getId());

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✓ Emprunt modifié avec succès");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la modification de l'emprunt: " + e.getMessage());
        }

        return false;
    }

    /**
     * Recherche un emprunt par son identifiant
     *
     * @param id L'identifiant de l'emprunt
     * @return L'emprunt trouvé ou null
     */
    @Override
    public Emprunt trouverParId(int id) {
        String sql = "SELECT * FROM emprunts WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToEmprunt(rs);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la recherche de l'emprunt: " + e.getMessage());
        }

        return null;
    }

    /**
     * Récupère tous les emprunts
     *
     * @return Liste de tous les emprunts
     */
    @Override
    public List<Emprunt> obtenirTous() {
        List<Emprunt> emprunts = new ArrayList<>();
        String sql = "SELECT * FROM emprunts ORDER BY date_emprunt DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                emprunts.add(mapResultSetToEmprunt(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la récupération des emprunts: " + e.getMessage());
        }

        return emprunts;
    }

    /**
     * Récupère tous les emprunts en cours (non retournés)
     *
     * @return Liste des emprunts en cours
     */
    @Override
    public List<Emprunt> obtenirEmpruntsEnCours() {
        List<Emprunt> emprunts = new ArrayList<>();
        String sql = "SELECT * FROM emprunts WHERE statut = 'EN_COURS' ORDER BY date_retour_prevue";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                emprunts.add(mapResultSetToEmprunt(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la récupération des emprunts en cours: " + e.getMessage());
        }

        return emprunts;
    }

    /**
     * Récupère tous les emprunts en retard
     *
     * @return Liste des emprunts en retard
     */
    @Override
    public List<Emprunt> obtenirEmpruntsEnRetard() {
        List<Emprunt> emprunts = new ArrayList<>();
        String sql = "SELECT * FROM emprunts WHERE statut = 'EN_COURS' AND date_retour_prevue < CURRENT_DATE " +
                "ORDER BY date_retour_prevue";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                emprunts.add(mapResultSetToEmprunt(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la récupération des emprunts en retard: " + e.getMessage());
        }

        return emprunts;
    }

    /**
     * Récupère tous les emprunts d'un membre spécifique
     *
     * @param membreId L'identifiant du membre
     * @return Liste des emprunts du membre
     */
    @Override
    public List<Emprunt> obtenirEmpruntsParMembre(int membreId) {
        List<Emprunt> emprunts = new ArrayList<>();
        String sql = "SELECT * FROM emprunts WHERE membre_id = ? ORDER BY date_emprunt DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, membreId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                emprunts.add(mapResultSetToEmprunt(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la récupération des emprunts du membre: " + e.getMessage());
        }

        return emprunts;
    }

    /**
     * Récupère tous les emprunts d'un livre spécifique
     *
     * @param livreId L'identifiant du livre
     * @return Liste des emprunts du livre
     */
    @Override
    public List<Emprunt> obtenirEmpruntsParLivre(int livreId) {
        List<Emprunt> emprunts = new ArrayList<>();
        String sql = "SELECT * FROM emprunts WHERE livre_id = ? ORDER BY date_emprunt DESC";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, livreId);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                emprunts.add(mapResultSetToEmprunt(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la récupération des emprunts du livre: " + e.getMessage());
        }

        return emprunts;
    }

    /**
     * Enregistre le retour d'un livre emprunté
     * Calcule automatiquement la pénalité en cas de retard
     *
     * @param empruntId L'identifiant de l'emprunt
     * @return true si le retour a été enregistré avec succès
     */
    @Override
    public boolean enregistrerRetour(int empruntId) {
        Emprunt emprunt = trouverParId(empruntId);

        if (emprunt == null) {
            System.err.println("❌ Emprunt introuvable");
            return false;
        }

        if (!"EN_COURS".equals(emprunt.getStatut())) {
            System.err.println("❌ Cet emprunt est déjà terminé");
            return false;
        }

        // Enregistrer la date de retour et calculer la pénalité
        emprunt.enregistrerRetour();

        // Mettre à jour la base de données
        boolean success = modifier(emprunt);

        if (success) {
            // Mettre à jour la disponibilité du livre
            LivreDAO livreDAO = new LivreDAO();
            livreDAO.mettreAJourDisponibilite(emprunt.getLivreId(), true);

            // Mettre à jour les pénalités du membre si nécessaire
            if (emprunt.getPenalite().compareTo(BigDecimal.ZERO) > 0) {
                MembreDAO membreDAO = new MembreDAO();
                var membre = membreDAO.trouverParId(emprunt.getMembreId());
                if (membre != null) {
                    membre.ajouterPenalite(emprunt.getPenalite());
                    membreDAO.modifier(membre);
                }
            }

            System.out.println("✓ Retour enregistré avec succès");
            if (emprunt.getPenalite().compareTo(BigDecimal.ZERO) > 0) {
                System.out.println("⚠ Pénalité appliquée : " + emprunt.getPenalite() + " F CFA");
            }
        }

        return success;
    }

    /**
     * Convertit un ResultSet en objet Emprunt
     */
    private Emprunt mapResultSetToEmprunt(ResultSet rs) throws SQLException {
        Date dateRetourEffective = rs.getDate("date_retour_effective");

        return new Emprunt(
                rs.getInt("id"),
                rs.getInt("membre_id"),
                rs.getInt("livre_id"),
                rs.getDate("date_emprunt").toLocalDate(),
                rs.getDate("date_retour_prevue").toLocalDate(),
                dateRetourEffective != null ? dateRetourEffective.toLocalDate() : null,
                rs.getBigDecimal("penalite"),
                rs.getString("statut")
        );
    }
}
