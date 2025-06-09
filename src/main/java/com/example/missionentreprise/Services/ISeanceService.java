package com.example.missionentreprise.Services;

import com.example.missionentreprise.dtos.AttendanceRequestDTO;
import com.example.missionentreprise.dtos.AttendanceResponseDTO;
import com.example.missionentreprise.dtos.SeanceRequestDTO;
import com.example.missionentreprise.dtos.SeanceResponseDTO;
import com.example.missionentreprise.entities.Attendance;
import com.example.missionentreprise.entities.Seance;

import java.util.List;
import java.util.Optional;

public interface ISeanceService {
    List<SeanceResponseDTO> getAllSeances();
    Optional<SeanceResponseDTO> getSeanceById(Long id);
    SeanceResponseDTO createSeance(SeanceRequestDTO seance);
    SeanceResponseDTO updateSeance(Long id, SeanceRequestDTO dto);


    void deleteSeance(Long id);
    List<SeanceResponseDTO> getCancelledSeances();

    List<AttendanceResponseDTO> getAttendanceForSeanceDTO(Long seanceId);

    // Dans ISeanceService
    void saveAttendanceForSeance(Long seanceId, List<AttendanceRequestDTO> attendanceDTOs);
    public long countSessions() ;


    }

