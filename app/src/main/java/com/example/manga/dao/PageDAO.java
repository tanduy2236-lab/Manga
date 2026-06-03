package com.example.manga.dao;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;
import androidx.room.Update;

import com.example.manga.model.Page;
import java.util.List;

@Dao
public interface PageDAO {

    @Query(
            "SELECT * FROM page " +
                    "WHERE chapterId = :chapterId " +
                    "ORDER BY pageNumber ASC"
    )
    List<Page> getPagesByChapter(int chapterId);


    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Page page);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<Page> pages);

    @Query("SELECT COUNT(*) FROM page WHERE chapterId = :chapterId")
    int countPages(int chapterId);

    @Query("DELETE FROM page WHERE chapterId = :chapterId")
    void deleteByChapter(int chapterId);

//    @Query("UPDATE page SET localPath = :path WHERE id = :pageId")
//    void updateLocalPath(int pageId, String path);

    @Update
    void update(Page page);

    @Query("SELECT DISTINCT chapterId FROM page WHERE localPath IS NOT NULL")
    List<Integer> getDownloadedChapters();

    @Query("DELETE FROM page WHERE chapterId IN (SELECT id FROM chapter WHERE mangaId = :mangaId)")
    void deleteByManga(int mangaId);

    @Query("SELECT * FROM page")
    List<Page> getAllPages();

    @Query("UPDATE page SET isDownloaded = 1 WHERE id = :pageId")
    void markAsDownloaded(int pageId);

    @Query(
            "UPDATE page SET localPath = NULL, isDownloaded = 0 " +
                    "WHERE chapterId IN (" +
                    "SELECT id FROM chapter WHERE mangaId = :mangaId)"
    )
    void clearDownloadedByManga(int mangaId);

    @Query(
            "SELECT * FROM page WHERE localPath IS NOT NULL " +
                    "AND chapterId IN (" +
                    "SELECT id FROM chapter WHERE mangaId = :mangaId)"
    )
    List<Page> getDownloadedPagesByManga(int mangaId);

    @Query(
            "UPDATE page SET localPath = NULL, isDownloaded = 0 " +
                    "WHERE chapterId = :chapterId"
    )
    void clearDownloadedByChapter(int chapterId);
//    @Query("DELETE FROM page")
//    void deleteAll();
}

