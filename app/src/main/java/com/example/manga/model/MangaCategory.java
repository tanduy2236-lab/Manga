package com.example.manga.model;

import androidx.room.Entity;
import androidx.room.ForeignKey;




@Entity(
        tableName = "manga_category",

        primaryKeys = {"mangaId","categoryId"},

        foreignKeys = {

                @ForeignKey(
                        entity = Manga.class,
                        parentColumns = "id",
                        childColumns = "mangaId",
                        onDelete = ForeignKey.CASCADE
                ),

                @ForeignKey(
                        entity = Category.class,
                        parentColumns = "id",
                        childColumns = "categoryId",
                        onDelete = ForeignKey.CASCADE
                )

        }
)

public class MangaCategory {

    public int mangaId;

    public int categoryId;
    public MangaCategory(){}
    public MangaCategory(int mangaId,int categoryId){

        this.mangaId = mangaId;

        this.categoryId = categoryId;

    }

}