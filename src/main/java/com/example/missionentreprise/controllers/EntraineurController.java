package com.example.missionentreprise.controllers;

import com.example.missionentreprise.Services.IEntraineurService;
import com.example.missionentreprise.entities.Entraineur;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/entraineurs")
public class EntraineurController {

    @Autowired
    private IEntraineurService entraineurService;

    // CREATE - Ajouter un nouvel entraîneur
    @PostMapping
    public ResponseEntity<Entraineur> addEntraineur(@ModelAttribute Entraineur entraineur) {
        try {
            Entraineur savedEntraineur = entraineurService.addEntraineur(entraineur);
            return new ResponseEntity<>(savedEntraineur, HttpStatus.CREATED);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // READ - Récupérer tous les entraîneurs
    @GetMapping
    public ResponseEntity<List<Entraineur>> getAllEntraineurs() {
        try {
            List<Entraineur> entraineurs = entraineurService.getAllEntraineurs();
            if (entraineurs.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(entraineurs, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // READ - Récupérer un entraîneur par ID
    @GetMapping("/{id}")
    public ResponseEntity<Entraineur> getEntraineurById(@PathVariable Long id) {
        try {
            Entraineur entraineur = entraineurService.getEntraineurById(id);
            if (entraineur != null) {
                return new ResponseEntity<>(entraineur, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // UPDATE - Mettre à jour un entraîneur
    @PutMapping("/{id}")
    public ResponseEntity<Entraineur> updateEntraineur(@PathVariable Long id, @ModelAttribute Entraineur entraineur)
{
        try {
            Entraineur updatedEntraineur = entraineurService.updateEntraineur(id, entraineur);
            if (updatedEntraineur != null) {
                return new ResponseEntity<>(updatedEntraineur, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // DELETE - Supprimer un entraîneur
    @DeleteMapping("/{id}")
    public ResponseEntity<HttpStatus> deleteEntraineur(@PathVariable Long id) {
        try {
            Entraineur entraineur = entraineurService.getEntraineurById(id);
            if (entraineur != null) {
                entraineurService.deleteEntraineur(id);
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // RECHERCHES SPÉCIALISÉES

    // Rechercher par spécialité
    @GetMapping("/specialite/{specialite}")
    public ResponseEntity<List<Entraineur>> getEntraineursBySpecialite(@PathVariable String specialite) {
        try {
            List<Entraineur> entraineurs = entraineurService.getEntraineursBySpecialite(specialite);
            if (entraineurs.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(entraineurs, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Rechercher par club
    @GetMapping("/club/{club}")
    public ResponseEntity<List<Entraineur>> getEntraineursByClub(@PathVariable String club) {
        try {
            List<Entraineur> entraineurs = entraineurService.getEntraineursByClub(club);
            if (entraineurs.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(entraineurs, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Rechercher par email
    @GetMapping("/email/{email}")
    public ResponseEntity<Entraineur> getEntraineurByEmail(@PathVariable String email) {
        try {
            Entraineur entraineur = entraineurService.getEntraineurByEmail(email);
            if (entraineur != null) {
                return new ResponseEntity<>(entraineur, HttpStatus.OK);
            } else {
                return new ResponseEntity<>(HttpStatus.NOT_FOUND);
            }
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }

    // Recherche avec paramètres de requête (Query Parameters)
    @GetMapping("/search")
    public ResponseEntity<List<Entraineur>> searchEntraineurs(
            @RequestParam(required = false) String specialite,
            @RequestParam(required = false) String club) {
        try {
            List<Entraineur> entraineurs;

            if (specialite != null && club != null) {
                // Si les deux paramètres sont fournis, on peut utiliser une méthode combinée
                // (à ajouter dans le service si nécessaire)
                entraineurs = entraineurService.getAllEntraineurs().stream()
                        .filter(e -> e.getSpecialite().equalsIgnoreCase(specialite) &&
                                e.getClub().equalsIgnoreCase(club))
                        .toList();
            } else if (specialite != null) {
                entraineurs = entraineurService.getEntraineursBySpecialite(specialite);
            } else if (club != null) {
                entraineurs = entraineurService.getEntraineursByClub(club);
            } else {
                entraineurs = entraineurService.getAllEntraineurs();
            }

            if (entraineurs.isEmpty()) {
                return new ResponseEntity<>(HttpStatus.NO_CONTENT);
            }
            return new ResponseEntity<>(entraineurs, HttpStatus.OK);
        } catch (Exception e) {
            return new ResponseEntity<>(null, HttpStatus.INTERNAL_SERVER_ERROR);
        }
    }
}