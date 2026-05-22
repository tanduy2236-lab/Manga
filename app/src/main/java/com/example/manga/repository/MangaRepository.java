package com.example.manga.repository;
import android.content.Context;

import com.example.manga.model.*;
import com.example.manga.remote.HistoryCallback;

import java.util.List;

public interface MangaRepository {

   void init(Context context);

   List<Manga> getAllManga();
   List<Manga> getFavoriteManga();
   Manga getMangaById(int mangaId);

   List<Manga> getMangaByCategory(int categoryId);

   List<Chapter> getChaptersByManga(int mangaId);

   List<Page> getPagesByChapter(int chapterId);

   void insertPage(Page page);

   void addFavorite(int mangaId);

   void removeFavorite(int mangaId);

   void loadFavoriteCloud(RepoCallback<List<Integer>> callback);




   List<Manga> searchManga(String keyword);
   Favorite getFavoriteByMangaId(int mangaId);
   List<Manga> getContinueReading();
   List<ReadingHistory> getReadingHistory();
   void saveReadingHistory(ReadingHistory history);

   void saveHistoryCloud(ReadingHistory history);


   void addComment(int mangaId, String content);

   void addRating(int mangaId, float score);

   List<Comment> getComments(int mangaId);

   float getAverageRating(int mangaId);

   float getUserRating(int mangaId);
   void createUserIfNotExists();

   User getUser(String uid);
   void updateUser(User user);
   void getMangaFromApi(RepoCallback<List<Manga>> callback);
   Manga getMangaByApiId(String apiId);
   void getChaptersFromApi(String mangaApiId,
                           int mangaId,
                           RepoCallback<List<Chapter>> callback);;
   void getPagesFromApi(String chapterApiId, RepoCallback<List<Page>> callback);


   void syncFavoritesFromCloud(Runnable onDone);
   boolean isFavorite(int mangaId);
   void syncAllHistoryFromCloud(Runnable onDone);
   void loadHistoryCloud(RepoCallback<List<ReadingHistory>> callback);
}