package com.example.missionentreprise.entities;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Groupe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    @Enumerated(EnumType.STRING)
    private Niveau niveau;

    private int capaciteMax;
    private String club;

    @OneToMany(mappedBy = "groupe")
    @JsonManagedReference
    private List<Nageur> nageurs;

    @OneToMany(mappedBy = "groupe")
    @JsonManagedReference
    private List<Seance> seances;
}
