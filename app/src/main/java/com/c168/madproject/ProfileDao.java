package com.c168.madproject;

import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface ProfileDao {

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insert(Profile profile);

    @Update
    void update(Profile profile);

    @Delete
    void delete(Profile profile);

    @Query("SELECT * FROM profiles ORDER BY id DESC LIMIT 1")
    Profile getLastProfile();

    @Query("SELECT * FROM profiles")
    List<Profile> getAllProfiles();

    @Query("SELECT * FROM profiles WHERE id = :id")
    Profile getProfileById(int id);
}
