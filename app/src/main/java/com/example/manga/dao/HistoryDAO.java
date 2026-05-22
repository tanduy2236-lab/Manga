package com.example.manga.dao;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import com.example.manga.model.History;

import java.util.List;

@Dao
public interface HistoryDAO {

    @Query("SELECT * FROM history WHERE mangaId = :mangaId")
    History getHistory(int mangaId);

    @Insert
    void insert(History history);

    @Update
    void update(History history);
    @Query("SELECT * FROM history WHERE lastRead IN (SELECT MAX(lastRead) FROM history GROUP BY mangaId) ORDER BY lastRead DESC LIMIT 10")
    List<History> getRecentHistory();
}