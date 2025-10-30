package org.example.handlers;

import com.google.gson.JsonArray;
import com.google.gson.JsonObject;
import org.example.database.DatabaseConnection;
import com.sun.net.httpserver.HttpExchange;

import java.io.IOException;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;

public class TasksHandler extends BaseHandler {

    @Override
    protected void handleRequest(HttpExchange exchange) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            sendResponse(exchange, createErrorResponse("Method not allowed"), 405);
            return;
        }

        try {
            String query = exchange.getRequestURI().getQuery();
            String email = getParameterFromQuery(query, "email");

            if (email == null) {
                sendResponse(exchange, createErrorResponse("Brak parametru email"), 400);
                return;
            }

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

                String tasksSql = "SELECT id, text, done FROM tasks WHERE user_id = ? ORDER BY id";
                PreparedStatement tasksStmt = conn.prepareStatement(tasksSql);
                tasksStmt.setInt(1, userId);
                ResultSet tasksRs = tasksStmt.executeQuery();

                JsonArray tasksArray = new JsonArray();
                while (tasksRs.next()) {
                    JsonObject task = new JsonObject();
                    task.addProperty("id", tasksRs.getInt("id"));
                    task.addProperty("text", tasksRs.getString("text"));
                    task.addProperty("done", tasksRs.getBoolean("done"));
                    tasksArray.add(task);
                }

                JsonObject response = new JsonObject();
                response.addProperty("success", true);
                response.add("tasks", tasksArray);

                sendResponse(exchange, response.toString(), 200);
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendResponse(exchange, createErrorResponse("Błąd serwera"), 500);
        }
    }
    private String getParameterFromQuery(String query, String paramName) {
        if (query == null) return null;
        String[] pairs = query.split("&");
        for (String pair : pairs) {
            String[] keyValue = pair.split("=");
            if (keyValue.length == 2 && keyValue[0].equals(paramName)) {
                return keyValue[1];
            }
        }
        return null;
    }
}