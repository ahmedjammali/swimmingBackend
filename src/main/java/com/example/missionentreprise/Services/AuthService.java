package com.example.missionentreprise.Services;

import com.example.missionentreprise.dtos.LoginRequest;
import com.example.missionentreprise.dtos.RegisterRequest;
import com.example.missionentreprise.dtos.ResetPasswordRequest;
import com.example.missionentreprise.dtos.DemandeEntrainementRequest;
import com.example.missionentreprise.entities.*;
import com.example.missionentreprise.repositories.DemandeVerificationTokenRepository;
import com.example.missionentreprise.repositories.UtilisateurRepository;
import com.example.missionentreprise.repositories.VerificationTokenRepository;
import com.example.missionentreprise.repositories.DemandeEntrainementRepository;
import jakarta.mail.MessagingException;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.transaction.Transactional;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.security.authentication.UsernamePasswordAuthenticationToken;
import org.springframework.security.core.authority.SimpleGrantedAuthority;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Service;

import java.sql.Date;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.*;

@Service
public class AuthService {

    private UtilisateurRepository utilisateurRepository;

    private VerificationTokenRepository tokenRepository;

    private PasswordEncoder passwordEncoder;

    private EmailService emailService;
    @Autowired
    private RecaptchaService recaptchaService;

    private DemandeEntrainementRepository demandeEntrainementRepository;

    private DemandeVerificationTokenRepository tokenDemandeEntrainementRepository;

    private static final int SESSION_DURATION_SHORT = 24 * 60 * 60; // 1 jour
    private static final int SESSION_DURATION_LONG = 30 * 24 * 60 * 60; // 30 jours

    @Transactional
    public String register(RegisterRequest request) throws Exception {
        // Validation
        if (!request.getEmail().equals(request.getConfirmEmail())) {
            throw new Exception("Les adresses email ne correspondent pas");
        }

        if (!request.getMotDePasse().equals(request.getConfirmMotDePasse())) {
            throw new Exception("Les mots de passe ne correspondent pas");
        }

        if (utilisateurRepository.existsByEmail(request.getEmail())) {
            throw new Exception("Cet email est déjà utilisé");
        }

        // Création de l'utilisateur selon son type
        Utilisateur utilisateur;

        switch (request.getTypeUtilisateur()) {
            case "NAGEUR":
                Nageur nageur = new Nageur();

                // Conversion sécurisée du niveau String vers Enum
                try {
                    if (request.getNiveau() != null && !request.getNiveau().isEmpty()) {
                        nageur.setNiveau(Niveau.valueOf(request.getNiveau()));
                    }
                } catch (IllegalArgumentException e) {
                    throw new Exception("Niveau invalide. Les valeurs acceptées sont: " +
                            Arrays.toString(Niveau.values()));
                }

                // Conversion sécurisée de la date de naissance
                if (request.getDateNaissance() != null && !request.getDateNaissance().isEmpty()) {
                    try {
                        LocalDate dateNaissance = LocalDate.parse(request.getDateNaissance(),
                                DateTimeFormatter.ISO_DATE);
                        nageur.setDateNaissance((Date) java.util.Date.from(
                                dateNaissance.atStartOfDay(ZoneId.systemDefault()).toInstant()));
                    } catch (DateTimeParseException e) {
                        throw new Exception("Format de date invalide. Utilisez le format YYYY-MM-DD");
                    }
                }

                nageur.setSexe(request.getSexe());
                nageur.setClub(request.getClub());

                utilisateur = nageur;
                break;



            default:
                throw new Exception("Type d'utilisateur invalide");
        }

        // Remplir les informations communes
        utilisateur.setNom(request.getNom());
        utilisateur.setPrenom(request.getPrenom());
        utilisateur.setEmail(request.getEmail());
        utilisateur.setMotDePasse(passwordEncoder.encode(request.getMotDePasse()));

        // Conversion du téléphone en String
        utilisateur.setTelephone(String.valueOf(request.getTelephone()));

        utilisateur.setDateInscription(new Date(System.currentTimeMillis()));
        utilisateur.setImage(request.getImage());


        // Sauvegarder l'utilisateur
        utilisateur = utilisateurRepository.save(utilisateur);

        // Générer un token et un code de vérification
        String token = UUID.randomUUID().toString();
        String verificationCode = generateVerificationCode();

        // Créer le token avec le code de vérification
        VerificationToken verificationToken = new VerificationToken(token, utilisateur, "EMAIL_VERIFICATION", verificationCode);
        tokenRepository.save(verificationToken);

        // Envoyer l'email de vérification
        try {
            emailService.sendVerificationEmail(utilisateur.getEmail(), token, verificationCode);
        } catch (MessagingException e) {
            throw new Exception("Erreur lors de l'envoi de l'email de vérification");
        }

        return verificationCode;
    }

    @Transactional
    public boolean verifyEmail(String token) {
        // Ajouter des logs pour déboguer
        System.out.println("Tentative de vérification avec token: " + token);

        Optional<VerificationToken> verificationToken = tokenRepository.findByToken(token);

        if (verificationToken.isPresent()) {
            System.out.println("Token trouvé: " + verificationToken.get().getToken());
            System.out.println("Type: " + verificationToken.get().getType());
            System.out.println("Used: " + verificationToken.get().isUsed());
            System.out.println("Expired: " + verificationToken.get().isExpired());

            if (!verificationToken.get().isUsed() &&
                    !verificationToken.get().isExpired() &&
                    "EMAIL_VERIFICATION".equals(verificationToken.get().getType())) {

                VerificationToken tokenEntity = verificationToken.get();
                tokenEntity.setUsed(true);
                tokenRepository.save(tokenEntity);

                return true;
            }
        } else {
            System.out.println("Token non trouvé: " + token);
        }

        return false;
    }

    @Transactional
    public Utilisateur login(LoginRequest request, HttpServletResponse response) throws Exception {
        // Vérifier le CAPTCHA si un token est fourni
        if (request.getRecaptchaToken() != null && !request.getRecaptchaToken().isEmpty()) {
            boolean isValidCaptcha = recaptchaService.validateCaptcha(request.getRecaptchaToken());
            if (!isValidCaptcha) {
                throw new Exception("Vérification CAPTCHA échouée. Veuillez réessayer.");
            }
        }

        Optional<Utilisateur> utilisateur = utilisateurRepository.findByEmail(request.getEmail());

        if (utilisateur.isEmpty()) {
            throw new Exception("Email ou mot de passe incorrect");
        }

        if (!passwordEncoder.matches(request.getMotDePasse(), utilisateur.get().getMotDePasse())) {
            throw new Exception("Email ou mot de passe incorrect");
        }

        // Vérifier si l'email a été vérifié
        Optional<VerificationToken> verificationToken = tokenRepository.findByUtilisateurIdAndType(
                utilisateur.get().getId(), "EMAIL_VERIFICATION");

        if (verificationToken.isEmpty() || !verificationToken.get().isUsed()) {
            throw new Exception("Veuillez vérifier votre email avant de vous connecter");
        }

        // Créer l'authentification
        UsernamePasswordAuthenticationToken authentication = new UsernamePasswordAuthenticationToken(
                utilisateur.get().getEmail(),
                null,
                Collections.singletonList(new SimpleGrantedAuthority("ROLE_" + utilisateur.get().getClass().getSimpleName().toUpperCase()))
        );

        // Définir l'authentification dans le contexte de sécurité
        SecurityContextHolder.getContext().setAuthentication(authentication);

        // Si "Se souvenir de moi" est activé, créer un token de session longue durée
        if (Boolean.TRUE.equals(request.getRememberMe()) && response != null) {
            // La gestion des cookies est maintenant gérée par Spring Security
            // Nous n'avons pas besoin d'ajouter manuellement un cookie ici
        }

        return utilisateur.get();
    }

    @Transactional
    public String generateNewVerificationCode(String email) throws Exception {
        Optional<Utilisateur> utilisateur = utilisateurRepository.findByEmail(email);

        if (utilisateur.isEmpty()) {
            throw new Exception("Utilisateur non trouvé");
        }

        // Générer un nouveau code de vérification
        String verificationCode = generateVerificationCode();

        // Récupérer le token existant ou en créer un nouveau
        Optional<VerificationToken> existingToken = tokenRepository.findByUtilisateurIdAndType(
                utilisateur.get().getId(), "EMAIL_VERIFICATION");

        VerificationToken verificationToken;

        if (existingToken.isPresent()) {
            // Mettre à jour le token existant
            verificationToken = existingToken.get();
            verificationToken.setCode(verificationCode);
            verificationToken.setUsed(false);
            verificationToken.setExpiryDate(new Date(System.currentTimeMillis() + 24 * 60 * 60 * 1000)); // 24 heures
        } else {
            // Créer un nouveau token
            String token = UUID.randomUUID().toString();
            verificationToken = new VerificationToken(token, utilisateur.get(), "EMAIL_VERIFICATION", verificationCode);
        }

        tokenRepository.save(verificationToken);

        // Envoyer l'email avec le nouveau code
        try {
            emailService.sendVerificationEmail(utilisateur.get().getEmail(), verificationToken.getToken(), verificationCode);
        } catch (MessagingException e) {
            throw new Exception("Erreur lors de l'envoi de l'email de vérification");
        }

        return verificationCode;
    }

    @Transactional
    public void forgotPassword(String email) {
        try {
            Optional<Utilisateur> utilisateur = utilisateurRepository.findByEmail(email);

            if (utilisateur.isPresent()) {
                String token = UUID.randomUUID().toString();

                // Supprimer tous les anciens tokens de réinitialisation pour cet utilisateur
                List<VerificationToken> oldTokens = tokenRepository.findAllByUtilisateurIdAndType(
                        utilisateur.get().getId(), "PASSWORD_RESET");
                if (!oldTokens.isEmpty()) {
                    tokenRepository.deleteAll(oldTokens);
                    tokenRepository.flush();
                }

                // Créer un nouveau token
                VerificationToken verificationToken = new VerificationToken(token, utilisateur.get(), "PASSWORD_RESET");
                tokenRepository.save(verificationToken);

                // Envoyer l'email
                emailService.sendPasswordResetEmail(utilisateur.get().getEmail(), token);
            }
        } catch (Exception e) {
            System.err.println("Erreur lors de la réinitialisation du mot de passe: " + e.getMessage());
        }
    }

    @Transactional
    public void resetPassword(ResetPasswordRequest request) throws Exception {
        if (!request.getMotDePasse().equals(request.getConfirmMotDePasse())) {
            throw new Exception("Les mots de passe ne correspondent pas");
        }

        Optional<VerificationToken> verificationToken = tokenRepository.findByToken(request.getToken());

        if (verificationToken.isEmpty() ||
                verificationToken.get().isUsed() ||
                verificationToken.get().isExpired() ||
                !"PASSWORD_RESET".equals(verificationToken.get().getType())) {
            throw new Exception("Token invalide ou expiré");
        }

        Utilisateur utilisateur = verificationToken.get().getUtilisateur();
        utilisateur.setMotDePasse(passwordEncoder.encode(request.getMotDePasse()));
        utilisateurRepository.save(utilisateur);

        // Marquer le token comme utilisé
        VerificationToken tokenEntity = verificationToken.get();
        tokenEntity.setUsed(true);
        tokenRepository.save(tokenEntity);
    }

    @Transactional
    public boolean verifyEmailWithCode(String email, String code) {
        Optional<Utilisateur> utilisateur = utilisateurRepository.findByEmail(email);

        if (utilisateur.isPresent()) {
            Optional<VerificationToken> verificationToken = tokenRepository.findByUtilisateurIdAndType(
                    utilisateur.get().getId(), "EMAIL_VERIFICATION");

            if (verificationToken.isPresent() && !verificationToken.get().isUsed() && !verificationToken.get().isExpired()) {
                VerificationToken tokenEntity = verificationToken.get();

                // Vérifier que le code fourni correspond au code stocké
                if (code.equals(tokenEntity.getCode())) {
                    tokenEntity.setUsed(true);
                    tokenRepository.save(tokenEntity);
                    return true;
                }
            }
        }
        return false;
    }

    @Transactional
    public Map<String, Object> createDemandeEntrainement(DemandeEntrainementRequest request) throws Exception {
        // Vérifier la confirmation d'email
        if (!request.getEmail().equals(request.getConfirmEmail())) {
            throw new Exception("Les adresses email ne correspondent pas");
        }

        // Vérifier la confirmation du mot de passe
        if (!request.getMotDePasse().equals(request.getConfirmMotDePasse())) {
            throw new Exception("Les mots de passe ne correspondent pas");
        }

        // Vérifier si l'email est déjà utilisé
        if (utilisateurRepository.existsByEmail(request.getEmail())) {
            throw new Exception("Cet email est déjà utilisé");
        }

        // Créer la demande d'entraînement
        DemandeEntrainement demande = new DemandeEntrainement();
        demande.setNom(request.getNom());
        demande.setPrenom(request.getPrenom());
        demande.setEmail(request.getEmail());
        demande.setTelephone(request.getTelephone());
        demande.setSexe(request.getSexe());
        demande.setSpecialite(request.getSpecialite());
        demande.setCertification(request.getCertification());
        demande.setClub(request.getClub());
        demande.setMessage(request.getMessage());
        demande.setImage(request.getImage());
        demande.setDateDemande(new java.util.Date());
        demande.setDateNaissance(request.getDateNaissance());
        demande.setStatut(StatutDemande.EN_ATTENTE);
        demande = demandeEntrainementRepository.save(demande); // Sauvegarde et récupère l'id

        String verificationCode = generateVerificationCode();
        String token = UUID.randomUUID().toString();

        DemandeVerificationToken verificationTokenEntity = new DemandeVerificationToken(
                token, demande, "TRAINING_REQUEST", verificationCode);
        tokenDemandeEntrainementRepository.save(verificationTokenEntity);

        try {
            emailService.sendTrainingRequestEmail(request.getEmail(), verificationCode);
        } catch (MessagingException e) {
            throw new Exception("Erreur lors de l'envoi de l'email de vérification");
        }

        Map<String, Object> result = new HashMap<>();
        result.put("id", demande.getId());
        result.put("verificationCode", verificationCode);
        return result;
    }

    @Transactional
    public boolean verifyTrainingRequest(Long demandeId, String code) {
        Optional<DemandeVerificationToken> verificationToken = tokenDemandeEntrainementRepository.findByDemandeIdAndType(
                demandeId, "TRAINING_REQUEST");
        if (verificationToken.isPresent() && !verificationToken.get().isUsed() && !verificationToken.get().isExpired()) {
            DemandeVerificationToken tokenEntity = verificationToken.get();
            if (code.equals(tokenEntity.getCode())) {
                tokenEntity.setUsed(true);
                tokenDemandeEntrainementRepository.save(tokenEntity);
                return true;
            }
        }
        return false;
    }

    private String generateVerificationCode() {
        Random random = new Random();
        int code = 100000 + random.nextInt(900000); // Génère un nombre à 6 chiffres
        return String.valueOf(code);
    }
}
