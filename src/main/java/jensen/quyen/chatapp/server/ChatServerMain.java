package jensen.quyen.chatapp.server;

import java.io.IOException;
import java.net.ServerSocket;

public class ChatServerMain {

    public static void main(String[] args) {
        int port = 5555; // startport
        if (args.length > 0) {
            try {
                port = Integer.parseInt(args[0]);
            } catch (NumberFormatException ignored) {}
        }

        final int MAX_TRIES = 100;
        int tries = 0;
        boolean started = false;

        while (!started && tries < MAX_TRIES) {
            if (isPortAvailable(port)) {
                ChatServer server = new ChatServer(port);
                try {
                    System.out.println("Startar server på port " + port + "...");
                    server.start();
                    started = true;
                } catch (IOException e) {
                    System.err.println("Kunde inte starta server: " + e.getMessage());
                    e.printStackTrace();
                    port++; // försök nästa port
                }
            } else {
                System.out.println("Port " + port + " är upptagen. Försöker nästa port...");
                port++;
            }
            tries++;
        }

        if (!started) {
            System.err.println("Kunde inte starta server efter " + MAX_TRIES + " försök.");
        }
    }

    private static boolean isPortAvailable(int port) {
        try (ServerSocket ignored = new ServerSocket(port)) {
            return true;
        } catch (IOException e) {
            return false;
        }
    }
}
