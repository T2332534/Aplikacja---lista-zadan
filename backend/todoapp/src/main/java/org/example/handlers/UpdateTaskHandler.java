package org.example.handlers;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.example.database.DatabaseConnection;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class UpdateTaskHandler extends BaseHandler {

    @Override
    protected void handleRequest(HttpExchange exchange) throws IOException {
        if (!"PUT".equals(exchange.getRequestMethod())) {
            sendResponse(exchange, createErrorResponse("Method not allowed"), 405);
            return;
        }

        try {
            String requestBody = getRequestBody(exchange);
            JsonObject json = JsonParser.parseString(requestBody).getAsJsonObject();

            String email = json.get("email").getAsString();
            int taskId = json.get("taskId").getAsInt();
            boolean done = json.get("done").getAsBoolean();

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

                String updateSql = "UPDATE tasks SET done = ? WHERE id = ? AND user_id = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                updateStmt.setBoolean(1, done);
                updateStmt.setInt(2, taskId);
                updateStmt.setInt(3, userId);
                int rowsUpdated = updateStmt.executeUpdate();

                if (rowsUpdated == 0) {
                    sendResponse(exchange, createErrorResponse("Zadanie nie istnieje"), 404);
                    return;
                }

                sendResponse(exchange, createSuccessResponse("Zaktualizowano zadanie"), 200);
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, createErrorResponse("Błąd serwera"), 500);
        }
    }
}