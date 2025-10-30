package org.example.handlers;

import org.example.database.DatabaseConnection;
import com.sun.net.httpserver.HttpExchange;
import java.sql.Connection;
import java.sql.PreparedStatement;
import java.io.IOException;
import java.io.OutputStream;

public class EmailVerificationHandler extends BaseHandler {

    @Override
    protected void handleRequest(HttpExchange exchange) throws IOException {
        if (!"GET".equals(exchange.getRequestMethod())) {
            sendResponse(exchange, createErrorResponse("Method not allowed"), 405);
            return;
        }

        try {
            String query = exchange.getRequestURI().getQuery();
            String token = getParameterFromQuery(query, "token");

            if (token == null || token.isEmpty()) {
                sendHtmlResponse(exchange, """
                    <html>
                        <body style="font-family: Arial, sans-serif; text-align: center; padding: 50px;">
                            <h2 style="color: #dc3545;">Błąd weryfikacji</h2>
                            <p>Brak tokenu weryfikacyjnego.</p>
                            <a href="/login" style="color: #007bff;">Przejdź do logowania</a>
                        </body>
                    </html>
                    """, 400);
                return;
            }

            try (Connection conn = DatabaseConnection.getConnection()) {
                String sql = "SELECT id, email FROM users WHERE verification_token = ? AND email_verified = false";
                PreparedStatement stmt = conn.prepareStatement(sql);
                stmt.setString(1, token);
                var rs = stmt.executeQuery();

                if (!rs.next()) {
                    sendHtmlResponse(exchange, """
                        <html>
                            <body style="font-family: Arial, sans-serif; text-align: center; padding: 50px;">
                                <h2 style="color: #dc3545;">Błąd weryfikacji</h2>
                                <p>Nieprawidłowy lub przedawniony token weryfikacyjny.</p>
                                <a href="/login" style="color: #007bff;">Przejdź do logowania</a>
                            </body>
                        </html>
                        """, 400);
                    return;
                }

                int userId = rs.getInt("id");
                String email = rs.getString("email");

                String updateSql = "UPDATE users SET email_verified = true, verification_token = NULL WHERE id = ?";
                PreparedStatement updateStmt = conn.prepareStatement(updateSql);
                updateStmt.setInt(1, userId);
                updateStmt.executeUpdate();

                sendHtmlResponse(exchange, """
                    <html>
                        <body style="font-family: Arial, sans-serif; text-align: center; padding: 50px;">
                            <h2 style="color: #28a745;">Email zweryfikowany pomyślnie!</h2>
                            <p>Twój email <strong>%s</strong> został pomyślnie zweryfikowany.</p>
                            <p>Możesz się teraz zalogować do aplikacji.</p>
                            <a href="/login" style="display: inline-block; padding: 10px 20px; 
                               background: #007bff; color: white; text-decoration: none; border-radius: 5px;">
                                Przejdź do logowania
                            </a>
                        </body>
                    </html>
                    """.formatted(email), 200);
            }
        } catch (Exception e) {
            e.printStackTrace();
            sendHtmlResponse(exchange, """
                <html>
                    <body style="font-family: Arial, sans-serif; text-align: center; padding: 50px;">
                        <h2 style="color: #dc3545;">Błąd serwera</h2>
                        <p>Wystąpił błąd podczas weryfikacji emaila.</p>
                        <a href="/login" style="color: #007bff;">Przejdź do logowania</a>
                    </body>
                </html>
                """, 500);
        }
    }

    private void sendHtmlResponse(HttpExchange exchange, String html, int statusCode) throws IOException {
        exchange.getResponseHeaders().set("Content-Type", "text/html; charset=utf-8");
        exchange.sendResponseHeaders(statusCode, html.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(html.getBytes());
        os.close();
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