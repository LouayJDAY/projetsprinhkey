package com.louay.animaux.util;

import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;

@Service
public class EmailService implements EmailSender {

    @Autowired
    private JavaMailSender mailSender;

    @Override
    public void sendEmail(String to, String email) {
        try {
            // Log du code pour debugging
            System.out.println("=== EMAIL DE VERIFICATION ===");
            System.out.println("To: " + to);
            System.out.println("Content: " + email);
            System.out.println("============================");

            // Envoi réel de l'email
            MimeMessage mimeMessage = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(mimeMessage, "utf-8");
            helper.setText(email, true);
            helper.setTo(to);
            helper.setSubject("Confirmez votre email - MesAnimaux");
            helper.setFrom("louayjday09@gmail.com");
            mailSender.send(mimeMessage);

            System.out.println("Email envoyé avec succès à : " + to);

        } catch (Exception e) {
            System.err.println("Erreur lors de l'envoi de l'email : " + e.getMessage());
            e.printStackTrace();
            throw new IllegalStateException("Échec de l'envoi de l'email", e);
        }
    }
}