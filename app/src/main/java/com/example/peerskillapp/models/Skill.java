
package com.example.peerskillapp.models;

import com.google.firebase.database.Exclude;
import java.util.HashMap;
import java.util.Map;

public class Skill {

    public String skillId;
    public String title;
    public String description;
    public String category;
    public String userId;
    public String userName;
    public long timestamp;

    public Skill() {
        // Default constructor required for calls to DataSnapshot.getValue(Skill.class)
    }

    public Skill(String skillId, String title, String description, String category, String userId, String userName, long timestamp) {
        this.skillId = skillId;
        this.title = title;
        this.description = description;
        this.category = category;
        this.userId = userId;
        this.userName = userName;
        this.timestamp = timestamp;
    }

    public String getSkillId() {
        return skillId;
    }

    public void setSkillId(String skillId) {
        this.skillId = skillId;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getUserId() {
        return userId;
    }

    public void setUserId(String userId) {
        this.userId = userId;
    }

    public String getUserName() {
        return userName;
    }

    public void setUserName(String userName) {
        this.userName = userName;
    }

    public long getTimestamp() {
        return timestamp;
    }

    public void setTimestamp(long timestamp) {
        this.timestamp = timestamp;
    }
}
