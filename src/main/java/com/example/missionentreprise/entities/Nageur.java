package com.example.missionentreprise.entities;

import com.fasterxml.jackson.annotation.JsonBackReference;
import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.Date;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Nageur extends Utilisateur {

    @Enumerated(EnumType.STRING)
    private Niveau niveau;

    private String licence;

    @ManyToOne
    @JoinColumn(name = "groupe_id")
    @JsonBackReference
    private Groupe groupe;

    // Nouvelle relation avec la table Licences
    @OneToOne
    @JoinColumn(name = "licence_id")
    private Licences licenceEntity;
}
