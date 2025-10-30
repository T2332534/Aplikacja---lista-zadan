package org.example.handlers;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.example.database.DatabaseConnection;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class LoginHandler extends BaseHandler {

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

            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "SELECT id, password, email_verified FROM users WHERE email = ?";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, email);
                ResultSet rs = stmt.executeQuery();

                if (!rs.next()) {
                    sendResponse(exchange, createErrorResponse("Użytkownik nie istnieje"), 401);
                    return;
                }

                String storedPassword = rs.getString("password");
                boolean emailVerified = rs.getBoolean("email_verified");

                if (!storedPassword.equals(password)) {
                    sendResponse(exchange, createErrorResponse("Błędne hasło"), 401);
                    return;
                }

                if (!emailVerified) {
                    JsonObject responseData = new JsonObject();
                    responseData.addProperty("emailVerified", false);
                    responseData.addProperty("email", email);
                    sendResponse(exchange, createDataResponse("Email niezweryfikowany", responseData), 403);
                    return;
                }

                JsonObject responseData = new JsonObject();
                responseData.addProperty("emailVerified", true);
                responseData.addProperty("email", email);

                sendResponse(exchange, createDataResponse("Logowanie udane!", responseData), 200);
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, createErrorResponse("Błąd serwera"), 500);
        }
    }
}