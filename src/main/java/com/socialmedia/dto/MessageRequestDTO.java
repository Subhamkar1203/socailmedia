package com.socialmedia.dto;

public class MessageRequestDTO {

    private Integer senderID;
    private Integer receiverID;
    private String messageText;

    // Constructors
    public MessageRequestDTO() {
    }

    public MessageRequestDTO(Integer senderID, Integer receiverID, String messageText) {
        this.senderID = senderID;
        this.receiverID = receiverID;
        this.messageText = messageText;
    }

    // Getters
    public Integer getSenderID() {
        return senderID;
    }

    public Integer getReceiverID() {
        return receiverID;
    }

    public String getMessageText() {
        return messageText;
    }

    // Setters
    public void setSenderID(Integer senderID) {
        this.senderID = senderID;
    }

    public void setReceiverID(Integer receiverID) {
        this.receiverID = receiverID;
    }

    public void setMessageText(String messageText) {
        this.messageText = messageText;
    }
}