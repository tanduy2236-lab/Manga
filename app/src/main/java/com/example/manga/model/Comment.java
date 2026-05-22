package com.example.manga.model;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class Comment {
    @PrimaryKey(autoGenerate = true)
    public int id;

    public int mangaId;
    public String userId;
    public String content;
    public long timestamp;
    public String username;
}