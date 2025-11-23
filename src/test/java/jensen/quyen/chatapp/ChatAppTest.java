package jensen.quyen.chatapp.dao;

import jensen.quyen.chatapp.model.Message;
import jensen.quyen.chatapp.model.User;
import jensen.quyen.chatapp.util.DatabaseUtil;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import java.sql.Connection;
import java.sql.SQLException;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;

public class ChatAppTest {

    @BeforeEach
    void setup() throws SQLException {
        Connection conn = DatabaseUtil.getInstance().getConnection();
        Statement stmt = conn.createStatement();

        stmt.execute("DROP TABLE IF EXISTS messages");
        stmt.execute("DROP TABLE IF EXISTS users");

        stmt.execute("""
            CREATE TABLE users(
                id INT AUTO_INCREMENT PRIMARY KEY,
                username VARCHAR(255),
                password VARCHAR(255)
            );
        """);

        stmt.execute("""
            CREATE TABLE messages(
                id INT AUTO_INCREMENT PRIMARY KEY,
                user_id INT,
                content VARCHAR(255),
                created_at TIMESTAMP,
                FOREIGN KEY (user_id) REFERENCES users(id)
            );
        """);

        stmt.close();
        conn.close();
    }

    @Test
    void userAndMessagesAreSavedAndLoadedCorrectly() throws SQLException {
        UserDAO userDao = new UserDatabaseDAO();
        MessageDAO messageDao = new MessageDatabaseDAO();

        User user = new User("alice", "secret");
        userDao.register(user);   // ID sätts här

        Message m1 = new Message(user.getId(), "Hej från test 1", LocalDateTime.now());
        Message m2 = new Message(user.getId(), "Hej från test 2", LocalDateTime.now());

        messageDao.save(m1);
        messageDao.save(m2);

        List<Message> messages = messageDao.getMessagesByUserId(user.getId());

        assertEquals(2, messages.size(), "Det ska finnas exakt två meddelanden för användaren");
    }
}
