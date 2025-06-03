package com.example.missionentreprise.controllers;

import com.example.missionentreprise.Services.IGroupeService;
import com.example.missionentreprise.entities.Groupe;
import com.example.missionentreprise.entities.Nageur;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/groupes")
public class GroupeController {

    private final IGroupeService groupeService;

    public GroupeController(IGroupeService groupeService) {
        this.groupeService = groupeService;
    }

    // Récupérer tous les groupes
    @GetMapping
    public List<Groupe> getAllGroupes() {
        return groupeService.getAllGroupes();
    }

    // Récupérer un groupe par ID
    @GetMapping("/{id}")
    public ResponseEntity<Groupe> getGroupeById(@PathVariable Long id) {
        Groupe groupe = groupeService.getGroupeById(id);
        if (groupe != null) {
            return ResponseEntity.ok(groupe);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Créer un nouveau groupe
    @PostMapping
    public Groupe createGroupe(@RequestBody Groupe groupe) {
        return groupeService.createGroupe(groupe);
    }

    // Mettre à jour un groupe existant
    @PutMapping("/{id}")
    public ResponseEntity<Groupe> updateGroupe(@PathVariable Long id, @RequestBody Groupe groupe) {
        Groupe updated = groupeService.updateGroupe(id, groupe);
        if (updated != null) {
            return ResponseEntity.ok(updated);
        } else {
            return ResponseEntity.notFound().build();
        }
    }

    // Supprimer un groupe
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteGroupe(@PathVariable Long id) {
        groupeService.deleteGroupe(id);
        return ResponseEntity.noContent().build();
    }

    // Ajouter des nageurs à un groupe
    @PostMapping("/{id}/nageurs")
    public ResponseEntity<Groupe> ajouterNageursAuGroupe(@PathVariable Long id, @RequestBody List<Nageur> nageurs) {
        try {
            Groupe groupe = groupeService.ajouterNageursAuGroupe(id, nageurs);
            return ResponseEntity.ok(groupe);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(null);
        } catch (RuntimeException e) {
            return ResponseEntity.notFound().build();
        }
    }
    @GetMapping("/by-club/{club}")
    public List<Groupe> getGroupesByClub(@PathVariable String club) {
        return groupeService.getGroupesByClub(club);
    }
}