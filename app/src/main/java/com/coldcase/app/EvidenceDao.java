
package com.coldcase.app;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface EvidenceDao {

    @Insert
    void insert(Evidence evidence);

    @Update
    void update(Evidence evidence);

    @Delete
    void delete(Evidence evidence);

    @Query("SELECT * FROM evidence WHERE caseId = :caseId ORDER BY createdAt DESC")
    List<Evidence> getEvidenceForCase(int caseId);

    @Query("SELECT * FROM evidence WHERE id = :evidenceId LIMIT 1")
    Evidence getEvidenceById(int evidenceId);

    @Query("SELECT COUNT(*) FROM evidence WHERE caseId = :caseId")
    int getEvidenceCount(int caseId);

    @Query("SELECT COUNT(*) FROM evidence")
    int getTotalEvidenceCount();
}
