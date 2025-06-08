package com.example.missionentreprise.entities;

import com.fasterxml.jackson.annotation.JsonManagedReference;
import jakarta.persistence.Entity;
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
    private String certification;

    @OneToMany(mappedBy = "entraineur")
    @JsonManagedReference
    private List<Seance> seances;
}
