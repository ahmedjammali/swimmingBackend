package com.example.missionentreprise.Services;

import com.example.missionentreprise.dtos.EntraineurRequestDTO;
import com.example.missionentreprise.dtos.EntraineurResponseDTO;
import com.example.missionentreprise.entities.Entraineur;
import com.example.missionentreprise.repositories.EntraineurRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.stereotype.Service;

import java.util.List;
import java.util.stream.Collectors;

@Service
@RequiredArgsConstructor
public class EntraineurService implements IEntraineurService {

    private final EntraineurRepository entraineurRepository;

    private EntraineurResponseDTO mapToDTO(Entraineur e) {
        return new EntraineurResponseDTO(
                e.getId(),
                e.getNom(),
                e.getPrenom(),
                e.getEmail(),
                e.getDateNaissance(),
                e.getTelephone(),
                e.getSpecialite(),
                e.getCertification(),
                e.getClub()
        );
    }

    private Entraineur mapToEntity(EntraineurRequestDTO dto) {
        Entraineur e = new Entraineur();
        e.setNom(dto.getNom());
        e.setPrenom(dto.getPrenom());
        e.setEmail(dto.getEmail());
        e.setMotDePasse(dto.getMotDePasse());

        if (dto.getDateNaissance() != null) {
            e.setDateNaissance(new java.sql.Date(dto.getDateNaissance().getTime())); // conversion
        }

        e.setTelephone(dto.getTelephone());
        e.setSpecialite(dto.getSpecialite());
        e.setCertification(dto.getCertification());
        e.setClub(dto.getClub());

        return e;
    }

    @Override
    public EntraineurResponseDTO addEntraineur(EntraineurRequestDTO dto) {
        Entraineur e = mapToEntity(dto);
        return mapToDTO(entraineurRepository.save(e));
    }

    @Override
    public EntraineurResponseDTO updateEntraineur(Long id, EntraineurRequestDTO dto) {
        Entraineur e = entraineurRepository.findById(id)
                .orElseThrow(() -> new RuntimeException("Entraîneur non trouvé"));

        e.setNom(dto.getNom());
        e.setPrenom(dto.getPrenom());
        e.setEmail(dto.getEmail());
        e.setMotDePasse(dto.getMotDePasse());

        if (dto.getDateNaissance() != null) {
            e.setDateNaissance(new java.sql.Date(dto.getDateNaissance().getTime()));
        }

        e.setTelephone(dto.getTelephone());
        e.setSpecialite(dto.getSpecialite());
        e.setCertification(dto.getCertification());
        e.setClub(dto.getClub());

        return mapToDTO(entraineurRepository.save(e));
    }

    @Override
    public void deleteEntraineur(Long id) {
        if (!entraineurRepository.existsById(id)) {
            throw new RuntimeException("Entraîneur non trouvé");
        }
        entraineurRepository.deleteById(id);
    }

    @Override
    public EntraineurResponseDTO getEntraineur(Long id) {
        return entraineurRepository.findById(id)
                .map(this::mapToDTO)
                .orElseThrow(() -> new RuntimeException("Entraîneur non trouvé"));
    }

    @Override
    public List<EntraineurResponseDTO> getAllEntraineurs() {
        return entraineurRepository.findAll()
                .stream()
                .map(this::mapToDTO)
                .collect(Collectors.toList());
    }
    @Override
    public long countCoaches() {
        return entraineurRepository.count();
    }
}
