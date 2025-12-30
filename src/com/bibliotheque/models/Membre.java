package com.bibliotheque.models;

import java.time.LocalDate;
import java.math.BigDecimal;

/**
 * Classe représentant un membre inscrit à la bibliothèque
 * Hérite de la classe abstraite Personne (Démonstration de l'héritage)
 *
 * @author Jordan Nandjo
 * @version 1.0
 */
public class Membre extends Personne {
    // Attributs spécifiques au membre
    private LocalDate adhesionDate;
    private boolean actif;
    private BigDecimal totalPenalites;

    /**
     * Constructeur complet pour récupération depuis la base de données
     *
     * @param id Identifiant unique
     * @param nom Nom de famille
     * @param prenom Prénom
     * @param email Adresse email
     * @param adhesionDate Date d'adhésion
     * @param actif Statut du membre
     * @param totalPenalites Total des pénalités accumulées
     */
    public Membre(int id, String nom, String prenom, String email,
                  LocalDate adhesionDate, boolean actif, BigDecimal totalPenalites) {
        super(id, nom, prenom, email);
        this.adhesionDate = adhesionDate;
        this.actif = actif;
        this.totalPenalites = totalPenalites != null ? totalPenalites : BigDecimal.ZERO;
    }

    /**
     * Constructeur pour création d'un nouveau membre
     *
     * @param nom Nom de famille
     * @param prenom Prénom
     * @param email Adresse email
     */
    public Membre(String nom, String prenom, String email) {
        super();
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
        this.adhesionDate = LocalDate.now();
        this.actif = true;
        this.totalPenalites = BigDecimal.ZERO;
    }

    // Getters et Setters

    public LocalDate getAdhesionDate() {
        return adhesionDate;
    }

    public void setAdhesionDate(LocalDate date) {
        this.adhesionDate = date;
    }

    public boolean isActif() {
        return actif;
    }

    public void setActif(boolean actif) {
        this.actif = actif;
    }

    public BigDecimal getTotalPenalites() {
        return totalPenalites;
    }

    public void setTotalPenalites(BigDecimal total) {
        this.totalPenalites = total != null ? total : BigDecimal.ZERO;
    }

    /**
     * Ajoute une pénalité au total du membre
     *
     * @param montant Montant de la pénalité à ajouter
     */
    public void ajouterPenalite(BigDecimal montant) {
        if (montant != null && montant.compareTo(BigDecimal.ZERO) > 0) {
            this.totalPenalites = this.totalPenalites.add(montant);
        }
    }

    /**
     * Vérifie si le membre peut emprunter un livre
     * Un membre peut emprunter s'il est actif et n'a pas trop de pénalités
     *
     * @return true si le membre peut emprunter
     */
    public boolean peutEmprunter() {
        // Limite de pénalités : 5000 F CFA
        final BigDecimal LIMITE_PENALITES = new BigDecimal("5000");
        return actif && totalPenalites.compareTo(LIMITE_PENALITES) < 0;
    }

    /**
     * Implémentation de la méthode abstraite afficherDetails()
     * Polymorphisme : comportement spécifique pour Membre
     */
    @Override
    public void afficherDetails() {
        System.out.println("╔═══════════════════════════════════════════════════════╗");
        System.out.println("║           INFORMATIONS DU MEMBRE                      ║");
        System.out.println("╠═══════════════════════════════════════════════════════╣");
        System.out.printf(" ║ ID: %-49d                                             ║\n", id);
        System.out.printf(" ║ Nom complet: %-40s                                    ║\n", getNomComplet());
        System.out.printf(" ║ Email: %-46s                                          ║\n", email);
        System.out.printf(" ║ Date d'adhésion: %-36s                                ║\n", adhesionDate);
        System.out.printf(" ║ Statut: %-45s                                         ║\n", actif ? "Actif" : "Inactif");
        System.out.printf(" ║ Pénalités: %-37s F CFA                                ║\n", totalPenalites);
        System.out.println("╚═══════════════════════════════════════════════════════╝");
    }

    /**
     * Représentation textuelle du membre
     */
    @Override
    public String toString() {
        return String.format("Membre[ID=%d, Nom=%s, Email=%s, Actif=%s, Pénalités=%s F]",
                id, getNomComplet(), email, actif, totalPenalites);
    }
}