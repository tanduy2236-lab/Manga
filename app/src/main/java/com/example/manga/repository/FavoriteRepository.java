package com.example.manga.repository;

import com.example.manga.model.Favorite;
import com.example.manga.model.Manga;

import java.util.List;

public interface FavoriteRepository {

    void addFavorite(int mangaId);

    void removeFavorite(int mangaId);

    List<Manga> getFavoriteManga();

    Favorite getFavoriteByMangaId(int mangaId);

    boolean isFavorite(int mangaId);

    void syncFavoritesFromCloud(Runnable onDone);

    void loadFavoriteCloud(RepoCallback<List<Integer>> callback);
}
