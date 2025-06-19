package com.example.missionentreprise.Services;

import com.example.missionentreprise.dtos.LoginRequest;
import com.example.missionentreprise.dtos.RegisterRequest;
import com.example.missionentreprise.dtos.ResetPasswordRequest;
import com.example.missionentreprise.dtos.DemandeEntrainementRequest;
import com.example.missionentreprise.entities.*;
import com.example.missionentreprise.repositories.*;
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
    @Autowired
    private UtilisateurRepository utilisateurRepository;
    @Autowired
    private VerificationTokenRepository tokenRepository;
    @Autowired
    private PasswordEncoder passwordEncoder;
    @Autowired
    private EmailService emailService;
    @Autowired
    private RecaptchaService recaptchaService;
    @Autowired
    private DemandeEntrainementRepository demandeEntrainementRepository;
    @Autowired
    private DemandeVerificationTokenRepository tokenDemandeEntrainementRepository;
    @Autowired
    private LicencesRepository licencesRepository;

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

                // Validation et attribution de la licence
                if (request.getLicenceCode() == null || request.getLicenceCode().trim().isEmpty()) {
                    throw new Exception("Le code de licence est obligatoire pour les nageurs");
                }

                // Vérifier si la licence existe et n'est pas utilisée
                Optional<Licences> licenceOpt = licencesRepository.findByCodeAndUsedFalse(request.getLicenceCode().trim());
                if (licenceOpt.isEmpty()) {
                    throw new Exception("Code de licence invalide ou déjà utilisé");
                }

                Licences licence = licenceOpt.get();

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
                        LocalDate dateNaissance = LocalDate.parse(request.getDateNaissance(), DateTimeFormatter.ISO_DATE);
                        nageur.setDateNaissance(java.sql.Date.valueOf(dateNaissance));
                    } catch (DateTimeParseException e) {
                        throw new Exception("Format de date invalide. Utilisez le format YYYY-MM-DD");
                    }
                }

                nageur.setSexe(request.getSexe());
                nageur.setLicence(request.getLicenceCode()); // Stocker le code de licence
                nageur.setLicenceEntity(licence); // Associer l'entité licence

                utilisateur = nageur;

                // Marquer la licence comme utilisée et l'associer au nageur
                licence.setUsed(true);
                licence.setNageur(nageur);
                licencesRepository.save(licence);

                break;

            default:
                throw new Exception("Type d'utilisateur invalide");
        }

        // Remplir les informations communes
        utilisateur.setNom(request.getNom());
        utilisateur.setPrenom(request.getPrenom());
        utilisateur.setEmail(request.getEmail());
        utilisateur.setMotDePasse(passwordEncoder.encode(request.getMotDePasse()));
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

    // Méthode pour vérifier si un code de licence est valide
    public boolean isLicenceCodeValid(String licenceCode) {
        if (licenceCode == null || licenceCode.trim().isEmpty()) {
            return false;
        }
        return licencesRepository.findByCodeAndUsedFalse(licenceCode.trim()).isPresent();
    }

    @Transactional
    public boolean verifyEmail(String token) {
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

        SecurityContextHolder.getContext().setAuthentication(authentication);

        return utilisateur.get();
    }

    @Transactional
    public String generateNewVerificationCode(String email) throws Exception {
        Optional<Utilisateur> utilisateur = utilisateurRepository.findByEmail(email);

        if (utilisateur.isEmpty()) {
            throw new Exception("Utilisateur non trouvé");
        }

        String verificationCode = generateVerificationCode();

        Optional<VerificationToken> existingToken = tokenRepository.findByUtilisateurIdAndType(
                utilisateur.get().getId(), "EMAIL_VERIFICATION");

        VerificationToken verificationToken;

        if (existingToken.isPresent()) {
            verificationToken = existingToken.get();
            verificationToken.setCode(verificationCode);
            verificationToken.setUsed(false);
            verificationToken.setExpiryDate(new Date(System.currentTimeMillis() + 24 * 60 * 60 * 1000));
        } else {
            String token = UUID.randomUUID().toString();
            verificationToken = new VerificationToken(token, utilisateur.get(), "EMAIL_VERIFICATION", verificationCode);
        }

        tokenRepository.save(verificationToken);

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

                List<VerificationToken> oldTokens = tokenRepository.findAllByUtilisateurIdAndType(
                        utilisateur.get().getId(), "PASSWORD_RESET");
                if (!oldTokens.isEmpty()) {
                    tokenRepository.deleteAll(oldTokens);
                    tokenRepository.flush();
                }

                VerificationToken verificationToken = new VerificationToken(token, utilisateur.get(), "PASSWORD_RESET");
                tokenRepository.save(verificationToken);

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
        if (!request.getEmail().equals(request.getConfirmEmail())) {
            throw new Exception("Les adresses email ne correspondent pas");
        }

        if (!request.getMotDePasse().equals(request.getConfirmMotDePasse())) {
            throw new Exception("Les mots de passe ne correspondent pas");
        }

        if (utilisateurRepository.existsByEmail(request.getEmail())) {
            throw new Exception("Cet email est déjà utilisé");
        }

        DemandeEntrainement demande = new DemandeEntrainement();
        demande.setNom(request.getNom());
        demande.setPrenom(request.getPrenom());
        demande.setEmail(request.getEmail());
        demande.setTelephone(request.getTelephone());
        demande.setSexe(request.getSexe());
        demande.setSpecialite(request.getSpecialite());
        demande.setCertification(request.getCertification());
        demande.setCv(request.getCv());
        demande.setMessage(request.getMessage());
        demande.setImage(request.getImage());
        demande.setDateDemande(new java.util.Date());
        demande.setDateNaissance(request.getDateNaissance());
        demande.setStatut(StatutDemande.EN_ATTENTE);
        demande = demandeEntrainementRepository.save(demande);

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
        int code = 100000 + random.nextInt(900000);
        return String.valueOf(code);
    }
}
