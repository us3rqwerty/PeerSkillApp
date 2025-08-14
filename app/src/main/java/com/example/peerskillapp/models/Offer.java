package com.example.peerskillapp.models;

public class Offer {
    public String offerId;
    public String offeringUserId; // FK to User
    public String skillId;        // FK to Skill
    public String offerDetails;   // Specific details about the offer
    public String status;         // e.g., "available", "fulfilled", "pending"

    public Offer() {
    }

    public Offer(String offerId, String offeringUserId, String skillId, String offerDetails, String status) {
        this.offerId = offerId;
        this.offeringUserId = offeringUserId;
        this.skillId = skillId;
        this.offerDetails = offerDetails;
        this.status = status;
    }

    // Getters
    public String getOfferId() { return offerId; }
    public String getOfferingUserId() { return offeringUserId; }
    public String getSkillId() { return skillId; }
    public String getOfferDetails() { return offerDetails; }
    public String getStatus() { return status; }

    // Setters
    public void setOfferId(String offerId) { this.offerId = offerId; }
    public void setOfferingUserId(String offeringUserId) { this.offeringUserId = offeringUserId; }
    public void setSkillId(String skillId) { this.skillId = skillId; }
    public void setOfferDetails(String offerDetails) { this.offerDetails = offerDetails; }
    public void setStatus(String status) { this.status = status; }
}

