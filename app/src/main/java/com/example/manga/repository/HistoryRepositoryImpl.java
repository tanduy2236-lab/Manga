package com.example.manga.repository;

import android.os.Handler;
import android.os.Looper;
import android.util.Log;

import com.example.manga.dao.MangaDAO;
import com.example.manga.dao.ReadingHistoryDAO;
import com.example.manga.database.AppDatabase;
import com.example.manga.model.Manga;
import com.example.manga.model.ReadingHistory;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;

import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class HistoryRepositoryImpl implements HistoryRepository {

    private ReadingHistoryDAO historyDAO;
    private MangaDAO mangaDAO;

    private FirebaseAuth auth;
    private DatabaseReference firebaseDb;

    private Executor executor = Executors.newSingleThreadExecutor();

    public HistoryRepositoryImpl(AppDatabase db){
        this.historyDAO = db.readingHistoryDao();
        this.mangaDAO = db.mangaDao();

        auth = FirebaseAuth.getInstance();

        firebaseDb = FirebaseDatabase
                .getInstance("https://manga-6df73-default-rtdb.asia-southeast1.firebasedatabase.app")
                .getReference();
    }

    @Override
    public List<ReadingHistory> getReadingHistory(){

        FirebaseUser user = auth.getCurrentUser();
        if(user == null) return new ArrayList<>();

        return historyDAO.getAllHistory(user.getUid());
    }

    @Override
    public void saveReadingHistory(ReadingHistory history){

        FirebaseUser user = auth.getCurrentUser();
        if(user == null) return;

        String uid = user.getUid();

        history.setUserId(uid);
        history.setTimestamp(System.currentTimeMillis());

        executor.execute(() -> {
            historyDAO.insertOrUpdate(history);
        });

        try{
            saveHistoryCloud(history);
        }catch(Exception e){
            Log.e("HISTORY", "Cloud error: " + e.getMessage());
        }

        Log.d("HISTORY", "Saved: manga=" + history.getMangaId());
    }

    @Override
    public List<Manga> getContinueReading(){

        FirebaseUser user = auth.getCurrentUser();
        if(user == null) return new ArrayList<>();

        String uid = user.getUid();

        List<Manga> result = new ArrayList<>();

        List<ReadingHistory> historyList =
                historyDAO.getRecentHistory(uid, 20);

        for(ReadingHistory h : historyList){

            Manga manga = mangaDAO.getById(h.getMangaId());

            if(manga != null){
                result.add(manga);
            }
        }

        return result;
    }

    @Override
    public void saveHistoryCloud(ReadingHistory history){

        FirebaseUser user = auth.getCurrentUser();
        if(user == null) return;

        String uid = user.getUid();

        firebaseDb.child("users")
                .child(uid)
                .child("history")
                .child(String.valueOf(history.getMangaId()))
                .setValue(history)
                .addOnSuccessListener(aVoid ->
                        Log.d("FIREBASE", "SAVE SUCCESS")
                )
                .addOnFailureListener(e ->
                        Log.e("FIREBASE", "SAVE FAIL: " + e.getMessage())
                );
    }
    @Override
    public void loadHistoryCloud(RepoCallback<List<ReadingHistory>> callback){

        FirebaseUser user = auth.getCurrentUser();
        if(user == null){
            callback.onError("User null");
            return;
        }

        String uid = user.getUid();

        firebaseDb.child("users")
                .child(uid)
                .child("history")
                .get()
                .addOnSuccessListener(snapshot -> {

                    List<ReadingHistory> list = new ArrayList<>();

                    if(snapshot.exists()){

                        for(DataSnapshot s : snapshot.getChildren()){

                            ReadingHistory h =
                                    s.getValue(ReadingHistory.class);

                            if(h != null){
                                h.setUserId(uid);
                                historyDAO.insertOrUpdate(h);
                                list.add(h);
                            }
                        }
                    }

                    callback.onSuccess(list);
                })
                .addOnFailureListener(e ->
                        callback.onError(e.getMessage())
                );
    }
    @Override
    public void syncAllHistoryFromCloud(Runnable onDone){

        FirebaseUser user = auth.getCurrentUser();
        if(user == null) return;

        String uid = user.getUid();

        firebaseDb.child("users")
                .child(uid)
                .child("history")
                .get()
                .addOnSuccessListener(snapshot -> {

                    executor.execute(() -> {

                        historyDAO.deleteAllByUser(uid);

                        if(snapshot.exists()){

                            for(DataSnapshot s : snapshot.getChildren()){

                                ReadingHistory h =
                                        s.getValue(ReadingHistory.class);

                                if(h != null){
                                    h.setUserId(uid);
                                    historyDAO.insertOrUpdate(h);
                                }
                            }
                        }

                        if(onDone != null){
                            new Handler(Looper.getMainLooper()).post(onDone);
                        }

                    });

                });
    }
}
