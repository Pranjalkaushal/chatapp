package backend;

import com.sun.net.httpserver.HttpExchange;
import com.sun.net.httpserver.HttpHandler;

import java.io.IOException;
import java.io.OutputStream;
import java.sql.*;

public class MessagesHandler implements HttpHandler {

    private static final String DB_URL =
            "jdbc:mysql://mysql-66f8b-pranjalkaushal9-a1d.c.aivencloud.com:20329/defaultdb?ssl-mode=REQUIRED";
    private static final String DB_USER = "avnadmin";
    private static final String DB_PASSWORD = "AVNS_hizyhZodXqR1KTuHTpd";

    @Override
    public void handle(HttpExchange exchange) throws IOException {
        if (!exchange.getRequestMethod().equalsIgnoreCase("GET")) {
            exchange.sendResponseHeaders(405, -1);
            return;
        }

        String query = exchange.getRequestURI().getQuery();
        System.out.println("Messages query: " + query);

        int senderId = -1, receiverId = -1;
        for (String part : query.split("&")) {
            String[] p = part.split("=");
            if (p[0].equals("sender")) senderId = Integer.parseInt(p[1]);
            if (p[0].equals("receiver")) receiverId = Integer.parseInt(p[1]);
        }

        StringBuilder response = new StringBuilder();

        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            PreparedStatement ps = conn.prepareStatement(
                    "SELECT sender_id, receiver_id, message FROM messages " +
                            "WHERE (sender_id=? AND receiver_id=?) OR (sender_id=? AND receiver_id=?) ORDER BY id"
            );
            ps.setInt(1, senderId);
            ps.setInt(2, receiverId);
            ps.setInt(3, receiverId);
            ps.setInt(4, senderId);

            ResultSet rs = ps.executeQuery();
            while (rs.next()) {
                response.append(rs.getInt("sender_id")).append(";")
                        .append(rs.getInt("receiver_id")).append(";")
                        .append(rs.getString("message")).append("\n");
            }

        } catch (Exception e) {
            e.printStackTrace();
            exchange.sendResponseHeaders(500, -1);
            return;
        }

        byte[] resp = response.toString().getBytes();
        exchange.sendResponseHeaders(200, resp.length);
        OutputStream os = exchange.getResponseBody();
        os.write(resp);
        os.close();
    }
}
