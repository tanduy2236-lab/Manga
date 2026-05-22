package com.example.manga.repository;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.manga.dao.FavoriteDAO;
import com.example.manga.dao.MangaDAO;
import com.example.manga.database.AppDatabase;
import com.example.manga.model.Favorite;
import com.example.manga.model.Manga;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import java.util.concurrent.Future;

public class FavoriteRepositoryImpl implements FavoriteRepository {

    private FavoriteDAO favoriteDAO;
    private MangaDAO mangaDAO;

    private FirebaseAuth auth;
    private DatabaseReference firebaseDb;

    private ExecutorService executor = Executors.newSingleThreadExecutor();

    public FavoriteRepositoryImpl(AppDatabase db){

        this.favoriteDAO = db.favoriteDao();
        this.mangaDAO = db.mangaDao();

        auth = FirebaseAuth.getInstance();

        firebaseDb = FirebaseDatabase
                .getInstance("https://manga-6df73-default-rtdb.asia-southeast1.firebasedatabase.app")
                .getReference();
    }

    @Override
    public void addFavorite(int mangaId){

        FirebaseUser user = auth.getCurrentUser();
        if(user == null) return;

        String uid = user.getUid();

        executor.execute(() -> {

            Favorite exist = favoriteDAO.getFavoriteByMangaId(mangaId, uid);

            if(exist == null){
                favoriteDAO.insert(new Favorite(mangaId, uid));
            }

            firebaseDb.child("users")
                    .child(uid)
                    .child("favorites")
                    .child(String.valueOf(mangaId))
                    .setValue(true);
        });
    }
    @Override
    public void removeFavorite(int mangaId){

        FirebaseUser user = auth.getCurrentUser();
        if(user == null) return;

        String uid = user.getUid();

        executor.execute(() -> {

            favoriteDAO.deleteByMangaId(mangaId, uid);

            firebaseDb.child("users")
                    .child(uid)
                    .child("favorites")
                    .child(String.valueOf(mangaId))
                    .removeValue();
        });
    }
    @Override
    public boolean isFavorite(int mangaId){

        FirebaseUser user = auth.getCurrentUser();
        if(user == null) return false;

        Future<Boolean> future = executor.submit(() ->
                favoriteDAO.getFavoriteByMangaId(
                        mangaId,
                        user.getUid()
                ) != null
        );

        try {
            return future.get();
        } catch (Exception e){
            return false;
        }
    }
    @Override
    public List<Manga> getFavoriteManga(){
        return mangaDAO.getFavoriteManga();
    }
    @Override
    public void syncFavoritesFromCloud(Runnable onDone){

        FirebaseUser user = auth.getCurrentUser();
        if(user == null) return;

        String uid = user.getUid();

        firebaseDb.child("users")
                .child(uid)
                .child("favorites")
                .get()
                .addOnSuccessListener(snapshot -> {

                    executor.execute(() -> {

                        favoriteDAO.deleteAllByUser(uid);

                        if(snapshot.exists()){

                            for(DataSnapshot s : snapshot.getChildren()){

                                int mangaId = Integer.parseInt(s.getKey());

                                favoriteDAO.insert(
                                        new Favorite(mangaId, uid)
                                );
                            }
                        }

                        if(onDone != null){
                            new Handler(Looper.getMainLooper()).post(onDone);
                        }

                    });

                });
    }
    @Override
    public Favorite getFavoriteByMangaId(int mangaId){

        FirebaseUser user = auth.getCurrentUser();
        if(user == null) return null;

        return favoriteDAO.getFavoriteByMangaId(
                mangaId,
                user.getUid()
        );
    }

    @Override
    public void loadFavoriteCloud(RepoCallback<List<Integer>> callback){

        FirebaseUser user = auth.getCurrentUser();
        if(user == null){
            callback.onError("User null");
            return;
        }

        String uid = user.getUid();

        firebaseDb.child("users")
                .child(uid)
                .child("favorites")
                .get()
                .addOnSuccessListener(snapshot -> {

                    List<Integer> list = new ArrayList<>();

                    if(snapshot.exists()){

                        for(DataSnapshot s : snapshot.getChildren()){

                            try{
                                int mangaId = Integer.parseInt(s.getKey());
                                favoriteDAO.insert(new Favorite(mangaId, uid));
                            }catch (Exception e){
                                Log.e("FAVORITE", "Invalid key: " + s.getKey());
                            }
                        }
                    }

                    callback.onSuccess(list);
                })
                .addOnFailureListener(e -> {
                    callback.onError(e.getMessage());
                });
    }
}