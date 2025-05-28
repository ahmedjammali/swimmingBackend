package com.example.missionentreprise.controllers;

import com.example.missionentreprise.Services.ISeanceService;
import com.example.missionentreprise.entities.Seance;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/seances")
public class SeanceController {

    @Autowired
    private ISeanceService seanceService;

    // GET: Toutes les séances
    @GetMapping
    public List<Seance> getAllSeances() {
        return seanceService.getAllSeances();
    }

    // GET: Une séance par ID
    @GetMapping("/{id}")
    public ResponseEntity<Seance> getSeanceById(@PathVariable Long id) {
        return seanceService.getSeanceById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    // POST: Créer une séance
    @PostMapping
    public ResponseEntity<Seance> createSeance(@RequestBody Seance seance) {
        try {
            Seance created = seanceService.createSeance(seance);
            return ResponseEntity.ok(created);
        } catch (RuntimeException e) {
            return ResponseEntity.badRequest().body(null);
        }
    }

    // PUT: Modifier une séance
    @PutMapping("/{id}")
    public ResponseEntity<Seance> updateSeance(@PathVariable Long id, @RequestBody Seance seance) {
        Seance updated = seanceService.updateSeance(id, seance);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // DELETE: Supprimer une séance
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteSeance(@PathVariable Long id) {
        seanceService.deleteSeance(id);
        return ResponseEntity.noContent().build();
    }
    @GetMapping("/cancelled")
    public List<Seance> getCancelledSeances() {
        return seanceService.getCancelledSeances();
    }
}
