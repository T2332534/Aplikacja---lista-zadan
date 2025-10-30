package org.example.handlers;

import com.google.gson.JsonObject;
import com.google.gson.JsonParser;
import org.example.database.DatabaseConnection;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class DeleteTaskHandler extends BaseHandler {

    @Override
    protected void handleRequest(HttpExchange exchange) throws IOException {
        if (!"DELETE".equals(exchange.getRequestMethod())) {
            sendResponse(exchange, createErrorResponse("Method not allowed"), 405);
            return;
        }

        try {
            String requestBody = getRequestBody(exchange);
            JsonObject json = JsonParser.parseString(requestBody).getAsJsonObject();

            String email = json.get("email").getAsString();
            int taskId = json.get("taskId").getAsInt();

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

                String checkTaskSql = "SELECT id FROM tasks WHERE id = ? AND user_id = ?";
                PreparedStatement checkTaskStmt = conn.prepareStatement(checkTaskSql);
                checkTaskStmt.setInt(1, taskId);
                checkTaskStmt.setInt(2, userId);
                ResultSet taskRs = checkTaskStmt.executeQuery();

                if (!taskRs.next()) {
                    sendResponse(exchange, createErrorResponse("Zadanie nie istnieje"), 404);
                    return;
                }

                String deleteSql = "DELETE FROM tasks WHERE id = ? AND user_id = ?";
                PreparedStatement deleteStmt = conn.prepareStatement(deleteSql);
                deleteStmt.setInt(1, taskId);
                deleteStmt.setInt(2, userId);
                deleteStmt.executeUpdate();

                sendResponse(exchange, createSuccessResponse("Usunięto zadanie"), 200);
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, createErrorResponse("Błąd serwera"), 500);
        }
    }
}