package com.bibliotheque.utils;

import java.util.regex.Pattern;

/**
 * Classe utilitaire pour la validation des données
 *
 * @author Jordan Nandjo
 * @version 1.0
 */
public class ValidationUtils {

    // Pattern pour la validation d'email
    private static final Pattern EMAIL_PATTERN =
            Pattern.compile("^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$");

    /**
     * Valide le format d'une adresse email
     *
     * @param email L'email à valider
     * @return true si l'email est valide
     */
    public static boolean validerEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            return false;
        }
        return EMAIL_PATTERN.matcher(email.trim()).matches();
    }

    /**
     * Valide qu'une chaîne n'est pas vide
     *
     * @param valeur La chaîne à valider
     * @return true si la chaîne n'est pas vide
     */
    public static boolean validerNonVide(String valeur) {
        return valeur != null && !valeur.trim().isEmpty();
    }

    /**
     * Valide qu'un nombre est positif
     *
     * @param nombre Le nombre à valider
     * @return true si le nombre est positif
     */
    public static boolean validerPositif(int nombre) {
        return nombre > 0;
    }
}