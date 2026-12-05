package com.example.messenger;

public class Message {
    private String id;
    private String senderId;
    private String text;
    private long timestamp;
    // id сообщения, на которое отвечают
    private String replyToId;

    // пустой конструктор обязателен для Firebase
    public Message() {
    }

    public Message(String id, String senderId, String text, long timestamp, String replyToId) {
        this.id = id;
        this.senderId = senderId;
        this.text = text;
        this.timestamp = timestamp;
        this.replyToId = replyToId;
    }

    public String getId() { return id; }
    public void setId(String id) { this.id = id; }

    public String getSenderId() { return senderId; }
    public void setSenderId(String senderId) { this.senderId = senderId; }

    public String getText() { return text; }
    public void setText(String text) { this.text = text; }

    public long getTimestamp() { return timestamp; }
    public void setTimestamp(long timestamp) { this.timestamp = timestamp; }

    public String getReplyToId() { return replyToId; }
    public void setReplyToId(String replyToId) { this.replyToId = replyToId; }
}