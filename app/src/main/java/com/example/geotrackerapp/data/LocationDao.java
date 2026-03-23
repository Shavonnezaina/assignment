package com.example.geotrackerapp.data;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;

import java.util.List;

@Dao
public interface LocationDao {
    @Insert
    void insert(SavedLocation location);

    @Delete
    void delete(SavedLocation location);

    @Query("SELECT * FROM saved_locations ORDER BY id DESC")
    LiveData<List<SavedLocation>> getAllLocations();
    
    @Query("SELECT * FROM saved_locations WHERE id = :id")
    SavedLocation getLocationById(int id);
}