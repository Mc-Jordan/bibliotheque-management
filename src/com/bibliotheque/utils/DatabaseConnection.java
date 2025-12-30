package com.bibliotheque.utils;

import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.SQLException;

/**
 * Classe utilitaire pour gérer la connexion à la base de données PostgreSQL
 * Utilise le pattern Singleton pour garantir une seule instance de connexion
 *
 * @author Jordan Nandjo
 * @version 1.0
 */
public class DatabaseConnection {
    // Paramètres de connexion à PostgreSQL
    private static final String URL = "jdbc:postgresql://172.21.253.109:5432/bibliotheque_db";
    private static final String USER = "kong";
    private static final String PASSWORD = "sKs7LY64EhA";

    // Instance unique de connexion (Singleton)
    private static Connection connection = null;

    /**
     * Constructeur privé pour empêcher l'instanciation externe
     */
    private DatabaseConnection() {}

    /**
     * Établit et retourne une connexion à la base de données
     * Si une connexion existe déjà et est valide, elle est réutilisée
     *
     * @return Connection active vers la base de données
     * @throws RuntimeException si la connexion échoue
     */
    public static Connection getConnection() {
        try {
            // Vérifier si la connexion existe et est toujours valide
            if (connection == null || connection.isClosed()) {
                // Chargement explicite du driver JDBC PostgreSQL
                Class.forName("org.postgresql.Driver");

                // Création de la connexion
                connection = DriverManager.getConnection(URL, USER, PASSWORD);
                System.out.println("✓ Connexion à la base de données établie avec succès");
            }
        } catch (ClassNotFoundException e) {
            System.err.println("❌ ERREUR : Driver PostgreSQL introuvable !");
            System.err.println("   Assurez-vous que postgresql-42.6.2.jar est dans le classpath");
            throw new RuntimeException("Driver PostgreSQL non trouvé", e);
        } catch (SQLException e) {
            System.err.println("❌ ERREUR : Impossible de se connecter à la base de données");
            System.err.println("   URL : " + URL);
            System.err.println("   Vérifiez que PostgreSQL est démarré et que les identifiants sont corrects");
            throw new RuntimeException("Échec de connexion à la base de données", e);
        }
        return connection;
    }

    /**
     * Ferme proprement la connexion à la base de données
     * À appeler lors de la fermeture de l'application
     */
    public static void closeConnection() {
        try {
            if (connection != null && !connection.isClosed()) {
                connection.close();
                System.out.println("✓ Connexion à la base de données fermée proprement");
            }
        } catch (SQLException e) {
            System.err.println("⚠ Avertissement : Erreur lors de la fermeture de la connexion");
            System.err.println("   " + e.getMessage());
        }
    }

    /**
     * Teste la connexion à la base de données
     *
     * @return true si la connexion fonctionne, false sinon
     */
    public static boolean testerConnexion() {
        try {
            Connection conn = getConnection();
            return conn != null && !conn.isClosed();
        } catch (Exception e) {
            return false;
        }
    }
}
