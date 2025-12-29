package com.bibliotheque.models;

import java.time.LocalDateTime;

/**
 * Classe représentant un livre dans la bibliothèque
 * Démontre l'encapsulation avec attributs privés et méthodes publiques
 *
 * @author Jordan Nandjo
 * @version 1.0
 */
public class Livre {
    // Attributs privés (Encapsulation)
    private int id;
    private String titre;
    private String auteur;
    private String categorie;
    private int nombreExemplaires;          // Nombre total d'exemplaires
    private int exemplairesDisponibles;     // Nombre d'exemplaires disponibles
    private LocalDateTime dateAjout;

    /**
     * Constructeur complet pour récupération depuis la base de données
     *
     * @param id Identifiant unique du livre
     * @param titre Titre du livre
     * @param auteur Auteur du livre
     * @param categorie Catégorie (Roman, Science-Fiction, etc.)
     * @param nombreExemplaires Nombre total d'exemplaires
     * @param exemplairesDisponibles Nombre d'exemplaires actuellement disponibles
     */
    public Livre(int id, String titre, String auteur, String categorie,
                 int nombreExemplaires, int exemplairesDisponibles) {
        this.id = id;
        this.titre = titre;
        this.auteur = auteur;
        this.categorie = categorie;
        this.nombreExemplaires = nombreExemplaires;
        this.exemplairesDisponibles = exemplairesDisponibles;
        this.dateAjout = LocalDateTime.now();
    }

    /**
     * Constructeur pour création d'un nouveau livre
     * L'ID sera généré automatiquement par la base de données
     *
     * @param titre Titre du livre
     * @param auteur Auteur du livre
     * @param categorie Catégorie du livre
     * @param nombreExemplaires Nombre d'exemplaires à ajouter
     */
    public Livre(String titre, String auteur, String categorie, int nombreExemplaires) {
        this.titre = titre;
        this.auteur = auteur;
        this.categorie = categorie;
        this.nombreExemplaires = nombreExemplaires;
        this.exemplairesDisponibles = nombreExemplaires; // Tous disponibles au début
        this.dateAjout = LocalDateTime.now();
    }

    // Getters et Setters (Encapsulation - Accès contrôlé aux attributs)

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getTitre() {
        return titre;
    }

    public void setTitre(String titre) {
        if (titre != null && !titre.trim().isEmpty()) {
            this.titre = titre.trim();
        }
    }

    public String getAuteur() {
        return auteur;
    }

    public void setAuteur(String auteur) {
        if (auteur != null && !auteur.trim().isEmpty()) {
            this.auteur = auteur.trim();
        }
    }

    public String getCategorie() {
        return categorie;
    }

    public void setCategorie(String categorie) {
        if (categorie != null && !categorie.trim().isEmpty()) {
            this.categorie = categorie.trim();
        }
    }

    public int getNombreExemplaires() {
        return nombreExemplaires;
    }

    public void setNombreExemplaires(int nombre) {
        if (nombre >= 0) {
            this.nombreExemplaires = nombre;
        }
    }

    public int getExemplairesDisponibles() {
        return exemplairesDisponibles;
    }

    public void setExemplairesDisponibles(int nombre) {
        if (nombre >= 0 && nombre <= nombreExemplaires) {
            this.exemplairesDisponibles = nombre;
        }
    }

    public LocalDateTime getDateAjout() {
        return dateAjout;
    }

    /**
     * Vérifie si le livre est disponible pour emprunt
     *
     * @return true si au moins un exemplaire est disponible
     */
    public boolean estDisponible() {
        return exemplairesDisponibles > 0;
    }

    /**
     * Décrémente le nombre d'exemplaires disponibles lors d'un emprunt
     *
     * @return true si l'opération a réussi
     */
    public boolean emprunter() {
        if (estDisponible()) {
            exemplairesDisponibles--;
            return true;
        }
        return false;
    }

    /**
     * Incrémente le nombre d'exemplaires disponibles lors d'un retour
     *
     * @return true si l'opération a réussi
     */
    public boolean retourner() {
        if (exemplairesDisponibles < nombreExemplaires) {
            exemplairesDisponibles++;
            return true;
        }
        return false;
    }

    /**
     * Polymorphisme : Redéfinition de toString() pour affichage personnalisé
     *
     * @return Représentation textuelle du livre
     */
    @Override
    public String toString() {
        return String.format(
                "        ┌─────────────────────────────────────────────────────┐\n" +
                        "│ ID: %-4d                                            │\n" +
                        "│ Titre: %-44s                                        │\n" +
                        "│ Auteur: %-43s                                       │\n" +
                        "│ Catégorie: %-40s                                    │\n" +
                        "│ Disponibles: %d/%d exemplaires                      │\n" +
                        "└─────────────────────────────────────────────────────┘",
                id, titre, auteur, categorie, exemplairesDisponibles, nombreExemplaires
        );
    }

    /**
     * Affiche les détails du livre de manière formatée
     */
    public void afficherDetails() {
        System.out.println(this.toString());
    }
}
