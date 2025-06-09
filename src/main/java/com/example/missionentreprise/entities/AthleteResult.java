package com.example.missionentreprise.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.util.Objects;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString(exclude = {"competitionEvent", "medal"}) // Prevent toString circular reference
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

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "competition_event_id")
    @JsonBackReference("event-results") // Back reference to prevent circular serialization
    private CompetitionEvent competitionEvent;

    @OneToOne(mappedBy = "athleteResult", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference("result-medal") // Manages the forward reference to medal
    private Medal medal; // Medal won by this athlete (if any)

    // Custom equals and hashCode excluding circular references
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        AthleteResult that = (AthleteResult) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(fullName, that.fullName) &&
                Objects.equals(place, that.place) &&
                Objects.equals(seriesName, that.seriesName);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, fullName, place, seriesName);
    }
}