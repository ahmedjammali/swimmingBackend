package com.example.missionentreprise.dtos;

import lombok.*;

import java.util.Date;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntraineurResponseDTO {
    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private Date dateNaissance;
    private String telephone;
    private String specialite;
    private String certification;
    private String club;
}
