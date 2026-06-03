package com.example.manga.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.manga.model.ReadingHistory;

import java.util.List;

@Dao
public interface ReadingHistoryDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertOrUpdate(ReadingHistory readingHistory);

    @Query("SELECT * FROM reading_history WHERE mangaId = :mangaId AND userId = :uid ORDER BY timestamp DESC LIMIT 1")
    ReadingHistory getHistory(int mangaId, String uid);

    @Query("SELECT * FROM reading_history " +
            "WHERE userId = :uid " +
            "AND timestamp IN (" +
            "   SELECT MAX(timestamp) FROM reading_history " +
            "   WHERE userId = :uid " +
            "   GROUP BY mangaId" +
            ")")
    List<ReadingHistory> getAllHistory(String uid);


//    @Query("SELECT * FROM reading_history WHERE userId = :uid ORDER BY timestamp DESC LIMIT 1")
//    ReadingHistory getLastHistory(String uid);

    @Query("SELECT * FROM reading_history WHERE userId = :uid ORDER BY timestamp DESC LIMIT :limit")
    List<ReadingHistory> getRecentHistory(String uid, int limit);

    @Query("DELETE FROM reading_history WHERE userId = :uid")
    void deleteAllByUser(String uid);

    @Query("SELECT * FROM reading_history")
    List<ReadingHistory> getAllHistory();
}