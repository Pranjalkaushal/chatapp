package backend;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;

public class RegisterHandler implements HttpHandler {

    private static final String DB_URL =
            "jdbc:mysql://mysql-66f8b-pranjalkaushal9-a1d.c.aivencloud.com:20329/defaultdb?ssl-mode=REQUIRED";
    private static final String DB_USER = "avnadmin";
    private static final String DB_PASSWORD = "AVNS_hizyhZodXqR1KTuHTpd";

    @Override
    public void handle(HttpExchange exchange) throws IOException {

        String response = "";
        int statusCode = 200;

        try {
            if (!exchange.getRequestMethod().equalsIgnoreCase("POST")) {
                response = "ERROR: Invalid request method";
                statusCode = 405;
            } else {
                BufferedReader reader = new BufferedReader(
                        new InputStreamReader(exchange.getRequestBody(), "UTF-8"));
                String body = reader.readLine();
                System.out.println("Received Register Body: " + body);  // DEBUG

                if (body == null || body.trim().isEmpty()) {
                    throw new RuntimeException("Empty request body received");
                }

                String[] parts = body.split(";");
                if (parts.length != 5) {
                    throw new RuntimeException("Invalid request format received");
                }

                String name = parts[0];
                String email = parts[1];
                String gender = parts[2];
                String phone = parts[3];
                String password = parts[4];

                Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);

                PreparedStatement ps = conn.prepareStatement(
                        "INSERT INTO register (u_name, u_emailID, u_gender, u_phoneno, u_password) VALUES (?, ?, ?, ?, ?)"
                );
                ps.setString(1, name);
                ps.setString(2, email);
                ps.setString(3, gender);
                ps.setString(4, phone);
                ps.setString(5, password);

                ps.executeUpdate();

                response = "OK";
            }

        } catch (Exception e) {
            e.printStackTrace();  // PRINT FULL ERROR IN CONSOLE
            response = "ERROR: " + e.getMessage();
            statusCode = 500;
        }

        exchange.sendResponseHeaders(statusCode, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }
}
