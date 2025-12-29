package com.bibliotheque.services;

import com.bibliotheque.dao.*;
import com.bibliotheque.models.*;
import com.bibliotheque.utils.ValidationUtils;

import java.util.List;

/**
 * Service principal coordonnant les opérations de la bibliothèque
 * Contient la logique métier et coordonne les DAO
 *
 * @author Jordan Nandjo
 * @version 1.0
 */
public class BibliothequeService {

    private final LivreDAO livreDAO;
    private final MembreDAO membreDAO;
    private final EmpruntDAO empruntDAO;

    /**
     * Constructeur initialisant tous les DAO nécessaires
     */
    public BibliothequeService() {
        this.livreDAO = new LivreDAO();
        this.membreDAO = new MembreDAO();
        this.empruntDAO = new EmpruntDAO();
    }

    // ============ GESTION DES LIVRES ============

    /**
     * Ajoute un nouveau livre à la bibliothèque
     *
     * @param livre Le livre à ajouter
     * @return true si l'ajout a réussi
     */
    public boolean ajouterLivre(Livre livre) {
        if (livre == null) {
            System.err.println("❌ Le livre ne peut pas être null");
            return false;
        }

        // Validation des données
        if (livre.getTitre() == null || livre.getTitre().trim().isEmpty()) {
            System.err.println("❌ Le titre du livre est obligatoire");
            return false;
        }

        if (livre.getAuteur() == null || livre.getAuteur().trim().isEmpty()) {
            System.err.println("❌ L'auteur du livre est obligatoire");
            return false;
        }

        if (livre.getNombreExemplaires() < 1) {
            System.err.println("❌ Le nombre d'exemplaires doit être supérieur à 0");
            return false;
        }

        return livreDAO.ajouter(livre);
    }

    /**
     * Recherche des livres par différents critères
     *
     * @param critere Le critère de recherche (titre, auteur, categorie)
     * @param valeur La valeur à rechercher
     * @return Liste des livres trouvés
     */
    public List<Livre> rechercherLivres(String critere, String valeur) {
        if (valeur == null || valeur.trim().isEmpty()) {
            System.err.println("❌ La valeur de recherche ne peut pas être vide");
            return List.of();
        }

        switch (critere.toLowerCase()) {
            case "titre":
                return livreDAO.rechercherParTitre(valeur);
            case "auteur":
                return livreDAO.rechercherParAuteur(valeur);
            case "categorie":
                return livreDAO.rechercherParCategorie(valeur);
            default:
                System.err.println("❌ Critère de recherche invalide");
                return List.of();
        }
    }

    /**
     * Obtient tous les livres disponibles
     *
     * @return Liste des livres disponibles
     */
    public List<Livre> obtenirLivresDisponibles() {
        return livreDAO.obtenirLivresDisponibles();
    }

    // ============ GESTION DES MEMBRES ============

    /**
     * Inscrit un nouveau membre
     *
     * @param membre Le membre à inscrire
     * @return true si l'inscription a réussi
     */
    public boolean inscrireMembre(Membre membre) {
        if (membre == null) {
            System.err.println("❌ Le membre ne peut pas être null");
            return false;
        }

        // Validation de l'email
        if (!ValidationUtils.validerEmail(membre.getEmail())) {
            System.err.println("❌ Format d'email invalide");
            return false;
        }

        // Vérifier que l'email n'existe pas déjà
        if (membreDAO.trouverParEmail(membre.getEmail()) != null) {
            System.err.println("❌ Cet email est déjà utilisé");
            return false;
        }

        return membreDAO.ajouter(membre);
    }

    /**
     * Recherche des membres par nom
     *
     * @param nom Le nom à rechercher
     * @return Liste des membres trouvés
     */
    public List<Membre> rechercherMembres(String nom) {
        if (nom == null || nom.trim().isEmpty()) {
            return membreDAO.obtenirTous();
        }
        return membreDAO.rechercherParNom(nom);
    }

    // ============ GESTION DES EMPRUNTS ============

    /**
     * Enregistre un nouvel emprunt
     * Vérifie la disponibilité du livre et l'éligibilité du membre
     *
     * @param membreId L'identifiant du membre
     * @param livreId L'identifiant du livre
     * @return true si l'emprunt a été enregistré
     */
    public boolean enregistrerEmprunt(int membreId, int livreId) {
        // Vérifier que le membre existe et peut emprunter
        Membre membre = membreDAO.trouverParId(membreId);
        if (membre == null) {
            System.err.println("❌ Membre introuvable");
            return false;
        }

        if (!membre.peutEmprunter()) {
            System.err.println("❌ Ce membre ne peut pas emprunter (inactif ou trop de pénalités)");
            return false;
        }

        // Vérifier que le livre existe et est disponible
        Livre livre = livreDAO.trouverParId(livreId);
        if (livre == null) {
            System.err.println("❌ Livre introuvable");
            return false;
        }

        if (!livre.estDisponible()) {
            System.err.println("❌ Ce livre n'est pas disponible actuellement");
            return false;
        }

        // Créer l'emprunt
        Emprunt emprunt = new Emprunt(membreId, livreId);
        boolean success = empruntDAO.ajouter(emprunt);

        if (success) {
            // Mettre à jour la disponibilité du livre
            livreDAO.mettreAJourDisponibilite(livreId, false);
            System.out.println("✓ Emprunt enregistré. Date de retour prévue : " + emprunt.getDateRetourPrevue());
        }

        return success;
    }

    /**
     * Enregistre le retour d'un livre
     *
     * @param empruntId L'identifiant de l'emprunt
     * @return true si le retour a été enregistré
     */
    public boolean enregistrerRetour(int empruntId) {
        return empruntDAO.enregistrerRetour(empruntId);
    }

    /**
     * Obtient tous les emprunts en cours
     *
     * @return Liste des emprunts en cours
     */
    public List<Emprunt> obtenirEmpruntsEnCours() {
        return empruntDAO.obtenirEmpruntsEnCours();
    }

    /**
     * Obtient tous les emprunts en retard
     *
     * @return Liste des emprunts en retard
     */
    public List<Emprunt> obtenirEmpruntsEnRetard() {
        return empruntDAO.obtenirEmpruntsEnRetard();
    }

    /**
     * Affiche les statistiques de la bibliothèque
     */
    public void afficherStatistiques() {
        List<Livre> tousLivres = livreDAO.obtenirTous();
        List<Livre> livresDisponibles = livreDAO.obtenirLivresDisponibles();
        List<Membre> tousMembres = membreDAO.obtenirTous();
        List<Membre> membresActifs = membreDAO.obtenirMembresActifs();
        List<Emprunt> empruntsEnCours = empruntDAO.obtenirEmpruntsEnCours();
        List<Emprunt> empruntsEnRetard = empruntDAO.obtenirEmpruntsEnRetard();

        System.out.println("\n╔═══════════════════════════════════════════════════════╗");
        System.out.println("  ║          STATISTIQUES DE LA BIBLIOTHÈQUE              ║");
        System.out.println("  ╠═══════════════════════════════════════════════════════╣");
        System.out.printf("   ║ Total livres: %-40d                                   ║\n", tousLivres.size());
        System.out.printf("   ║ Livres disponibles: %-33d                             ║\n", livresDisponibles.size());
        System.out.printf("   ║ Total membres: %-39d                                  ║\n", tousMembres.size());
        System.out.printf("   ║ Membres actifs: %-36d                                 ║\n", membresActifs.size());
        System.out.printf("   ║ Emprunts en cours: %-33d                              ║\n", empruntsEnCours.size());
        System.out.printf("   ║ Emprunts en retard: %-32d                             ║\n", empruntsEnRetard.size());
        System.out.println("  ╚═══════════════════════════════════════════════════════╝\n");
    }
}
