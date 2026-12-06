package com.coldcase.app;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface BoardTaskDao {

    @Insert
    void insert(BoardTask task);

    @Update
    void update(BoardTask task);

    @Delete
    void delete(BoardTask task);

    @Query("SELECT * FROM board_tasks WHERE caseId = :caseId ORDER BY createdAt DESC")
    List<BoardTask> getTasksForCase(int caseId);

    @Query("SELECT COUNT(*) FROM board_tasks WHERE caseId = :caseId")
    int getTaskCount(int caseId);
}

