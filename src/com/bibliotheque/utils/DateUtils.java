package com.bibliotheque.utils;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.time.temporal.ChronoUnit;

/**
 * Classe utilitaire pour les opérations sur les dates
 * Facilite la manipulation et le formatage des dates
 *
 * @author Jordan Nandjo
 * @version 1.0
 */
public class DateUtils {

    // Formats de date courants
    private static final DateTimeFormatter FORMAT_FR = DateTimeFormatter.ofPattern("dd/MM/yyyy");
    private static final DateTimeFormatter FORMAT_ISO = DateTimeFormatter.ofPattern("yyyy-MM-dd");

    /**
     * Formate une date au format français (jj/mm/aaaa)
     *
     * @param date La date à formater
     * @return La date formatée
     */
    public static String formaterDateFR(LocalDate date) {
        if (date == null) {
            return "Non définie";
        }
        return date.format(FORMAT_FR);
    }

    /**
     * Formate une date au format ISO (aaaa-mm-jj)
     *
     * @param date La date à formater
     * @return La date formatée
     */
    public static String formaterDateISO(LocalDate date) {
        if (date == null) {
            return null;
        }
        return date.format(FORMAT_ISO);
    }

    /**
     * Calcule le nombre de jours entre deux dates
     *
     * @param dateDebut La date de début
     * @param dateFin La date de fin
     * @return Le nombre de jours
     */
    public static long joursEntre(LocalDate dateDebut, LocalDate dateFin) {
        if (dateDebut == null || dateFin == null) {
            return 0;
        }
        return ChronoUnit.DAYS.between(dateDebut, dateFin);
    }

    /**
     * Vérifie si une date est dans le passé
     *
     * @param date La date à vérifier
     * @return true si la date est passée
     */
    public static boolean estDansLePasse(LocalDate date) {
        if (date == null) {
            return false;
        }
        return date.isBefore(LocalDate.now());
    }

    /**
     * Vérifie si une date est dans le futur
     *
     * @param date La date à vérifier
     * @return true si la date est future
     */
    public static boolean estDansFutur(LocalDate date) {
        if (date == null) {
            return false;
        }
        return date.isAfter(LocalDate.now());
    }

    /**
     * Ajoute un nombre de jours à une date
     *
     * @param date La date de départ
     * @param jours Le nombre de jours à ajouter
     * @return La nouvelle date
     */
    public static LocalDate ajouterJours(LocalDate date, int jours) {
        if (date == null) {
            return null;
        }
        return date.plusDays(jours);
    }

    /**
     * Parse une chaîne en date (format français)
     *
     * @param dateString La chaîne à parser
     * @return La date ou null si invalide
     */
    public static LocalDate parseDate(String dateString) {
        try {
            return LocalDate.parse(dateString, FORMAT_FR);
        } catch (Exception e) {
            try {
                return LocalDate.parse(dateString, FORMAT_ISO);
            } catch (Exception ex) {
                return null;
            }
        }
    }
}
