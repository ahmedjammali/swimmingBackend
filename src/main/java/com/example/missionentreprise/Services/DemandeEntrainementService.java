package com.example.missionentreprise.Services;

import com.example.missionentreprise.entities.*;
import com.example.missionentreprise.repositories.DemandeEntrainementRepository;
import com.example.missionentreprise.repositories.DemandeVerificationTokenRepository;
import com.example.missionentreprise.repositories.UtilisateurRepository;
import com.example.missionentreprise.repositories.VerificationTokenRepository;
import jakarta.mail.MessagingException;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.sql.Date;
import java.util.List;
import java.util.Optional;

@Service
public class DemandeEntrainementService {

    @Autowired
    private VerificationTokenRepository verificationTokenRepository;

    @Autowired
    private DemandeEntrainementRepository demandeEntrainementRepository;

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @Autowired
    private EmailService emailService;

    @Autowired
    private DemandeVerificationTokenRepository tokenRepository;

    public List<DemandeEntrainement> getAllDemandes() {
        return demandeEntrainementRepository.findAll();
    }

    public Optional<DemandeEntrainement> getDemandeById(Long id) {
        return demandeEntrainementRepository.findById(id);
    }

    @Transactional
    public void deleteDemande(Long id) {
        Optional<DemandeEntrainement> demandeOpt = demandeEntrainementRepository.findById(id);
        if (demandeOpt.isPresent()) {
            // Supprimer d'abord les tokens associés
            tokenRepository.deleteByDemandeId(id);
            // Puis supprimer la demande
            demandeEntrainementRepository.deleteById(id);
        } else {
            throw new IllegalStateException("Demande non trouvée");
        }
    }

    @Transactional
    public void accepterDemande(Long id) {
        Optional<DemandeEntrainement> demandeOpt = demandeEntrainementRepository.findById(id);
        if (demandeOpt.isPresent()) {
            DemandeEntrainement demande = demandeOpt.get();

            // Vérifier si la demande est en attente
            if (demande.getStatut() != StatutDemande.EN_ATTENTE) {
                throw new IllegalStateException("Cette demande ne peut pas être acceptée car elle n'est pas en attente");
            }

            // Récupérer le token de vérification de la demande
            Optional<DemandeVerificationToken> demandeTokenOpt = tokenRepository.findByDemandeIdAndType(id, "TRAINING_REQUEST");
            if (demandeTokenOpt.isEmpty()) {
                throw new IllegalStateException("Token de vérification de la demande non trouvé");
            }

            DemandeVerificationToken demandeToken = demandeTokenOpt.get();

            // Créer un nouvel entraîneur
            Entraineur entraineur = new Entraineur();
            entraineur.setNom(demande.getNom());
            entraineur.setPrenom(demande.getPrenom());
            entraineur.setEmail(demande.getEmail());
            entraineur.setTelephone(demande.getTelephone());
            entraineur.setSexe(demande.getSexe());
            entraineur.setSpecialite(demande.getSpecialite());
            entraineur.setCertification(demande.getCertification());
            entraineur.setClub(demande.getClub());
            entraineur.setDateNaissance(demande.getDateNaissance());
            entraineur.setImage(demande.getImage());

            // Générer un mot de passe temporaire
            String tempPassword = generateTemporaryPassword();
            entraineur.setMotDePasse(passwordEncoder.encode(tempPassword));

            // Définir la date d'inscription
            entraineur.setDateInscription(new Date(System.currentTimeMillis()));

            // Sauvegarder l'entraîneur
            entraineur = utilisateurRepository.save(entraineur);

            // NOUVEAU : Transférer le token de vérification vers la table VerificationToken
            VerificationToken newVerificationToken = new VerificationToken();
            newVerificationToken.setToken(demandeToken.getToken()); // Réutiliser le même token
            newVerificationToken.setCode(demandeToken.getCode()); // Réutiliser le même code
            newVerificationToken.setUtilisateur(entraineur); // Associer au nouvel entraîneur
            newVerificationToken.setType("EMAIL_VERIFICATION"); // Changer le type
            newVerificationToken.setUsed(true); // Marquer comme utilisé car l'email était déjà vérifié
            newVerificationToken.setExpiryDate(demandeToken.getExpiryDate()); // Garder la même date d'expiration

            // Sauvegarder le nouveau token
            verificationTokenRepository.save(newVerificationToken);

            // Optionnel : Marquer l'ancien token comme utilisé ou le supprimer
            demandeToken.setUsed(true);
            tokenRepository.save(demandeToken);
            // Ou alternativement : tokenRepository.delete(demandeToken);

            // Mettre à jour le statut de la demande
            demande.setStatut(StatutDemande.ACCEPTEE);
            demandeEntrainementRepository.save(demande);

            // Envoyer l'email d'acceptation avec le mot de passe temporaire
            try {
                emailService.sendDemandeAccepteeEmail(demande.getEmail(), demande.getNom(), demande.getPrenom(), tempPassword);
            } catch (MessagingException e) {
                // Log l'erreur mais ne pas bloquer le processus
                System.err.println("Erreur lors de l'envoi de l'email d'acceptation: " + e.getMessage());
            }
        } else {
            throw new IllegalStateException("Demande non trouvée");
        }
    }

    @Transactional
    public void refuserDemande(Long id) {
        Optional<DemandeEntrainement> demandeOpt = demandeEntrainementRepository.findById(id);
        if (demandeOpt.isPresent()) {
            DemandeEntrainement demande = demandeOpt.get();

            // Vérifier si la demande est en attente
            if (demande.getStatut() != StatutDemande.EN_ATTENTE) {
                throw new IllegalStateException("Cette demande ne peut pas être refusée car elle n'est pas en attente");
            }

            // Mettre à jour le statut de la demande
            demande.setStatut(StatutDemande.REFUSEE);
            demandeEntrainementRepository.save(demande);

            // Envoyer l'email de refus
            try {
                emailService.sendDemandeRefuseeEmail(demande.getEmail(), demande.getNom(), demande.getPrenom());
            } catch (MessagingException e) {
                // Log l'erreur mais ne pas bloquer le processus
                System.err.println("Erreur lors de l'envoi de l'email de refus: " + e.getMessage());
            }
        } else {
            throw new IllegalStateException("Demande non trouvée");
        }
    }

    private String generateTemporaryPassword() {
        // Générer un mot de passe aléatoire de 12 caractères
        String chars = "ABCDEFGHIJKLMNOPQRSTUVWXYZabcdefghijklmnopqrstuvwxyz0123456789!@#$%^&*";
        StringBuilder password = new StringBuilder();
        java.util.Random random = new java.util.Random();
        for (int i = 0; i < 12; i++) {
            password.append(chars.charAt(random.nextInt(chars.length())));
        }
        return password.toString();
    }

    public List<DemandeEntrainement> getDemandesByStatut(StatutDemande statut) {
        return demandeEntrainementRepository.findByStatut(statut);
    }
}
