package com.example.missionentreprise.dtos;

import lombok.*;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntraineurRequestDTO {
    private String nom;
    private String prenom;
    private String email;
    private String motDePasse;
    private String specialite;
    private String certification;
    private String club;
    private Date dateNaissance;
    private String telephone;
}
