package com.example.missionentreprise.entities;

import com.example.missionentreprise.entities.Utilisateur;
import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Entity
@Data
@NoArgsConstructor
@AllArgsConstructor
public class Entraineur extends Utilisateur {

    private String specialite;
    private String certification;
    private String club;
}