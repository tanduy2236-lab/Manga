package com.example.manga.repository;

import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;


import com.example.manga.dao.*;
import com.example.manga.database.AppDatabase;
import com.example.manga.model.*;
import com.example.manga.remote.MangaRemoteDataSource;
import com.google.firebase.auth.FirebaseAuth;
import com.google.firebase.auth.FirebaseUser;
import com.google.firebase.database.DataSnapshot;
import com.google.firebase.database.DatabaseError;
import com.google.firebase.database.DatabaseReference;
import com.google.firebase.database.FirebaseDatabase;
import com.google.firebase.database.ValueEventListener;

import java.io.File;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.*;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;


public class MangaRepositoryImpl
        implements MangaRepository{
    private AppDatabase database;

    private Executor executor =
            Executors.newSingleThreadExecutor();
    private MangaDAO mangaDAO;

    private ChapterDAO chapterDAO;
    private FavoriteDAO favoriteDAO;
    private PageDAO pageDAO;
    private Context context;
    private List<Manga> favoriteList = new ArrayList<>();
    private MangaCategoryDAO mangaCategoryDAO;
    public MangaRepositoryImpl(){}
    private FirebaseAuth auth;
    private boolean initialized = false;
    private DatabaseReference firebaseDb;

    private CommentDAO commentDAO;
    private RatingDAO ratingDAO;

    private UserDAO userDAO;
    private FavoriteRepository favoriteRepo;
    private MangaRemoteDataSource remote;
    private HistoryRepository historyRepo;
    @Override
    public void init(Context context){
        if(initialized) return;
        this.context = context.getApplicationContext();
        database = AppDatabase.getInstance(context);


        auth =
                FirebaseAuth.getInstance();

        firebaseDb =
                FirebaseDatabase
                        .getInstance(
                                "https://manga-6df73-default-rtdb.asia-southeast1.firebasedatabase.app"
                        )
                        .getReference();
        initialized = true;
        CategoryDAO categoryDAO = database.categoryDao();
        mangaCategoryDAO = database.mangaCategoryDao();
        MangaCategoryDAO mangaCategoryDAO =
                database.mangaCategoryDao();
        mangaDAO = database.mangaDao();
        chapterDAO = database.chapterDao();

        pageDAO = database.pageDao();

        favoriteDAO =
                database.favoriteDao();

        commentDAO = database.commentDao();
        ratingDAO = database.ratingDao();
        userDAO = database.userDao();
        remote = new MangaRemoteDataSource();

        favoriteRepo = new FavoriteRepositoryImpl(database);
        historyRepo = new HistoryRepositoryImpl(database);
    }

@Override
public void loadHistoryCloud(RepoCallback<List<ReadingHistory>> callback){
    historyRepo.loadHistoryCloud(callback);
}
    @Override
    public List<Manga> getAllManga(){

        return mangaDAO.getAllManga();

    }


    @Override
    public Manga getMangaById(int mangaId){

        return mangaDAO.getById(mangaId);

    }


    @Override
    public List<Manga> getMangaByCategory(int categoryId){

        return mangaDAO.getMangaByCategory(categoryId);

    }


    @Override
    public List<Chapter>
    getChaptersByManga(int mangaId){

        return chapterDAO
                .getChaptersByManga(mangaId);

    }
    @Override
    public List<Page>
    getPagesByChapter(int chapterId){


        return pageDAO.getPagesByChapter(chapterId);

    }
    @Override
    public void addFavorite(int mangaId){
        favoriteRepo.addFavorite(mangaId);
    }
@Override
public void removeFavorite(int mangaId){
    favoriteRepo.removeFavorite(mangaId);
}
    @Override
    public boolean isFavorite(int mangaId){
        return favoriteRepo.isFavorite(mangaId);
    }
    @Override
    public List<Manga>
    searchManga(String keyword){

        if(keyword==null
                || keyword.isEmpty()){

            return getAllManga();

        }

        return mangaDAO.search("%"+keyword+"%");

    }
    @Override
    public List<Manga> getFavoriteManga(){

        return mangaDAO.getFavoriteManga();

    }
    @Override
    public void insertPage(Page page) {
        pageDAO.insert(page);
    }
@Override
public Favorite getFavoriteByMangaId(int mangaId){
    return favoriteRepo.getFavoriteByMangaId(mangaId);
}

@Override
public List<Manga> getContinueReading(){
    return historyRepo.getContinueReading();
}

    @Override
    public void loadFavoriteCloud(RepoCallback<List<Integer>> callback){
        favoriteRepo.loadFavoriteCloud(callback);
    }
    public interface FavoriteCallback{

        void onResult(List<Integer> ids);

    }
@Override
public List<ReadingHistory> getReadingHistory(){
    return historyRepo.getReadingHistory();
}


@Override
public void saveReadingHistory(ReadingHistory history){
    historyRepo.saveReadingHistory(history);
}


@Override
public void saveHistoryCloud(ReadingHistory history){
    historyRepo.saveHistoryCloud(history);
}
    @Override
    public void syncFavoritesFromCloud(Runnable onDone){
        favoriteRepo.syncFavoritesFromCloud(onDone);
    }

    @Override
    public void syncAllHistoryFromCloud(Runnable onDone){
        historyRepo.syncAllHistoryFromCloud(onDone);
    }

    public void addComment(int mangaId, String content){
        executor.execute(() -> {

            if(auth.getCurrentUser() == null) return;

            String uid = auth.getCurrentUser().getUid();

            User user = userDAO.getUser(uid);

            Comment comment = new Comment();
            comment.mangaId = mangaId;
            comment.userId = uid;
            comment.content = content;
            comment.timestamp = System.currentTimeMillis();

            if(user != null){
                comment.username = user.username;
            } else {
                comment.username = "User_" + uid.substring(0, Math.min(5, uid.length()));
            }

            commentDAO.insert(comment);

            String key = firebaseDb.child("comments")
                    .child("manga_" + mangaId)
                    .push()
                    .getKey();

            if(key == null) return;

            firebaseDb.child("comments")
                    .child("manga_" + mangaId)
                    .child(key)
                    .setValue(comment)
                    .addOnSuccessListener(aVoid ->
                            Log.d("FIREBASE", "Comment OK"))
                    .addOnFailureListener(e ->
                            Log.e("FIREBASE", e.getMessage()));
        });

        Log.d("DEBUG", "addComment called");
    }
    public void addRating(int mangaId, float score){
        executor.execute(() -> {

            if(auth.getCurrentUser() == null) return;

            String uid = auth.getCurrentUser().getUid();

            Rating rating = new Rating();
            rating.mangaId = mangaId;
            rating.userId = uid;
            rating.score = score;

            ratingDAO.insert(rating);

            firebaseDb.child("ratings")
                    .child(String.valueOf(mangaId))
                    .child(uid)
                    .setValue(rating)
                    .addOnSuccessListener(aVoid ->
                            Log.d("FIREBASE", "Rating OK"))
                    .addOnFailureListener(e ->
                            Log.e("FIREBASE", e.getMessage()));
        });
        Log.d("DEBUG", "addRating called");
    }
    @Override
    public List<Comment> getComments(int mangaId){
        return database.commentDao().getCommentsByManga(mangaId);
    }
    @Override
    public float getAverageRating(int mangaId){
        Float avg = database.ratingDao().getAverageRating(mangaId);
        return avg != null ? avg : 0f;
    }
    @Override
    public float getUserRating(int mangaId){

        if(auth.getCurrentUser() == null) return 0f;

        String uid = auth.getCurrentUser().getUid();

        Rating r = database.ratingDao().getUserRating(mangaId, uid);

        return r != null ? r.score : 0f;
    }
    @Override
    public void createUserIfNotExists(){

        FirebaseUser currentUser = auth.getCurrentUser();

        if(currentUser == null) return;

        String uid = currentUser.getUid();
        String email = currentUser.getEmail();

        firebaseDb.child("users")
                .child(uid)
                .get()
                .addOnSuccessListener(snapshot -> {

                    executor.execute(() -> {

                        if(snapshot.exists()){

                            User cloudUser = snapshot.getValue(User.class);

                            if(cloudUser != null && cloudUser.uid != null){
                                userDAO.insert(cloudUser);
                            }

                        } else {

                            if(uid == null) return;

                            User user = new User();
                            user.uid = uid;
                            user.email = email;
                            user.username =
                                    "User_" + uid.substring(0, Math.min(5, uid.length()));

                            userDAO.insert(user);

                            firebaseDb.child("users")
                                    .child(uid)
                                    .setValue(user);
                        }

                    });

                });
    }
    @Override
    public User getUser(String uid){
        return database.userDao().getUser(uid);
    }
    @Override
    public void updateUser(User user){

        // 🔥 update local (thread riêng OK)
        executor.execute(() -> {
            database.userDao().update(user);
        });

        // 🔥 update firebase user
        firebaseDb.child("users")
                .child(user.uid)
                .child("username")
                .setValue(user.username);

        // 🔥 update comment cũ (CHẠY NGOÀI executor)
        firebaseDb.child("comments")
                .addListenerForSingleValueEvent(new ValueEventListener() {

                    @Override
                    public void onDataChange(DataSnapshot snapshot) {

                        Log.d("DEBUG", "Updating comments...");

                        for(DataSnapshot mangaSnap : snapshot.getChildren()){

                            // ⚠️ tránh null node
                            if(!mangaSnap.hasChildren()) continue;

                            for(DataSnapshot c : mangaSnap.getChildren()){

                                Comment cm = c.getValue(Comment.class);

                                if(cm != null && user.uid.equals(cm.userId)){

                                    c.getRef()
                                            .child("username")
                                            .setValue(user.username);
                                }
                            }
                        }
                    }

                    @Override
                    public void onCancelled(DatabaseError error) {
                        Log.e("FIREBASE", "Update comment fail: " + error.getMessage());
                    }
                });
    }
    @Override
public void getMangaFromApi(RepoCallback<List<Manga>> callback){

    remote.getMangaFromApi(new RepoCallback<List<Manga>>() {

        @Override
        public void onSuccess(List<Manga> list){

            executor.execute(() -> {
                database.mangaCategoryDao().deleteAll();
                database.categoryDao().deleteAll();

                String[] defaultCategories = {
                        "Action",
                        "Romance",
                        "Comedy",
                        "Fantasy",
                        "Drama",
                        "Adventure"
                };

                for (String name : defaultCategories) {
                    Category c = new Category();
                    c.setName(name);
                    database.categoryDao().insertIgnore(c);
                }
                Map<String, List<String>> mangaTagsMap = new HashMap<>();

                for (Manga m : list) {

                    Manga exist =
                            database.mangaDao().getByApiId(m.apiId);

                    int mangaId;

                    if (exist == null) {
                        long id = database.mangaDao().insert(m);
                        mangaId = (int) id;
                    } else {
                        mangaId = exist.id;
                    }

                    Random random = new Random();

                    String categoryName =
                            defaultCategories[random.nextInt(defaultCategories.length)];

                    Category category =
                            database.categoryDao().getByName(categoryName);

                    if (category != null) {
                        MangaCategory mc =
                                new MangaCategory(mangaId, category.id);

                        database.mangaCategoryDao().insert(mc);
                        Log.d("MAP_TEST",
                                "MangaId=" + mangaId +
                                        " CategoryId=" + category.id +
                                        " Name=" + category.getName());
                    }

                }

                new Handler(Looper.getMainLooper()).post(() -> {
                    callback.onSuccess(list);
                });

            });
        }

        @Override
        public void onError(String err){
            callback.onError(err);
        }
    });
}
    @Override
    public Manga getMangaByApiId(String apiId){
        return database.mangaDao().getByApiId(apiId);
    }

@Override
public void getChaptersFromApi(String mangaApiId,
                               int mangaId,
                               RepoCallback<List<Chapter>> callback){

    remote.getChaptersFromApi(mangaApiId, mangaId,
            new RepoCallback<List<Chapter>>() {

                @Override
                public void onSuccess(List<Chapter> list){

                    executor.execute(() -> {

                        database.chapterDao().deleteByManga(mangaId);

                        for(Chapter c : list){
                            database.chapterDao().insert(c);
                        }

                        new Handler(Looper.getMainLooper()).post(() -> {
                            callback.onSuccess(list);
                        });

                    });
                }

                @Override
                public void onError(String err){
                    callback.onError(err);
                }
            });
}
@Override
public void getPagesFromApi(String chapterApiId,
                            RepoCallback<List<Page>> callback){

    remote.getPagesFromApi(chapterApiId,
            new RepoCallback<List<Page>>() {

                @Override
                public void onSuccess(List<Page> list){
                    callback.onSuccess(list); // không cần DB
                }

                @Override
                public void onError(String err){
                    callback.onError(err);
                }
            });
}
}