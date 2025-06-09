package com.example.missionentreprise.controllers;

import com.example.missionentreprise.entities.Utilisateur;
import com.example.missionentreprise.repositories.UtilisateurRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.core.user.OAuth2User;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.web.bind.annotation.*;

import java.io.IOException;
import java.sql.Date;
import java.util.HashMap;
import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import jakarta.servlet.http.HttpServletResponse;

@RestController
@RequestMapping("/api/auth")

public class GoogleAuthController {

    @Autowired
    private UtilisateurRepository utilisateurRepository;

    @Autowired
    private PasswordEncoder passwordEncoder;

    @GetMapping("/google")
    public void initiateGoogleAuth(HttpServletResponse response) throws IOException {
        response.sendRedirect("/oauth2/authorization/google");
    }

    @PostMapping("/logout")
    public ResponseEntity<?> logout() {
        return ResponseEntity.ok().body(Map.of(
                "message", "Déconnexion réussie",
                "success", true
        ));
    }

    @GetMapping("/google/callback")
    public ResponseEntity<?> googleCallback(@AuthenticationPrincipal OAuth2User principal) {
        if (principal == null) {
            return ResponseEntity.badRequest()
                    .header("Access-Control-Allow-Origin", "http://localhost:4200")
                    .header("Access-Control-Allow-Credentials", "true")
                    .body(Map.of(
                            "error", "Non authentifié",
                            "message", "Échec de l'authentification Google"
                    ));
        }

        String email = principal.getAttribute("email");

        // Cherche l'utilisateur dans la base de données
        Optional<Utilisateur> existingUser = utilisateurRepository.findByEmail(email);

        if (existingUser.isPresent()) {
            Utilisateur utilisateur = existingUser.get();

            Map<String, Object> response = new HashMap<>();
            response.put("id", utilisateur.getId());
            response.put("nom", utilisateur.getNom());
            response.put("prenom", utilisateur.getPrenom());
            response.put("email", utilisateur.getEmail());
            response.put("image", utilisateur.getImage());
            response.put("type", utilisateur.getClass().getSimpleName().toUpperCase());
            response.put("telephone", utilisateur.getTelephone());


            return ResponseEntity.ok()
                    .header("Access-Control-Allow-Origin", "http://localhost:4200")
                    .header("Access-Control-Allow-Credentials", "true")
                    .body(response);
        } else {
            // Si l'utilisateur n'existe pas, tu peux le créer ou retourner une erreur
            return ResponseEntity.status(404).body(Map.of("error", "Utilisateur non trouvé"));
        }
    }

    @GetMapping("/check-session")
    public ResponseEntity<?> checkSession(@AuthenticationPrincipal OAuth2User principal) {
        if (principal == null) {
            return ResponseEntity.status(401).body(Map.of("error", "Non authentifié"));
        }
        String email = principal.getAttribute("email");

        // Cherche l'utilisateur dans la base de données
        Optional<Utilisateur> existingUser = utilisateurRepository.findByEmail(email);

        if (existingUser.isPresent()) {
            Utilisateur utilisateur = existingUser.get();

            Map<String, Object> response = new HashMap<>();
            response.put("id", utilisateur.getId());
            response.put("nom", utilisateur.getNom());
            response.put("prenom", utilisateur.getPrenom());
            response.put("email", utilisateur.getEmail());
            response.put("image", utilisateur.getImage());
            response.put("type", utilisateur.getClass().getSimpleName().toUpperCase());
            response.put("telephone", utilisateur.getTelephone());


            return ResponseEntity.ok(response);
        } else {
            return ResponseEntity.status(404).body(Map.of("error", "Utilisateur non trouvé"));
        }
    }
}