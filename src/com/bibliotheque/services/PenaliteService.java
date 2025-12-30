package com.bibliotheque.services;

import com.bibliotheque.models.Emprunt;
import java.math.BigDecimal;
import java.time.LocalDate;
import java.time.temporal.ChronoUnit;

/**
 * Service pour la gestion des pénalités
 * Centralise tous les calculs liés aux pénalités
 *
 * @author Jordan Nandjo
 * @version 1.0
 */
public class PenaliteService {

    // Constantes de pénalités
    private static final BigDecimal PENALITE_PAR_JOUR = new BigDecimal("100.00"); // 100 F CFA
    private static final BigDecimal PENALITE_MAXIMALE = new BigDecimal("10000.00"); // 10 000 F CFA

    /**
     * Calcule la pénalité pour un emprunt
     *
     * @param dateRetourPrevue Date de retour prévue
     * @param dateRetourEffective Date de retour effective
     * @return Montant de la pénalité
     */
    public static BigDecimal calculerPenalite(LocalDate dateRetourPrevue, LocalDate dateRetourEffective) {
        if (dateRetourPrevue == null || dateRetourEffective == null) {
            return BigDecimal.ZERO;
        }

        // Si retour dans les temps, pas de pénalité
        if (!dateRetourEffective.isAfter(dateRetourPrevue)) {
            return BigDecimal.ZERO;
        }

        // Calculer le nombre de jours de retard
        long joursRetard = ChronoUnit.DAYS.between(dateRetourPrevue, dateRetourEffective);

        // Calculer la pénalité
        BigDecimal penalite = PENALITE_PAR_JOUR.multiply(new BigDecimal(joursRetard));

        // Appliquer le plafond maximum
        if (penalite.compareTo(PENALITE_MAXIMALE) > 0) {
            penalite = PENALITE_MAXIMALE;
        }

        return penalite;
    }

    /**
     * Calcule la pénalité pour un emprunt en cours
     *
     * @param emprunt L'emprunt à évaluer
     * @return Montant de la pénalité potentielle
     */
    public static BigDecimal calculerPenaliteActuelle(Emprunt emprunt) {
        if (emprunt == null || emprunt.getDateRetourEffective() != null) {
            return BigDecimal.ZERO;
        }

        return calculerPenalite(emprunt.getDateRetourPrevue(), LocalDate.now());
    }

    /**
     * Obtient le montant de la pénalité par jour
     *
     * @return Montant en F CFA
     */
    public static BigDecimal getPenaliteParJour() {
        return PENALITE_PAR_JOUR;
    }

    /**
     * Obtient le montant maximum de pénalité
     *
     * @return Montant maximum en F CFA
     */
    public static BigDecimal getPenaliteMaximale() {
        return PENALITE_MAXIMALE;
    }

    /**
     * Formatte un montant de pénalité pour affichage
     *
     * @param montant Le montant à formater
     * @return Chaîne formatée
     */
    public static String formaterMontant(BigDecimal montant) {
        if (montant == null) {
            return "0,00 F CFA";
        }
        return String.format("%,.2f F CFA", montant);
    }
}
