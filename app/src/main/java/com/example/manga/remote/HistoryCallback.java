package com.example.manga.remote;

import com.example.manga.model.ReadingHistory;

import java.util.List;

public interface HistoryCallback{

    void onLoaded(
            List<ReadingHistory> historyList
    );

}
