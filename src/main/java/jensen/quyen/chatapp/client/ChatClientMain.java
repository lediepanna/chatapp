package jensen.quyen.chatapp.client;

public class ChatClientMain {
    public static void main(String[] args) {
        String host = "localhost";
        int port = 5555;
        if (args.length >= 1) host = args[0];
        if (args.length >= 2) {
            try { port = Integer.parseInt(args[1]); } catch (NumberFormatException ignored) {}
        }
        ChatClient client = new ChatClient(host, port);
        client.start();
    }
}
