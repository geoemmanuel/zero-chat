package com.chat.zero.model;

import com.chat.zero.enums.MessageType;

import java.time.LocalDateTime;

public class Message {
    private String id;
    private String roomName;
    private String sender;
    private String encryptedContent;
    private String recipient;
    private LocalDateTime timestamp;
    private MessageType type;

    public Message() {
        this.timestamp = LocalDateTime.now();
        this.id = java.util.UUID.randomUUID().toString();
    }

    public Message(String roomName, String sender, String encryptedContent, MessageType type) {
        this();
        this.roomName = roomName;
        this.sender = sender;
        this.encryptedContent = encryptedContent;
        this.type = type;
    }

    public String getId() {
        return id;
    }

    public void setId(String id) {
        this.id = id;
    }

    public String getRoomName() {
        return roomName;
    }

    public void setRoomName(String roomName) {
        this.roomName = roomName;
    }

    public String getSender() {
        return sender;
    }

    public void setSender(String sender) {
        this.sender = sender;
    }

    public String getEncryptedContent() {
        return encryptedContent;
    }

    public void setEncryptedContent(String encryptedContent) {
        this.encryptedContent = encryptedContent;
    }

    public String getRecipient() {
        return recipient;
    }

    public void setRecipient(String recipient) {
        this.recipient = recipient;
    }

    public LocalDateTime getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(LocalDateTime timestamp) {
        this.timestamp = timestamp;
    }

    public MessageType getType() {
        return type;
    }

    public void setType(MessageType type) {
        this.type = type;
    }
}
