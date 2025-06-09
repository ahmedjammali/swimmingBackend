package com.example.missionentreprise.Services;

import com.example.missionentreprise.dtos.NageurDTO;
import com.example.missionentreprise.dtos.NageurRequest;
import com.example.missionentreprise.entities.Groupe;
import com.example.missionentreprise.entities.Nageur;

import com.example.missionentreprise.exceptions.ResourceNotFoundException;
import com.example.missionentreprise.repositories.GroupeRepository;
import com.example.missionentreprise.repositories.NageurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.List;
import java.util.stream.Collectors;

@Service
public class NageurServiceImpl implements NageurService {

    private final NageurRepository nageurRepository;
    private final GroupeRepository groupeRepository;

    @Autowired
    public NageurServiceImpl(NageurRepository nageurRepository, GroupeRepository groupeRepository) {
        this.nageurRepository = nageurRepository;
        this.groupeRepository = groupeRepository;
    }

    @Override
    public List<NageurDTO> getAllNageurs() {
        return nageurRepository.findAll()
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public NageurDTO getNageurById(Long id) {
        Nageur nageur = nageurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nageur not found with id: " + id));
        return convertToDTO(nageur);
    }

    @Override
    @Transactional
    public NageurDTO createNageur(NageurRequest nageurRequest) {
        Nageur nageur = convertToEntity(nageurRequest);

        // Set groupe if specified
        if (nageurRequest.getGroupeId() != null) {
            Groupe groupe = groupeRepository.findById(nageurRequest.getGroupeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Groupe not found with id: " + nageurRequest.getGroupeId()));
            nageur.setGroupe(groupe);
        }

        Nageur savedNageur = nageurRepository.save(nageur);
        return convertToDTO(savedNageur);
    }

    @Override
    @Transactional
    public NageurDTO updateNageur(Long id, NageurRequest nageurRequest) {
        Nageur existingNageur = nageurRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Nageur not found with id: " + id));

        // Update the fields from the request
        if (nageurRequest.getNom() != null) {
            existingNageur.setNom(nageurRequest.getNom());
        }
        if (nageurRequest.getPrenom() != null) {
            existingNageur.setPrenom(nageurRequest.getPrenom());
        }
        if (nageurRequest.getEmail() != null) {
            existingNageur.setEmail(nageurRequest.getEmail());
        }
        if (nageurRequest.getMotDePasse() != null) {
            existingNageur.setMotDePasse(nageurRequest.getMotDePasse()); // Ideally should be encrypted
        }
        if (nageurRequest.getNiveau() != null) {
            existingNageur.setNiveau(nageurRequest.getNiveau());
        }
        if (nageurRequest.getDateNaissance() != null) {
            existingNageur.setDateNaissance((Date) nageurRequest.getDateNaissance());
        }
        if (nageurRequest.getClub() != null) {
            existingNageur.setClub(nageurRequest.getClub());
        }
        if (nageurRequest.getSexe() != null) {
            existingNageur.setSexe(nageurRequest.getSexe());
        }
        if (nageurRequest.getLicence() != null) {
            existingNageur.setLicence(nageurRequest.getLicence());
        }

        // Update groupe if specified
        if (nageurRequest.getGroupeId() != null) {
            Groupe groupe = groupeRepository.findById(nageurRequest.getGroupeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Groupe not found with id: " + nageurRequest.getGroupeId()));
            existingNageur.setGroupe(groupe);
        }

        Nageur updatedNageur = nageurRepository.save(existingNageur);
        return convertToDTO(updatedNageur);
    }

    @Override
    @Transactional
    public void deleteNageur(Long id) {
        if (!nageurRepository.existsById(id)) {
            throw new ResourceNotFoundException("Nageur not found with id: " + id);
        }
        nageurRepository.deleteById(id);
    }

    @Override
    public List<NageurDTO> getNageursByGroupeId(Long groupeId) {
        return nageurRepository.findByGroupeId(groupeId)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    @Override
    public List<NageurDTO> getNageursByClub(String club) {
        return nageurRepository.findByClub(club)
                .stream()
                .map(this::convertToDTO)
                .collect(Collectors.toList());
    }

    // Helper method to convert Nageur entity to NageurDTO
    private NageurDTO convertToDTO(Nageur nageur) {
        NageurDTO dto = new NageurDTO();
        dto.setId(nageur.getId());
        dto.setNom(nageur.getNom());
        dto.setPrenom(nageur.getPrenom());
        dto.setEmail(nageur.getEmail());
        dto.setNiveau(nageur.getNiveau());
        dto.setDateNaissance(nageur.getDateNaissance());
        dto.setClub(nageur.getClub());
        dto.setSexe(nageur.getSexe());
        dto.setLicence(nageur.getLicence());

        if (nageur.getGroupe() != null) {
            dto.setGroupeId(nageur.getGroupe().getId());
            dto.setGroupeNom(nageur.getGroupe().getNom());
        }

        return dto;
    }

    // Helper method to convert NageurRequest to Nageur entity
    private Nageur convertToEntity(NageurRequest request) {
        Nageur nageur = new Nageur();
        nageur.setNom(request.getNom());
        nageur.setPrenom(request.getPrenom());
        nageur.setEmail(request.getEmail());
        nageur.setMotDePasse(request.getMotDePasse()); // Using motDePasse instead of password
        nageur.setNiveau(request.getNiveau());
        nageur.setDateNaissance((Date) request.getDateNaissance());
        nageur.setClub(request.getClub());
        nageur.setSexe(request.getSexe());
        nageur.setLicence(request.getLicence());
        return nageur;
    }
    @Override
    public long countSwimmers() {
        return nageurRepository.count();}

    }