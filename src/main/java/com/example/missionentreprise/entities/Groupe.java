package com.example.missionentreprise.entities;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.util.ArrayList;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
@Table(name = "groupe")
public class Groupe {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String nom;

    @Enumerated(EnumType.STRING)
    private Niveau niveau;

    private int capaciteMax;

    private String club;

    @OneToMany(mappedBy = "groupe", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JsonManagedReference(value = "groupe-nageur")
    private List<Nageur> nageurs = new ArrayList<>();

    @OneToMany(mappedBy = "groupe", fetch = FetchType.LAZY, cascade = CascadeType.ALL)
    @JsonManagedReference(value = "groupe-seance")
    private List<Seance> seances = new ArrayList<>();
}
