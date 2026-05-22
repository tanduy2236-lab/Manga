package com.example.manga;

import android.app.AlertDialog;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.util.Log;
import android.view.View;
import android.view.animation.AccelerateInterpolator;
import android.view.animation.DecelerateInterpolator;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.manga.adapter.PageAdapter;
import com.example.manga.model.Chapter;
import com.example.manga.model.LoadingUtil;
import com.example.manga.model.Page;
import com.example.manga.model.ThemeManager;
import com.example.manga.remote.AuthManager;
import com.example.manga.repository.MangaRepository;
import com.example.manga.repository.MangaRepositoryImpl;
import com.example.manga.database.AppDatabase;
import com.example.manga.model.ReadingHistory;
import com.example.manga.repository.RepoCallback;
import com.google.android.material.appbar.AppBarLayout;
import com.google.android.material.appbar.MaterialToolbar;
import com.google.android.material.button.MaterialButton;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class ReaderActivity extends AppCompatActivity {

    private Executor executor = Executors.newSingleThreadExecutor();
    private int startPage = -1;
    private List<Page> pageList = new ArrayList<>();
    private PageAdapter adapter;
    private MangaRepository repo;
    private String chapterNumber;
    private int mangaId;
    private RecyclerView recycler;
    private LinearLayoutManager layoutManager;
    private AppDatabase database;
    private AuthManager auth;
    private String uid;
    private int lastSavedPage = -1;
    private List<Chapter> chapterList;
    private int currentChapterIndex;
    private String currentChapterApiId;

    private AppBarLayout appBarReader;
    private View bottomControl;
    private boolean isControlVisible = true;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        ThemeManager.applyTheme(this);
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_reader);
        database = AppDatabase.getInstance(this);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        currentChapterApiId = getIntent().getStringExtra("chapterApiId");
        chapterNumber = getIntent().getStringExtra("chapterNumber");
        mangaId = getIntent().getIntExtra("mangaId", -1);
        startPage = getIntent().getIntExtra("page", -1);

        appBarReader = findViewById(R.id.appBarReader);
        bottomControl = findViewById(R.id.bottomControl);
        MaterialToolbar toolbar = findViewById(R.id.toolbarReader);
        setSupportActionBar(toolbar);
        if (getSupportActionBar() != null) {
            getSupportActionBar().setDisplayHomeAsUpEnabled(true);
        }
        toolbar.setNavigationOnClickListener(v -> onBackPressed());

        View root = findViewById(android.R.id.content);
        ViewCompat.setOnApplyWindowInsetsListener(root, (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            appBarReader.setPadding(0, systemBars.top, 0, 0);
            return insets;
        });

        auth = new AuthManager();
        if (auth.getCurrentUser() == null) {
            finish();
            return;
        }
        uid = auth.getCurrentUser().getUid();

        MaterialButton btnPrev = findViewById(R.id.btnPrevChapter);
        MaterialButton btnNext = findViewById(R.id.btnNextChapter);

        repo = new MangaRepositoryImpl();
        repo.init(this);
        
        chapterList = repo.getChaptersByManga(mangaId);
        Collections.sort(chapterList, (a, b) ->
                Float.compare(parseChapterNumber(a.getChapterNumber()), parseChapterNumber(b.getChapterNumber()))
        );
        findCurrentChapterIndex();

        updateChapterUI();

        recycler = findViewById(R.id.recyclerPages);
        layoutManager = new LinearLayoutManager(this);
        recycler.setLayoutManager(layoutManager);
        adapter = new PageAdapter(pageList);
        recycler.setAdapter(adapter);

        adapter.setOnItemClickListener(() -> toggleControls());

        if (currentChapterApiId != null) {
            loadPages(currentChapterApiId);
        }

        btnPrev.setOnClickListener(v -> {
            if (currentChapterIndex > 0) {
                currentChapterIndex--;
                openChapter(chapterList.get(currentChapterIndex));
            } else {
                Toast.makeText(this, "Đây là chương đầu tiên", Toast.LENGTH_SHORT).show();
            }
        });

        btnNext.setOnClickListener(v -> {
            if (currentChapterIndex < chapterList.size() - 1) {
                currentChapterIndex++;
                openChapter(chapterList.get(currentChapterIndex));
            } else {
                Toast.makeText(this, "Đây là chương cuối cùng", Toast.LENGTH_SHORT).show();
            }
        });

        recycler.addOnScrollListener(new RecyclerView.OnScrollListener() {
            @Override
            public void onScrolled(RecyclerView recyclerView, int dx, int dy) {
                if (dy > 20 && isControlVisible) toggleControls();
                else if (dy < -20 && !isControlVisible) toggleControls();

                int firstVisible = layoutManager.findFirstVisibleItemPosition();
                if (firstVisible >= 0 && firstVisible != lastSavedPage) {
                    lastSavedPage = firstVisible;
                    saveProgress(firstVisible);
                }
            }
        });

        loadLocalProgress();
    }

    private void updateChapterUI() {
        if (getSupportActionBar() != null && chapterNumber != null) {
            getSupportActionBar().setTitle("Chương " + chapterNumber);
        }
    }

    private void toggleControls() {
        if (isControlVisible) {
            appBarReader.animate().translationY(-appBarReader.getHeight()).setInterpolator(new AccelerateInterpolator()).start();
            bottomControl.animate().translationY(bottomControl.getHeight() + 100).setInterpolator(new AccelerateInterpolator()).start();
        } else {
            appBarReader.animate().translationY(0).setInterpolator(new DecelerateInterpolator()).start();
            bottomControl.animate().translationY(0).setInterpolator(new DecelerateInterpolator()).start();
        }
        isControlVisible = !isControlVisible;
    }

    private void saveProgress(int page) {
        executor.execute(() -> {
            if (chapterNumber != null) {
                ReadingHistory history = new ReadingHistory(mangaId, chapterNumber, page, uid);
                repo.saveReadingHistory(history);
            }
        });
    }

    private void loadLocalProgress() {
        executor.execute(() -> {
            ReadingHistory lastRead = database.readingHistoryDao().getHistory(mangaId, uid);
            if (lastRead == null || startPage >= 0) return;

            runOnUiThread(() -> {
                boolean isSameChapter = chapterNumber != null && chapterNumber.equals(lastRead.getChapterNumber());

                if (isSameChapter && lastRead.getPage() <= 0) return;

                new AlertDialog.Builder(this)
                        .setTitle("Tiếp tục đọc")
                        .setMessage("Bạn muốn tiếp tục đọc Chap " + lastRead.getChapterNumber() + 
                                  " - Trang " + (lastRead.getPage() + 1) + " không?")
                        .setPositiveButton("Tiếp tục", (d, w) -> {
                            if (isSameChapter) {
                                startPage = lastRead.getPage();
                                if (adapter.getItemCount() > startPage) {
                                    recycler.scrollToPosition(startPage);
                                    startPage = -1;
                                }
                            } else {
                                executor.execute(() -> {
                                    Chapter target = database.chapterDao().getChapterByNumberAndManga(
                                            lastRead.getChapterNumber(), mangaId);
                                    if (target != null) {
                                        new Handler(Looper.getMainLooper()).post(() -> {
                                            startPage = lastRead.getPage();
                                            openChapter(target);
                                        });
                                    }
                                });
                            }
                        })
                        .setNegativeButton(isSameChapter ? "Đầu chương" : "Bỏ qua", (d, w) -> {
                            if (isSameChapter) recycler.scrollToPosition(0);
                        })
                        .setCancelable(false)
                        .show();
            });
        });
    }

    private void openChapter(Chapter chapter) {
        chapterNumber = chapter.getChapterNumber();
        currentChapterApiId = chapter.getApiId();
        updateChapterUI();
        loadPages(currentChapterApiId);
        recycler.scrollToPosition(0);
        if (startPage < 0) {
            saveProgress(0);
        }
    }

    private void findCurrentChapterIndex() {
        if (currentChapterApiId == null) return;
        for (int i = 0; i < chapterList.size(); i++) {
            if (currentChapterApiId.equals(chapterList.get(i).getApiId())) {
                currentChapterIndex = i;
                return;
            }
        }
    }

    private void loadPages(String chapterApiId) {
        runOnUiThread(() -> LoadingUtil.show());
        repo.getPagesFromApi(chapterApiId, new RepoCallback<List<Page>>() {
            @Override
            public void onSuccess(List<Page> pages) {
                executor.execute(() -> {
                    Chapter chapter = database.chapterDao().getByApiId(chapterApiId);
                    if (chapter == null) {
                        runOnUiThread(() -> LoadingUtil.hide());
                        return;
                    }
                    int realChapterId = chapter.getId();
                    database.pageDao().deleteByChapter(realChapterId);
                    for (Page p : pages) {
                        p.setChapterId(realChapterId);
                        database.pageDao().insert(p);
                    }
                    List<Page> updated = database.pageDao().getPagesByChapter(realChapterId);
                    runOnUiThread(() -> {
                        pageList.clear();
                        pageList.addAll(updated);
                        adapter.notifyDataSetChanged();
                        if (startPage >= 0) {
                            recycler.scrollToPosition(startPage);
                            startPage = -1;
                        }
                        LoadingUtil.hide();
                    });
                });
            }
            @Override
            public void onError(String error) {
                Log.e("READER", error);
                runOnUiThread(() -> {
                    LoadingUtil.hide();
                    Toast.makeText(ReaderActivity.this, "Lỗi khi tải trang", Toast.LENGTH_SHORT).show();
                });
            }
        });
    }

    private float parseChapterNumber(String num) {
        if (num == null) return 0f;
        try { return Float.parseFloat(num.replaceAll("[^0-9.]", "")); }
        catch (Exception e) { return 0f; }
    }
}
