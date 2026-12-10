
package com.coldcase.app;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "evidence",
        foreignKeys = @ForeignKey(
                entity = Case.class,
                parentColumns = "id",
                childColumns = "caseId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("caseId")}
)
public class Evidence {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int caseId;
    private String title;
    private String category;
    private String description;
    private String locationFound;
    private String imageUri;
    private long createdAt;

    public Evidence(
            int caseId,
            String title,
            String category,
            String description,
            String locationFound,
            String imageUri,
            long createdAt
    ) {
        this.caseId = caseId;
        this.title = title;
        this.category = category;
        this.description = description;
        this.locationFound = locationFound;
        this.imageUri = imageUri;
        this.createdAt = createdAt;
    }

    public int getId() { return id; }
    public void setId(int id) { this.id = id; }

    public int getCaseId() { return caseId; }
    public void setCaseId(int caseId) { this.caseId = caseId; }

    public String getTitle() { return title; }
    public void setTitle(String title) { this.title = title; }

    public String getCategory() { return category; }
    public void setCategory(String category) { this.category = category; }

    public String getDescription() { return description; }
    public void setDescription(String description) { this.description = description; }

    public String getLocationFound() { return locationFound; }
    public void setLocationFound(String locationFound) {
        this.locationFound = locationFound;
    }

    public String getImageUri() { return imageUri; }
    public void setImageUri(String imageUri) { this.imageUri = imageUri; }

    public long getCreatedAt() { return createdAt; }
    public void setCreatedAt(long createdAt) { this.createdAt = createdAt; }
}
