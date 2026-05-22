package com.example.manga.model;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity
public class User {

    @PrimaryKey
    @NonNull
    public String uid;

    public String username;
    public String email;
    public String avatar;
}