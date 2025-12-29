package com.bibliotheque.dao.interfaces;

import com.bibliotheque.models.Membre;
import java.util.List;

/**
 * Interface définissant le contrat pour les opérations sur les membres
 *
 * @author Jordan Nandjo
 * @version 1.0
 */
public interface IMembreDAO {

    boolean ajouter(Membre membre);
    boolean modifier(Membre membre);
    boolean supprimer(int id);
    Membre trouverParId(int id);
    List<Membre> obtenirTous();
    List<Membre> rechercherParNom(String nom);
    Membre trouverParEmail(String email);
    List<Membre> obtenirMembresActifs();
}
