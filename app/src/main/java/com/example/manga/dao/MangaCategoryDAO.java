package com.example.manga.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.manga.model.MangaCategory;

import java.util.List;
    @Dao
    public interface MangaCategoryDAO {

        @Query("SELECT categoryId FROM manga_category WHERE mangaId = :mangaId")
        List<Integer> getCategories(int mangaId);
        @Query("SELECT mangaId FROM manga_category WHERE categoryId = :categoryId")
        List<Integer> getMangaIdsByCategory(int categoryId);

        @Insert(onConflict = OnConflictStrategy.IGNORE)
        void insert(MangaCategory mangaCategory);
        @Query("DELETE FROM manga_category")
        void deleteAll();
    }

