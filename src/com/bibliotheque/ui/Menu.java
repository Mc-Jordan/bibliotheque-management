package com.bibliotheque.ui;

import com.bibliotheque.models.*;
import com.bibliotheque.services.BibliothequeService;
import com.bibliotheque.utils.Logger;
import com.bibliotheque.utils.ValidationUtils;

import java.util.List;
import java.util.Scanner;

/**
 * Classe gérant l'interface utilisateur en mode console
 * Fournit un menu interactif pour toutes les fonctionnalités
 *
 * @author Jordan Nandjo
 * @version 1.0
 */
public class Menu {

    private final BibliothequeService service;
    private final Scanner scanner;

    /**
     * Constructeur du menu
     */
    public Menu() {
        this.service = new BibliothequeService();
        this.scanner = new Scanner(System.in);
    }

    /**
     * Menu principal et gère la navigation
     */
    public void afficherMenuPrincipal() {
        boolean continuer = true;

        while (continuer) {
            MenuHelper.afficherTitre("MENU PRINCIPAL");
            System.out.println("1. Gestion des Livres");
            System.out.println("2. Gestion des Membres");
            System.out.println("3. Gestion des Emprunts");
            System.out.println("4. Recherche");
            System.out.println("5. Statistiques");
            System.out.println("6. Quitter");
            MenuHelper.afficherSeparateur();
            System.out.print("Votre choix : ");

            try {
                int choix = Integer.parseInt(scanner.nextLine().trim());

                switch (choix) {
                    case 1:
                        menuGestionLivres();
                        break;
                    case 2:
                        menuGestionMembres();
                        break;
                    case 3:
                        menuGestionEmprunts();
                        break;
                    case 4:
                        menuRecherche();
                        break;
                    case 5:
                        afficherStatistiquesDetaillees();
                        pause();
                        break;
                    case 6:
                        continuer = false;
                        System.out.println("\n✓ Merci d'avoir utilisé le système de gestion de bibliothèque !");
                        break;
                    default:
                        System.out.println("\n❌ Choix invalide. Veuillez réessayer.");
                        pause();
                }
            } catch (NumberFormatException e) {
                System.out.println("\n❌ Entrée invalide. Veuillez entrer un nombre.");
                pause();
            }
        }
    }

    /**
     * Menu de gestion des livres
     */
    private void menuGestionLivres() {
        boolean retour = false;

        while (!retour) {
            MenuHelper.afficherTitre("GESTION DES LIVRES");
            System.out.println("1. Ajouter un livre");
            System.out.println("2. Modifier un livre");
            System.out.println("3. Supprimer un livre");
            System.out.println("4. Afficher tous les livres");
            System.out.println("5. Afficher les livres disponibles");
            System.out.println("6. Retour au menu principal");
            MenuHelper.afficherSeparateur();
            System.out.print("Votre choix : ");

            try {
                int choix = Integer.parseInt(scanner.nextLine().trim());

                switch (choix) {
                    case 1:
                        ajouterLivre();
                        break;
                    case 2:
                        modifierLivre();
                        break;
                    case 3:
                        supprimerLivre();
                        break;
                    case 4:
                        afficherTousLesLivres();
                        break;
                    case 5:
                        afficherLivresDisponibles();
                        break;
                    case 6:
                        retour = true;
                        break;
                    default:
                        System.out.println("\n❌ Choix invalide.");
                        pause();
                }
            } catch (NumberFormatException e) {
                System.out.println("\n❌ Entrée invalide.");
                pause();
            }
        }
    }

    /**
     * Ajoute un nouveau livre
     */
    private void ajouterLivre() {
        MenuHelper.afficherTitre("AJOUTER UN LIVRE");

        System.out.print("Titre : ");
        String titre = scanner.nextLine().trim();

        if (!ValidationUtils.validerNonVide(titre)) {
            MenuHelper.afficherErreur("Le titre est obligatoire");
            pause();
            return;
        }

        System.out.print("Auteur : ");
        String auteur = scanner.nextLine().trim();

        if (!ValidationUtils.validerNonVide(auteur)) {
            MenuHelper.afficherErreur("L'auteur est obligatoire");
            pause();
            return;
        }

        System.out.print("Catégorie : ");
        String categorie = scanner.nextLine().trim();

        System.out.print("Nombre d'exemplaires : ");
        try {
            int nbExemplaires = Integer.parseInt(scanner.nextLine().trim());

            if (!ValidationUtils.validerPositif(nbExemplaires)) {
                MenuHelper.afficherErreur("Le nombre doit être positif");
                pause();
                return;
            }

            Livre livre = new Livre(titre, auteur, categorie, nbExemplaires);

            if (service.ajouterLivre(livre)) {
                MenuHelper.afficherSucces("Livre ajouté avec succès ! ID: " + livre.getId());
                Logger.logAction("AJOUT_LIVRE", "Livre: " + titre);
            } else {
                MenuHelper.afficherErreur("Échec de l'ajout du livre");
            }
        } catch (NumberFormatException e) {
            MenuHelper.afficherErreur("Nombre d'exemplaires invalide");
        }

        pause();
    }

    /**
     * Modifie un livre existant
     */
    private void modifierLivre() {
        System.out.println("\n========== MODIFIER UN LIVRE ==========");

        System.out.print("ID du livre à modifier : ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());

            // Récupérer le livre existant
            var livreDAO = new com.bibliotheque.dao.LivreDAO();
            Livre livre = livreDAO.trouverParId(id);

            if (livre == null) {
                System.out.println("\n❌ Livre introuvable.");
                pause();
                return;
            }

            System.out.println("\nLivre actuel :");
            livre.afficherDetails();

            System.out.print("\nNouveau titre (laisser vide pour conserver) : ");
            String titre = scanner.nextLine().trim();
            if (!titre.isEmpty()) livre.setTitre(titre);

            System.out.print("Nouvel auteur (laisser vide pour conserver) : ");
            String auteur = scanner.nextLine().trim();
            if (!auteur.isEmpty()) livre.setAuteur(auteur);

            System.out.print("Nouvelle catégorie (laisser vide pour conserver) : ");
            String categorie = scanner.nextLine().trim();
            if (!categorie.isEmpty()) livre.setCategorie(categorie);

            if (livreDAO.modifier(livre)) {
                System.out.println("\n✓ Livre modifié avec succès !");
            } else {
                System.out.println("\n❌ Échec de la modification.");
            }

        } catch (NumberFormatException e) {
            System.out.println("\n❌ ID invalide.");
        }

        pause();
    }

    /**
     * Supprime un livre
     */
    private void supprimerLivre() {
        System.out.println("\n========== SUPPRIMER UN LIVRE ==========");

        System.out.print("ID du livre à supprimer : ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("Êtes-vous sûr ? (oui/non) : ");
            String confirmation = scanner.nextLine().trim().toLowerCase();

            if (confirmation.equals("oui")) {
                var livreDAO = new com.bibliotheque.dao.LivreDAO();
                if (livreDAO.supprimer(id)) {
                    System.out.println("\n✓ Livre supprimé avec succès !");
                } else {
                    System.out.println("\n❌ Échec de la suppression.");
                }
            } else {
                System.out.println("\n✓ Suppression annulée.");
            }

        } catch (NumberFormatException e) {
            System.out.println("\n❌ ID invalide.");
        }

        pause();
    }

    /**
     * Affiche tous les livres
     */
    private void afficherTousLesLivres() {
        System.out.println("\n========== TOUS LES LIVRES ==========");

        var livreDAO = new com.bibliotheque.dao.LivreDAO();
        List<Livre> livres = livreDAO.obtenirTous();

        if (livres.isEmpty()) {
            System.out.println("\nAucun livre dans la bibliothèque.");
        } else {
            System.out.println("\nNombre total de livres : " + livres.size());
            System.out.println();
            for (Livre livre : livres) {
                livre.afficherDetails();
                System.out.println();
            }
        }

        pause();
    }

    /**
     * Affiche les livres disponibles
     */
    private void afficherLivresDisponibles() {
        System.out.println("\n========== LIVRES DISPONIBLES ==========");

        List<Livre> livres = service.obtenirLivresDisponibles();

        if (livres.isEmpty()) {
            System.out.println("\nAucun livre disponible actuellement.");
        } else {
            System.out.println("\nNombre de livres disponibles : " + livres.size());
            System.out.println();
            for (Livre livre : livres) {
                livre.afficherDetails();
                System.out.println();
            }
        }

        pause();
    }

    /**
     * Menu de gestion des membres
     */
    private void menuGestionMembres() {
        boolean retour = false;

        while (!retour) {
            afficherEnTete();
            System.out.println("\n========== GESTION DES MEMBRES ==========");
            System.out.println("1. Inscrire un nouveau membre");
            System.out.println("2. Modifier un membre");
            System.out.println("3. Désactiver un membre");
            System.out.println("4. Afficher tous les membres");
            System.out.println("5. Rechercher un membre");
            System.out.println("6. Retour au menu principal");
            System.out.println("=========================================");
            System.out.print("Votre choix : ");

            try {
                int choix = Integer.parseInt(scanner.nextLine().trim());

                switch (choix) {
                    case 1:
                        inscrireMembre();
                        break;
                    case 2:
                        modifierMembre();
                        break;
                    case 3:
                        desactiverMembre();
                        break;
                    case 4:
                        afficherTousMembres();
                        break;
                    case 5:
                        rechercherMembre();
                        break;
                    case 6:
                        retour = true;
                        break;
                    default:
                        System.out.println("\n❌ Choix invalide.");
                        pause();
                }
            } catch (NumberFormatException e) {
                System.out.println("\n❌ Entrée invalide.");
                pause();
            }
        }
    }

    /**
     * Inscrit un nouveau membre
     */
    private void inscrireMembre() {
        System.out.println("\n========== INSCRIRE UN MEMBRE ==========");

        System.out.print("Nom : ");
        String nom = scanner.nextLine().trim();

        System.out.print("Prénom : ");
        String prenom = scanner.nextLine().trim();

        System.out.print("Email : ");
        String email = scanner.nextLine().trim();

        Membre membre = new Membre(nom, prenom, email);

        if (service.inscrireMembre(membre)) {
            System.out.println("\n✓✓✓ Membre inscrit avec succès ! ✓✓✓");
            System.out.println("ID du membre : " + membre.getId());
        } else {
            System.out.println("\n❌ Échec de l'inscription.");
        }

        pause();
    }

    /**
     * Modifie un membre existant
     */
    private void modifierMembre() {
        System.out.println("\n========== MODIFIER UN MEMBRE ==========");

        System.out.print("ID du membre à modifier : ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());

            var membreDAO = new com.bibliotheque.dao.MembreDAO();
            Membre membre = membreDAO.trouverParId(id);

            if (membre == null) {
                System.out.println("\n❌ Membre introuvable.");
                pause();
                return;
            }

            System.out.println("\nMembre actuel :");
            membre.afficherDetails();

            System.out.print("\nNouveau nom (laisser vide pour conserver) : ");
            String nom = scanner.nextLine().trim();
            if (!nom.isEmpty()) membre.setNom(nom);

            System.out.print("Nouveau prénom (laisser vide pour conserver) : ");
            String prenom = scanner.nextLine().trim();
            if (!prenom.isEmpty()) membre.setPrenom(prenom);

            System.out.print("Nouvel email (laisser vide pour conserver) : ");
            String email = scanner.nextLine().trim();
            if (!email.isEmpty()) membre.setEmail(email);

            if (membreDAO.modifier(membre)) {
                System.out.println("\n✓ Membre modifié avec succès !");
            } else {
                System.out.println("\n❌ Échec de la modification.");
            }

        } catch (NumberFormatException e) {
            System.out.println("\n❌ ID invalide.");
        }

        pause();
    }

    /**
     * Désactive un membre
     */
    private void desactiverMembre() {
        System.out.println("\n========== DÉSACTIVER UN MEMBRE ==========");

        System.out.print("ID du membre à désactiver : ");
        try {
            int id = Integer.parseInt(scanner.nextLine().trim());

            var membreDAO = new com.bibliotheque.dao.MembreDAO();
            Membre membre = membreDAO.trouverParId(id);

            if (membre == null) {
                System.out.println("\n❌ Membre introuvable.");
                pause();
                return;
            }

            membre.setActif(false);

            if (membreDAO.modifier(membre)) {
                System.out.println("\n✓ Membre désactivé avec succès !");
            } else {
                System.out.println("\n❌ Échec de la désactivation.");
            }

        } catch (NumberFormatException e) {
            System.out.println("\n❌ ID invalide.");
        }

        pause();
    }

    /**
     * Affiche tous les membres
     */
    private void afficherTousMembres() {
        System.out.println("\n========== TOUS LES MEMBRES ==========");

        var membreDAO = new com.bibliotheque.dao.MembreDAO();
        List<Membre> membres = membreDAO.obtenirTous();

        if (membres.isEmpty()) {
            System.out.println("\nAucun membre inscrit.");
        } else {
            System.out.println("\nNombre total de membres : " + membres.size());
            System.out.println();
            for (Membre membre : membres) {
                membre.afficherDetails();
                System.out.println();
            }
        }

        pause();
    }

    /**
     * Recherche un membre
     */
    private void rechercherMembre() {
        System.out.println("\n========== RECHERCHER UN MEMBRE ==========");
        System.out.print("Nom ou prénom : ");
        String nom = scanner.nextLine().trim();

        List<Membre> membres = service.rechercherMembres(nom);

        if (membres.isEmpty()) {
            System.out.println("\nAucun membre trouvé.");
        } else {
            System.out.println("\nMembres trouvés : " + membres.size());
            System.out.println();
            for (Membre membre : membres) {
                membre.afficherDetails();
                System.out.println();
            }
        }

        pause();
    }

    /**
     * Menu de gestion des emprunts
     */
    private void menuGestionEmprunts() {
        boolean retour = false;

        while (!retour) {
            afficherEnTete();
            System.out.println("\n========== GESTION DES EMPRUNTS ==========");
            System.out.println("1. Enregistrer un emprunt");
            System.out.println("2. Enregistrer un retour");
            System.out.println("3. Afficher les emprunts en cours");
            System.out.println("4. Afficher les emprunts en retard");
            System.out.println("5. Historique d'un membre");
            System.out.println("6. Retour au menu principal");
            System.out.println("==========================================");
            System.out.print("Votre choix : ");

            try {
                int choix = Integer.parseInt(scanner.nextLine().trim());

                switch (choix) {
                    case 1:
                        enregistrerEmprunt();
                        break;
                    case 2:
                        enregistrerRetour();
                        break;
                    case 3:
                        afficherEmpruntsEnCours();
                        break;
                    case 4:
                        afficherEmpruntsEnRetard();
                        break;
                    case 5:
                        afficherHistoriqueMembre();
                        break;
                    case 6:
                        retour = true;
                        break;
                    default:
                        System.out.println("\n❌ Choix invalide.");
                        pause();
                }
            } catch (NumberFormatException e) {
                System.out.println("\n❌ Entrée invalide.");
                pause();
            }
        }
    }

    /**
     * Enregistre un nouvel emprunt
     */
    private void enregistrerEmprunt() {
        System.out.println("\n========== ENREGISTRER UN EMPRUNT ==========");

        System.out.print("ID du membre : ");
        try {
            int membreId = Integer.parseInt(scanner.nextLine().trim());

            System.out.print("ID du livre : ");
            int livreId = Integer.parseInt(scanner.nextLine().trim());

            if (service.enregistrerEmprunt(membreId, livreId)) {
                System.out.println("\n✓✓✓ Emprunt enregistré avec succès ! ✓✓✓");
            } else {
                System.out.println("\n❌ Échec de l'enregistrement de l'emprunt.");
            }

        } catch (NumberFormatException e) {
            System.out.println("\n❌ ID invalide.");
        }

        pause();
    }

    /**
     * Enregistre le retour d'un livre
     */
    private void enregistrerRetour() {
        System.out.println("\n========== ENREGISTRER UN RETOUR ==========");

        System.out.print("ID de l'emprunt : ");
        try {
            int empruntId = Integer.parseInt(scanner.nextLine().trim());

            if (service.enregistrerRetour(empruntId)) {
                System.out.println("\n✓✓✓ Retour enregistré avec succès ! ✓✓✓");
            } else {
                System.out.println("\n❌ Échec de l'enregistrement du retour.");
            }

        } catch (NumberFormatException e) {
            System.out.println("\n❌ ID invalide.");
        }

        pause();
    }

    /**
     * Affiche les emprunts en cours
     */
    private void afficherEmpruntsEnCours() {
        System.out.println("\n========== EMPRUNTS EN COURS ==========");

        List<Emprunt> emprunts = service.obtenirEmpruntsEnCours();

        if (emprunts.isEmpty()) {
            System.out.println("\nAucun emprunt en cours.");
        } else {
            System.out.println("\nNombre d'emprunts en cours : " + emprunts.size());
            System.out.println();
            for (Emprunt emprunt : emprunts) {
                emprunt.afficherDetails();
                System.out.println();
            }
        }

        pause();
    }

    /**
     * Affiche les emprunts en retard
     */
    private void afficherEmpruntsEnRetard() {
        System.out.println("\n========== EMPRUNTS EN RETARD ==========");

        List<Emprunt> emprunts = service.obtenirEmpruntsEnRetard();

        if (emprunts.isEmpty()) {
            System.out.println("\n✓ Aucun emprunt en retard. Excellent !");
        } else {
            System.out.println("\n⚠ Nombre d'emprunts en retard : " + emprunts.size());
            System.out.println();
            for (Emprunt emprunt : emprunts) {
                emprunt.afficherDetails();
                System.out.println();
            }
        }

        pause();
    }

    /**
     * Affiche l'historique des emprunts d'un membre
     */
    private void afficherHistoriqueMembre() {
        System.out.println("\n========== HISTORIQUE D'UN MEMBRE ==========");

        System.out.print("ID du membre : ");
        try {
            int membreId = Integer.parseInt(scanner.nextLine().trim());

            var empruntDAO = new com.bibliotheque.dao.EmpruntDAO();
            List<Emprunt> emprunts = empruntDAO.obtenirEmpruntsParMembre(membreId);

            if (emprunts.isEmpty()) {
                System.out.println("\nAucun emprunt pour ce membre.");
            } else {
                System.out.println("\nNombre d'emprunts : " + emprunts.size());
                System.out.println();
                for (Emprunt emprunt : emprunts) {
                    emprunt.afficherDetails();
                    System.out.println();
                }
            }

        } catch (NumberFormatException e) {
            System.out.println("\n❌ ID invalide.");
        }

        pause();
    }

    /**
     * Menu de recherche
     */
    private void menuRecherche() {
        boolean retour = false;

        while (!retour) {
            afficherEnTete();
            System.out.println("\n========== RECHERCHE ==========");
            System.out.println("1. Rechercher un livre par titre");
            System.out.println("2. Rechercher un livre par auteur");
            System.out.println("3. Rechercher un livre par catégorie");
            System.out.println("4. Retour au menu principal");
            System.out.println("===============================");
            System.out.print("Votre choix : ");

            try {
                int choix = Integer.parseInt(scanner.nextLine().trim());

                switch (choix) {
                    case 1:
                        rechercherLivresParCritere("titre");
                        break;
                    case 2:
                        rechercherLivresParCritere("auteur");
                        break;
                    case 3:
                        rechercherLivresParCritere("categorie");
                        break;
                    case 4:
                        retour = true;
                        break;
                    default:
                        System.out.println("\n❌ Choix invalide.");
                        pause();
                }
            } catch (NumberFormatException e) {
                System.out.println("\n❌ Entrée invalide.");
                pause();
            }
        }
    }

    /**
     * Recherche des livres par critère
     */
    private void rechercherLivresParCritere(String critere) {
        System.out.println("\n========== RECHERCHE PAR " + critere.toUpperCase() + " ==========");
        System.out.print(critere.substring(0, 1).toUpperCase() + critere.substring(1) + " : ");
        String valeur = scanner.nextLine().trim();

        List<Livre> livres = service.rechercherLivres(critere, valeur);

        if (livres.isEmpty()) {
            System.out.println("\nAucun livre trouvé.");
        } else {
            System.out.println("\nLivres trouvés : " + livres.size());
            System.out.println();
            for (Livre livre : livres) {
                livre.afficherDetails();
                System.out.println();
            }
        }

        pause();
    }

    /**
     * Affiche les statistiques détaillées avec le service
     */
    private void afficherStatistiquesDetaillees() {
        var statsService = new com.bibliotheque.services.StatistiquesService();
        statsService.afficherRapportComplet();
    }

    /**
     * Affiche l'en-tête de l'application
     */
    private void afficherEnTete() {
        System.out.println("\n\n");
        System.out.println("╔═══════════════════════════════════════════════════════╗");
        System.out.println("║   SYSTÈME DE GESTION DE BIBLIOTHÈQUE                  ║");
        System.out.println("║   Version 1.0 - Projet POO Java                       ║");
        System.out.println("╚═══════════════════════════════════════════════════════╝");
    }

    /**
     * Attend que l'utilisateur appuie sur Entrée
     */
    private void pause() {
        System.out.print("\nAppuyez sur Entrée pour continuer...");
        scanner.nextLine();
    }
}
