package com.example.manga.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(
        tableName="reading_history",
        primaryKeys={"mangaId","userId"}
)
public class ReadingHistory{

    private int mangaId;

    private String chapterNumber;

    private int page;

    @NonNull
    private String userId;

    private long timestamp;
    public ReadingHistory(){}
    public ReadingHistory(
            int mangaId,
            String chapterNumber,
            int page,
            @NonNull String userId){

        this.mangaId = mangaId;
        this.chapterNumber = chapterNumber;
        this.page = page;
        this.userId = userId;

        this.timestamp =
                System.currentTimeMillis();
    }

    public int getMangaId(){
        return mangaId;
    }

    public String getChapterNumber(){
        return chapterNumber;
    }

    public int getPage(){
        return page;
    }

    @NonNull
    public String getUserId(){
        return userId;
    }

    public long getTimestamp(){
        return timestamp;
    }


    public void setChapterNumber(String chapterNumber){
        this.chapterNumber = chapterNumber;
    }

    public void setPage(int page){
        this.page = page;
    }

    public void setTimestamp(long timestamp){
        this.timestamp = timestamp;
    }

    public void setMangaId(int mangaId){
        this.mangaId = mangaId;
    }

    public void setUserId(@NonNull String userId){
        this.userId = userId;
    }

}
