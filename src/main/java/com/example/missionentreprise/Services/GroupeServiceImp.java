package com.example.missionentreprise.Services;

import com.example.missionentreprise.dtos.GroupeRequestDTO;
import com.example.missionentreprise.dtos.GroupeResponseDTO;
import com.example.missionentreprise.dtos.NageurDTO;
import com.example.missionentreprise.entities.Groupe;
import com.example.missionentreprise.entities.Nageur;
import com.example.missionentreprise.repositories.GroupeRepository;
import com.example.missionentreprise.repositories.NageurRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.*;
import java.util.stream.Collectors;

@Service
@Transactional
public class GroupeServiceImp implements IGroupeService {

    private final GroupeRepository groupeRepository;
    private final NageurRepository nageurRepository;

    public GroupeServiceImp(GroupeRepository groupeRepository, NageurRepository nageurRepository) {
        this.groupeRepository = groupeRepository;
        this.nageurRepository = nageurRepository;
    }

    @Override
    public GroupeResponseDTO addGroupe(GroupeRequestDTO dto) {
        Groupe groupe = new Groupe();
        groupe.setNom(dto.getNom());
        groupe.setNiveau(dto.getNiveau());
        groupe.setCapaciteMax(dto.getCapaciteMax());
        groupe.setClub(dto.getClub());

        if (dto.getNageursIds() != null) {
            List<Nageur> nageurs = nageurRepository.findAllById(dto.getNageursIds());
            groupe.setNageurs(nageurs);
            nageurs.forEach(n -> n.setGroupe(groupe)); // liaison bidirectionnelle
        }

        Groupe saved = groupeRepository.save(groupe);
        return toDTO(saved);
    }

    @Override
    public GroupeResponseDTO getGroupeById(Long id) {
        Groupe groupe = groupeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Groupe non trouvé"));
        return toDTO(groupe);
    }

    @Override
    public List<GroupeResponseDTO> getAllGroupes() {
        return groupeRepository.findAll().stream()
                .map(this::toDTO)
                .collect(Collectors.toList());
    }

    @Override
    public GroupeResponseDTO updateGroupe(Long id, GroupeRequestDTO dto) {
        Groupe groupe = groupeRepository.findById(id)
                .orElseThrow(() -> new NoSuchElementException("Groupe non trouvé"));

        groupe.setNom(dto.getNom());
        groupe.setNiveau(dto.getNiveau());
        groupe.setCapaciteMax(dto.getCapaciteMax());
        groupe.setClub(dto.getClub());

        if (dto.getNageursIds() != null) {
            List<Nageur> nageurs = nageurRepository.findAllById(dto.getNageursIds());
            groupe.setNageurs(nageurs);
            nageurs.forEach(n -> n.setGroupe(groupe));
        }

        Groupe updated = groupeRepository.save(groupe);
        return toDTO(updated);
    }

    @Override
    public void deleteGroupe(Long id) {
        groupeRepository.deleteById(id);
    }

    private GroupeResponseDTO toDTO(Groupe groupe) {
        return new GroupeResponseDTO(
                groupe.getId(),
                groupe.getNom(),
                groupe.getNiveau(),
                groupe.getCapaciteMax(),
                groupe.getClub(),
                groupe.getNageurs().stream().map(n -> new NageurDTO(
                        n.getId(), n.getNom(), n.getPrenom(), n.getEmail(), n.getTelephone(),
                        n.getNiveau(), n.getDateNaissance(), n.getClub(), n.getSexe(),
                        n.getLicence(), groupe.getId(), groupe.getNom()
                )).collect(Collectors.toList())
        );
    }
}
