package com.example.manga;

import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.widget.EditText;
import android.widget.ImageView;
import android.widget.RatingBar;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.manga.adapter.ChapterAdapter;
import com.example.manga.adapter.CommentAdapter;
import com.example.manga.database.AppDatabase;
import com.example.manga.fragment.FavoriteFragment;
import com.example.manga.model.Chapter;
import com.example.manga.model.Comment;
import com.example.manga.model.Favorite;
import com.example.manga.model.LoadingUtil;
import com.example.manga.model.Manga;
import com.example.manga.model.ReadingHistory;
import com.example.manga.model.ThemeManager;
import com.example.manga.remote.AuthManager;
import com.example.manga.repository.MangaRepository;
import com.example.manga.repository.RepoCallback;
import com.example.manga.repository.RepositoryProvider;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class DetailActivity extends AppCompatActivity {

    private ImageView imgCover, imgCoverBackground;
    private MaterialButton btnFavorite, btnDownload, btnSendComment, btnContinue;
    private TextView tvTitle, tvAuthor, tvStatus, tvDescription, txtAverageRating, txtUserRating;
    private RecyclerView recyclerChapter, recyclerComment;
    private RatingBar ratingBar, ratingBarSmall;
    private EditText edtComment;

    private ChapterAdapter adapter;
    private Manga manga;
    private MangaRepository repo;
    private AppDatabase database;
    private CommentAdapter commentAdapter;
    private boolean isFavorite = false;
    private static long lastOpenTime = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeManager.applyTheme(this);
        long now = System.currentTimeMillis();
        if (now - lastOpenTime < 500) {
            finish();
            return;
        }
        lastOpenTime = now;
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_detail);
        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);

        LoadingUtil.init(findViewById(R.id.loadingView));
        LoadingUtil.show();

        View root = findViewById(R.id.appBar).getRootView();
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            return insets;
        });

        MaterialToolbar toolbar = findViewById(R.id.toolbar);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
            getSupportActionBar().setTitle("");
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        imgCover = findViewById(R.id.imgCover);
        imgCoverBackground = findViewById(R.id.imgCoverBackground);
        btnFavorite = findViewById(R.id.btnFavorite);
        btnContinue = findViewById(R.id.btnContinue);
//        btnDownload = findViewById(R.id.btnDownload);
        tvTitle = findViewById(R.id.tvTitle);
        tvAuthor = findViewById(R.id.tvAuthor);
        tvStatus = findViewById(R.id.tvStatus);
        tvDescription = findViewById(R.id.tvDescription);
        recyclerChapter = findViewById(R.id.recyclerChapter);
        ratingBar = findViewById(R.id.ratingBar);
        ratingBarSmall = findViewById(R.id.ratingBarSmall);
        txtAverageRating = findViewById(R.id.txtAverageRating);
        txtUserRating = findViewById(R.id.txtUserRating);
        edtComment = findViewById(R.id.edtComment);
        btnSendComment = findViewById(R.id.btnSendComment);
        recyclerComment = findViewById(R.id.recyclerComment);

        repo = RepositoryProvider.get(this);
        repo.init(this);
        database = AppDatabase.getInstance(this);

        int mangaId = getIntent().getIntExtra("mangaId", -1);
        String apiId = getIntent().getStringExtra("api_id");

        if (mangaId == -1 && apiId == null) {
            LoadingUtil.hide();
            finish();
            return;
        }


        if (mangaId != -1) {
            manga = repo.getMangaById(mangaId);
        } else if (apiId != null) {
            Manga existing = repo.getMangaByApiId(apiId);
            if (existing != null) {
                manga = existing;
            } else {
                manga = new Manga();
                manga.setApiId(apiId);
                manga.setTitle("Manga từ API");
                long newId = database.mangaDao().insert(manga);
                manga.setId((int) newId);
            }
        }

        if (manga == null) {
            LoadingUtil.hide();
            finish();
            return;
        }

        tvTitle.setText(manga.title);
        tvAuthor.setText(manga.author != null ? manga.author : "Unknown");
        tvStatus.setText(manga.status != null ? manga.status : "Unknown");
        tvDescription.setText(manga.description != null ? manga.description : "No description");

        Glide.with(this).load(manga.getCover()).placeholder(R.drawable.placeholder).into(imgCover);
        Glide.with(this).load(manga.getCover()).into(imgCoverBackground);

        repo.getChaptersFromApi(manga.getApiId(), manga.getId(), new RepoCallback<List<Chapter>>() {
            @Override
            public void onSuccess(List<Chapter> list) {
                runOnUiThread(() -> {
                    adapter = new ChapterAdapter(DetailActivity.this, list, manga.getId());
                    recyclerChapter.setAdapter(adapter);
                    LoadingUtil.hide();
                });
            }
            @Override
            public void onError(String error) {
                Log.e("CHAPTER_API", error);
                runOnUiThread(LoadingUtil::hide);
            }
        });

        recyclerChapter.setLayoutManager(new LinearLayoutManager(this) {
            @Override
            public boolean canScrollVertically() { return false; }
        });
        recyclerChapter.setNestedScrollingEnabled(false);

        commentAdapter = new CommentAdapter();
        recyclerComment.setLayoutManager(new LinearLayoutManager(this));
        recyclerComment.setAdapter(commentAdapter);
        recyclerComment.setNestedScrollingEnabled(false);

        loadRatingData();
        loadComments();
        checkContinueReading();

        Favorite fav = repo.getFavoriteByMangaId(manga.id);
        isFavorite = (fav != null);
        updateFavoriteIcon();


        btnFavorite.setOnClickListener(v -> {
            if (isFavorite) {
                repo.removeFavorite(manga.id);
                isFavorite = false;
                Toast.makeText(this, "Đã xóa khỏi yêu thích", Toast.LENGTH_SHORT).show();
            } else {
                repo.addFavorite(manga.id);
                isFavorite = true;
                Toast.makeText(this, manga.title + " đã thêm vào yêu thích ❤️", Toast.LENGTH_SHORT).show();
            }
            updateFavoriteIcon();
            FavoriteFragment favFrag = (FavoriteFragment) getSupportFragmentManager().findFragmentByTag("favoriteFragment");
            if (favFrag != null) favFrag.refreshFavorites();
        });

        ratingBar.setOnRatingBarChangeListener((bar, rating, fromUser) -> {
            if (fromUser) {
                repo.addRating(manga.id, rating);
                loadRatingData();
            }
        });

        btnSendComment.setOnClickListener(v -> {
            String content = edtComment.getText().toString().trim();
            if (!content.isEmpty()) {
                repo.addComment(manga.id, content);
                edtComment.setText("");
                new Handler(Looper.getMainLooper()).postDelayed(this::loadComments, 300);
            }
        });
    }

    private void checkContinueReading() {
        AuthManager auth = new AuthManager();
        String uid = auth.getUid();
        if (uid == null) return;

        new Thread(() -> {
            ReadingHistory history = database.readingHistoryDao().getHistory(manga.getId(), uid);
            if (history != null) {
                runOnUiThread(() -> {
                    btnContinue.setVisibility(View.VISIBLE);
                    btnContinue.setText("Đọc tiếp Chap " + history.getChapterNumber());
                    btnContinue.setOnClickListener(v -> {
                        new Thread(() -> {
                            Chapter target = database.chapterDao().getChapterByNumberAndManga(
                                    history.getChapterNumber(), manga.getId());
                            
                            runOnUiThread(() -> {
                                Intent intent = new Intent(this, ReaderActivity.class);
                                intent.putExtra("mangaId", manga.getId());
                                intent.putExtra("chapterNumber", history.getChapterNumber());
                                intent.putExtra("page", history.getPage());
                                
                                if (target != null) {
                                    intent.putExtra("chapterId", target.getId());
                                    intent.putExtra("chapterApiId", target.getApiId());
                                }
                                
                                startActivity(intent);
                            });
                        }).start();
                    });
                });
            } else {
                runOnUiThread(() -> btnContinue.setVisibility(View.GONE));
            }
        }).start();
    }

    private void updateFavoriteIcon() {
        if (isFavorite) {
            btnFavorite.setIconResource(R.drawable.ic_heart_filled);
            btnFavorite.setText("Đã thích");
        } else {
            btnFavorite.setIconResource(R.drawable.ic_heart_outline);
            btnFavorite.setText("Yêu thích");
        }
    }

    private void loadComments() {
        new Thread(() -> {
            List<Comment> list = repo.getComments(manga.id);
            runOnUiThread(() -> commentAdapter.submitList(list));
        }).start();
    }

    private void loadRatingData() {
        new Thread(() -> {
            float avg = repo.getAverageRating(manga.id);
            float user = repo.getUserRating(manga.id);
            runOnUiThread(() -> {
                txtAverageRating.setText(String.valueOf(avg));
                ratingBarSmall.setRating(avg);
                if (user == 0f) {
                    txtUserRating.setText("Bạn chưa đánh giá");
                    ratingBar.setRating(0);
                } else {
                    txtUserRating.setText("Bạn: " + user + "⭐");
                    ratingBar.setRating(user);
                }
            });
        }).start();
    }

    @Override
    protected void onResume() {
        super.onResume();
        loadComments();
        checkContinueReading();
    }
}
