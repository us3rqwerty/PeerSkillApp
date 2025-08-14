package com.example.peerskillapp.models;

public class Conversation {
    private String chatId; // The unique ID of the chat (e.g., user1_user2)
    private String otherParticipantId; // The ID of the other user in the conversation
    private String otherParticipantName; // The name of the other user
    private String lastMessageText; // The text of the last message
    private long lastMessageTimestamp; // Timestamp of the last message

    // Required public no-argument constructor for Firebase Realtime Database
    public Conversation() {
    }

    public Conversation(String chatId, String otherParticipantId, String otherParticipantName, String lastMessageText, long lastMessageTimestamp) {
        this.chatId = chatId;
        this.otherParticipantId = otherParticipantId;
        this.otherParticipantName = otherParticipantName;
        this.lastMessageText = lastMessageText;
        this.lastMessageTimestamp = lastMessageTimestamp;
    }

    // Getters
    public String getChatId() {
        return chatId;
    }

    public String getOtherParticipantId() {
        return otherParticipantId;
    }

    public String getOtherParticipantName() {
        return otherParticipantName;
    }

    public String getLastMessageText() {
        return lastMessageText;
    }

    public long getLastMessageTimestamp() {
        return lastMessageTimestamp;
    }


    public void setChatId(String chatId) {
        this.chatId = chatId;
    }

    public void setOtherParticipantId(String otherParticipantId) {
        this.otherParticipantId = otherParticipantId;
    }

    public void setOtherParticipantName(String otherParticipantName) {
        this.otherParticipantName = otherParticipantName;
    }

    public void setLastMessageText(String lastMessageText) {
        this.lastMessageText = lastMessageText;
    }

    public void setLastMessageTimestamp(long lastMessageTimestamp) {
        this.lastMessageTimestamp = lastMessageTimestamp;
    }
}
