package jensen.quyen.chatapp.dao;

import jensen.quyen.chatapp.model.Message;

import java.util.List;

public interface MessageDAO {
    /**
     * Spara meddelande. Returnera message med id eller null vid fel.
     */
    Message saveMessage(Message message);

    List<Message> getMessagesByUserId(int userId);

    List<Message> getAllMessages();
}
