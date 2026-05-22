package com.example.manga.model;

import android.view.View;

public class LoadingUtil {

    private static View loadingView;

    public static void init(View view) {
        loadingView = view;
    }

    public static void show() {
        if (loadingView != null)
            loadingView.setVisibility(View.VISIBLE);
    }

    public static void hide() {
        if (loadingView != null)
            loadingView.setVisibility(View.GONE);
    }
}
