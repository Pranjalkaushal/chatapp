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
import java.sql.ResultSet;

public class LoginHandler implements HttpHandler {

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
                System.out.println("Received Login Body: " + body);

                String[] parts = body.split(";");
                String email = parts[0];
                String password = parts[1];

                Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD);

                PreparedStatement ps = conn.prepareStatement(
                        "SELECT u_id, u_name, u_emailID FROM register WHERE u_emailID = ? AND u_password = ?"
                );

                ps.setString(1, email);
                ps.setString(2, password);

                ResultSet rs = ps.executeQuery();

                if (rs.next()) {
                    int userId = rs.getInt("u_id");
                    String username = rs.getString("u_name");
                    String emailDb = rs.getString("u_emailID");

                    response = "OK;" + userId + ";" + username + ";" + emailDb;
                } else {
                    response = "FAIL";
                }
            }

        } catch (Exception e) {
            e.printStackTrace();
            response = "ERROR: " + e.getMessage();
            statusCode = 500;
        }

        exchange.sendResponseHeaders(statusCode, response.getBytes().length);
        OutputStream os = exchange.getResponseBody();
        os.write(response.getBytes());
        os.close();
    }
}
