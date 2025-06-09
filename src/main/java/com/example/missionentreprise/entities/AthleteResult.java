package com.example.missionentreprise.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@AllArgsConstructor
@NoArgsConstructor

public class AthleteResult {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String seriesName; // e.g., "Séries"

    private String place; // 1., 2., etc.
    private String fullName; // "SLITI Tayssir"
    private String nation;   // "TUN"
    private String birthYear; // "2004"
    private String club;     // "EST"
    private String time;     // "27.53"
    private String points;   // "1209"
    private String splitTime; // Temps de passage (can be empty)

    @ManyToOne
    @JoinColumn(name = "competition_event_id")
    private CompetitionEvent competitionEvent;
}
