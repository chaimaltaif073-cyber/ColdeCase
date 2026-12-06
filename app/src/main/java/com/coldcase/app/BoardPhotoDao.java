package com.coldcase.app;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface BoardPhotoDao {

    @Insert
    void insert(BoardPhoto photo);

    @Update
    void update(BoardPhoto photo);

    @Delete
    void delete(BoardPhoto photo);

    @Query("SELECT * FROM board_photos WHERE caseId = :caseId ORDER BY createdAt DESC")
    List<BoardPhoto> getPhotosForCase(int caseId);
}
