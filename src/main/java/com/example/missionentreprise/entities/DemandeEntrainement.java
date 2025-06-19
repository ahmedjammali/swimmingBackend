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

    // Modification : certification devient une pièce jointe
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String certification; // Stockage en base64 du fichier de certification

    private String club = "EST";

    // Nouveau champ : CV en pièce jointe
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String cv; // Stockage en base64 du CV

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
