package jensen.quyen.chatapp.client;

import java.io.BufferedReader;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;

public class ChatClient {
    private final String host;
    private final int port;

    public ChatClient(String host, int port) {
        this.host = host;
        this.port = port;
    }

    public void start() {
        try (Socket socket = new Socket(host, port);
             BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             BufferedReader console = new BufferedReader(new InputStreamReader(System.in));
             PrintWriter out = new PrintWriter(socket.getOutputStream(), true)) {

            Thread reader = new Thread(() -> {
                try {
                    String line;
                    while ((line = in.readLine()) != null) {
                        System.out.println(line);
                    }
                } catch (Exception e) { /* avslutad */ }
            });
            reader.setDaemon(true);
            reader.start();

            String input;
            while ((input = console.readLine()) != null) {
                out.println(input);
                if ("/quit".equalsIgnoreCase(input)) break;
            }
        } catch (Exception e) {
            System.err.println("Klientfel: " + e.getMessage());
            e.printStackTrace();
        }
    }
}
