package jensen.quyen.chatapp.dao;

import jensen.quyen.chatapp.model.Message;
import jensen.quyen.chatapp.model.User;
import jensen.quyen.chatapp.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class UserDatabaseDAO implements UserDAO {

    @Override
    public User register(User user) {
        String sql = "INSERT INTO users (username, password) VALUES (?, ?)";
        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setString(1, user.getUsername());
            stmt.setString(2, user.getPassword());
            int rows = stmt.executeUpdate();
            if (rows == 0) return null;
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) user.setId(rs.getInt(1));
            }
            return user;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public User login(String username, String password) {
        // JOIN to also fetch messages (VG)
        String sql = "SELECT u.id AS uid, u.username, u.password, " +
                "m.id AS mid, m.content AS content, m.created_at AS created_at " +
                "FROM users u LEFT JOIN messages m ON u.id = m.user_id " +
                "WHERE u.username = ? AND u.password = ?";
        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setString(1, username);
            stmt.setString(2, password);
            try (ResultSet rs = stmt.executeQuery()) {
                User user = null;
                List<Message> messages = new ArrayList<>();
                while (rs.next()) {
                    if (user == null) {
                        user = new User();
                        user.setId(rs.getInt("uid"));
                        user.setUsername(rs.getString("username"));
                        user.setPassword(rs.getString("password"));
                    }
                    int mid = rs.getInt("mid");
                    if (!rs.wasNull()) {
                        Message m = new Message();
                        m.setId(mid);
                        m.setUserId(user.getId());
                        m.setText(rs.getString("content"));
                        Timestamp ts = rs.getTimestamp("created_at");
                        if (ts != null) m.setTimestamp(ts.toLocalDateTime());
                        messages.add(m);
                    }
                }
                if (user != null) user.setMessages(messages);
                return user;
            }
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public User findById(int id) {
        String sql = "SELECT id, username, password FROM users WHERE id = ?";
        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, id);
            try (ResultSet rs = stmt.executeQuery()) {
                if (rs.next()) {
                    User u = new User();
                    u.setId(rs.getInt("id"));
                    u.setUsername(rs.getString("username"));
                    u.setPassword(rs.getString("password"));
                    return u;
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return null;
    }
}
