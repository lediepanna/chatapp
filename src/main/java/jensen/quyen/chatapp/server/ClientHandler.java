package jensen.quyen.chatapp.server;

import jensen.quyen.chatapp.dao.MessageDAO;
import jensen.quyen.chatapp.dao.MessageDatabaseDAO;
import jensen.quyen.chatapp.dao.UserDAO;
import jensen.quyen.chatapp.dao.UserDatabaseDAO;
import jensen.quyen.chatapp.model.Message;
import jensen.quyen.chatapp.model.User;

import java.io.BufferedReader;
import java.io.IOException;
import java.io.InputStreamReader;
import java.io.PrintWriter;
import java.net.Socket;
import java.sql.SQLException;
import java.time.LocalDateTime;
import java.util.List;

public class ClientHandler implements Runnable {

    private final Socket socket;
    private final ChatServer server;
    private PrintWriter out;
    private User user;

    private final UserDAO userDAO = new UserDatabaseDAO();
    private final MessageDAO messageDAO = new MessageDatabaseDAO();

    ClientHandler(Socket socket, ChatServer server) {
        this.socket = socket;
        this.server = server;
    }

    public User getUser() {
        return user;
    }

    @Override
    public void run() {
        try (BufferedReader in = new BufferedReader(new InputStreamReader(socket.getInputStream()));
             PrintWriter writer = new PrintWriter(socket.getOutputStream(), true)) {

            this.out = writer;

            writer.println("Välkommen! Har du redan ett konto? (ja/nej)");
            String answer = in.readLine();

            if ("ja".equalsIgnoreCase(answer)) {
                writer.println("Ange användarnamn:");
                String username = in.readLine();
                writer.println("Ange lösenord:");
                String password = in.readLine();

                user = userDAOlogin(username, password, writer);
                if (user == null) {
                    writer.println("Du måste skriva /quit nu för att avsluta denna klient.");
                    return;
                }

            } else {
                user = registerNewUser(in, writer);
                if (user == null) {
                    return;
                }
            }

            writer.println("Du är inloggad som: " + user.getUsername());
            writer.println("Nu kan du börja skriva meddelanden.");
            writer.println("Skriv /quit för att avsluta.");
            writer.println("Skriv /mymsgs för att lista alla dina sparade meddelanden.");

            System.out.println(user.getUsername() + " anslöt.");

            String incoming;
            while ((incoming = in.readLine()) != null) {

                if (incoming.equalsIgnoreCase("/quit")) {
                    break;
                } else if (incoming.equalsIgnoreCase("/mymsgs")) {
                    sendOwnMessages();
                } else {
                    saveAndBroadcast(incoming);
                }
            }

        } catch (IOException e) {
            System.out.println("Problem med klient: " + e.getMessage());
        } finally {
            server.removeClient(this);
            try {
                socket.close();
            } catch (IOException ignored) {}
        }
    }

    private User userDAOlogin(String username, String password, PrintWriter writer) {
        try {
            User u = userDAO.login(username, password);
            if (u == null) {
                writer.println("Fel användarnamn eller lösenord.");
            }
            return u;
        } catch (SQLException e) {
            writer.println("Fel vid inloggning: " + e.getMessage());
            return null;
        }
    }

    private User registerNewUser(BufferedReader in, PrintWriter writer) throws IOException {
        writer.println("Skapa nytt konto. Ange användarnamn:");
        String username = in.readLine();
        writer.println("Ange lösenord:");
        String password = in.readLine();

        try {
            User u = userDAO.register(new User(username, password));
            writer.println("Konto skapat. Välkommen, " + u.getUsername() + "!");
            return u;
        } catch (SQLException e) {
            writer.println("Fel vid registrering: " + e.getMessage());
            return null;
        }
    }

    private void sendOwnMessages() {
        try {
            List<Message> messages = messageDAO.getMessagesByUserId(user.getId());
            if (messages.isEmpty()) {
                out.println("Inga sparade meddelanden.");
            } else {
                out.println("Dina meddelanden:");
                for (Message m : messages) {
                    out.println("[" + m.getCreatedAt() + "] " + m.getText());
                }
            }
        } catch (SQLException e) {
            out.println("Fel vid hämtning av meddelanden: " + e.getMessage());
        }
    }

    private void saveAndBroadcast(String incoming) {
        try {
            Message msg = new Message(user.getId(), incoming, LocalDateTime.now());
            messageDAO.save(msg);
        } catch (SQLException e) {
            out.println("Kunde inte spara meddelandet i databasen.");
        }

        server.broadcast(incoming, this);
    }

    void sendMessage(String msg) {
        if (out != null) out.println(msg);
    }
}
