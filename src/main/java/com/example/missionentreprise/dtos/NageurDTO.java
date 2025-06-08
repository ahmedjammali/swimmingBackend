package com.example.missionentreprise.dtos;

import com.example.missionentreprise.entities.Niveau;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NageurDTO {
    private Long id;
    private String nom;          // Assuming these fields are in Utilisateur
    private String prenom;       // Assuming these fields are in Utilisateur
    private String email;        // Assuming these fields are in Utilisateur
    private String telephone;
    private Niveau niveau;
    private Date dateNaissance;
    private String club;
    private String sexe;
    private String licence;
    private Long groupeId;
    private String groupeNom;}    // To display the groupe name in the UI

