package com.example.manga.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.manga.model.Rating;

@Dao
public interface RatingDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Rating rating);

    @Query("SELECT AVG(score) FROM Rating WHERE mangaId = :mangaId")
    Float getAverageRating(int mangaId);

    @Query("SELECT * FROM Rating WHERE mangaId = :mangaId AND userId = :userId LIMIT 1")
    Rating getUserRating(int mangaId, String userId);

}
