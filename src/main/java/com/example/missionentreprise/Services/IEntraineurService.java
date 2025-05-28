package com.example.missionentreprise.Services;

import com.example.missionentreprise.entities.Entraineur;
import java.util.List;

public interface IEntraineurService {

    Entraineur addEntraineur(Entraineur entraineur);

    Entraineur updateEntraineur(Long id, Entraineur entraineur);

    void deleteEntraineur(Long id);

    Entraineur getEntraineurById(Long id);

    List<Entraineur> getAllEntraineurs();

    // Méthodes de recherche spécifiques
    List<Entraineur> getEntraineursBySpecialite(String specialite);

    List<Entraineur> getEntraineursByClub(String club);

    Entraineur getEntraineurByEmail(String email);
}