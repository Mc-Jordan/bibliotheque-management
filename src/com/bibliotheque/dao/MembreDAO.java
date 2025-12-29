package com.bibliotheque.dao;

import com.bibliotheque.dao.interfaces.IMembreDAO;
import com.bibliotheque.models.Membre;
import com.bibliotheque.utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;
import java.math.BigDecimal;

/**
 * Data Access Object pour la gestion des membres
 *
 * @author Jordan Nandjo
 * @version 1.0
 */
public class MembreDAO implements IMembreDAO {

    @Override
    public boolean ajouter(Membre membre) {
        String sql = "INSERT INTO membres (nom, prenom, email, adhesion_date, actif, total_penalites) " +
                "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, membre.getNom());
            stmt.setString(2, membre.getPrenom());
            stmt.setString(3, membre.getEmail());
            stmt.setDate(4, Date.valueOf(membre.getAdhesionDate()));
            stmt.setBoolean(5, membre.isActif());
            stmt.setBigDecimal(6, membre.getTotalPenalites());

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    membre.setId(rs.getInt(1));
                    System.out.println("✓ Membre inscrit avec succès. ID: " + membre.getId());
                }
                return true;
            }

        } catch (SQLException e) {
            if (e.getMessage().contains("unique") || e.getMessage().contains("duplicate")) {
                System.err.println("❌ Erreur : Cet email est déjà utilisé");
            } else {
                System.err.println("❌ Erreur lors de l'inscription du membre: " + e.getMessage());
            }
        }

        return false;
    }

    @Override
    public boolean modifier(Membre membre) {
        String sql = "UPDATE membres SET nom = ?, prenom = ?, email = ?, actif = ?, total_penalites = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, membre.getNom());
            stmt.setString(2, membre.getPrenom());
            stmt.setString(3, membre.getEmail());
            stmt.setBoolean(4, membre.isActif());
            stmt.setBigDecimal(5, membre.getTotalPenalites());
            stmt.setInt(6, membre.getId());

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✓ Membre modifié avec succès");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la modification du membre: " + e.getMessage());
        }

        return false;
    }

    @Override
    public boolean supprimer(int id) {
        String sql = "DELETE FROM membres WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✓ Membre supprimé avec succès");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la suppression du membre: " + e.getMessage());
        }

        return false;
    }

    @Override
    public Membre trouverParId(int id) {
        String sql = "SELECT * FROM membres WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToMembre(rs);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la recherche du membre: " + e.getMessage());
        }

        return null;
    }

    @Override
    public List<Membre> obtenirTous() {
        List<Membre> membres = new ArrayList<>();
        String sql = "SELECT * FROM membres ORDER BY nom, prenom";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                membres.add(mapResultSetToMembre(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la récupération des membres: " + e.getMessage());
        }

        return membres;
    }

    @Override
    public List<Membre> rechercherParNom(String nom) {
        List<Membre> membres = new ArrayList<>();
        String sql = "SELECT * FROM membres WHERE LOWER(nom) LIKE LOWER(?) OR LOWER(prenom) LIKE LOWER(?) ORDER BY nom";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            String pattern = "%" + nom + "%";
            stmt.setString(1, pattern);
            stmt.setString(2, pattern);
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                membres.add(mapResultSetToMembre(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la recherche par nom: " + e.getMessage());
        }

        return membres;
    }

    @Override
    public Membre trouverParEmail(String email) {
        String sql = "SELECT * FROM membres WHERE LOWER(email) = LOWER(?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, email);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToMembre(rs);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la recherche par email: " + e.getMessage());
        }

        return null;
    }

    @Override
    public List<Membre> obtenirMembresActifs() {
        List<Membre> membres = new ArrayList<>();
        String sql = "SELECT * FROM membres WHERE actif = TRUE ORDER BY nom";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                membres.add(mapResultSetToMembre(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la récupération des membres actifs: " + e.getMessage());
        }

        return membres;
    }

    /**
     * Convertit un ResultSet en objet Membre
     */
    private Membre mapResultSetToMembre(ResultSet rs) throws SQLException {
        return new Membre(
                rs.getInt("id"),
                rs.getString("nom"),
                rs.getString("prenom"),
                rs.getString("email"),
                rs.getDate("adhesion_date").toLocalDate(),
                rs.getBoolean("actif"),
                rs.getBigDecimal("total_penalites")
        );
    }
}
