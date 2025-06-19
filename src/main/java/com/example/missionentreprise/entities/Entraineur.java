package com.example.missionentreprise.entities;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.Column;
import jakarta.persistence.Entity;
import jakarta.persistence.Lob;
import jakarta.persistence.OneToMany;
import lombok.*;

import java.util.Date;
import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Entraineur extends Utilisateur {

    private String specialite;

    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String certification; // Stockage en base64 du fichier de certification

    // Nouveau champ : CV
    @Lob
    @Column(columnDefinition = "LONGTEXT")
    private String cv; // Stockage en base64 du CV

    @OneToMany(mappedBy = "entraineur")
    @JsonManagedReference
    private List<Seance> seances;
}
