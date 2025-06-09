package com.example.missionentreprise.controllers;

import com.example.missionentreprise.Services.IEntraineurService;
import com.example.missionentreprise.dtos.EntraineurRequestDTO;
import com.example.missionentreprise.dtos.EntraineurResponseDTO;
import lombok.RequiredArgsConstructor;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/entraineurs")
@RequiredArgsConstructor
public class EntraineurController {

    private final IEntraineurService entraineurService;

    @PostMapping
    public ResponseEntity<EntraineurResponseDTO> create(@RequestBody EntraineurRequestDTO dto) {
        return ResponseEntity.ok(entraineurService.addEntraineur(dto));
    }

    @PutMapping("/{id}")
    public ResponseEntity<EntraineurResponseDTO> update(@PathVariable Long id, @RequestBody EntraineurRequestDTO dto) {
        return ResponseEntity.ok(entraineurService.updateEntraineur(id, dto));
    }

    @GetMapping("/{id}")
    public ResponseEntity<EntraineurResponseDTO> get(@PathVariable Long id) {
        return ResponseEntity.ok(entraineurService.getEntraineur(id));
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable Long id) {
        entraineurService.deleteEntraineur(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping
    public ResponseEntity<List<EntraineurResponseDTO>> getAll() {
        return ResponseEntity.ok(entraineurService.getAllEntraineurs());
    }
    @GetMapping("/count")
    public long getEntraineurCount() {
        return entraineurService.countCoaches();
    }
}
