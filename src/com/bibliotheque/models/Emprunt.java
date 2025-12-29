package com.bibliotheque.models;

import java.time.LocalDate;
import java.time.temporal.ChronoUnit;
import java.math.BigDecimal;

/**
 * Classe représentant un emprunt effectué par un membre
 * Gère les dates d'emprunt, retour et calcul des pénalités
 *
 * @author Jordan Nandjo
 * @version 1.0
 */
public class Emprunt {
    // Attributs privés (Encapsulation)
    private int id;
    private int membreId;
    private int livreId;
    private LocalDate dateEmprunt;
    private LocalDate dateRetourPrevue;
    private LocalDate dateRetourEffective;
    private BigDecimal penalite;
    private String statut; // EN_COURS, TERMINE, EN_RETARD

    // Constante pour le calcul des pénalités
    public static final BigDecimal PENALITE_PAR_JOUR = new BigDecimal("100"); // 100 F CFA
    public static final int DUREE_EMPRUNT_JOURS = 14; // 2 semaines

    /**
     * Constructeur complet pour récupération depuis la base de données
     */
    public Emprunt(int id, int membreId, int livreId, LocalDate dateEmprunt,
                   LocalDate dateRetourPrevue, LocalDate dateRetourEffective,
                   BigDecimal penalite, String statut) {
        this.id = id;
        this.membreId = membreId;
        this.livreId = livreId;
        this.dateEmprunt = dateEmprunt;
        this.dateRetourPrevue = dateRetourPrevue;
        this.dateRetourEffective = dateRetourEffective;
        this.penalite = penalite != null ? penalite : BigDecimal.ZERO;
        this.statut = statut != null ? statut : "EN_COURS";
    }

    /**
     * Constructeur pour création d'un nouvel emprunt
     *
     * @param membreId ID du membre emprunteur
     * @param livreId ID du livre emprunté
     */
    public Emprunt(int membreId, int livreId) {
        this.membreId = membreId;
        this.livreId = livreId;
        this.dateEmprunt = LocalDate.now();
        this.dateRetourPrevue = LocalDate.now().plusDays(DUREE_EMPRUNT_JOURS);
        this.penalite = BigDecimal.ZERO;
        this.statut = "EN_COURS";
    }

    // Getters et Setters

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getMembreId() { return membreId; }
    public void setMembreId(int membreId) { this.membreId = membreId; }

    public int getLivreId() { return livreId; }
    public void setLivreId(int livreId) { this.livreId = livreId; }

    public LocalDate getDateEmprunt() { return dateEmprunt; }
    public void setDateEmprunt(LocalDate date) { this.dateEmprunt = date; }

    public LocalDate getDateRetourPrevue() { return dateRetourPrevue; }
    public void setDateRetourPrevue(LocalDate date) { this.dateRetourPrevue = date; }

    public LocalDate getDateRetourEffective() { return dateRetourEffective; }
    public void setDateRetourEffective(LocalDate date) { this.dateRetourEffective = date; }

    public BigDecimal getPenalite() { return penalite; }
    public void setPenalite(BigDecimal penalite) {
        this.penalite = penalite != null ? penalite : BigDecimal.ZERO;
    }

    public String getStatut() { return statut; }
    public void setStatut(String statut) { this.statut = statut; }

    /**
     * Calcule le nombre de jours de retard
     *
     * @return Nombre de jours de retard (0 si pas de retard)
     */
    public long getJoursRetard() {
        LocalDate dateReference = dateRetourEffective != null ?
                dateRetourEffective : LocalDate.now();

        long jours = ChronoUnit.DAYS.between(dateRetourPrevue, dateReference);
        return jours > 0 ? jours : 0;
    }

    /**
     * Calcule la pénalité en fonction du retard
     * Formule : joursRetard × PENALITE_PAR_JOUR
     *
     * @return Montant de la pénalité en F CFA
     */
    public BigDecimal calculerPenalite() {
        long joursRetard = getJoursRetard();
        if (joursRetard > 0) {
            penalite = PENALITE_PAR_JOUR.multiply(new BigDecimal(joursRetard));
        } else {
            penalite = BigDecimal.ZERO;
        }
        return penalite;
    }

    /**
     * Vérifie si l'emprunt est en retard
     *
     * @return true si la date actuelle dépasse la date de retour prévue
     */
    public boolean estEnRetard() {
        if (dateRetourEffective != null) {
            return dateRetourEffective.isAfter(dateRetourPrevue);
        }
        return LocalDate.now().isAfter(dateRetourPrevue);
    }

    /**
     * Enregistre le retour du livre
     * Met à jour la date de retour effective, calcule la pénalité et le statut
     */
    public void enregistrerRetour() {
        this.dateRetourEffective = LocalDate.now();
        this.calculerPenalite();
        this.statut = "TERMINE";
    }

    /**
     * Affiche les détails de l'emprunt
     */
    public void afficherDetails() {
        System.out.println("╔═══════════════════════════════════════════════════════╗");
        System.out.println("║           DÉTAILS DE L'EMPRUNT                        ║");
        System.out.println("╠═══════════════════════════════════════════════════════╣");
        System.out.printf(" ║ ID Emprunt: %-42d                                     ║\n", id);
        System.out.printf(" ║ ID Membre: %-43d                                      ║\n", membreId);
        System.out.printf(" ║ ID Livre: %-44d                                       ║\n", livreId);
        System.out.printf(" ║ Date d'emprunt: %-37s                                 ║\n", dateEmprunt);
        System.out.printf(" ║ Date retour prévue: %-33s                             ║\n", dateRetourPrevue);

        if (dateRetourEffective != null) {
            System.out.printf(" ║ Date retour effective: %-30s                     ║\n", dateRetourEffective);
        } else {
            System.out.println("║ Date retour effective: Non retourné              ║");
        }

        System.out.printf(" ║ Statut: %-45s                                           ║\n", statut);

        if (estEnRetard()) {
            System.out.printf("║ ⚠ RETARD: %d jours                                   ║\n", getJoursRetard());
        }

        System.out.printf(" ║ Pénalité: %-38s F CFA ║\n", penalite);
        System.out.println("╚═══════════════════════════════════════════════════════╝");
    }

    @Override
    public String toString() {
        return String.format("Emprunt[ID=%d, Membre=%d, Livre=%d, Statut=%s, Retard=%d jours, Pénalité=%s F]",
                id, membreId, livreId, statut, getJoursRetard(), penalite);
    }
}