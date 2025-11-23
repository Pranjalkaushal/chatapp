package backend;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.net.URI;
import java.sql.*;

public class UsersHandler implements HttpHandler {

    private static final String DB_URL =
            "jdbc:mysql://mysql-66f8b-pranjalkaushal9-a1d.c.aivencloud.com:20329/defaultdb?ssl-mode=REQUIRED";
    private static final String DB_USER = "avnadmin";
    private static final String DB_PASSWORD = "AVNS_hizyhZodXqR1KTuHTpd";

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        String response = "";
        int statusCode = 200;

        try {
            if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
                response = "ERROR: Invalid method";
                statusCode = 405;
            } else {
                URI uri = exchange.getRequestURI();
                String query = uri.getQuery(); // e.g. "currentUserId=3"
                int currentUserId = -1;

                if (query != null && query.startsWith("currentUserId=")) {
                    currentUserId = Integer.parseInt(query.substring("currentUserId=".length()));
                } else {
                    throw new RuntimeException("Missing currentUserId");
                }

                Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);

                PreparedStatement ps = conn.prepareStatement(
                        "SELECT u_id, u_name, u_emailID FROM register WHERE u_id <> ?"
                );
                ps.setInt(1, currentUserId);

                ResultSet rs = ps.executeQuery();

                // Format: OK|id,name,email|id2,name2,email2|...
                StringBuilder sb = new StringBuilder("OK");
                while (rs.next()) {
                    int id = rs.getInt("u_id");
                    String name = rs.getString("u_name");
                    String email = rs.getString("u_emailID");

                    sb.append("|")
                      .append(id).append(",")
                      .append(name).append(",")
                      .append(email);
                }

                response = sb.toString();
            }

        } catch (Exception e) {
            e.printStackTrace();
            response = "ERROR: " + e.getMessage();
            statusCode = 500;
        }

        exchange.sendResponseHeaders(statusCode, response.getBytes().length);
        try (OutputStream os = exchange.getResponseBody()) {
            os.write(response.getBytes());
        }
    }
}
