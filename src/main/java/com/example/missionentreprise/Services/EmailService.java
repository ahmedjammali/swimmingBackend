package com.example.missionentreprise.Services;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService {

    @Autowired
    private JavaMailSender mailSender;

    public void sendVerificationEmail(String to, String token, String code) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setTo(to);
        helper.setSubject("Vérification de votre compte");

        String htmlContent =
                "<div style='font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #e0e0e0; border-radius: 5px;'>" +
                        "<h2 style='color: #0088cc;'>Bienvenue sur notre plateforme de natation!</h2>" +
                        "<p>Merci de vous être inscrit. Pour activer votre compte, veuillez utiliser le code de vérification suivant :</p>" +
                        "<div style='background-color: #f5f5f5; padding: 15px; border-radius: 5px; text-align: center; font-size: 24px; letter-spacing: 5px; font-weight: bold;'>" + code + "</div>" +
                        "<p>Ou cliquez sur le bouton ci-dessous pour vérifier votre compte :</p>" +
                        "<a href='http://localhost:4200/verify-email?token=" + token + "' style='display: inline-block; background-color: #0088cc; color: white; padding: 10px 20px; text-decoration: none; border-radius: 5px; margin: 15px 0;'>Vérifier mon compte</a>" +
                        "<p>Ce lien expirera dans 24 heures.</p>" +
                        "<p>Si vous n'avez pas créé de compte, veuillez ignorer cet email.</p>" +
                        "</div>";

        helper.setText(htmlContent, true);

        mailSender.send(message);
    }

    public void sendPasswordResetEmail(String to, String token) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setTo(to);
        helper.setSubject("Réinitialisation de votre mot de passe");

        String htmlContent =
                "<div style='font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #e0e0e0; border-radius: 5px;'>" +
                        "<h2 style='color: #0088cc;'>Réinitialisation de mot de passe</h2>" +
                        "<p>Vous avez demandé à réinitialiser votre mot de passe. Cliquez sur le bouton ci-dessous pour créer un nouveau mot de passe :</p>" +
                        "<a href='http://localhost:4200/reset-password?token=" + token + "' style='display: inline-block; background-color: #0088cc; color: white; padding: 10px 20px; text-decoration: none; border-radius: 5px; margin: 15px 0;'>Réinitialiser mon mot de passe</a>" +
                        "<p>Ce lien expirera dans 24 heures.</p>" +
                        "<p>Si vous n'avez pas demandé à réinitialiser votre mot de passe, veuillez ignorer cet email.</p>" +
                        "</div>";

        helper.setText(htmlContent, true);

        mailSender.send(message);
    }

    public void sendTrainingRequestEmail(String to, String verificationCode) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setTo(to);
        helper.setSubject("Confirmation de votre demande d'entraînement");

        String htmlContent =
                "<div style='font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #e0e0e0; border-radius: 5px;'>" +
                        "<h2 style='color: #0088cc;'>Confirmation de votre demande d'entraînement</h2>" +
                        "<p>Votre demande d'entraînement a été reçue. Pour confirmer votre demande, veuillez utiliser le code de vérification suivant :</p>" +
                        "<div style='background-color: #f5f5f5; padding: 15px; border-radius: 5px; text-align: center; font-size: 24px; letter-spacing: 5px; font-weight: bold;'>" + verificationCode + "</div>" +
                        "<p>Ce code expirera dans 24 heures.</p>" +
                        "<p>Si vous n'avez pas fait cette demande, veuillez ignorer cet email.</p>" +
                        "</div>";

        helper.setText(htmlContent, true);
        mailSender.send(message);
    }

    public void sendDemandeAccepteeEmail(String to, String nom, String prenom, String tempPassword) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setFrom("votre-email@example.com");
        helper.setTo(to);
        helper.setSubject("Votre demande d'entraîneur a été acceptée");

        String content = String.format(
                "Bonjour %s %s,<br><br>" +
                        "Nous avons le plaisir de vous informer que votre demande pour devenir entraîneur a été acceptée.<br>" +
                        "Vous pouvez maintenant vous connecter à votre espace entraîneur avec les identifiants suivants :<br><br>" +
                        "Email : %s<br>" +
                        "Mot de passe temporaire : %s<br><br>" +
                        "Pour des raisons de sécurité, nous vous recommandons de changer votre mot de passe dès votre première connexion.<br><br>" +
                        "Cordialement,<br>" +
                        "L'équipe de gestion",
                prenom, nom, to, tempPassword
        );

        helper.setText(content, true);
        mailSender.send(message);
    }

    public void sendDemandeRefuseeEmail(String to, String nom, String prenom) throws MessagingException {
        MimeMessage message = mailSender.createMimeMessage();
        MimeMessageHelper helper = new MimeMessageHelper(message, true, "UTF-8");

        helper.setTo(to);
        helper.setSubject("Réponse à votre demande d'entraînement");

        String htmlContent =
                "<div style='font-family: Arial, sans-serif; max-width: 600px; margin: 0 auto; padding: 20px; border: 1px solid #e0e0e0; border-radius: 5px;'>" +
                        "<h2 style='color: #0088cc;'>Cher(e) " + prenom + " " + nom + ",</h2>" +
                        "<p>Nous regrettons de vous informer que votre demande d'entraînement n'a pas pu être acceptée à ce moment.</p>" +
                        "<p>Nous vous remercions de l'intérêt que vous portez à notre plateforme et nous vous encourageons à postuler à nouveau à l'avenir.</p>" +
                        "<p>Si vous avez des questions, n'hésitez pas à nous contacter.</p>" +
                        "</div>";

        helper.setText(htmlContent, true);
        mailSender.send(message);
    }
}
