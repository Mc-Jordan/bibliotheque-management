package com.bibliotheque.ui;

/**
 * Classe utilitaire pour le menu
 * Fournit des méthodes d'affichage et de formatage
 *
 * @author Jordan Nandjo
 * @version 1.0
 */
public class MenuHelper {

    /**
     * Affiche un titre avec bordure
     *
     * @param titre Le titre à afficher
     */
    public static void afficherTitre(String titre) {
        int longueur = titre.length() + 4;
        String bordure = "═".repeat(longueur);

        System.out.println("\n╔" + bordure + "╗");
        System.out.println("║  " + titre + "  ║");
        System.out.println("╚" + bordure + "╝");
    }

    /**
     * Affiche un message de succès
     *
     * @param message Le message
     */
    public static void afficherSucces(String message) {
        System.out.println("\n✓ " + message);
    }

    /**
     * Affiche un message d'erreur
     *
     * @param message Le message
     */
    public static void afficherErreur(String message) {
        System.err.println("\n❌ " + message);
    }

    /**
     * Affiche un message d'avertissement
     *
     * @param message Le message
     */
    public static void afficherAvertissement(String message) {
        System.out.println("\n⚠ " + message);
    }

    /**
     * Affiche un séparateur
     */
    public static void afficherSeparateur() {
        System.out.println("\n" + "─".repeat(60));
    }

    /**
     * Affiche une ligne vide
     */
    public static void sauterLigne() {
        System.out.println();
    }

    /**
     * Formate un texte en gras (simulation console)
     *
     * @param texte Le texte
     * @return Le texte formaté
     */
    public static String gras(String texte) {
        return "**" + texte + "**";
    }

    /**
     * Centre un texte dans une largeur donnée
     *
     * @param texte Le texte à centrer
     * @param largeur La largeur totale
     * @return Le texte centré
     */
    public static String centrer(String texte, int largeur) {
        int padding = (largeur - texte.length()) / 2;
        return " ".repeat(Math.max(0, padding)) + texte;
    }

    /**
     * Affiche un tableau formaté
     *
     * @param entetes Les en-têtes du tableau
     * @param lignes Les lignes de données
     */
    public static void afficherTableau(String[] entetes, String[][] lignes) {
        // Calculer les largeurs des colonnes
        int[] largeurs = new int[entetes.length];
        for (int i = 0; i < entetes.length; i++) {
            largeurs[i] = entetes[i].length();
            for (String[] ligne : lignes) {
                if (ligne[i].length() > largeurs[i]) {
                    largeurs[i] = ligne[i].length();
                }
            }
        }

        // Afficher les en-têtes
        System.out.println();
        for (int i = 0; i < entetes.length; i++) {
            System.out.printf("%-" + (largeurs[i] + 2) + "s", entetes[i]);
        }
        System.out.println();

        // Afficher la ligne de séparation
        for (int largeur : largeurs) {
            System.out.print("─".repeat(largeur + 2));
        }
        System.out.println();

        // Afficher les lignes
        for (String[] ligne : lignes) {
            for (int i = 0; i < ligne.length; i++) {
                System.out.printf("%-" + (largeurs[i] + 2) + "s", ligne[i]);
            }
            System.out.println();
        }
        System.out.println();
    }
}
