package com.example.manga.model;

import android.content.Context;
import android.content.SharedPreferences;

import androidx.appcompat.app.AppCompatDelegate;

public class ThemeManager {

    public static void applyTheme(Context context){

        SharedPreferences pref =
                context.getSharedPreferences(
                        "theme",
                        Context.MODE_PRIVATE);

        int mode =
                pref.getInt(
                        "night",
                        AppCompatDelegate.MODE_NIGHT_NO);

        AppCompatDelegate.setDefaultNightMode(mode);
    }

    public static void saveTheme(
            Context context,
            int mode){

        SharedPreferences pref =
                context.getSharedPreferences(
                        "theme",
                        Context.MODE_PRIVATE);

        pref.edit()
                .putInt("night",mode)
                .apply();
    }

}
