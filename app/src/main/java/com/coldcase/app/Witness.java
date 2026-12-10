package com.coldcase.app;

import androidx.room.Entity;
import androidx.room.ForeignKey;
import androidx.room.Index;
import androidx.room.PrimaryKey;

@Entity(
        tableName = "witnesses",
        foreignKeys = @ForeignKey(
                entity = Case.class,
                parentColumns = "id",
                childColumns = "caseId",
                onDelete = ForeignKey.CASCADE
        ),
        indices = {@Index("caseId")}
)
public class Witness {

    @PrimaryKey(autoGenerate = true)
    private int id;

    private int caseId;
    private String name;
    private int age;
    private String contact;
    private String statement;
    private String reliability;
    private String interviewDate;
    private long createdAt;

    public Witness(
            int caseId,
            String name,
            int age,
            String contact,
            String statement,
            String reliability,
            String interviewDate,
            long createdAt
    ) {
        this.caseId = caseId;
        this.name = name;
        this.age = age;
        this.contact = contact;
        this.statement = statement;
        this.reliability = reliability;
        this.interviewDate = interviewDate;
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

    public String getContact() {
        return contact;
    }

    public void setContact(String contact) {
        this.contact = contact;
    }

    public String getStatement() {
        return statement;
    }

    public void setStatement(String statement) {
        this.statement = statement;
    }

    public String getReliability() {
        return reliability;
    }

    public void setReliability(String reliability) {
        this.reliability = reliability;
    }

    public String getInterviewDate() {
        return interviewDate;
    }

    public void setInterviewDate(String interviewDate) {
        this.interviewDate = interviewDate;
    }

    public long getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(long createdAt) {
        this.createdAt = createdAt;
    }
}
