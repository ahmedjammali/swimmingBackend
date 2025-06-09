package com.example.missionentreprise.Services;

import com.example.missionentreprise.dtos.EntraineurRequestDTO;
import com.example.missionentreprise.dtos.EntraineurResponseDTO;

import java.util.List;

public interface IEntraineurService {
    EntraineurResponseDTO addEntraineur(EntraineurRequestDTO dto);
    EntraineurResponseDTO updateEntraineur(Long id, EntraineurRequestDTO dto);
    void deleteEntraineur(Long id);
    EntraineurResponseDTO getEntraineur(Long id);
    List<EntraineurResponseDTO> getAllEntraineurs();
    public long countCoaches();
}
