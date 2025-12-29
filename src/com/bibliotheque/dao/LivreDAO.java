package com.bibliotheque.dao;

import com.bibliotheque.dao.interfaces.ILivreDAO;
import com.bibliotheque.models.Livre;
import com.bibliotheque.utils.DatabaseConnection;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

/**
 * Data Access Object pour la gestion des livres
 * Implémente toutes les opérations CRUD et recherches
 *
 * @author Jordan Nandjo
 * @version 1.0
 */
public class LivreDAO implements ILivreDAO {

    /**
     * Ajoute un nouveau livre dans la base de données
     * Utilise PreparedStatement pour éviter les injections SQL
     *
     * @param livre Le livre à ajouter
     * @return true si l'ajout a réussi
     */
    @Override
    public boolean ajouter(Livre livre) {
        String sql = "INSERT INTO livres (titre, auteur, categorie, nombre_exemplaires, exemplaires_disponibles) " +
                "VALUES (?, ?, ?, ?, ?)";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            // Définition des paramètres de la requête
            stmt.setString(1, livre.getTitre());
            stmt.setString(2, livre.getAuteur());
            stmt.setString(3, livre.getCategorie());
            stmt.setInt(4, livre.getNombreExemplaires());
            stmt.setInt(5, livre.getNombreExemplaires()); // Tous disponibles au début

            // Exécution de la requête
            int rowsAffected = stmt.executeUpdate();

            // Récupération de l'ID généré automatiquement
            if (rowsAffected > 0) {
                ResultSet rs = stmt.getGeneratedKeys();
                if (rs.next()) {
                    livre.setId(rs.getInt(1));
                    System.out.println("✓ Livre ajouté avec succès. ID: " + livre.getId());
                }
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de l'ajout du livre: " + e.getMessage());
        }

        return false;
    }

    /**
     * Modifie les informations d'un livre existant
     *
     * @param livre Le livre avec les nouvelles informations
     * @return true si la modification a réussi
     */
    @Override
    public boolean modifier(Livre livre) {
        String sql = "UPDATE livres SET titre = ?, auteur = ?, categorie = ?, " +
                "nombre_exemplaires = ?, exemplaires_disponibles = ? WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, livre.getTitre());
            stmt.setString(2, livre.getAuteur());
            stmt.setString(3, livre.getCategorie());
            stmt.setInt(4, livre.getNombreExemplaires());
            stmt.setInt(5, livre.getExemplairesDisponibles());
            stmt.setInt(6, livre.getId());

            int rowsAffected = stmt.executeUpdate();

            if (rowsAffected > 0) {
                System.out.println("✓ Livre modifié avec succès");
                return true;
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la modification du livre: " + e.getMessage());
        }

        return false;
    }

    /**
     * Supprime un livre de la base de données
     * Vérifie d'abord qu'il n'y a pas d'emprunts en cours
     *
     * @param id L'identifiant du livre à supprimer
     * @return true si la suppression a réussi
     */
    @Override
    public boolean supprimer(int id) {
        // Vérifier d'abord s'il y a des emprunts en cours
        String checkSql = "SELECT COUNT(*) FROM emprunts WHERE livre_id = ? AND statut = 'EN_COURS'";
        String deleteSql = "DELETE FROM livres WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement checkStmt = conn.prepareStatement(checkSql)) {

            checkStmt.setInt(1, id);
            ResultSet rs = checkStmt.executeQuery();

            if (rs.next() && rs.getInt(1) > 0) {
                System.err.println("❌ Impossible de supprimer : le livre a des emprunts en cours");
                return false;
            }

            // Procéder à la suppression
            try (PreparedStatement deleteStmt = conn.prepareStatement(deleteSql)) {
                deleteStmt.setInt(1, id);
                int rowsAffected = deleteStmt.executeUpdate();

                if (rowsAffected > 0) {
                    System.out.println("✓ Livre supprimé avec succès");
                    return true;
                }
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la suppression du livre: " + e.getMessage());
        }

        return false;
    }

    /**
     * Recherche un livre par son identifiant
     *
     * @param id L'identifiant du livre
     * @return Le livre trouvé ou null
     */
    @Override
    public Livre trouverParId(int id) {
        String sql = "SELECT * FROM livres WHERE id = ?";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, id);
            ResultSet rs = stmt.executeQuery();

            if (rs.next()) {
                return mapResultSetToLivre(rs);
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la recherche du livre: " + e.getMessage());
        }

        return null;
    }

    /**
     * Récupère tous les livres de la bibliothèque
     *
     * @return Liste de tous les livres
     */
    @Override
    public List<Livre> obtenirTous() {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT * FROM livres ORDER BY titre";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                livres.add(mapResultSetToLivre(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la récupération des livres: " + e.getMessage());
        }

        return livres;
    }

    /**
     * Recherche des livres par titre (recherche partielle, insensible à la casse)
     *
     * @param titre Le titre ou partie du titre
     * @return Liste des livres correspondants
     */
    @Override
    public List<Livre> rechercherParTitre(String titre) {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT * FROM livres WHERE LOWER(titre) LIKE LOWER(?) ORDER BY titre";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + titre + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                livres.add(mapResultSetToLivre(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la recherche par titre: " + e.getMessage());
        }

        return livres;
    }

    /**
     * Recherche des livres par auteur
     *
     * @param auteur Le nom de l'auteur
     * @return Liste des livres de cet auteur
     */
    @Override
    public List<Livre> rechercherParAuteur(String auteur) {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT * FROM livres WHERE LOWER(auteur) LIKE LOWER(?) ORDER BY titre";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + auteur + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                livres.add(mapResultSetToLivre(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la recherche par auteur: " + e.getMessage());
        }

        return livres;
    }

    /**
     * Recherche des livres par catégorie
     *
     * @param categorie La catégorie recherchée
     * @return Liste des livres de cette catégorie
     */
    @Override
    public List<Livre> rechercherParCategorie(String categorie) {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT * FROM livres WHERE LOWER(categorie) LIKE LOWER(?) ORDER BY titre";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, "%" + categorie + "%");
            ResultSet rs = stmt.executeQuery();

            while (rs.next()) {
                livres.add(mapResultSetToLivre(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la recherche par catégorie: " + e.getMessage());
        }

        return livres;
    }

    /**
     * Récupère uniquement les livres disponibles
     *
     * @return Liste des livres avec au moins un exemplaire disponible
     */
    @Override
    public List<Livre> obtenirLivresDisponibles() {
        List<Livre> livres = new ArrayList<>();
        String sql = "SELECT * FROM livres WHERE exemplaires_disponibles > 0 ORDER BY titre";

        try (Connection conn = DatabaseConnection.getConnection();
             Statement stmt = conn.createStatement();
             ResultSet rs = stmt.executeQuery(sql)) {

            while (rs.next()) {
                livres.add(mapResultSetToLivre(rs));
            }

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la récupération des livres disponibles: " + e.getMessage());
        }

        return livres;
    }

    /**
     * Méthode utilitaire privée pour convertir un ResultSet en objet Livre
     * Évite la duplication de code
     *
     * @param rs Le ResultSet de la requête SQL
     * @return Un objet Livre
     * @throws SQLException Si erreur lors de la lecture des données
     */
    private Livre mapResultSetToLivre(ResultSet rs) throws SQLException {
        return new Livre(
                rs.getInt("id"),
                rs.getString("titre"),
                rs.getString("auteur"),
                rs.getString("categorie"),
                rs.getInt("nombre_exemplaires"),
                rs.getInt("exemplaires_disponibles")
        );
    }

    /**
     * Met à jour le nombre d'exemplaires disponibles après un emprunt
     *
     * @param livreId L'identifiant du livre
     * @param increment true pour augmenter (retour), false pour diminuer (emprunt)
     * @return true si la mise à jour a réussi
     */
    public boolean mettreAJourDisponibilite(int livreId, boolean increment) {
        String sql = increment ?
                "UPDATE livres SET exemplaires_disponibles = exemplaires_disponibles + 1 WHERE id = ?" :
                "UPDATE livres SET exemplaires_disponibles = exemplaires_disponibles - 1 WHERE id = ? AND exemplaires_disponibles > 0";

        try (Connection conn = DatabaseConnection.getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, livreId);
            int rowsAffected = stmt.executeUpdate();

            return rowsAffected > 0;

        } catch (SQLException e) {
            System.err.println("❌ Erreur lors de la mise à jour de la disponibilité: " + e.getMessage());
            return false;
        }
    }
}
