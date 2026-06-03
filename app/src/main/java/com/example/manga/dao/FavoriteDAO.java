package com.example.manga.dao;

import androidx.room.Dao;
import androidx.room.Insert;


import com.example.manga.model.Favorite;

import java.util.List;


import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Delete;

import com.example.manga.model.Favorite;

import java.util.List;

@Dao
public interface FavoriteDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Favorite favorite);

    @Query("DELETE FROM favorite WHERE mangaId = :mangaId AND userId = :uid")
    void deleteByMangaId(int mangaId,String uid);

//    @Query("SELECT COUNT(*) FROM favorite WHERE mangaId = :mangaId AND userId = :uid")
//    int isFavorite(int mangaId,String uid);

    @Query("SELECT * FROM favorite WHERE userId = :uid ORDER BY timestamp DESC")
    List<Favorite> getFavoritesByUser(String uid);

    @Query("SELECT * FROM favorite WHERE mangaId = :mangaId AND userId = :uid LIMIT 1")
    Favorite getFavoriteByMangaId(int mangaId,String uid);
//    @Query("DELETE FROM favorite WHERE userId = :uid")
//    void deleteByUser(String uid);
//
//    @Insert(onConflict = OnConflictStrategy.REPLACE)
//    void insertAll(List<Favorite> favorites);

    @Query("DELETE FROM favorite WHERE userId = :uid")
    void deleteAllByUser(String uid);
}