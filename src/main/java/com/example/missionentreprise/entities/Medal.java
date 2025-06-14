package com.example.missionentreprise.entities;


import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.*;

import java.util.Objects;

@Entity
@Getter
@Setter
@AllArgsConstructor
@NoArgsConstructor
@ToString(exclude = "athleteResult") // Prevent toString circular reference
public class Medal {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    @Enumerated(EnumType.STRING)
    private MedalType type; // GOLD, SILVER, BRONZE

    private String eventTitle; // Title of the competition event

    @OneToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "athlete_result_id")
    @JsonBackReference("result-medal") // Back reference to prevent circular serialization
    private AthleteResult athleteResult;

    public enum MedalType {
        GOLD, SILVER, BRONZE
    }

    // Custom equals and hashCode excluding circular references
    @Override
    public boolean equals(Object o) {
        if (this == o) return true;
        if (o == null || getClass() != o.getClass()) return false;
        Medal medal = (Medal) o;
        return Objects.equals(id, medal.id) &&
                type == medal.type &&
                Objects.equals(eventTitle, medal.eventTitle);
    }

    @Override
    public int hashCode() {
        return Objects.hash(id, type, eventTitle);
    }

}

