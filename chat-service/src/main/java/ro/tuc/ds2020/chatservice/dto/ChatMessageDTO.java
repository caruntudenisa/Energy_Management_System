package ro.tuc.ds2020.chatservice.dto;
import java.io.Serializable;

public class ChatMessageDTO implements Serializable {
    private String senderId;
    private String receiverId; // "ADMIN" or specific user ID
    private String content;
    private long timestamp;
    private boolean isRead;

    public ChatMessageDTO() {}

    public ChatMessageDTO(String senderId, String receiverId, String content, long timestamp, boolean isRead) {
        this.senderId = senderId;
        this.receiverId = receiverId;
        this.content = content;
        this.timestamp = timestamp;
        this.isRead = isRead;
    }

    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }
    public String getReceiverId() { return receiverId; }
    public void setReceiverId(String receiverId) { this.receiverId = receiverId; }
    public String getContent() { return content; }
    public void setContent(String content) { this.content = content; }
    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }
    public boolean isRead() { return isRead; }
    public void setRead(boolean read) { isRead = read; }
}
