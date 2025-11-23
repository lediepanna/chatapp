package jensen.quyen.chatapp.dao;

import jensen.quyen.chatapp.model.Message;
import jensen.quyen.chatapp.model.User;
import jensen.quyen.chatapp.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class UserDatabaseDAO implements UserDAO {

    @Override
    public User register(User user) throws SQLException {
        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";

        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    user.setId(rs.getInt(1));
                }
            }
        }

        return user;
    }

    /**
     * VG: login gör en JOIN och hämtar både User + alla dess Message.
     */
    @Override
    public User login(String username, String password) throws SQLException {
        String sql =
                "SELECT u.id AS user_id, u.username, u.password, " +
                        "       m.id AS msg_id, m.content, m.created_at " +
                        "FROM users u " +
                        "LEFT JOIN messages m ON u.id = m.user_id " +
                        "WHERE u.username = ? AND u.password = ?";

        User user = null;
        List<Message> messages = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setString(1, username);
            stmt.setString(2, password);

            try (ResultSet rs = stmt.executeQuery()) {

                while (rs.next()) {
                    if (user == null) {
                        int userId = rs.getInt("user_id");
                        String uname = rs.getString("username");
                        String pwd = rs.getString("password");

                        user = new User();
                        user.setId(userId);
                        user.setUsername(uname);
                        user.setPassword(pwd);
                    }

                    int msgId = rs.getInt("msg_id");
                    if (!rs.wasNull()) {
                        Message msg = new Message();
                        msg.setId(msgId);
                        msg.setUserId(user.getId());
                        msg.setText(rs.getString("content"));
                        Timestamp ts = rs.getTimestamp("created_at");
                        if (ts != null) {
                            msg.setCreatedAt(ts.toLocalDateTime());
                        } else {
                            msg.setCreatedAt(LocalDateTime.now());
                        }
                        messages.add(msg);
                    }
                }
            }
        }

        if (user != null) {
            user.setMessages(messages);
        }

        return user;
    }

    @Override
    public List<User> getAll() throws SQLException {
        String sql = "SELECT id, username, password FROM users";
        List<User> result = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                User u = new User();
                u.setId(rs.getInt("id"));
                u.setUsername(rs.getString("username"));
                u.setPassword(rs.getString("password"));
                result.add(u);
            }
        }

        return result;
    }
}
