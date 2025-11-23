package jensen.quyen.chatapp.server;

import jensen.quyen.chatapp.ClientHandler;

import java.io.IOException;
import java.net.ServerSocket;
import java.net.Socket;
import java.util.Collections;
import java.util.HashSet;
import java.util.Set;

public class ChatServer {
    private final int port;
    private ServerSocket serverSocket;
    private final Set<ClientHandler> clients = Collections.synchronizedSet(new HashSet<>());

    public ChatServer(int port) {
        this.port = port;
    }

    public void start() throws IOException {
        serverSocket = new ServerSocket(port);
        System.out.println("Server startad på port " + port);

        while (!serverSocket.isClosed()) {
            Socket socket = serverSocket.accept();
            ClientHandler handler = new ClientHandler(socket, this);
            clients.add(handler);
            new Thread(handler).start();
        }
    }

    public void removeClient(ClientHandler handler) {
        clients.remove(handler);
        System.out.println("Klient borttagen. Kvar: " + clients.size());
    }

    public void broadcast(String text, ClientHandler from) {
        String msg = from.getUser() != null ? from.getUser().getUsername() + ": " + text : text;
        synchronized (clients) {
            for (ClientHandler c : clients) {
                // Skicka bara om klienten är inloggad
                if (c.getUser() != null) {
                    c.sendMessage(msg);
                }
            }
        }
    }
}
