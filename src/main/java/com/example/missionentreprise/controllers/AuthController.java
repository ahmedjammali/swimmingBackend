package com.example.missionentreprise.controllers;

import com.example.missionentreprise.dtos.LoginRequest;
import com.example.missionentreprise.dtos.RegisterRequest;
import com.example.missionentreprise.dtos.ResetPasswordRequest;
import com.example.missionentreprise.dtos.DemandeEntrainementRequest;
import com.example.missionentreprise.entities.Nageur;
import com.example.missionentreprise.entities.Niveau;
import com.example.missionentreprise.entities.Utilisateur;
import com.example.missionentreprise.entities.VerificationToken;
import com.example.missionentreprise.repositories.UtilisateurRepository;
import com.example.missionentreprise.repositories.VerificationTokenRepository;
import com.example.missionentreprise.Services.AuthService;
import jakarta.servlet.http.HttpServletRequest;
import jakarta.servlet.http.HttpServletResponse;
import jakarta.validation.Valid;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.core.context.SecurityContextHolder;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.web.bind.annotation.*;

import java.sql.Date;
import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.DateTimeFormatter;
import java.time.format.DateTimeParseException;
import java.util.Arrays;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;

@RestController
@RequestMapping("/api/auth")

public class AuthController {
    @Autowired
    private AuthService authService;
    @Autowired
    private UtilisateurRepository utilisateurRepository;
    @Autowired
    private VerificationTokenRepository tokenRepository;

    @PutMapping("/update")
    public ResponseEntity<?> updateUser(@RequestBody Map<String, Object> updates, HttpServletRequest request) {
        // Récupérer l'authentification depuis le contexte de sécurité
        Authentication authentication = SecurityContextHolder.getContext().getAuthentication();
        if (authentication == null || !authentication.isAuthenticated()) {
            return ResponseEntity.status(HttpStatus.UNAUTHORIZED).body(Map.of("error", "Non authentifié"));
        }

        // Récupérer l'email/username de l'authentification
        String email = authentication.getName();

        // Logging pour debugging
        System.out.println("Mise à jour demandée pour l'utilisateur: " + email);
        System.out.println("Données de mise à jour reçues: " + updates);

        Optional<Utilisateur> userOpt = utilisateurRepository.findByEmail(email);
        if (userOpt.isEmpty()) {
            System.out.println("Utilisateur non trouvé avec l'email: " + email);
            return ResponseEntity.status(HttpStatus.NOT_FOUND).body(Map.of("error", "Utilisateur non trouvé"));
        }

        Utilisateur user = userOpt.get();
        boolean updated = false;

        // Mettre à jour les champs communs
        if (updates.containsKey("nom")) {
            String nom = (String) updates.get("nom");
            user.setNom(nom);
            updated = true;
        }

        if (updates.containsKey("prenom")) {
            String prenom = (String) updates.get("prenom");
            user.setPrenom(prenom);
            updated = true;
        }

        if (updates.containsKey("telephone")) {
            // Conversion sécurisée en String
            Object telephoneObj = updates.get("telephone");
            if (telephoneObj != null) {
                String telephone = String.valueOf(telephoneObj);
                user.setTelephone(telephone);
                updated = true;
            }
        }

        if (updates.containsKey("image")) {
            String image = (String) updates.get("image");
            user.setImage(image);
            updated = true;
        }

        // Mettre à jour les champs spécifiques selon le type d'utilisateur
        if (user instanceof Nageur) {
            Nageur nageur = (Nageur) user;

            if (updates.containsKey("niveau")) {
                try {
                    String niveauStr = (String) updates.get("niveau");
                    if (niveauStr != null && !niveauStr.isEmpty()) {
                        nageur.setNiveau(Niveau.valueOf(niveauStr));
                        updated = true;
                    }
                } catch (IllegalArgumentException e) {
                    return ResponseEntity.badRequest().body(Map.of("error",
                            "Niveau invalide. Les valeurs acceptées sont: " + Arrays.toString(Niveau.values())));
                }
            }

            if (updates.containsKey("dateNaissance")) {
                try {
                    String dateStr = (String) updates.get("dateNaissance");
                    if (dateStr != null && !dateStr.isEmpty()) {
                        LocalDate dateNaissance = LocalDate.parse(dateStr, DateTimeFormatter.ISO_DATE);
                        nageur.setDateNaissance((Date) java.util.Date.from(
                                dateNaissance.atStartOfDay(ZoneId.systemDefault()).toInstant()));
                        updated = true;
                    }
                } catch (DateTimeParseException e) {
                    return ResponseEntity.badRequest().body(Map.of("error",
                            "Format de date invalide. Utilisez le format YYYY-MM-DD"));
                }
            }

            if (updates.containsKey("club")) {
                String club = (String) updates.get("club");
                nageur.setClub(club);
                updated = true;
            }

            if (updates.containsKey("sexe")) {
                String sexe = (String) updates.get("sexe");
                nageur.setSexe(sexe);
                updated = true;
            }

            if (updates.containsKey("licence")) {
                String licence = (String) updates.get("licence");
                nageur.setLicence(licence);
                updated = true;
            }
        }

        if (updated) {
            try {
                utilisateurRepository.save(user);

                // Créer une réponse propre
                Map<String, Object> userMap = new HashMap<>();
                userMap.put("id", user.getId());
                userMap.put("nom", user.getNom());
                userMap.put("prenom", user.getPrenom());
                userMap.put("email", user.getEmail());
                userMap.put("telephone", user.getTelephone());
                userMap.put("image", user.getImage());
                userMap.put("type", user.getClass().getSimpleName().toUpperCase());

                // Ajouter les champs spécifiques selon le type
                if (user instanceof Nageur) {
                    Nageur nageur = (Nageur) user;
                    userMap.put("niveau", nageur.getNiveau() != null ? nageur.getNiveau().name() : null);
                    userMap.put("dateNaissance", nageur.getDateNaissance());
                    userMap.put("club", nageur.getClub());
                    userMap.put("sexe", nageur.getSexe());
                    userMap.put("licence", nageur.getLicence());
                }

                return ResponseEntity.ok(Map.of(
                        "message", "Modifications enregistrées",
                        "user", userMap
                ));
            } catch (Exception e) {
                System.err.println("Erreur lors de l'enregistrement de l'utilisateur: " + e.getMessage());
                e.printStackTrace();
                return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
                        .body(Map.of("error", "Erreur lors de l'enregistrement des modifications"));
            }
        } else {
            return ResponseEntity.ok(Map.of("message", "Aucune modification effectuée"));
        }
    }

    @PostMapping("/register")
    public ResponseEntity<?> register(@Valid @RequestBody RegisterRequest request) {
        try {
            String verificationCode = authService.register(request);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Inscription réussie. Veuillez vérifier votre email.");
            response.put("verificationCode", verificationCode);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            // Modifiez cette partie pour renvoyer des messages d'erreur plus spécifiques
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @GetMapping("/verify-email")
    public ResponseEntity<?> verifyEmail(@RequestParam String token) {
        try {
            boolean verified = authService.verifyEmail(token);
            if (verified) {
                return ResponseEntity.ok().body(Map.of("message", "Email vérifié avec succès"));
            } else {
                return ResponseEntity.badRequest().body(Map.of("error", "Token invalide ou expiré."));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    // Ajouter des logs pour déboguer
    @GetMapping("/debug-token")
    public ResponseEntity<?> debugToken(@RequestParam String token) {
        try {
            Optional<VerificationToken> verificationToken = tokenRepository.findByToken(token);
            if (verificationToken.isPresent()) {
                VerificationToken tokenEntity = verificationToken.get();
                Map<String, Object> tokenInfo = Map.of(
                        "token", tokenEntity.getToken(),
                        "type", tokenEntity.getType(),
                        "used", tokenEntity.isUsed(),
                        "expired", tokenEntity.isExpired(),
                        "expiryDate", tokenEntity.getExpiryDate()
                );
                return ResponseEntity.ok().body(tokenInfo);
            } else {
                return ResponseEntity.badRequest().body(Map.of("error", "Token non trouvé"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/verify-email-code")
    public ResponseEntity<?> verifyEmailWithCode(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");
            String code = request.get("code");

            if (email == null || code == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email et code requis"));
            }

            // Ajouter des logs pour déboguer
            System.out.println("Tentative de vérification avec email: " + email + " et code: " + code);

            boolean verified = authService.verifyEmailWithCode(email, code);
            if (verified) {
                return ResponseEntity.ok().body(Map.of("message", "Email vérifié avec succès"));
            } else {
                return ResponseEntity.badRequest().body(Map.of("error", "Code invalide ou expiré"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@Valid @RequestBody LoginRequest request, HttpServletResponse response) {
        try {
            Utilisateur utilisateur = authService.login(request, response);

            Map<String, Object> responseMap = new HashMap<>();
            responseMap.put("message", "Connexion réussie");
            responseMap.put("id", utilisateur.getId());
            responseMap.put("nom", utilisateur.getNom());
            responseMap.put("prenom", utilisateur.getPrenom());
            responseMap.put("email", utilisateur.getEmail());
            responseMap.put("image", utilisateur.getImage());
            responseMap.put("telephone", utilisateur.getTelephone());
            responseMap.put("rememberMe", request.getRememberMe());
            responseMap.put("type", utilisateur.getClass().getSimpleName().toUpperCase());

            return ResponseEntity.ok(responseMap);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/forgot-password")
    public ResponseEntity<?> forgotPassword(@RequestParam String email) {
        try {
            authService.forgotPassword(email);
            return ResponseEntity.ok(Map.of("message", "Si un compte est associé à cet email, vous recevrez un lien de réinitialisation."));
        } catch (Exception e) {
            // Pour des raisons de sécurité, ne pas révéler si l'email existe ou non
            return ResponseEntity.ok(Map.of("message", "Si un compte est associé à cet email, vous recevrez un lien de réinitialisation."));
        }
    }

    @PostMapping("/resend-verification-code")
    public ResponseEntity<?> resendVerificationCode(@RequestBody Map<String, String> request) {
        try {
            String email = request.get("email");

            if (email == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email requis"));
            }

            // Vérifier si l'utilisateur existe
            Optional<Utilisateur> utilisateur = utilisateurRepository.findByEmail(email);
            if (utilisateur.isEmpty()) {
                return ResponseEntity.badRequest().body(Map.of("error", "Utilisateur non trouvé"));
            }

            // Générer un nouveau code de vérification
            String verificationCode = authService.generateNewVerificationCode(email);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Un nouveau code de vérification a été envoyé à votre email.");
            response.put("verificationCode", verificationCode);

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/reset-password")
    public ResponseEntity<?> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        try {
            authService.resetPassword(request);
            return ResponseEntity.ok(Map.of("message", "Mot de passe réinitialisé avec succès. Vous pouvez maintenant vous connecter."));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/demande-entrainement")
    public ResponseEntity<?> createDemandeEntrainement(@Valid @RequestBody DemandeEntrainementRequest request) {
        try {
            Map<String, Object> result = authService.createDemandeEntrainement(request);

            Map<String, Object> response = new HashMap<>();
            response.put("message", "Demande d'entraînement créée avec succès. Veuillez vérifier votre email.");
            response.put("verificationCode", result.get("verificationCode"));
            response.put("id", result.get("id"));

            return ResponseEntity.ok(response);
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }

    @PostMapping("/verify-training-request")
    public ResponseEntity<?> verifyTrainingRequest(@RequestBody Map<String, String> request) {
        try {
            Long id = Long.parseLong(request.get("id"));
            String email = request.get("email");
            String code = request.get("code");

            if (code == null) {
                return ResponseEntity.badRequest().body(Map.of("error", "Email et code requis"));
            }

            boolean verified = authService.verifyTrainingRequest(id, code);
            if (verified) {
                Map<String, Object> response = new HashMap<>();

                response.put("message", "Demande d'entraînement vérifiée avec succès");
                response.put("status", "EN_ATTENTE");
                response.put("nextStep", "Votre demande est en attente d'approbation par l'administrateur");
                return ResponseEntity.ok(response);
            } else {
                return ResponseEntity.badRequest().body(Map.of("error", "Code invalide ou expiré"));
            }
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
    @GetMapping("/validate-licence")
    public ResponseEntity<?> validateLicence(@RequestParam String code) {
        try {
            boolean isValid = authService.isLicenceCodeValid(code);
            return ResponseEntity.ok(Map.of("valid", isValid));
        } catch (Exception e) {
            return ResponseEntity.badRequest().body(Map.of("error", e.getMessage()));
        }
    }
}
