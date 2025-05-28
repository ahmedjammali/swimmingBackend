package com.example.missionentreprise.entities;

import com.example.missionentreprise.entities.Utilisateur;
import jakarta.persistence.Entity;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.EqualsAndHashCode;
import lombok.NoArgsConstructor;

@EqualsAndHashCode(callSuper = true)
@Entity
@Data
@NoArgsConstructor
public class Administrateur extends Utilisateur {
    // Pas d'attributs supplémentaires pour le moment
}