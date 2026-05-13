package com.propertymanagement.services;

import jakarta.mail.*;
import jakarta.mail.internet.*;
import java.util.Properties;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

/**
 * Service to handle sending emails (OTPs, notifications).
 * Uses Jakarta Mail.
 */
public class EmailService {
    // IMPORTANT: The user must update these with real SMTP credentials for this to work.
    // For Gmail, use an "App Password" from your Google Account settings.
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";
    private static final String SENDER_EMAIL = "your-email@gmail.com"; 
    private static final String SENDER_PASSWORD = "your-app-password"; 

    private static final ExecutorService executor = Executors.newSingleThreadExecutor();

    public static void sendOTPAsync(String recipientEmail, String otp) {
        executor.submit(() -> {
            try {
                sendOTP(recipientEmail, otp);
                System.out.println("OTP sent successfully to " + recipientEmail);
            } catch (Exception e) {
                System.err.println("Failed to send email: " + e.getMessage());
                // In a real app, you might show a notification here.
            }
        });
    }

    public static void sendOTP(String recipientEmail, String otp) throws MessagingException {
        Properties props = new Properties();
        props.put("mail.smtp.auth", "true");
        props.put("mail.smtp.starttls.enable", "true");
        props.put("mail.smtp.host", SMTP_HOST);
        props.put("mail.smtp.port", SMTP_PORT);
        props.put("mail.smtp.ssl.protocols", "TLSv1.2");

        Session session = Session.getInstance(props, new Authenticator() {
            @Override
            protected PasswordAuthentication getPasswordAuthentication() {
                return new PasswordAuthentication(SENDER_EMAIL, SENDER_PASSWORD);
            }
        });

        Message message = new MimeMessage(session);
        message.setFrom(new InternetAddress(SENDER_EMAIL));
        message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(recipientEmail));
        message.setSubject("Property Management - Security OTP");
        
        String content = "Hello,\n\n" +
                         "Your One-Time Password (OTP) for password reset is: " + otp + "\n\n" +
                         "Please enter this code in the application to verify your identity.\n\n" +
                         "If you did not request this, please ignore this email.\n\n" +
                         "Regards,\n" +
                         "Property Management System";
        
        message.setText(content);
        Transport.send(message);
    }
}
