package jensen.quyen.chatapp.model;

import java.time.LocalDateTime;

public class Message {

    private int id;
    private int userId;
    private String text;
    private LocalDateTime createdAt;

    public Message() {
    }

    public Message(int userId, String text, LocalDateTime createdAt) {
        this.userId = userId;
        this.text = text;
        this.createdAt = createdAt;
    }

    public Message(int id, int userId, String text, LocalDateTime createdAt) {
        this.id = id;
        this.userId = userId;
        this.text = text;
        this.createdAt = createdAt;
    }

    // getters & setters

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getUserId() {
        return userId;
    }

    public void setUserId(int userId) {
        this.userId = userId;
    }

    public String getText() {
        return text;
    }

    public void setText(String text) {
        this.text = text;
    }

    public LocalDateTime getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
}
