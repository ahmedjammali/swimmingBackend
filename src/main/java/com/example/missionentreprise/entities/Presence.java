package com.example.missionentreprise.entities;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Presence {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private Date datePresence;
    private boolean estPresent;
    private String commentaire;

    @ManyToOne
    private Seance seance;

    @ManyToOne
    private Nageur nageur;
}
