package com.example.manga.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.OnConflictStrategy;

import com.example.manga.model.Category;
import com.example.manga.model.Manga;

import java.util.List;

@Dao
public interface CategoryDAO {

    @Query("SELECT * FROM category")
    List<Category> getAll();


    @Query(
            "SELECT manga.* FROM manga " +
                    "INNER JOIN manga_category " +
                    "ON manga.id = manga_category.mangaId " +
                    "WHERE manga_category.categoryId = :categoryId"
    )
    List<Manga> getMangaByCategory(int categoryId);

    @Insert(onConflict = OnConflictStrategy.IGNORE)
    void insertIgnore(Category category);

//    @Query("SELECT * FROM category WHERE apiId = :apiId LIMIT 1")
//    Category getByApiId(String apiId);
    @Query("SELECT * FROM category WHERE name = :name LIMIT 1")
    Category getByName(String name);

    @Query("SELECT * FROM category GROUP BY name")
    List<Category> getAllUnique();

    @Query("DELETE FROM category")
    void deleteAll();
}