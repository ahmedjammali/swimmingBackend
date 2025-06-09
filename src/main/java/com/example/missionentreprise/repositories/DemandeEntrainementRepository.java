package com.example.missionentreprise.repositories;

import com.example.missionentreprise.entities.DemandeEntrainement;
import com.example.missionentreprise.entities.StatutDemande;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface DemandeEntrainementRepository extends JpaRepository<DemandeEntrainement, Long> {
    Optional<DemandeEntrainement> findByEmail(String email);
    Optional<DemandeEntrainement> findFirstByEmailOrderByDateDemandeDesc(String email);
    List<DemandeEntrainement> findByStatut(StatutDemande statut);
}