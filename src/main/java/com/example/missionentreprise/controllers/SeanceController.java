package com.example.missionentreprise.controllers;

import com.example.missionentreprise.Services.ISeanceService;
import com.example.missionentreprise.dtos.AttendanceRequestDTO;
import com.example.missionentreprise.dtos.AttendanceResponseDTO;
import com.example.missionentreprise.dtos.SeanceRequestDTO;
import com.example.missionentreprise.dtos.SeanceResponseDTO;
import com.example.missionentreprise.entities.Attendance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
@CrossOrigin(origins = "http://localhost:4200")
@RestController
@RequestMapping("/api/seances")
public class SeanceController {

    @Autowired
    private ISeanceService seanceService;

    // GET toutes les séances (réponse avec DTO)
    @GetMapping
    public ResponseEntity<List<SeanceResponseDTO>> getAllSeances() {
        List<SeanceResponseDTO> seances = seanceService.getAllSeances();
        return ResponseEntity.ok(seances);
    }

    // GET une séance par ID
    @GetMapping("/{id}")
    public ResponseEntity<SeanceResponseDTO> getSeanceById(@PathVariable Long id) {
        return seanceService.getSeanceById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST créer une séance (avec DTO de requête)
    @PostMapping
    public ResponseEntity<SeanceResponseDTO> createSeance(@RequestBody SeanceRequestDTO dto) {
        SeanceResponseDTO created = seanceService.createSeance(dto);
        return ResponseEntity.ok(created);  // corps non vide
    }

    // PUT modifier une séance
    @PutMapping("/{id}")
    public ResponseEntity<SeanceResponseDTO> updateSeance(@PathVariable Long id, @RequestBody SeanceRequestDTO dto) {
        SeanceResponseDTO updated = seanceService.updateSeance(id, dto);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // DELETE une séance
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSeance(@PathVariable Long id) {
        seanceService.deleteSeance(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/{seanceId}/attendances")
    public ResponseEntity<List<AttendanceResponseDTO>> getAttendanceForSeance(@PathVariable Long seanceId) {
        List<AttendanceResponseDTO> attendances = seanceService.getAttendanceForSeanceDTO(seanceId);
        return ResponseEntity.ok(attendances);
    }
    @PostMapping("/{seanceId}/attendances")
    public ResponseEntity<Void> saveAttendanceForSeance(@PathVariable Long seanceId,
                                                        @RequestBody List<AttendanceRequestDTO> attendanceRequestDTOs) {
        seanceService.saveAttendanceForSeance(seanceId, attendanceRequestDTOs);
        return ResponseEntity.ok().build();
    }
    @GetMapping("/count")
    public long getSeanceCount() {
        return seanceService.countSessions();
    }
}
