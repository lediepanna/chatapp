package jensen.quyen.chatapp.server;

public class ChatServerMain {
    public static void main(String[] args) {
        ChatServer server = new ChatServer(5555);
        server.start();
    }
}
