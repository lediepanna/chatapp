package jensen.quyen.chatapp.dao;

import org.junit.jupiter.api.*;
import jensen.quyen.chatapp.model.Message;
import jensen.quyen.chatapp.model.User;
import jensen.quyen.chatapp.util.DatabaseUtil;

import java.sql.Connection;
import java.sql.Statement;
import java.time.LocalDateTime;
import java.util.List;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertTrue;

@TestInstance(TestInstance.Lifecycle.PER_CLASS)
public class ChatAppTest {

    @BeforeAll
    void setupDb() throws Exception {
        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("CREATE TABLE users (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "username VARCHAR(100) NOT NULL UNIQUE," +
                    "password VARCHAR(255) NOT NULL" +
                    ")");
            stmt.execute("CREATE TABLE messages (" +
                    "id INT AUTO_INCREMENT PRIMARY KEY," +
                    "user_id INT NOT NULL," +
                    "content VARCHAR(1000) NOT NULL," +
                    "created_at DATETIME NOT NULL," +
                    "FOREIGN KEY (user_id) REFERENCES users(id) ON DELETE CASCADE" +
                    ")");
        }
    }

    @AfterAll
    void tearDown() throws Exception {
        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             Statement stmt = conn.createStatement()) {
            stmt.execute("DROP TABLE messages");
            stmt.execute("DROP TABLE users");
        }
    }

    @Test
    void testRegisterAndMessages() {
        UserDatabaseDAO userDao = new UserDatabaseDAO();
        MessageDatabaseDAO msgDao = new MessageDatabaseDAO();

        User u = new User("unittest", "pwd");
        User created = userDao.register(u);
        assertTrue(created != null && created.getId() > 0);

        Message m1 = new Message(created.getId(), "msg1", LocalDateTime.now());
        Message m2 = new Message(created.getId(), "msg2", LocalDateTime.now().plusMinutes(1));

        Message r1 = msgDao.saveMessage(m1);
        Message r2 = msgDao.saveMessage(m2);

        List<Message> messages = msgDao.getMessagesByUserId(created.getId());
        assertEquals(2, messages.size());
    }
}
