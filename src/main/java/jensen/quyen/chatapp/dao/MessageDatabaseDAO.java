package jensen.quyen.chatapp.dao;

import jensen.quyen.chatapp.model.Message;
import jensen.quyen.chatapp.util.DatabaseUtil;

import java.sql.*;
import java.time.LocalDateTime;
import java.util.ArrayList;
import java.util.List;

public class MessageDatabaseDAO implements MessageDAO {

    @Override
    public void save(Message message) throws SQLException {
        String sql = "INSERT INTO messages (user_id, content, created_at) VALUES (?, ?, ?)";

        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {

            stmt.setInt(1, message.getUserId());
            stmt.setString(2, message.getText());
            stmt.setTimestamp(3, Timestamp.valueOf(message.getCreatedAt()));

            stmt.executeUpdate();

            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) {
                    message.setId(rs.getInt(1));
                }
            }
        }
    }

    @Override
    public List<Message> getAll() throws SQLException {
        String sql = "SELECT id, user_id, content, created_at FROM messages ORDER BY created_at";
        List<Message> result = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {

            while (rs.next()) {
                result.add(mapRowToMessage(rs));
            }
        }

        return result;
    }

    @Override
    public List<Message> getMessagesByUserId(int userId) throws SQLException {
        String sql = "SELECT id, user_id, content, created_at FROM messages " +
                "WHERE user_id = ? ORDER BY created_at";

        List<Message> result = new ArrayList<>();

        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {

            stmt.setInt(1, userId);

            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    result.add(mapRowToMessage(rs));
                }
            }
        }

        return result;
    }

    private Message mapRowToMessage(ResultSet rs) throws SQLException {
        int id = rs.getInt("id");
        int userId = rs.getInt("user_id");
        String content = rs.getString("content");
        Timestamp ts = rs.getTimestamp("created_at");
        LocalDateTime createdAt = ts.toLocalDateTime();

        return new Message(id, userId, content, createdAt);
    }
}
