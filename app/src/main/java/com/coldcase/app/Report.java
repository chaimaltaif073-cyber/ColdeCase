package com.coldcase.app;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "reports",
        foreignKeys = @ForeignKey(
                entity = Case.class,
                parentColumns = "id",
                childColumns = "caseId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("caseId")}
)
public class Report {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int caseId;
    private String title;
    private String investigator;
    private String reportType;
    private String date;
    private String content;
    private String status;
    private long createdAt;

    public Report(
            int caseId,
            String title,
            String investigator,
            String reportType,
            String date,
            String content,
            String status,
            long createdAt
    ) {
        this.caseId = caseId;
        this.title = title;
        this.investigator = investigator;
        this.reportType = reportType;
        this.date = date;
        this.content = content;
        this.status = status;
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

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getInvestigator() {
        return investigator;
    }

    public void setInvestigator(String investigator) {
        this.investigator = investigator;
    }

    public String getReportType() {
        return reportType;
    }

    public void setReportType(String reportType) {
        this.reportType = reportType;
    }

    public String getDate() {
        return date;
    }

    public void setDate(String date) {
        this.date = date;
    }

    public String getContent() {
        return content;
    }

    public void setContent(String content) {
        this.content = content;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
