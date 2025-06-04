package com.example.missionentreprise.dtos;

import lombok.*;

@Data
@NoArgsConstructor
@AllArgsConstructor
public class EntraineurResponseDTO {
    private Long id;
    private String nom;
    private String prenom;
    private String email;
    private String specialite;
    private String certification;
    private String club;
}
