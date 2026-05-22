package com.example.manga.repository;

import java.util.List;

public interface FavoriteCallback {

    void onSuccess(List<Integer> favoriteIds);

    void onError(String error);
}
