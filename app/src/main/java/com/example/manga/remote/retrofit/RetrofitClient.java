package com.example.manga.remote.retrofit;

import com.example.manga.remote.MangaApi;

import okhttp3.OkHttpClient;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;
import okhttp3.logging.HttpLoggingInterceptor;
public class RetrofitClient {

    private static Retrofit retrofit;

    public static MangaApi getApi(){

        if(retrofit == null){

            HttpLoggingInterceptor logging =
                    new HttpLoggingInterceptor();
            logging.setLevel(HttpLoggingInterceptor.Level.BODY);

            OkHttpClient client =
                    new OkHttpClient.Builder()
                            .addInterceptor(logging)
                            .build();

            retrofit = new Retrofit.Builder()
                    .baseUrl("https://api.mangadex.org/")
                    .client(client)
                    .addConverterFactory(GsonConverterFactory.create())
                    .build();
        }

        return retrofit.create(MangaApi.class);
    }
}