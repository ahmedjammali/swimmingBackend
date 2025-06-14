package com.example.missionentreprise.entities;


import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.*;
import lombok.*;

import java.util.List;
import java.util.Objects;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString(exclude = "results") // Prevent toString circular reference
public class CompetitionEvent {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String title; // e.g., "50 m NAGE LIBRE Dames Classement"

    @ElementCollection
    private List<String> series; // e.g., ["Séries"]

    @OneToMany(mappedBy = "competitionEvent", cascade = CascadeType.ALL, fetch = FetchType.LAZY)
    @JsonManagedReference("event-results") // Manages the forward reference
    private List<AthleteResult> results; // List of results (linked)

    // Custom equals and hashCode to avoid circular references
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        CompetitionEvent that = (CompetitionEvent) o;
        return Objects.equals(id, that.id) &&
                Objects.equals(title, that.title);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, title);
    }

}

