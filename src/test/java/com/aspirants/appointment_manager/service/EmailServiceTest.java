package com.aspirants.appointment_manager.service;

import jakarta.mail.Session;
import jakarta.mail.internet.InternetAddress;
import jakarta.mail.internet.MimeMessage;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.mail.javamail.JavaMailSender;

import java.util.Properties;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
public class EmailServiceTest {

    @Mock
    private JavaMailSender mailSender;

    @Test
    void sendOtp_SendsSmtpMessage() throws Exception {
        MimeMessage mimeMessage = new MimeMessage(Session.getInstance(new Properties()));
        when(mailSender.createMimeMessage()).thenReturn(mimeMessage);

        EmailService emailService = new EmailService(
                mailSender,
                "no-reply@appointment-manager.local",
                "Appointment Manager",
                300);

        emailService.sendOtp("user@example.com", "123456");

        ArgumentCaptor<MimeMessage> messageCaptor = ArgumentCaptor.forClass(MimeMessage.class);
        verify(mailSender).send(messageCaptor.capture());

        MimeMessage sentMessage = messageCaptor.getValue();
        assertEquals("Appointment Manager verification code", sentMessage.getSubject());
        assertEquals("user@example.com", ((InternetAddress) sentMessage.getAllRecipients()[0]).getAddress());
        assertEquals("no-reply@appointment-manager.local", ((InternetAddress) sentMessage.getFrom()[0]).getAddress());
        assertTrue(sentMessage.getContent().toString().contains("123456"));
        assertTrue(sentMessage.getContent().toString().contains("valid for 5 minutes"));
    }
}
