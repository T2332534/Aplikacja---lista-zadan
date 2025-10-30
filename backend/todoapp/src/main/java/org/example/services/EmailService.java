package org.example.services;

import javax.mail.*;
import javax.mail.internet.*;
import java.util.Properties;
import java.util.UUID;

public class EmailService {
    private static final String SMTP_HOST = "smtp.gmail.com";
    private static final String SMTP_PORT = "587";
    private static final String USERNAME = "todoappver@gmail.com";
    private static final String PASSWORD = "shwrqyyiypqxmqvw";

    public static String generateVerificationToken() {
        return UUID.randomUUID().toString();
    }

    public static boolean sendVerificationEmail(String toEmail, String verificationToken) {
        System.out.println("=== WYSYŁANIE EMAIL WERYFIKACYJNEGO ===");
        System.out.println("Do: " + toEmail);
        System.out.println("Token: " + verificationToken);

        try {
            Properties props = new Properties();
            props.put("mail.smtp.auth", "true");
            props.put("mail.smtp.starttls.enable", "true");
            props.put("mail.smtp.host", SMTP_HOST);
            props.put("mail.smtp.port", SMTP_PORT);
            props.put("mail.smtp.ssl.trust", SMTP_HOST);
            props.put("mail.smtp.connectiontimeout", "10000");
            props.put("mail.smtp.timeout", "10000");

            Session session = Session.getInstance(props, new Authenticator() {
                @Override
                protected PasswordAuthentication getPasswordAuthentication() {
                    return new PasswordAuthentication(USERNAME, PASSWORD);
                }
            });

            Message message = new MimeMessage(session);
            message.setFrom(new InternetAddress(USERNAME));
            message.setRecipients(Message.RecipientType.TO, InternetAddress.parse(toEmail));
            message.setSubject("Weryfikacja email - Todo App");

            String verificationLink = "http://localhost:8080/verify-email?token=" + verificationToken;

            String emailContent = """
                <!DOCTYPE html>
                <html>
                <head>
                    <meta charset="UTF-8">
                    <style>
                        body { font-family: Arial, sans-serif; line-height: 1.6; color: #333; }
                        .container { max-width: 600px; margin: 0 auto; padding: 20px; }
                        .header { background: #007bff; color: white; padding: 20px; text-align: center; }
                        .content { padding: 20px; background: #f9f9f9; }
                        .button { display: inline-block; padding: 12px 24px; background: #007bff; 
                                 color: white; text-decoration: none; border-radius: 5px; margin: 20px 0; }
                        .footer { text-align: center; padding: 20px; font-size: 12px; color: #666; }
                    </style>
                </head>
                <body>
                    <div class="container">
                        <div class="header">
                            <h1>Todo App</h1>
                        </div>
                        <div class="content">
                            <h2>Witaj!</h2>
                            <p>Dziękujemy za rejestrację w naszej aplikacji Todo App.</p>
                            <p>Aby aktywować swoje konto, kliknij poniższy przycisk:</p>
                            <p style="text-align: center;">
                                <a href="%s" class="button">Zweryfikuj Email</a>
                            </p>
                            <p>Jeśli przycisk nie działa, skopiuj i wklej poniższy link w przeglądarce:</p>
                            <p style="word-break: break-all; background: #eee; padding: 10px; border-radius: 5px;">
                                %s
                            </p>
                            <p>Link jest ważny przez 24 godziny.</p>
                        </div>
                        <div class="footer">
                            <p>Jeśli nie zakładałeś konta, zignoruj tę wiadomość.</p>
                        </div>
                    </div>
                </body>
                </html>
                """.formatted(verificationLink, verificationLink);

            message.setContent(emailContent, "text/html; charset=utf-8");

            Transport.send(message);

            System.out.println("=== EMAIL WYSŁANY POMYŚLNIE ===");
            System.out.println("Weryfikacja wysłana na: " + toEmail);
            return true;

        } catch (Exception e) {
            System.err.println("=== BŁĄD WYSYŁANIA EMAIL ===");
            System.err.println("Error: " + e.getMessage());
            return false;
        }
    }
}