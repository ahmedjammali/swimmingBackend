package com.example.missionentreprise.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class DemandeEntrainement {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    // Informations personnelles
    private String nom;
    private String prenom;
    private String email;
    private String telephone;
    private String sexe;

    @Temporal(TemporalType.DATE)
    private Date dateNaissance;

    // Informations professionnelles
    private String specialite;
    private String certification;
    private String club;

    // Informations de la demande
    @Temporal(TemporalType.TIMESTAMP)
    private Date dateDemande;

    @Enumerated(EnumType.STRING)
    private StatutDemande statut = StatutDemande.EN_ATTENTE;

    private String message;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String image;
}
