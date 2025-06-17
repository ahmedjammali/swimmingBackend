package com.example.missionentreprise.Services;

import com.example.missionentreprise.dtos.*;
import com.example.missionentreprise.entities.*;
import com.example.missionentreprise.repositories.*;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.stream.Collectors;

@Service
public class SeanceServiceImp implements ISeanceService {

    @Autowired
    private SeanceRepository seanceRepository;

    @Autowired
    private EntraineurRepository entraineurRepository;

    @Autowired
    private BassinRepository bassinRepository;

    @Autowired
    private GroupeRepository groupeRepository;


    @Autowired
    private NageurRepository nageurRepository;
    @Autowired
    private AttendanceRepository attendanceRepository;
    private SeanceResponseDTO toResponseDTO(Seance seance) {
        SeanceResponseDTO dto = new SeanceResponseDTO();
        dto.setId(seance.getId());
        dto.setTitre(seance.getTitre());
        dto.setDateDebut(seance.getDateDebut());
        dto.setDateFin(seance.getDateFin());
        dto.setDescription(seance.getDescription());
        dto.setCapaciteMax(seance.getCapaciteMax());
        dto.setEstAnnulee(seance.isEstAnnulee());
        dto.setClub(seance.getClub());

        if (seance.getEntraineur() != null) {
            EntraineurResponseDTO entraineurDTO = new EntraineurResponseDTO();
            entraineurDTO.setId(seance.getEntraineur().getId());
            entraineurDTO.setNom(seance.getEntraineur().getNom());
            entraineurDTO.setSpecialite(seance.getEntraineur().getSpecialite());
            dto.setEntraineur(entraineurDTO);
        }

        if (seance.getBassin() != null) {
            Bassin bassinDTO = new Bassin();
            bassinDTO.setId(seance.getBassin().getId());
            bassinDTO.setNom(seance.getBassin().getNom());
            dto.setBassin(bassinDTO);
        }

        if (seance.getGroupe() != null) {
            GroupeResponseDTO groupeDTO = new GroupeResponseDTO();
            groupeDTO.setId(seance.getGroupe().getId());
            groupeDTO.setNom(seance.getGroupe().getNom());
            dto.setGroupe(groupeDTO);
        }

        return dto;
    }


    private Seance fromRequestDTO(SeanceRequestDTO dto) {
        Seance seance = new Seance();
        seance.setTitre(dto.getTitre());
        seance.setDateDebut(dto.getDateDebut());
        seance.setDateFin(dto.getDateFin());
        seance.setDescription(dto.getDescription());
        seance.setCapaciteMax(dto.getCapaciteMax());
        seance.setEstAnnulee(dto.isEstAnnulee());
        seance.setClub(dto.getClub());

        if (dto.getEntraineurId() != null) {
            Entraineur entraineur = entraineurRepository.findById(dto.getEntraineurId())
                    .orElseThrow(() -> new RuntimeException("Entraîneur non trouvé avec ID: " + dto.getEntraineurId()));
            seance.setEntraineur(entraineur);
        }

        if (dto.getBassinId() != null) {
            Bassin bassin = bassinRepository.findById(dto.getBassinId())
                    .orElseThrow(() -> new RuntimeException("Bassin non trouvé avec ID: " + dto.getBassinId()));
            seance.setBassin(bassin);
        }

        if (dto.getGroupeId() != null) {
            Groupe groupe = groupeRepository.findById(dto.getGroupeId())
                    .orElseThrow(() -> new RuntimeException("Groupe non trouvé avec ID: " + dto.getGroupeId()));
            seance.setGroupe(groupe);
        }
        return seance;
    }

    @Override
    public List<SeanceResponseDTO> getAllSeances() {
        return seanceRepository.findAll().stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }

    @Override
    public Optional<SeanceResponseDTO> getSeanceById(Long id) {
        return seanceRepository.findById(id).map(this::toResponseDTO);
    }

    @Override
    public SeanceResponseDTO createSeance(SeanceRequestDTO dto) {
        Seance seance = fromRequestDTO(dto);
        Seance saved = seanceRepository.save(seance);
        return toResponseDTO(saved);
    }

    @Override
    public SeanceResponseDTO updateSeance(Long id, SeanceRequestDTO dto) {
        return seanceRepository.findById(id).map(existing -> {
            existing.setTitre(dto.getTitre());
            existing.setDateDebut(dto.getDateDebut());
            existing.setDateFin(dto.getDateFin());
            existing.setDescription(dto.getDescription());
            existing.setCapaciteMax(dto.getCapaciteMax());
            existing.setEstAnnulee(dto.isEstAnnulee());
            existing.setClub(dto.getClub());

            if (dto.getEntraineurId() != null) {
                Entraineur entraineur = entraineurRepository.findById(dto.getEntraineurId())
                        .orElseThrow(() -> new RuntimeException("Entraîneur non trouvé avec ID: " + dto.getEntraineurId()));
                existing.setEntraineur(entraineur);
            }

            if (dto.getBassinId() != null) {
                Bassin bassin = bassinRepository.findById(dto.getBassinId())
                        .orElseThrow(() -> new RuntimeException("Bassin non trouvé avec ID: " + dto.getBassinId()));
                existing.setBassin(bassin);
            }

            if (dto.getGroupeId() != null) {
                Groupe groupe = groupeRepository.findById(dto.getGroupeId())
                        .orElseThrow(() -> new RuntimeException("Groupe non trouvé avec ID: " + dto.getGroupeId()));
                existing.setGroupe(groupe);
            }

            Seance updated = seanceRepository.save(existing);
            return toResponseDTO(updated);
        }).orElse(null);
    }

    @Override
    public void deleteSeance(Long id) {
        seanceRepository.deleteById(id);
    }

    @Override
    public List<SeanceResponseDTO> getCancelledSeances() {
        return seanceRepository.findByEstAnnuleeTrue()
                .stream()
                .map(this::toResponseDTO)
                .collect(Collectors.toList());
    }
    @Override
    public List<AttendanceResponseDTO> getAttendanceForSeanceDTO(Long seanceId) {
        Seance seance = seanceRepository.findById(seanceId)
                .orElseThrow(() -> new RuntimeException("Séance non trouvée"));

        Groupe groupe = seance.getGroupe();
        List<Nageur> nageursDuGroupe = groupe.getNageurs();

        List<Attendance> presencesSeance = attendanceRepository.findBySeanceId(seanceId);

        List<Attendance> filteredAttendances = presencesSeance.stream()
                .filter(a -> nageursDuGroupe.stream()
                        .anyMatch(n -> n.getId().equals(a.getNageur().getId())))
                .collect(Collectors.toList());

        return filteredAttendances.stream()
                .map(a -> new AttendanceResponseDTO(
                        a.getId(),
                        a.getNageur().getId(),
                        a.getSeance().getId(),
                        a.getIsPresent()))
                .collect(Collectors.toList());
    }

    @Override
    @Transactional
    public void saveAttendanceForSeance(Long seanceId, List<AttendanceRequestDTO> attendanceDTOs) {
        Seance seance = seanceRepository.findById(seanceId)
                .orElseThrow(() -> new RuntimeException("Séance introuvable avec id: " + seanceId));

        attendanceRepository.deleteBySeance(seance);

        List<Attendance> attendances = attendanceDTOs.stream()
                .map(dto -> {
                    Attendance att = new Attendance();
                    Nageur nageur = nageurRepository.findById(dto.getNageurId())
                            .orElseThrow(() -> new RuntimeException("Nageur introuvable avec id: " + dto.getNageurId()));
                    att.setNageur(nageur);
                    att.setIsPresent(dto.getIsPresent());
                    att.setSeance(seance);
                    return att;
                }).collect(Collectors.toList());

        attendanceRepository.saveAll(attendances);
    }
    @Override
    public long countSessions() {
        return seanceRepository.count();
    }

}