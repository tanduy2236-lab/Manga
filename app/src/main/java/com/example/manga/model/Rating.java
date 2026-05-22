package com.example.manga.model;


import androidx.room.Entity;
import androidx.room.PrimaryKey;

import org.jetbrains.annotations.NotNull;

@Entity(primaryKeys = {"mangaId", "userId"})
public class Rating {

    public int mangaId;
    @NotNull
    public String userId;
    public float score;
}