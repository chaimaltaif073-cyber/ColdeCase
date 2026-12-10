package com.coldcase.app;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface CaseDao {

    @Insert
    void insert(Case investigationCase);

    @Update
    void update(Case investigationCase);

    @Delete
    void delete(Case investigationCase);

    @Query("SELECT * FROM cases ORDER BY createdAt DESC")
    List<Case> getAllCases();

    @Query("SELECT * FROM cases WHERE id = :caseId LIMIT 1")
    Case getCaseById(int caseId);

    @androidx.room.Transaction
    @Query("SELECT * FROM cases WHERE id = :caseId LIMIT 1")
    CaseRecord getFullCaseRecord(int caseId);

    @Query("SELECT COUNT(*) FROM cases")
    int getTotalCases();

    @Query("SELECT COUNT(*) FROM cases WHERE status = 'Active'")
    int getActiveCases();
}
