package com.example.manga.model;
import androidx.room.Entity;
import androidx.room.PrimaryKey;
import androidx.room.Ignore;
@Entity(tableName = "manga")

public class Manga {

    @PrimaryKey(autoGenerate = true)
    public int id;
    public String apiId;
    public String title;
    public String author;
    public String description;
    public String status;
    public String cover;

    public boolean favorite;

    public Manga(){}

    @Ignore
    public Manga(String title,String author,String description,String status,String cover){

        this.title = title;
        this.author = author;
        this.description = description;
        this.status = status;
        this.cover = cover;

    }

    @Ignore
    public Manga(int id,String title,String author,String description,String status,String cover){

        this.id = id;
        this.title = title;
        this.author = author;
        this.description = description;
        this.status = status;
        this.cover = cover;

    }



    public int getId() { return id; }
    public String getTitle() { return title; }
    public String getAuthor() { return author; }
    public String getDescription() { return description; }
    public String getStatus() { return status; }
    public String getCover() { return cover; }

    public void setCover(String cover) { this.cover = cover; }

    public String getApiId() {
        return apiId;
    }

    public void setApiId(String apiId) {
        this.apiId = apiId;
    }
    public void setTitle(String title) {
        this.title = title;
    }

    public void setAuthor(String author) {
        this.author = author;
    }
    public void setId(int id) {
        this.id = id;
    }
    public void setStatus(String status) {
        this.status = status;
    }
    public void setDescription(String description) {
        this.description = description;
    }

}