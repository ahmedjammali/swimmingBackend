package com.example.missionentreprise.Services;

import com.example.missionentreprise.dtos.NageurDTO;
import com.example.missionentreprise.dtos.NageurRequest;
import com.example.missionentreprise.entities.Nageur;

import java.util.List;

public interface NageurService {
    List<NageurDTO> getAllNageurs();
    NageurDTO getNageurById(Long id);
    NageurDTO createNageur(NageurRequest nageurRequest);
    NageurDTO updateNageur(Long id, NageurRequest nageurRequest);
    void deleteNageur(Long id);
    List<NageurDTO> getNageursByGroupeId(Long groupeId);
    List<NageurDTO> getNageursByClub(String club);
    public long countSwimmers() ;

    }