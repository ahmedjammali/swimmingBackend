package com.example.missionentreprise.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor
public class CompetitionEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title; // e.g., "50 m NAGE LIBRE Dames Classement"

    @ElementCollection
    private List<String> series; // e.g., ["Séries"]

    @OneToMany(mappedBy = "competitionEvent", cascade = CascadeType.ALL)
    private List<AthleteResult> results; // List of results (linked)



}
