package org.example.handlers;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.example.database.DatabaseConnection;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class AddTaskHandler extends BaseHandler {

    @Override
    protected void handleRequest(HttpExchange exchange) throws IOException {
        if (!"POST".equals(exchange.getRequestMethod())) {
            sendResponse(exchange, createErrorResponse("Method not allowed"), 405);
            return;
        }

        try {
            String requestBody = getRequestBody(exchange);
            JsonObject json = JsonParser.parseString(requestBody).getAsJsonObject();

            String email = json.get("email").getAsString();
            String text = json.get("text").getAsString();

            try (Connection conn = DatabaseConnection.getConnection()) {
                String userIdSql = "SELECT id FROM users WHERE email = ?";
                PreparedStatement userIdStmt = conn.prepareStatement(userIdSql);
                userIdStmt.setString(1, email);
                ResultSet userIdRs = userIdStmt.executeQuery();

                if (!userIdRs.next()) {
                    sendResponse(exchange, createErrorResponse("Użytkownik nie istnieje"), 404);
                    return;
                }

                int userId = userIdRs.getInt("id");

                String insertSql = "INSERT INTO tasks (user_id, text) VALUES (?, ?)";
                PreparedStatement insertStmt = conn.prepareStatement(insertSql);
                insertStmt.setInt(1, userId);
                insertStmt.setString(2, text);
                insertStmt.executeUpdate();

                sendResponse(exchange, createSuccessResponse("Dodano zadanie"), 200);
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, createErrorResponse("Błąd serwera"), 500);
        }
    }
}