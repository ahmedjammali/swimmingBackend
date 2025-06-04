
package com.example.missionentreprise.dtos;

import lombok.*;

import java.time.LocalDateTime;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class SeanceRequestDTO {
    private String titre;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;
    private String description;
    private int capaciteMax;
    private boolean estAnnulee;
    private String club;
    private Long entraineurId;
    private Long bassinId;
    private Long groupeId;
}