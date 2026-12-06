package com.coldcase.app;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "cases")
public class Case {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private String caseNumber;
    private String title;
    private String category;
    private String status;
    private String priority;
    private String location;
    private String description;
    private long createdAt;

    public Case(
            String caseNumber,
            String title,
            String category,
            String status,
            String priority,
            String location,
            String description,
            long createdAt
    ) {
        this.caseNumber = caseNumber;
        this.title = title;
        this.category = category;
        this.status = status;
        this.priority = priority;
        this.location = location;
        this.description = description;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public String getCaseNumber() {
        return caseNumber;
    }

    public void setCaseNumber(String caseNumber) {
        this.caseNumber = caseNumber;
    }

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getPriority() {
        return priority;
    }

    public void setPriority(String priority) {
        this.priority = priority;
    }

    public String getLocation() {
        return location;
    }

    public void setLocation(String location) {
        this.location = location;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
