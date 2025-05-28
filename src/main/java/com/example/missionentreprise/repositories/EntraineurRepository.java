package com.example.missionentreprise.repositories;

import com.example.missionentreprise.entities.Entraineur;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface EntraineurRepository extends JpaRepository<Entraineur, Long> {

    // Méthodes de recherche par spécialité
    List<Entraineur> findBySpecialite(String specialite);

    // Méthodes de recherche par club
    List<Entraineur> findByClub(String club);

    // Méthode de recherche par email (héritée de Utilisateur)
    Entraineur findByEmail(String email);

    // Méthodes de recherche combinées
    List<Entraineur> findBySpecialiteAndClub(String specialite, String club);

    // Recherche par nom et prénom (héritées de Utilisateur)
    List<Entraineur> findByNomContainingIgnoreCase(String nom);
    List<Entraineur> findByPrenomContainingIgnoreCase(String prenom);
    List<Entraineur> findByNomAndPrenom(String nom, String prenom);
}