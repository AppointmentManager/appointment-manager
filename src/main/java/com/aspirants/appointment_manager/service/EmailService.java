package com.aspirants.appointment_manager.service;

import jakarta.mail.MessagingException;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;
import org.springframework.beans.factory.annotation.Value;
import org.springframework.mail.MailException;
import org.springframework.mail.javamail.JavaMailSender;
import org.springframework.mail.javamail.MimeMessageHelper;
import org.springframework.stereotype.Service;

import java.io.UnsupportedEncodingException;
import java.nio.charset.StandardCharsets;

@Service
public class EmailService {

    private static final Logger logger = LoggerFactory.getLogger(EmailService.class);
    private static final String OTP_SUBJECT = "Appointment Manager verification code";

    private final JavaMailSender mailSender;
    private final String fromAddress;
    private final String fromName;
    private final Integer otpExpirationSeconds;

    public EmailService(
            JavaMailSender mailSender,
            @Value("${app.mail.from}") String fromAddress,
            @Value("${app.mail.from-name}") String fromName,
            @Value("${otp.expiration}") Integer otpExpirationSeconds) {
        this.mailSender = mailSender;
        this.fromAddress = fromAddress;
        this.fromName = fromName;
        this.otpExpirationSeconds = otpExpirationSeconds;
    }

    /**
     * Send OTP email using the configured SMTP server.
     */
    public void sendOtp(String emailId, String otp) {
        try {
            MimeMessage message = mailSender.createMimeMessage();
            MimeMessageHelper helper = new MimeMessageHelper(message, false, StandardCharsets.UTF_8.name());

            helper.setTo(emailId);
            helper.setSubject(OTP_SUBJECT);
            helper.setText(buildOtpMessage(otp), false);
            helper.setFrom(buildFromAddress());

            mailSender.send(message);
            logger.info("OTP email sent to {}", emailId);
        } catch (MailException | MessagingException | UnsupportedEncodingException ex) {
            logger.error("Failed to send OTP email to {}", emailId, ex);
            throw new IllegalStateException("Failed to send OTP email", ex);
        }
    }

    private InternetAddress buildFromAddress() throws UnsupportedEncodingException {
        return new InternetAddress(fromAddress, fromName);
    }

    private String buildOtpMessage(String otp) {
        return "Your OTP for Appointment Manager is: " + otp + System.lineSeparator()
                + "This OTP is valid for " + getOtpValidityMinutes() + " minutes." + System.lineSeparator()
                + "If you did not request this code, you can safely ignore this email.";
    }

    private long getOtpValidityMinutes() {
        return Math.max(1, (long) Math.ceil(otpExpirationSeconds / 60.0));
    }
}
