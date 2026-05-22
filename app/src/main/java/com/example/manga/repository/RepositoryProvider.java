package com.example.manga.repository;

import android.content.Context;

public class RepositoryProvider {

    private static MangaRepository repo;

    public static MangaRepository get(Context context){

        if(repo == null){

            synchronized (RepositoryProvider.class){

                if(repo == null){

                    repo = new MangaRepositoryImpl();

                    repo.init(
                            context.getApplicationContext()
                    );

                }

            }

        }

        return repo;

    }

}
