package com.gaurikumari.marketplace.service.impl;

import com.gaurikumari.marketplace.service.EmailService;
import jakarta.mail.MessagingException;
import jakarta.mail.internet.MimeMessage;
import lombok.RequiredArgsConstructor;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;
import org.thymeleaf.TemplateEngine;
import org.thymeleaf.context.Context;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

@Service
@RequiredArgsConstructor
public class EmailServiceImpl implements EmailService {

    private final JavaMailSender mailSender;
    private final TemplateEngine templateEngine;

    @Value("${app.mail.from}")
    private String from;

    @Value("${app.frontend-url}")
    private String frontendUrl;

    @Value("${app.name:Scholar Stack}")
    private String appName;

    @Value("${app.security.verification-token-hours:24}")
    private long verificationHours;

    @Value("${app.security.password-reset-token-minutes:30}")
    private long resetMinutes;

    @Override
    public void sendVerificationEmail(String to, String fullName, String rawToken) {
        Context context = baseContext(fullName);
        context.setVariable("verificationLink", link("/verify-email", rawToken));
        context.setVariable("expiryHours", verificationHours);

        send(to, "Verify your email - " + appName,
                templateEngine.process("email/verification-email", context));
    }

    @Override
    public void sendPasswordResetEmail(String to, String fullName, String rawToken) {
        Context context = baseContext(fullName);
        context.setVariable("resetLink", link("/reset-password", rawToken));
        context.setVariable("expiryMinutes", resetMinutes);

        send(to, "Reset your password - " + appName,
                templateEngine.process("email/password-reset-email", context));
    }

    private Context baseContext(String fullName) {
        Context context = new Context();
        context.setVariable("appName", appName);
        context.setVariable("name", fullName);
        return context;
    }

    // Links point at the FRONTEND page, which then calls the backend API with the token
    private String link(String path, String rawToken) {
        String base = frontendUrl.endsWith("/") ? frontendUrl.substring(0, frontendUrl.length() - 1) : frontendUrl;
        return base + path + "?token=" + URLEncoder.encode(rawToken, StandardCharsets.UTF_8);
    }

    private void send(String to, String subject, String html) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, "UTF-8");
            helper.setFrom(from);
            helper.setTo(to);
            helper.setSubject(subject);
            helper.setText(html, true);
            mailSender.send(message);
        } catch (MessagingException e) {
            throw new IllegalStateException("Could not build email message", e);
        }
    }

}