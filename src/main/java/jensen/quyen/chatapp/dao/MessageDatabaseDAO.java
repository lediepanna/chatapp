package jensen.quyen.chatapp.dao;

import jensen.quyen.chatapp.model.Message;
import jensen.quyen.chatapp.util.DatabaseUtil;

import java.sql.*;
import java.util.ArrayList;
import java.util.List;

public class MessageDatabaseDAO implements MessageDAO {

    @Override
    public Message saveMessage(Message message) {
        String sql = "INSERT INTO messages (user_id, content, created_at) VALUES (?, ?, ?)";
        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql, Statement.RETURN_GENERATED_KEYS)) {
            stmt.setInt(1, message.getUserId());
            stmt.setString(2, message.getText());
            stmt.setTimestamp(3, Timestamp.valueOf(message.getTimestamp()));
            int rows = stmt.executeUpdate();
            if (rows == 0) return null;
            try (ResultSet rs = stmt.getGeneratedKeys()) {
                if (rs.next()) message.setId(rs.getInt(1));
            }
            return message;
        } catch (SQLException e) {
            e.printStackTrace();
            return null;
        }
    }

    @Override
    public List<Message> getMessagesByUserId(int userId) {
        String sql = "SELECT id, user_id, content, created_at FROM messages WHERE user_id = ? ORDER BY created_at ASC";
        List<Message> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql)) {
            stmt.setInt(1, userId);
            try (ResultSet rs = stmt.executeQuery()) {
                while (rs.next()) {
                    list.add(mapRow(rs));
                }
            }
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    @Override
    public List<Message> getAllMessages() {
        String sql = "SELECT id, user_id, content, created_at FROM messages ORDER BY created_at ASC";
        List<Message> list = new ArrayList<>();
        try (Connection conn = DatabaseUtil.getInstance().getConnection();
             PreparedStatement stmt = conn.prepareStatement(sql);
             ResultSet rs = stmt.executeQuery()) {
            while (rs.next()) list.add(mapRow(rs));
        } catch (SQLException e) { e.printStackTrace(); }
        return list;
    }

    private Message mapRow(ResultSet rs) throws SQLException {
        Message m = new Message();
        m.setId(rs.getInt("id"));
        m.setUserId(rs.getInt("user_id"));
        m.setText(rs.getString("content"));
        Timestamp ts = rs.getTimestamp("created_at");
        if (ts != null) m.setTimestamp(ts.toLocalDateTime());
        return m;
    }
}
