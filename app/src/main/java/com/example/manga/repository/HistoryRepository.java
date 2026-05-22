package com.example.manga.repository;

import com.example.manga.model.Manga;
import com.example.manga.model.ReadingHistory;

import java.util.List;

public interface HistoryRepository {

    List<ReadingHistory> getReadingHistory();

    void saveReadingHistory(ReadingHistory history);

    List<Manga> getContinueReading();

    void saveHistoryCloud(ReadingHistory history);

    void loadHistoryCloud(RepoCallback<List<ReadingHistory>> callback);

    void syncAllHistoryFromCloud(Runnable onDone);
}
