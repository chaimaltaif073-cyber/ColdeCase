package com.coldcase.app;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ReportDao {

    @Insert
    void insert(Report report);

    @Update
    void update(Report report);

    @Delete
    void delete(Report report);

    @Query("SELECT * FROM reports WHERE caseId = :caseId ORDER BY createdAt DESC")
    List<Report> getReportsForCase(int caseId);

    @Query("SELECT * FROM reports WHERE id = :reportId LIMIT 1")
    Report getReportById(int reportId);

    @Query("SELECT COUNT(*) FROM reports WHERE caseId = :caseId")
    int getReportCount(int caseId);

    @Query("SELECT COUNT(*) FROM reports")
    int getTotalReportCount();
}
