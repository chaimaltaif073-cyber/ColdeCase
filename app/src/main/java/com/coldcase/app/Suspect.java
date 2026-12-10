package com.coldcase.app;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "suspects",
        foreignKeys = @ForeignKey(
                entity = Case.class,
                parentColumns = "id",
                childColumns = "caseId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("caseId")}
)
public class Suspect {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int caseId;
    private String name;
    private int age;
    private String description;
    private String status;
    private String imageUri;
    private long createdAt;

    public Suspect(
            int caseId,
            String name,
            int age,
            String description,
            String status,
            String imageUri,
            long createdAt
    ) {
        this.caseId = caseId;
        this.name = name;
        this.age = age;
        this.description = description;
        this.status = status;
        this.imageUri = imageUri;
        this.createdAt = createdAt;
    }

    public int getId() {
        return id;
    }

    public void setId(int id) {
        this.id = id;
    }

    public int getCaseId() {
        return caseId;
    }

    public void setCaseId(int caseId) {
        this.caseId = caseId;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public int getAge() {
        return age;
    }

    public void setAge(int age) {
        this.age = age;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public String getImageUri() {
        return imageUri;
    }

    public void setImageUri(String imageUri) {
        this.imageUri = imageUri;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
