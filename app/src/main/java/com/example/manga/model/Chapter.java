package com.example.manga.model;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.ForeignKey;
@Entity(
        tableName = "chapter",
        foreignKeys = @ForeignKey(
                entity = Manga.class,
                parentColumns = "id",
                childColumns = "mangaId",
                onDelete = ForeignKey.CASCADE
        )
)
public class Chapter {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public int mangaId;


    public String apiId;


    public String chapterNumber;

    public String title;

    public Chapter(){}

    public Chapter(
            int mangaId,
            String apiId,
            String chapterNumber,
            String title
    ){
        this.mangaId = mangaId;
        this.apiId = apiId;
        this.chapterNumber = chapterNumber;
        this.title = title;
    }

    public int getId(){ return id; }

    public int getMangaId(){ return mangaId; }

    public String getApiId(){ return apiId; }

    public String getChapterNumber(){ return chapterNumber; }

    public String getTitle(){ return title; }

    public void setMangaId(int mangaId){ this.mangaId = mangaId; }

    public void setApiId(String apiId){ this.apiId = apiId; }

    public void setChapterNumber(String chapterNumber){
        this.chapterNumber = chapterNumber;
    }

    public void setTitle(String title){ this.title = title; }


    public void setId(int id) {
        this.id = id;
    }

}