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

public class ResendVerificationHandler extends BaseHandler {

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

            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "SELECT id, email_verified FROM users WHERE email = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, email);
                ResultSet rs = stmt.executeQuery();

                if (!rs.next()) {
                    sendResponse(exchange, createErrorResponse("Użytkownik nie istnieje"), 404);
                    return;
                }

                boolean emailVerified = rs.getBoolean("email_verified");

                if (emailVerified) {
                    sendResponse(exchange, createErrorResponse("Email jest już zweryfikowany"), 400);
                    return;
                }

                String newToken = EmailService.generateVerificationToken();

                String updateSql = "UPDATE users SET verification_token = ? WHERE email = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                updateStmt.setString(1, newToken);
                updateStmt.setString(2, email);
                updateStmt.executeUpdate();

                boolean emailSent = EmailService.sendVerificationEmail(email, newToken);

                JsonObject responseData = new JsonObject();
                responseData.addProperty("emailSent", emailSent);

                String message = emailSent ?
                        "Wysłano nowy email weryfikacyjny" :
                        "Nie udało się wysłać emaila weryfikacyjnego";

                sendResponse(exchange, createDataResponse(message, responseData), 200);
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, createErrorResponse("Błąd serwera"), 500);
        }
    }
}