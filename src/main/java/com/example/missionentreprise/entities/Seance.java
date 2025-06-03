package com.example.missionentreprise.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;

import java.time.LocalDateTime;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Seance {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String titre;
    private LocalDateTime dateDebut;
    private LocalDateTime dateFin;
    private String description;
    private int capaciteMax;
    private boolean estAnnulee;
    private String club;

    @ManyToOne
    @JsonBackReference
    private Entraineur entraineur;

    @ManyToOne
    private Bassin bassin;

    @ManyToOne
    @JoinColumn(name = "groupe_id")
    @JsonBackReference
    private Groupe groupe;
}
