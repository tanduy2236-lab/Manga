package com.example.manga.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;


@Entity(tableName = "history")

public class History {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int mangaId;

    public int chapterId;

    public int page;

    public long lastRead;
    public History(){}
    public History(int mangaId,int chapterId,int page){

        this.mangaId = mangaId;

        this.chapterId = chapterId;

        this.page = page;

        this.lastRead = System.currentTimeMillis();

    }
    public int getMangaId(){
        return mangaId;
    }

    public int getChapterId(){
        return chapterId;
    }

    public int getPage(){
        return page;
    }

    public long getLastRead(){
        return lastRead;
    }

}