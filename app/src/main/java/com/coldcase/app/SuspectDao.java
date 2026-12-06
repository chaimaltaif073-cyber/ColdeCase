package com.coldcase.app;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface SuspectDao {

    @Insert
    void insert(Suspect suspect);

    @Update
    void update(Suspect suspect);

    @Delete
    void delete(Suspect suspect);

    @Query("SELECT * FROM suspects WHERE caseId = :caseId ORDER BY createdAt DESC")
    List<Suspect> getSuspectsForCase(int caseId);

    @Query("SELECT * FROM suspects WHERE id = :suspectId LIMIT 1")
    Suspect getSuspectById(int suspectId);

    @Query("SELECT COUNT(*) FROM suspects WHERE caseId = :caseId")
    int getSuspectCount(int caseId);

    @Query("SELECT COUNT(*) FROM suspects")
    int getTotalSuspectCount();
}
