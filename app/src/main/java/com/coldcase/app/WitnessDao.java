package com.coldcase.app;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface WitnessDao {

    @Insert
    void insert(Witness witness);

    @Update
    void update(Witness witness);

    @Delete
    void delete(Witness witness);

    @Query("SELECT * FROM witnesses WHERE caseId = :caseId ORDER BY createdAt DESC")
    List<Witness> getWitnessesForCase(int caseId);

    @Query("SELECT * FROM witnesses WHERE id = :witnessId LIMIT 1")
    Witness getWitnessById(int witnessId);

    @Query("SELECT COUNT(*) FROM witnesses WHERE caseId = :caseId")
    int getWitnessCount(int caseId);

    @Query("SELECT COUNT(*) FROM witnesses")
    int getTotalWitnessCount();
}
