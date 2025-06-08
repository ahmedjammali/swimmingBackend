package com.example.missionentreprise.dtos;

import com.example.missionentreprise.entities.Bassin;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SeanceResponseDTO {
    private Long id;
    private String titre;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;
    private String description;
    private int capaciteMax;
    private boolean estAnnulee;
    private String club;
    private EntraineurResponseDTO entraineur;
    private Bassin bassin;
    private GroupeResponseDTO groupe;
}