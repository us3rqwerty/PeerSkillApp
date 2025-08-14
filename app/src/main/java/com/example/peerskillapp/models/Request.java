package com.example.peerskillapp.models;

public class Request {
    public String requestId;
    public String requestingUserId; // FK to User
    public String skillId;          // FK to Skill
    public String requestDetails;   // Specific details about the request
    public String status;           // e.g., "open", "matched", "fulfilled"

    public Request() {
        // Default constructor required for calls to DataSnapshot.getValue(Request.class)
    }

    public Request(String requestId, String requestingUserId, String skillId, String requestDetails, String status) {
        this.requestId = requestId;
        this.requestingUserId = requestingUserId;
        this.skillId = skillId;
        this.requestDetails = requestDetails;
        this.status = status;
    }

    // Getters
    public String getRequestId() { return requestId; }
    public String getRequestingUserId() { return requestingUserId; }
    public String getSkillId() { return skillId; }
    public String getRequestDetails() { return requestDetails; }
    public String getStatus() { return status; }

    // Setters
    public void setRequestId(String requestId) { this.requestId = requestId; }
    public void setRequestingUserId(String requestingUserId) { this.requestingUserId = requestingUserId; }
    public void setSkillId(String skillId) { this.skillId = skillId; }
    public void setRequestDetails(String requestDetails) { this.requestDetails = requestDetails; }
    public void setStatus(String status) { this.status = status; }
}

