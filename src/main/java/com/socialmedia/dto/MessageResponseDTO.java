package com.socialmedia.dto;

import java.sql.Timestamp;

public class MessageResponseDTO {

    private Integer messageID;
    private Integer senderID;
    private String senderUsername;
    private Integer receiverID;
    private String receiverUsername;
    private String messageText;
    private Timestamp timestamp;

    // Constructors
    public MessageResponseDTO() {
    }

    public MessageResponseDTO(Integer messageID, Integer senderID, String senderUsername,
            Integer receiverID, String receiverUsername,
            String messageText, Timestamp timestamp) {
        this.messageID = messageID;
        this.senderID = senderID;
        this.senderUsername = senderUsername;
        this.receiverID = receiverID;
        this.receiverUsername = receiverUsername;
        this.messageText = messageText;
        this.timestamp = timestamp;
    }

    // Getters
    public Integer getMessageID() {
        return messageID;
    }

    public Integer getSenderID() {
        return senderID;
    }

    public String getSenderUsername() {
        return senderUsername;
    }

    public Integer getReceiverID() {
        return receiverID;
    }

    public String getReceiverUsername() {
        return receiverUsername;
    }

    public String getMessageText() {
        return messageText;
    }

    public Timestamp getTimestamp() {
        return timestamp;
    }

    // Setters
    public void setMessageID(Integer messageID) {
        this.messageID = messageID;
    }

    public void setSenderID(Integer senderID) {
        this.senderID = senderID;
    }

    public void setSenderUsername(String senderUsername) {
        this.senderUsername = senderUsername;
    }

    public void setReceiverID(Integer receiverID) {
        this.receiverID = receiverID;
    }

    public void setReceiverUsername(String receiverUsername) {
        this.receiverUsername = receiverUsername;
    }

    public void setMessageText(String messageText) {
        this.messageText = messageText;
    }

    public void setTimestamp(Timestamp timestamp) {
        this.timestamp = timestamp;
    }
}