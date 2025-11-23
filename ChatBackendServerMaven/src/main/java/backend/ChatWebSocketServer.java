package backend;

import org.java_websocket.server.WebSocketServer;
import org.java_websocket.handshake.ClientHandshake;
import org.java_websocket.WebSocket;

import java.net.InetSocketAddress;
import java.sql.Connection;
import java.sql.DriverManager;
import java.sql.PreparedStatement;
import java.util.Map;
import java.util.concurrent.ConcurrentHashMap;

public class ChatWebSocketServer extends WebSocketServer {

    private static final String DB_URL =
            "jdbc:mysql://mysql-66f8b-pranjalkaushal9-a1d.c.aivencloud.com:20329/defaultdb?ssl-mode=REQUIRED";
    private static final String DB_USER = "avnadmin";
    private static final String DB_PASSWORD = "AVNS_hizyhZodXqR1KTuHTpd";

    // userId -> socket
    private static final Map<Integer, WebSocket> userSockets = new ConcurrentHashMap<>();
    // socket -> userId
    private static final Map<WebSocket, Integer> socketUsers = new ConcurrentHashMap<>();

    public ChatWebSocketServer(int port) {
        super(new InetSocketAddress(port));
        System.out.println("Chat WebSocket server created on port " + port);
    }

    @Override
    public void onOpen(WebSocket conn, ClientHandshake handshake) {
        try {
            String resource = handshake.getResourceDescriptor(); // like "/?userId=3"
            System.out.println("WS onOpen resource: " + resource);

            int userId = parseUserId(resource);
            if (userId <= 0) {
                System.out.println("Invalid userId on connection, closing.");
                conn.close();
                return;
            }

            userSockets.put(userId, conn);
            socketUsers.put(conn, userId);

            System.out.println("User " + userId + " connected via WebSocket.");

        } catch (Exception e) {
            e.printStackTrace();
            conn.close();
        }
    }

    @Override
    public void onMessage(WebSocket conn, String message) {
        // Expected: "senderId;receiverId;text"
        try {
            System.out.println("WS received: " + message);
            String[] parts = message.split(";", 3);
            if (parts.length != 3) return;

            int senderId = Integer.parseInt(parts[0]);
            int receiverId = Integer.parseInt(parts[1]);
            String text = parts[2];

            // Save to DB
            saveMessageToDb(senderId, receiverId, text);

            // Forward only to receiver
            WebSocket receiverSocket = userSockets.get(receiverId);
            if (receiverSocket != null && receiverSocket.isOpen()) {
                receiverSocket.send(message);
            }

            // Broadcast back to sender ONLY if receiver != sender
            WebSocket senderSocket = userSockets.get(senderId);
            if (senderSocket != null && senderSocket.isOpen()) {
                senderSocket.send(message);
            }

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    @Override
    public void onClose(WebSocket conn, int code, String reason, boolean remote) {
        Integer uid = socketUsers.remove(conn);
        if (uid != null) {
            userSockets.remove(uid);
            System.out.println("User " + uid + " disconnected from WebSocket.");
        }
    }

    @Override
    public void onError(WebSocket conn, Exception ex) {
        ex.printStackTrace();
    }

    @Override
    public void onStart() {
        System.out.println("Chat WebSocket server started.");
    }

    private int parseUserId(String resource) {
        if (resource == null) return -1;
        int idx = resource.indexOf("userId=");
        if (idx == -1) return -1;
        try { return Integer.parseInt(resource.substring(idx + 7)); }
        catch (Exception e) { return -1; }
    }

    private void saveMessageToDb(int senderId, int receiverId, String text) {
        try (Connection conn = DriverManager.getConnection(DB_URL, DB_USER, DB_PASSWORD)) {
            PreparedStatement ps = conn.prepareStatement(
                    "INSERT INTO messages (sender_id, receiver_id, message_text) VALUES (?, ?, ?)"
            );
            ps.setInt(1, senderId);
            ps.setInt(2, receiverId);
            ps.setString(3, text);
            ps.executeUpdate();
            ps.close();
        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    public static void main(String[] args) {
        ChatWebSocketServer server = new ChatWebSocketServer(8081);
        server.start();
        System.out.println("Chat WebSocket server running at ws://localhost:8081");
    }
}
