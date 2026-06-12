package com.ecommerce.auth.service;

import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.SimpleMailMessage;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.scheduling.annotation.Async;
import org.springframework.stereotype.Service;

@Slf4j
@Service
@RequiredArgsConstructor
public class EmailService {

    private final JavaMailSender mailSender;

    @Value("${app.frontend-url:http://localhost:3000}")
    private String frontendUrl;

    @Async
    public void sendVerificationEmail(String to, String token, String username) {
        try {
            String verificationUrl = frontendUrl + "/verify-email?token=" + token;
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("Verify Your Email - E-Commerce Platform");
            message.setText(String.format(
                "Hello %s,\n\nPlease verify your email by clicking the link below:\n%s\n\nThis link expires in 24 hours.\n\nBest regards,\nE-Commerce Platform Team",
                username, verificationUrl
            ));
            mailSender.send(message);
            log.info("Verification email sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send verification email to: {}", to, e);
        }
    }

    @Async
    public void sendPasswordResetEmail(String to, String token, String username) {
        try {
            String resetUrl = frontendUrl + "/reset-password?token=" + token;
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("Password Reset - E-Commerce Platform");
            message.setText(String.format(
                "Hello %s,\n\nYou requested a password reset. Click the link below:\n%s\n\nThis link expires in 1 hour.\n\nIf you did not request this, please ignore this email.\n\nBest regards,\nE-Commerce Platform Team",
                username, resetUrl
            ));
            mailSender.send(message);
            log.info("Password reset email sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send password reset email to: {}", to, e);
        }
    }

    @Async
    public void sendAccountLockedEmail(String to, String username, int lockMinutes) {
        try {
            SimpleMailMessage message = new SimpleMailMessage();
            message.setTo(to);
            message.setSubject("Account Locked - E-Commerce Platform");
            message.setText(String.format(
                "Hello %s,\n\nYour account has been locked due to multiple failed login attempts.\nIt will be unlocked in %d minutes.\n\nIf you did not attempt to login, please contact support.\n\nBest regards,\nE-Commerce Platform Team",
                username, lockMinutes
            ));
            mailSender.send(message);
            log.info("Account locked email sent to: {}", to);
        } catch (Exception e) {
            log.error("Failed to send account locked email to: {}", to, e);
        }
    }
}