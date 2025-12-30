package com.bibliotheque.services;

import com.bibliotheque.dao.LivreDAO;
import com.bibliotheque.dao.MembreDAO;
import com.bibliotheque.dao.EmpruntDAO;
import com.bibliotheque.models.Livre;
import com.bibliotheque.models.Membre;
import com.bibliotheque.models.Emprunt;

import java.util.List;
import java.util.stream.Collectors;

/**
 * Service pour les recherches avancées
 * Fournit des méthodes de recherche et filtrage complexes
 *
 * @author Jordan Nandjo
 * @version 1.0
 */
public class RechercheService {

    private final LivreDAO livreDAO;
    private final MembreDAO membreDAO;
    private final EmpruntDAO empruntDAO;

    /**
     * Constructeur
     */
    public RechercheService() {
        this.livreDAO = new LivreDAO();
        this.membreDAO = new MembreDAO();
        this.empruntDAO = new EmpruntDAO();
    }

    /**
     * Recherche globale de livres (titre, auteur ou catégorie)
     *
     * @param motCle Le mot-clé à rechercher
     * @return Liste des livres correspondants
     */
    public List<Livre> rechercheGlobaleLivres(String motCle) {
        List<Livre> resultats = livreDAO.obtenirTous();

        if (motCle == null || motCle.trim().isEmpty()) {
            return resultats;
        }

        String motCleMin = motCle.toLowerCase();

        return resultats.stream()
                .filter(livre ->
                        livre.getTitre().toLowerCase().contains(motCleMin) ||
                                livre.getAuteur().toLowerCase().contains(motCleMin) ||
                                livre.getCategorie().toLowerCase().contains(motCleMin)
                )
                .collect(Collectors.toList());
    }

    /**
     * Trouve les livres les plus empruntés
     *
     * @param limite Nombre maximum de résultats
     * @return Liste des livres les plus populaires
     */
    public List<Livre> livresLesPlusEmpruntes(int limite) {
        // Cette fonctionnalité nécessiterait une requête SQL spécifique
        // Pour l'instant, retourne tous les livres
        return livreDAO.obtenirTous().stream()
                .limit(limite)
                .collect(Collectors.toList());
    }

    /**
     * Trouve les membres les plus actifs
     *
     * @param limite Nombre maximum de résultats
     * @return Liste des membres les plus actifs
     */
    public List<Membre> membresLesPlusActifs(int limite) {
        return membreDAO.obtenirMembresActifs().stream()
                .limit(limite)
                .collect(Collectors.toList());
    }

    /**
     * Recherche des livres par plage de disponibilité
     *
     * @param minDisponibles Nombre minimum d'exemplaires disponibles
     * @return Liste des livres
     */
    public List<Livre> livresParDisponibilite(int minDisponibles) {
        return livreDAO.obtenirTous().stream()
                .filter(livre -> livre.getExemplairesDisponibles() >= minDisponibles)
                .collect(Collectors.toList());
    }

    /**
     * Recherche les emprunts d'un membre par statut
     *
     * @param membreId L'identifiant du membre
     * @param statut Le statut recherché (EN_COURS, TERMINE, etc.)
     * @return Liste des emprunts
     */
    public List<Emprunt> empruntsParStatut(int membreId, String statut) {
        return empruntDAO.obtenirEmpruntsParMembre(membreId).stream()
                .filter(emprunt -> emprunt.getStatut().equals(statut))
                .collect(Collectors.toList());
    }
}
