package com.example.manga.dao;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.manga.model.Chapter;

import java.util.List;
@Dao
public interface ChapterDAO {

    @Query("SELECT * FROM chapter WHERE mangaId = :mangaId ORDER BY CAST(chapterNumber AS REAL) ASC")
    List<Chapter> getChaptersByManga(int mangaId);



    @Query("SELECT * FROM chapter WHERE id = :id LIMIT 1")
    Chapter getChapterById(int id);
    @Query("DELETE FROM chapter WHERE mangaId = :mangaId")
    void deleteByManga(int mangaId);

    @Query("SELECT * FROM chapter")
    List<Chapter> getAll();

    @Query("SELECT * FROM chapter WHERE apiId = :apiId LIMIT 1")
    Chapter getByApiId(String apiId);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Chapter chapter);

//    @Query("SELECT * FROM chapter WHERE id = :id LIMIT 1")
//    Chapter getById(int id);
//
//    @Query("SELECT * FROM chapter WHERE apiId = :apiId AND mangaId = :mangaId LIMIT 1")
//    Chapter getByApiIdAndManga(String apiId, int mangaId);

    @Query("SELECT * FROM chapter WHERE chapterNumber = :number AND mangaId = :mangaId LIMIT 1")
    Chapter getChapterByNumberAndManga(String number, int mangaId);
}