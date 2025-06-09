package com.example.missionentreprise.controllers;

import com.example.missionentreprise.entities.DemandeEntrainement;
import com.example.missionentreprise.entities.StatutDemande;
import com.example.missionentreprise.Services.DemandeEntrainementService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/demandes")
public class DemandeEntrainementController {

    @Autowired
    private DemandeEntrainementService demandeEntrainementService;

    @GetMapping
    public ResponseEntity<List<DemandeEntrainement>> getAllDemandes() {
        List<DemandeEntrainement> demandes = demandeEntrainementService.getAllDemandes();
        return ResponseEntity.ok(demandes);
    }

    @GetMapping("/{id}")
    public ResponseEntity<?> getDemandeById(@PathVariable Long id) {
        return demandeEntrainementService.getDemandeById(id)
                .map(ResponseEntity::ok)
                .orElse(ResponseEntity.notFound().build());
    }

    @DeleteMapping("/{id}")
    public ResponseEntity<?> deleteDemande(@PathVariable Long id) {
        try {
            demandeEntrainementService.deleteDemande(id);
            return ResponseEntity.ok(Map.of("message", "Demande supprimée avec succès"));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/{id}/accepter")
    public ResponseEntity<?> accepterDemande(@PathVariable Long id) {
        try {
            demandeEntrainementService.accepterDemande(id);
            return ResponseEntity.ok(Map.of("message", "Demande acceptée avec succès"));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Une erreur est survenue lors de l'acceptation de la demande"));
        }
    }

    @PostMapping("/{id}/refuser")
    public ResponseEntity<?> refuserDemande(@PathVariable Long id) {
        try {
            demandeEntrainementService.refuserDemande(id);
            return ResponseEntity.ok(Map.of("message", "Demande refusée avec succès"));
        } catch (IllegalStateException e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        } catch (Exception e) {
            return ResponseEntity.internalServerError().body(Map.of("error", "Une erreur est survenue lors du refus de la demande"));
        }
    }

    @GetMapping("/statut/{statut}")
    public ResponseEntity<List<DemandeEntrainement>> getDemandesByStatut(@PathVariable StatutDemande statut) {
        List<DemandeEntrainement> demandes = demandeEntrainementService.getDemandesByStatut(statut);
        return ResponseEntity.ok(demandes);
    }
}
