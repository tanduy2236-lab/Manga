package com.example.manga.remote;

import retrofit2.http.Path;
import retrofit2.http.Query;

import com.example.manga.model.ChapterResponse;
import com.example.manga.model.MangaResponse;
import com.example.manga.model.PageResponse;

import java.util.List;

import retrofit2.Call;
import retrofit2.http.GET;

public interface MangaApi {

    @GET("manga")
    Call<MangaResponse> getMangaList(
            @Query("includes[]") List<String> includes
    );



    @GET("chapter")
    Call<ChapterResponse> getChapters(
            @Query("manga") String mangaId,
            @Query("order[chapter]") String order,
            @Query("limit") int limit,
            @Query("offset") int offset
    );
    @GET("at-home/server/{chapterId}")
    Call<PageResponse> getPages(
            @Path("chapterId") String chapterId
    );
}