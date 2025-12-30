package com.bibliotheque.dao.interfaces;

import com.bibliotheque.models.Emprunt;
import java.util.List;

/**
 * Interface définissant le contrat pour les opérations sur les emprunts
 *
 * @author Jordan Nandjo
 * @version 1.0
 */
public interface IEmpruntDAO {

    boolean ajouter(Emprunt emprunt);
    boolean modifier(Emprunt emprunt);
    Emprunt trouverParId(int id);
    List<Emprunt> obtenirTous();
    List<Emprunt> obtenirEmpruntsEnCours();
    List<Emprunt> obtenirEmpruntsEnRetard();
    List<Emprunt> obtenirEmpruntsParMembre(int membreId);
    List<Emprunt> obtenirEmpruntsParLivre(int livreId);
    boolean enregistrerRetour(int empruntId);
}