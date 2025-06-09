package com.example.missionentreprise.dtos;

import com.example.missionentreprise.entities.Bassin;
import com.fasterxml.jackson.annotation.JsonFormat;
import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SeanceResponseDTO {
    private Long id;
    private String titre;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")

    private LocalDateTime dateDebut;
    @JsonFormat(pattern = "yyyy-MM-dd HH:mm:ss")

    private LocalDateTime dateFin;
    private String description;
    private int capaciteMax;
    private boolean estAnnulee;
    private String club;
    private EntraineurResponseDTO entraineur;
    private Bassin bassin;
    private GroupeResponseDTO groupe;
}