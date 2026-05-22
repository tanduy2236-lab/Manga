package com.example.manga.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;


@Entity(
        tableName = "favorite",
        primaryKeys = {"mangaId","userId"}
)
public class Favorite {

    private int mangaId;

    @NonNull
    private String userId;

    private long timestamp;

    public Favorite(){}
    @Ignore
    public Favorite(int mangaId,
                    @NonNull String userId){

        this.mangaId = mangaId;
        this.userId = userId;
        this.timestamp =
                System.currentTimeMillis();

    }

    public int getMangaId(){
        return mangaId;
    }

    public void setMangaId(int mangaId){
        this.mangaId = mangaId;
    }

    @NonNull
    public String getUserId(){
        return userId;
    }

    public void setUserId(
            @NonNull String userId){

        this.userId = userId;
    }

    public long getTimestamp(){
        return timestamp;
    }

    public void setTimestamp(long timestamp){
        this.timestamp = timestamp;
    }

}