package com.bibliotheque.models;

/**
 * Classe abstraite représentant une personne
 * Démontre le concept d'héritage en POO
 * Sert de base pour la classe Membre
 *
 * @author Jordan Nandjo
 * @version 1.0
 */
public abstract class Personne {
    // Attributs communs à toutes les personnes (Encapsulation)
    protected int id;
    protected String nom;
    protected String prenom;
    protected String email;

    /**
     * Constructeur protégé (accessible uniquement aux classes filles)
     */
    protected Personne() {}

    /**
     * Constructeur avec paramètres
     *
     * @param id Identifiant unique
     * @param nom Nom de famille
     * @param prenom Prénom
     * @param email Adresse email
     */
    protected Personne(int id, String nom, String prenom, String email) {
        this.id = id;
        this.nom = nom;
        this.prenom = prenom;
        this.email = email;
    }

    // Getters et Setters (Encapsulation)
    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public String getNom() { return nom; }
    public void setNom(String nom) { this.nom = nom; }

    public String getPrenom() { return prenom; }
    public void setPrenom(String prenom) { this.prenom = prenom; }

    public String getEmail() { return email; }
    public void setEmail(String email) { this.email = email; }

    /**
     * Retourne le nom complet de la personne
     *
     * @return Nom et prénom
     */
    public String getNomComplet() {
        return prenom + " " + nom;
    }

    /**
     * Méthode abstraite pour afficher les détails
     * Doit être implémentée par les classes filles (Polymorphisme)
     */
    public abstract void afficherDetails();
}
