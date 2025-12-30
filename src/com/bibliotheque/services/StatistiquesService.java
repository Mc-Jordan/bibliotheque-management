package com.bibliotheque.services;

import com.bibliotheque.dao.*;
import com.bibliotheque.models.*;
import com.bibliotheque.ui.MenuHelper;

import java.math.BigDecimal;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

/**
 * Service pour générer des statistiques avancées
 * Fournit des analyses détaillées de l'activité de la bibliothèque
 *
 * @author Jordan Nandjo
 * @version 1.0
 */
public class StatistiquesService {

    private final LivreDAO livreDAO;
    private final MembreDAO membreDAO;
    private final EmpruntDAO empruntDAO;

    public StatistiquesService() {
        this.livreDAO = new LivreDAO();
        this.membreDAO = new MembreDAO();
        this.empruntDAO = new EmpruntDAO();
    }

    /**
     * Affiche un rapport complet des statistiques
     */
    public void afficherRapportComplet() {
        MenuHelper.afficherTitre("RAPPORT STATISTIQUE COMPLET");

        afficherStatistiquesLivres();
        MenuHelper.afficherSeparateur();

        afficherStatistiquesMembres();
        MenuHelper.afficherSeparateur();

        afficherStatistiquesEmprunts();
        MenuHelper.afficherSeparateur();

        afficherStatistiquesPenalites();
    }

    /**
     * Affiche les statistiques sur les livres
     */
    private void afficherStatistiquesLivres() {
        List<Livre> livres = livreDAO.obtenirTous();
        List<Livre> disponibles = livreDAO.obtenirLivresDisponibles();

        int totalExemplaires = livres.stream()
                .mapToInt(Livre::getNombreExemplaires)
                .sum();

        int totalDisponibles = livres.stream()
                .mapToInt(Livre::getExemplairesDisponibles)
                .sum();

        Map<String, Long> parCategorie = livres.stream()
                .collect(Collectors.groupingBy(Livre::getCategorie, Collectors.counting()));

        System.out.println("📚 STATISTIQUES LIVRES");
        System.out.println("   Total de livres uniques : " + livres.size());
        System.out.println("   Total d'exemplaires : " + totalExemplaires);
        System.out.println("   Exemplaires disponibles : " + totalDisponibles);
        System.out.println("   Exemplaires empruntés : " + (totalExemplaires - totalDisponibles));
        System.out.println("   Taux d'utilisation : " +
                String.format("%.1f%%", (100.0 * (totalExemplaires - totalDisponibles)) / totalExemplaires));

        System.out.println("\n   Répartition par catégorie :");
        parCategorie.forEach((categorie, count) ->
                System.out.println("      • " + categorie + " : " + count + " livre(s)")
        );
    }

    /**
     * Affiche les statistiques sur les membres
     */
    private void afficherStatistiquesMembres() {
        List<Membre> membres = membreDAO.obtenirTous();
        List<Membre> actifs = membreDAO.obtenirMembresActifs();

        BigDecimal totalPenalites = membres.stream()
                .map(Membre::getTotalPenalites)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long membresAvecPenalites = membres.stream()
                .filter(m -> m.getTotalPenalites().compareTo(BigDecimal.ZERO) > 0)
                .count();

        System.out.println("👥 STATISTIQUES MEMBRES");
        System.out.println("   Total de membres : " + membres.size());
        System.out.println("   Membres actifs : " + actifs.size());
        System.out.println("   Membres inactifs : " + (membres.size() - actifs.size()));
        System.out.println("   Membres avec pénalités : " + membresAvecPenalites);
        System.out.println("   Total pénalités : " + PenaliteService.formaterMontant(totalPenalites));
    }

    /**
     * Affiche les statistiques sur les emprunts
     */
    private void afficherStatistiquesEmprunts() {
        List<Emprunt> tous = empruntDAO.obtenirTous();
        List<Emprunt> enCours = empruntDAO.obtenirEmpruntsEnCours();
        List<Emprunt> enRetard = empruntDAO.obtenirEmpruntsEnRetard();

        long termines = tous.stream()
                .filter(e -> "TERMINE".equals(e.getStatut()))
                .count();

        System.out.println("📋 STATISTIQUES EMPRUNTS");
        System.out.println("   Total emprunts (historique) : " + tous.size());
        System.out.println("   Emprunts en cours : " + enCours.size());
        System.out.println("   Emprunts en retard : " + enRetard.size());
        System.out.println("   Emprunts terminés : " + termines);

        if (enCours.size() > 0) {
            double tauxRetard = (100.0 * enRetard.size()) / enCours.size();
            System.out.println("   Taux de retard : " + String.format("%.1f%%", tauxRetard));
        }
    }

    /**
     * Affiche les statistiques sur les pénalités
     */
    private void afficherStatistiquesPenalites() {
        List<Emprunt> tous = empruntDAO.obtenirTous();

        BigDecimal totalPenalites = tous.stream()
                .map(Emprunt::getPenalite)
                .reduce(BigDecimal.ZERO, BigDecimal::add);

        long empruntsAvecPenalites = tous.stream()
                .filter(e -> e.getPenalite().compareTo(BigDecimal.ZERO) > 0)
                .count();

        System.out.println("💰 STATISTIQUES PÉNALITÉS");
        System.out.println("   Total pénalités accumulées : " +
                PenaliteService.formaterMontant(totalPenalites));
        System.out.println("   Emprunts avec pénalités : " + empruntsAvecPenalites);
        System.out.println("   Pénalité par jour : " +
                PenaliteService.formaterMontant(PenaliteService.getPenaliteParJour()));
        System.out.println("   Pénalité maximale : " +
                PenaliteService.formaterMontant(PenaliteService.getPenaliteMaximale()));
    }
}
