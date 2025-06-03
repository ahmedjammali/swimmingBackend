package com.example.missionentreprise.entities;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.Entity;
import jakarta.persistence.OneToMany;
import lombok.*;

import java.util.List;

@Entity
@Getter
@Setter
@NoArgsConstructor
@AllArgsConstructor
public class Entraineur extends Utilisateur {

    private String specialite;
    private String certification;
    private String club;

    @OneToMany(mappedBy = "entraineur")
    @JsonManagedReference
    private List<Seance> seances;
}
