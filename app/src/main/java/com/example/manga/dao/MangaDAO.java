package com.example.manga.dao;
import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Delete;

import com.example.manga.model.Manga;
import androidx.room.OnConflictStrategy;
import java.util.List;



@Dao
public interface MangaDAO {

    @Query("SELECT * FROM manga ORDER BY id DESC")
    List<Manga> getAllManga();

    @Query("SELECT * FROM manga WHERE id = :id")
    Manga getById(int id);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    long insert(Manga manga);

    @Delete
    void delete(Manga manga);

    @Query(
            "SELECT manga.* FROM manga " +
                    "INNER JOIN manga_category " +
                    "ON manga.id = manga_category.mangaId " +
                    "WHERE manga_category.categoryId = :categoryId " +
                    "ORDER BY manga.id DESC"
    )
    List<Manga> getMangaByCategory(int categoryId);

    @Query("SELECT * FROM manga WHERE favorite = 1")
    List<Manga> getFavoriteManga();

    @Query("SELECT * FROM manga WHERE title LIKE '%' || :keyword || '%'")
    List<Manga> search(String keyword);

    @Query("UPDATE manga SET favorite = :favorite WHERE id = :mangaId")
    void updateFavorite(int mangaId, boolean favorite);

    @Query(
            "SELECT m.* FROM manga m " +
                    "INNER JOIN reading_history h ON m.id = h.mangaId " +
                    "WHERE h.userId = :uid " +
                    "GROUP BY m.id " +
                    "ORDER BY MAX(h.timestamp) DESC " +
                    "LIMIT 10"
    )
    List<Manga> getContinueReading(String uid);

    @Query("SELECT * FROM manga WHERE id = :id LIMIT 1")
    Manga getMangaById(int id);

    @Query(
            "SELECT DISTINCT m.* FROM manga m " +
                    "INNER JOIN chapter c ON m.id = c.mangaId " +
                    "INNER JOIN page p ON c.id = p.chapterId"
    )
    List<Manga> getDownloadedManga();

    @Query("SELECT * FROM manga WHERE apiId = :apiId LIMIT 1")
    Manga getByApiId(String apiId);
}
