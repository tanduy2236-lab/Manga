package com.example.manga.database;
import androidx.room.Database;
import androidx.room.RoomDatabase;
import android.content.Context;
import com.example.manga.dao.CategoryDAO;
import com.example.manga.model.*;
import androidx.room.Room;
import com.example.manga.dao.ChapterDAO;
import com.example.manga.dao.*;

@Database(
        entities = {
                Manga.class,
                Chapter.class,
                Page.class,
                Favorite.class,
                History.class,
                Category.class,
                MangaCategory.class,
                ReadingHistory.class,
                Comment.class,
                Rating.class,
                User.class
        },
        version = 9
)

public abstract class AppDatabase extends RoomDatabase {

    public abstract MangaDAO mangaDao();

    public abstract ChapterDAO chapterDao();

    public abstract PageDAO pageDao();

    public abstract FavoriteDAO favoriteDao();

    public abstract HistoryDAO historyDao();

    public abstract ReadingHistoryDAO readingHistoryDao();

    public abstract CategoryDAO categoryDao();

    public abstract MangaCategoryDAO mangaCategoryDao();
    public abstract CommentDAO commentDao();
    public abstract RatingDAO ratingDao();
    public abstract UserDAO userDao();
    private static AppDatabase instance;

    public static AppDatabase getInstance(Context context){

        if(instance == null){

            instance = Room.databaseBuilder(
                            context.getApplicationContext(),
                            AppDatabase.class,
                            "manga.db"
                    )
                    .allowMainThreadQueries()
                    .fallbackToDestructiveMigration()
                    .build();

        }

        return instance;

    }

}
