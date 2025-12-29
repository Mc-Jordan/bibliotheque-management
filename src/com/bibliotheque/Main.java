package com.bibliotheque;

import com.bibliotheque.ui.Menu;
import com.bibliotheque.utils.DatabaseConnection;

/**
 * Classe principale - Point d'entrée de l'application
 * Lance le système de gestion de bibliothèque
 *
 * @author Jordan Nandjo
 * @version 1.0
 */
public class Main {

    /**
     * Méthode principale
     *
     * @param args Arguments de la ligne de commande (non utilisés)
     */
    public static void main(String[] args) {
        try {
            // Afficher le banner de démarrage
            afficherBannerDemarrage();

            // Tester la connexion à la base de données
            System.out.println("Tentative de connexion à la base de données...");

            if (DatabaseConnection.testerConnexion()) {
                System.out.println("✓ Connexion réussie !\n");

                // Lancer le menu principal
                Menu menu = new Menu();
                menu.afficherMenuPrincipal();

            } else {
                System.err.println("\n❌ ERREUR CRITIQUE : Impossible de se connecter à la base de données");
                System.err.println("\nVérifiez que :");
                System.err.println("  1. PostgreSQL est installé et démarré");
                System.err.println("  2. La base 'bibliotheque_db' existe");
                System.err.println("  3. Les identifiants dans DatabaseConnection.java sont corrects");
                System.err.println("  4. Le driver JDBC PostgreSQL est dans le classpath\n");
            }

        } catch (Exception e) {
            System.err.println("\n❌ ERREUR FATALE : " + e.getMessage());
            e.printStackTrace();
        } finally {
            // Fermer proprement la connexion
            DatabaseConnection.closeConnection();
        }
    }

    /**
     * Affiche le banner de démarrage de l'application
     */
    private static void afficherBannerDemarrage() {
        System.out.println("\n\n");
        System.out.println("╔════════════════════════════════════════════════════════════╗");
        System.out.println("║                                                            ║");
        System.out.println("║     ██████  ██ ██████  ██      ██  ██████  ████████        ║");
        System.out.println("║     ██   ██ ██ ██   ██ ██      ██ ██    ██    ██           ║");
        System.out.println("║     ██████  ██ ██████  ██      ██ ██    ██    ██           ║");
        System.out.println("║     ██   ██ ██ ██   ██ ██      ██ ██    ██    ██           ║");
        System.out.println("║     ██████  ██ ██████  ███████ ██  ██████     ██           ║");
        System.out.println("║                                                            ║");
        System.out.println("║              SYSTÈME DE GESTION                            ║");
        System.out.println("║                                                            ║");
        System.out.println("║         Projet POO Java avec PostgreSQL                    ║");
        System.out.println("║              Version 1.0 - 2025                            ║");
        System.out.println("╚════════════════════════════════════════════════════════════╝");

    }
}