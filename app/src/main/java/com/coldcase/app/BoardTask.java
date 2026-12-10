
package com.coldcase.app;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Ignore;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "board_tasks",
        foreignKeys = @ForeignKey(
                entity = Case.class,
                parentColumns = "id",
                childColumns = "caseId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("caseId")}
)
public class BoardTask {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int caseId;
    private String title;
    private String description;
    private String status;
    private String priority;
    private String photoUri;
    private float positionX;
    private float positionY;
    private long createdAt;

    public BoardTask(
            int caseId,
            String title,
            String description,
            String status,
            String priority,
            String photoUri,
            float positionX,
            float positionY,
            long createdAt
    ) {
        this.caseId = caseId;
        this.title = title;
        this.description = description;
        this.status = status;
        this.priority = priority;
        this.photoUri = photoUri;
        this.positionX = positionX;
        this.positionY = positionY;
        this.createdAt = createdAt;
    }

    @Ignore
    public BoardTask(
            int caseId,
            String title,
            String description,
            String status,
            String priority,
            String photoUri,
            long createdAt
    ) {
        this(caseId, title, description, status, priority, photoUri, 0f, 0f, createdAt);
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

    public String getPhotoUri() {
        return photoUri;
    }

    public void setPhotoUri(String photoUri) {
        this.photoUri = photoUri;
    }

    public float getPositionX() {
        return positionX;
    }

    public void setPositionX(float positionX) {
        this.positionX = positionX;
    }

    public float getPositionY() {
        return positionY;
    }

    public void setPositionY(float positionY) {
        this.positionY = positionY;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
