package jensen.quyen.chatapp.dao;

import jensen.quyen.chatapp.model.Message;

import java.sql.SQLException;
import java.util.List;

public interface MessageDAO {

    void save(Message message) throws SQLException;

    List<Message> getAll() throws SQLException;

    List<Message> getMessagesByUserId(int userId) throws SQLException;
}
