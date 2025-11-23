package jensen.quyen.chatapp.server;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Set;
import java.util.concurrent.ConcurrentHashMap;

public class ChatServer {

    private final int port;
    private final Set<ClientHandler> clients = ConcurrentHashMap.newKeySet();

    public ChatServer(int port) {
        this.port = port;
    }

    public void start() {
        System.out.println("Server startar på port " + port + "...");
        try (ServerSocket serverSocket = new ServerSocket(port)) {
            while (true) {
                Socket clientSocket = serverSocket.accept();
                ClientHandler handler = new ClientHandler(clientSocket, this);
                clients.add(handler);
                new Thread(handler).start();
            }
        } catch (IOException e) {
            e.printStackTrace();
        }
    }

    void broadcast(String message, ClientHandler sender) {
        String username = sender.getUser() != null ? sender.getUser().getUsername() : "Okänd";
        System.out.println("Meddelande från " + username + ": " + message);

        for (ClientHandler client : clients) {
            if (client != sender) {
                client.sendMessage(username + ": " + message);
            }
        }
    }

    void removeClient(ClientHandler client) {
        clients.remove(client);
        String username = client.getUser() != null ? client.getUser().getUsername() : "Okänd";
        System.out.println(username + " kopplade från.");
    }
}
