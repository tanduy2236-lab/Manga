package com.example.manga.remote;



import com.example.manga.database.AppDatabase;
import com.example.manga.model.Category;
import com.example.manga.model.Chapter;
import com.example.manga.model.ChapterDto;
import com.example.manga.model.ChapterResponse;
import com.example.manga.model.Manga;
import com.example.manga.model.MangaDto;
import com.example.manga.model.MangaResponse;
import com.example.manga.model.Page;
import com.example.manga.model.PageResponse;
import com.example.manga.model.Relationship;
import com.example.manga.remote.retrofit.RetrofitClient;
import com.example.manga.repository.RepoCallback;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

import retrofit2.Call;
import retrofit2.Callback;
import retrofit2.Response;

public class MangaRemoteDataSource {
    public void getMangaFromApi(RepoCallback<List<Manga>> callback){

        MangaApi api = RetrofitClient.getApi();

        api.getMangaList(
                Arrays.asList("cover_art", "author","tag")
        ).enqueue(new Callback<MangaResponse>() {

            @Override
            public void onResponse(Call<MangaResponse> call,
                                   Response<MangaResponse> response) {

                if(response.isSuccessful() && response.body() != null){

                    List<Manga> list = new ArrayList<>();

                    for(MangaDto dto : response.body().data){

                        Manga m = new Manga();

                        m.apiId = dto.id;

                        if(dto.attributes != null &&
                                dto.attributes.title != null &&
                                !dto.attributes.title.isEmpty()){

                            m.title = dto.attributes.title.values().iterator().next();
                        } else {
                            m.title = "No title";
                        }


                        String desc = "No description";

                        if(dto.attributes != null && dto.attributes.description != null){

                            JsonElement descElement = dto.attributes.description;

                            if(descElement.isJsonObject()){

                                JsonObject obj = descElement.getAsJsonObject();

                                if(obj.has("en")){
                                    desc = obj.get("en").getAsString();
                                }
                                else if(obj.entrySet().size() > 0){
                                    desc = obj.entrySet()
                                            .iterator()
                                            .next()
                                            .getValue()
                                            .getAsString();
                                }
                            }
                        }

                        m.setDescription(desc);

                        m.setStatus(
                                dto.attributes != null && dto.attributes.status != null
                                        ? dto.attributes.status
                                        : "Unknown"
                        );

                        String authorName = "Unknown";
                        String coverFile = "";

                        if(dto.relationships != null){

                            for(Relationship r : dto.relationships){

                                if("author".equals(r.type) && r.attributes != null){
                                    if(r.attributes.has("name")){
                                        authorName = r.attributes.get("name").getAsString();
                                    }
                                }

                                if("cover_art".equals(r.type) && r.attributes != null){
                                    if(r.attributes.has("fileName")){
                                        coverFile = r.attributes.get("fileName").getAsString();
                                    }
                                }

                            }
                        }

                        m.setAuthor(authorName);

                        if(!coverFile.isEmpty()){
                            m.setCover("https://uploads.mangadex.org/covers/"
                                    + dto.id + "/" + coverFile + ".256.jpg");
                        }

                        list.add(m);
                    }

                    callback.onSuccess(list);

                } else {
                    callback.onError("API fail: " + response.code());
                }
            }

            @Override
            public void onFailure(Call<MangaResponse> call, Throwable t) {
                callback.onError(t != null ? t.getMessage() : "API error");
            }
        });
    }
    public void getChaptersFromApi(String mangaApiId,
                                   int mangaId,
                                   RepoCallback<List<Chapter>> callback){

        MangaApi api = RetrofitClient.getApi();

        api.getChapters(mangaApiId, "asc", 100, 0)
                .enqueue(new Callback<ChapterResponse>() {

                    @Override
                    public void onResponse(Call<ChapterResponse> call,
                                           Response<ChapterResponse> response) {

                        if(response.isSuccessful() && response.body() != null){

                            List<Chapter> list = new ArrayList<>();

                            for(ChapterDto dto : response.body().data){

                                Chapter c = new Chapter();

                                c.setMangaId(mangaId);
                                c.setApiId(dto.id);

                                if(dto.attributes != null){

                                    c.setTitle(
                                            dto.attributes.title != null
                                                    ? dto.attributes.title
                                                    : "No title"
                                    );

                                    c.setChapterNumber(
                                            dto.attributes.chapter != null
                                                    ? dto.attributes.chapter
                                                    : "0"
                                    );
                                }

                                list.add(c);
                            }

                            callback.onSuccess(list);

                        } else {
                            callback.onError("API fail: " + response.code());
                        }
                    }

                    @Override
                    public void onFailure(Call<ChapterResponse> call, Throwable t) {
                        callback.onError(t != null ? t.getMessage() : "API error");
                    }
                });
    }
    public void getPagesFromApi(String chapterApiId,
                                RepoCallback<List<Page>> callback){

        MangaApi api = RetrofitClient.getApi();

        api.getPages(chapterApiId)
                .enqueue(new Callback<PageResponse>() {

                    @Override
                    public void onResponse(Call<PageResponse> call,
                                           Response<PageResponse> response) {

                        if(response.isSuccessful() && response.body() != null){

                            List<Page> list = new ArrayList<>();

                            String baseUrl = response.body().baseUrl;
                            String hash = response.body().chapter.hash;

                            int index = 0;

                            for(String fileName : response.body().chapter.data){

                                String url = baseUrl + "/data/" + hash + "/" + fileName;

                                Page p = new Page();
                                p.setImageUrl(url);
                                p.setPageNumber(index++);

                                list.add(p);
                            }

                            callback.onSuccess(list);
                        }
                    }

                    @Override
                    public void onFailure(Call<PageResponse> call, Throwable t) {
                        callback.onError(t.getMessage());
                    }
                });
    }
}
