package com.example.manga;

import android.os.Bundle;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.graphics.Insets;
import androidx.core.view.ViewCompat;
import androidx.core.view.WindowCompat;
import androidx.core.view.WindowInsetsCompat;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.manga.database.AppDatabase;
import com.example.manga.adapter.MangaAdapter;
import com.example.manga.model.Manga;
import com.google.android.material.appbar.MaterialToolbar;

import java.util.HashMap;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class MangaByCategoryActivity extends AppCompatActivity {

    private RecyclerView recyclerView;
    private MangaAdapter mangaAdapter;
    private MaterialToolbar toolbar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        WindowCompat.setDecorFitsSystemWindows(getWindow(), false);
        
        setContentView(R.layout.activity_manga_by_category);

        recyclerView = findViewById(R.id.recycler);
        toolbar = findViewById(R.id.toolbar);

        ViewCompat.setOnApplyWindowInsetsListener(findViewById(android.R.id.content), (v, insets) -> {
            Insets systemBars = insets.getInsets(WindowInsetsCompat.Type.systemBars());
            v.setPadding(systemBars.left, systemBars.top, systemBars.right, systemBars.bottom);
            return insets;
        });

        String categoryName = getIntent().getStringExtra("categoryName");
        toolbar.setTitle(categoryName != null ? categoryName : "Danh mục");
        toolbar.setNavigationOnClickListener(v -> finish());

        recyclerView.setLayoutManager(new GridLayoutManager(this, 2));
        recyclerView.setHasFixedSize(true);

        loadData();
    }

    private void loadData() {
        int categoryId = getIntent().getIntExtra("categoryId", 0);
        Executor executor = Executors.newSingleThreadExecutor();

        executor.execute(() -> {
            List<Manga> list = AppDatabase.getInstance(this)
                    .categoryDao()
                    .getMangaByCategory(categoryId);

            runOnUiThread(() -> {
                mangaAdapter = new MangaAdapter(
                        this,
                        list,
                        false,
                        new HashMap<>(),
                        new HashMap<>()
                );

                recyclerView.setAdapter(mangaAdapter);

                mangaAdapter.preloadHistory();
                mangaAdapter.preloadDownload();
            });
        });
    }
}
