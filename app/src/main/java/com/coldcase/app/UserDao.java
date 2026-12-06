package com.coldcase.app;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;

@Dao
public interface UserDao {

    @Insert
    void insert(User user);

    @androidx.room.Update
    void update(User user);

    @Query("SELECT * FROM users WHERE LOWER(matricule) = LOWER(:matricule) AND password = :password LIMIT 1")
    User login(String matricule, String password);

    @Query("SELECT * FROM users WHERE LOWER(matricule) = LOWER(:matricule) LIMIT 1")
    User getUserByMatricule(String matricule);

    @Query("SELECT COUNT(*) FROM users")
    int getUserCount();
}
