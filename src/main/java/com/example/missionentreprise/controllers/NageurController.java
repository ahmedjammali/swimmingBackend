package com.example.missionentreprise.controllers;

import com.example.missionentreprise.dtos.NageurDTO;
import com.example.missionentreprise.dtos.NageurRequest;
import com.example.missionentreprise.Services.NageurService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/nageurs")
public class NageurController {

    private final NageurService nageurService;

    @Autowired
    public NageurController(NageurService nageurService) {
        this.nageurService = nageurService;
    }

    @GetMapping
    public ResponseEntity<List<NageurDTO>> getAllNageurs() {
        List<NageurDTO> nageurs = nageurService.getAllNageurs();
        return ResponseEntity.ok(nageurs);
    }

    @GetMapping("/{id}")
    public ResponseEntity<NageurDTO> getNageurById(@PathVariable Long id) {
        NageurDTO nageur = nageurService.getNageurById(id);
        return ResponseEntity.ok(nageur);
    }

    @PostMapping()
    public ResponseEntity<NageurDTO> createNageur(@RequestBody NageurRequest nageurRequest) {
        NageurDTO createdNageur = nageurService.createNageur(nageurRequest);
        return new ResponseEntity<>(createdNageur, HttpStatus.CREATED);
    }

    @PutMapping("/{id}")
    public ResponseEntity<NageurDTO> updateNageur(@PathVariable Long id, @RequestBody NageurRequest nageurRequest) {
        NageurDTO updatedNageur = nageurService.updateNageur(id, nageurRequest);
        return ResponseEntity.ok(updatedNageur);
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<Void> deleteNageur(@PathVariable Long id) {
        nageurService.deleteNageur(id);
        return ResponseEntity.noContent().build();
    }

    @GetMapping("/groupe/{groupeId}")
    public ResponseEntity<List<NageurDTO>> getNageursByGroupeId(@PathVariable Long groupeId) {
        List<NageurDTO> nageurs = nageurService.getNageursByGroupeId(groupeId);
        return ResponseEntity.ok(nageurs);
    }

    @GetMapping("/club/{club}")
    public ResponseEntity<List<NageurDTO>> getNageursByClub(@PathVariable String club) {
        List<NageurDTO> nageurs = nageurService.getNageursByClub(club);
        return ResponseEntity.ok(nageurs);
    }
    @GetMapping("/count")
    public long getNageurCount() {
        return nageurService.countSwimmers();
    }

}