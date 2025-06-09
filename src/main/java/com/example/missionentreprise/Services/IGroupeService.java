package com.example.missionentreprise.Services;

import com.example.missionentreprise.dtos.GroupeRequestDTO;
import com.example.missionentreprise.dtos.GroupeResponseDTO;

import java.util.List;

public interface IGroupeService {
    GroupeResponseDTO addGroupe(GroupeRequestDTO dto);
    GroupeResponseDTO getGroupeById(Long id);
    List<GroupeResponseDTO> getAllGroupes();
    GroupeResponseDTO updateGroupe(Long id, GroupeRequestDTO dto);
    void deleteGroupe(Long id);
    GroupeResponseDTO ajouterNageursAuGroupe(Long groupeId, List<Long> nageursIds);
    public long countGroups();
}
