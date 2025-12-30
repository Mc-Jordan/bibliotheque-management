package com.bibliotheque.dao.interfaces;

import com.bibliotheque.models.Livre;
import java.util.List;

/**
 * Interface définissant le contrat pour les opérations sur les livres
 * Démontre le concept d'abstraction et de polymorphisme
 *
 * @author Jordan Nandjo
 * @version 1.0
 */
public interface ILivreDAO {

    /**
     * Ajoute un nouveau livre dans la base de données
     * @param livre Le livre à ajouter
     * @return true si l'ajout a réussi
     */
    boolean ajouter(Livre livre);

    /**
     * Modifie les informations d'un livre existant
     * @param livre Le livre avec les nouvelles informations
     * @return true si la modification a réussi
     */
    boolean modifier(Livre livre);

    /**
     * Supprime un livre de la base de données
     * @param id L'identifiant du livre à supprimer
     * @return true si la suppression a réussi
     */
    boolean supprimer(int id);

    /**
     * Recherche un livre par son identifiant
     * @param id L'identifiant du livre
     * @return Le livre trouvé ou null
     */
    Livre trouverParId(int id);

    /**
     * Récupère tous les livres
     * @return Liste de tous les livres
     */
    List<Livre> obtenirTous();

    /**
     * Recherche des livres par titre (recherche partielle)
     * @param titre Le titre ou partie du titre
     * @return Liste des livres correspondants
     */
    List<Livre> rechercherParTitre(String titre);

    /**
     * Recherche des livres par auteur
     * @param auteur Le nom de l'auteur
     * @return Liste des livres de cet auteur
     */
    List<Livre> rechercherParAuteur(String auteur);

    /**
     * Recherche des livres par catégorie
     * @param categorie La catégorie recherchée
     * @return Liste des livres de cette catégorie
     */
    List<Livre> rechercherParCategorie(String categorie);

    /**
     * Récupère uniquement les livres disponibles
     * @return Liste des livres avec au moins un exemplaire disponible
     */
    List<Livre> obtenirLivresDisponibles();
}
