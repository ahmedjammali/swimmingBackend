package com.example.missionentreprise.dtos;

import com.example.missionentreprise.entities.Niveau;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class NageurRequest {
    private String nom;
    private String prenom;
    private String email;
    private String motDePasse;
    private Niveau niveau;
    private Date dateNaissance;
    private String club;
    private String sexe;
    private String licence;
    private Long groupeId;
}