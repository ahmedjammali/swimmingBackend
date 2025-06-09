package com.example.missionentreprise.entities;

import jakarta.persistence.*;
import lombok.Data;
import java.util.Date;

@Entity
@Data
public class DemandeVerificationToken {
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String token;
    private String code;
    private String type;
    private boolean used = false;
    private Date expiryDate;

    @ManyToOne
    @JoinColumn(name = "demande_id")
    private DemandeEntrainement demande;

    public boolean isExpired() {
        return new Date().after(this.expiryDate);
    }

    public DemandeVerificationToken() {
        this.expiryDate = calculateExpiryDate(24);
    }

    public DemandeVerificationToken(String token, DemandeEntrainement demande, String type, String code) {
        this.token = token;
        this.demande = demande;
        this.type = type;
        this.code = code;
        this.expiryDate = calculateExpiryDate(24);
    }

    private Date calculateExpiryDate(int expiryTimeInHours) {
        java.util.Calendar cal = java.util.Calendar.getInstance();
        cal.add(java.util.Calendar.HOUR, expiryTimeInHours);
        return cal.getTime();
    }
}
