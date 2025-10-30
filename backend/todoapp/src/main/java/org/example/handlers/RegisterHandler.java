package org.example.handlers;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.example.database.DatabaseConnection;
import org.example.services.EmailService;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.util.regex.Pattern;

public class RegisterHandler extends BaseHandler {

    private static final Pattern EMAIL_PATTERN = Pattern.compile(
            "^[A-Za-z0-9+_.-]+@[A-Za-z0-9.-]+\\.[A-Za-z]{2,}$"
    );

    @Override
    protected void handleRequest(HttpExchange exchange) throws IOException {
        if (!"POST".equals(exchange.getRequestMethod())) {
            sendResponse(exchange, createErrorResponse("Method not allowed"), 405);
            return;
        }

        try {
            String requestBody = getRequestBody(exchange);
            JsonObject json = JsonParser.parseString(requestBody).getAsJsonObject();

            String email = json.get("email").getAsString().toLowerCase().trim();
            String password = json.get("password").getAsString();

            // Walidacja email
            if (!isValidEmail(email)) {
                sendResponse(exchange, createErrorResponse("Nieprawidłowy format email"), 400);
                return;
            }

            // Walidacja hasła
            if (password.length() < 3) {
                sendResponse(exchange, createErrorResponse("Hasło musi mieć co najmniej 3 znaki"), 400);
                return;
            }

            // Sprawdź czy użytkownik już istnieje
            try (Connection conn = DatabaseConnection.getConnection()) {
                String checkUserSql = "SELECT id FROM users WHERE email = ?";
                PreparedStatement checkStmt = conn.prepareStatement(checkUserSql);
                checkStmt.setString(1, email);
                ResultSet rs = checkStmt.executeQuery();

                if (rs.next()) {
                    sendResponse(exchange, createErrorResponse("Użytkownik już istnieje"), 400);
                    return;
                }

                String verificationToken = EmailService.generateVerificationToken();

                String insertSql = "INSERT INTO users (email, password, verification_token) VALUES (?, ?, ?)";
                PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                insertStmt.setString(1, email);
                insertStmt.setString(2, password); // W prawdziwej aplikacji powinno być hashowanie!
                insertStmt.setString(3, verificationToken);
                insertStmt.executeUpdate();

                boolean emailSent = EmailService.sendVerificationEmail(email, verificationToken);

                JsonObject responseData = new JsonObject();
                responseData.addProperty("emailSent", emailSent);
                responseData.addProperty("email", email);

                String message = emailSent ?
                        "Rejestracja udana! Wysłaliśmy email weryfikacyjny." :
                        "Rejestracja udana, ale nie udało się wysłać emaila weryfikacyjnego.";

                sendResponse(exchange, createDataResponse(message, responseData), 200);
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, createErrorResponse("Błąd serwera"), 500);
        }
    }

    private boolean isValidEmail(String email) {
        return EMAIL_PATTERN.matcher(email).matches();
    }
}