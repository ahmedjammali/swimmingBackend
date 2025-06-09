package com.example.missionentreprise.entities;

import jakarta.persistence.*;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDateTime;
import java.util.Calendar;
import java.util.Date;

@Entity
@Data
@AllArgsConstructor

@Table(
        uniqueConstraints = @UniqueConstraint(columnNames = {"token"})
)
public class VerificationToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String token;

    // Ajout du champ code
    private String code;

    @ManyToOne
    @JoinColumn(name = "utilisateur_id")
    private Utilisateur utilisateur;

    private String type;
    private boolean used = false;
    private Date expiryDate;

    // Constructeur par défaut
    public VerificationToken() {
        this.expiryDate = calculateExpiryDate(24); // 24 heures par défaut
    }

    // Constructeur mis à jour pour inclure le code
    public VerificationToken(String token, Utilisateur utilisateur, String type, String code) {
        this.token = token;
        this.utilisateur = utilisateur;
        this.type = type;
        this.code = code;
        this.expiryDate = calculateExpiryDate(24);
    }

    // Constructeur existant pour la compatibilité
    public VerificationToken(String token, Utilisateur utilisateur, String type) {
        this(token, utilisateur, type, null);
    }


    public String getCode() {
        return code;
    }

    public void setCode(String code) {
        this.code = code;
    }



    // Méthode pour vérifier si le token est expiré
    public boolean isExpired() {
        return new Date().after(this.expiryDate);
    }

    private Date calculateExpiryDate(int expiryTimeInHours) {
        Calendar cal = Calendar.getInstance();
        cal.add(Calendar.HOUR, expiryTimeInHours);
        return cal.getTime();
    }
}