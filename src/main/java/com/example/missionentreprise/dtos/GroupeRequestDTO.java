package com.example.missionentreprise.dtos;

import com.example.missionentreprise.entities.Niveau;
import lombok.*;

import java.util.List;

@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class GroupeRequestDTO {
    private String nom;
    private Niveau niveau;
    private int capaciteMax;
    private String club;
    private List<Long> nageursIds;
}
