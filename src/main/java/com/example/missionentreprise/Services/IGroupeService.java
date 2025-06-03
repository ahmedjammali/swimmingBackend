package com.example.missionentreprise.Services;

import com.example.missionentreprise.entities.Groupe;
import com.example.missionentreprise.entities.Nageur;

import java.util.List;

public interface IGroupeService {
    Groupe createGroupe(Groupe groupe);
    Groupe updateGroupe(Long id, Groupe groupe);
    void deleteGroupe(Long id);
    Groupe getGroupeById(Long id);
    List<Groupe> getAllGroupes();
    Groupe ajouterNageursAuGroupe(Long groupeId, List<Nageur> nageurs);
    List<Groupe> getGroupesByClub(String club);

}

