package backend;

import com.sun.net.httpserver.HttpServer;
import java.io.IOException;
import java.net.InetSocketAddress;

public class BackendServer {

    public static void main(String[] args) throws IOException {

        // Start HTTP server
        HttpServer server = HttpServer.create(new InetSocketAddress(8080), 0);

        server.createContext("/register", new RegisterHandler());
        server.createContext("/login", new LoginHandler());
        server.createContext("/users", new UsersHandler());
        server.createContext("/messages", new MessagesHandler());

        server.setExecutor(null);
        System.out.println("HTTP Backend running on http://0.0.0.0:8080");
        server.start();

        // WebSocket
        ChatWebSocketServer wsServer = new ChatWebSocketServer(8081);
        wsServer.start();
        System.out.println("WebSocket running on ws://0.0.0.0:8081/?userId=ID");
    }
}
