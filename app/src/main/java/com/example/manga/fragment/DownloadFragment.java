package com.example.manga.fragment;

import android.app.AlertDialog;
import android.os.Bundle;
import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import com.example.manga.R;
import com.example.manga.database.AppDatabase;
import com.example.manga.adapter.DownloadAdapter;
import com.example.manga.model.Chapter;
import com.example.manga.model.Manga;
import com.example.manga.model.Page;


import java.util.ArrayList;
import java.util.List;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class DownloadFragment extends Fragment {

    private RecyclerView rvDownload;
    private DownloadAdapter adapter;
    private List<Manga> list = new ArrayList<>();

    private Executor executor = Executors.newSingleThreadExecutor();

    public DownloadFragment() {
    }

    @Override
    public View onCreateView(
            LayoutInflater inflater,
            ViewGroup container,
            Bundle savedInstanceState) {

        return inflater.inflate(R.layout.fragment_download, container, false);

    }

    @Override
    public void onViewCreated(
            @NonNull View view,
            @Nullable Bundle savedInstanceState) {
        Log.d("DB_TEST", AppDatabase.getInstance(requireContext()).toString());
        super.onViewCreated(view, savedInstanceState);

        rvDownload = view.findViewById(R.id.rvDownload);


        rvDownload.setLayoutManager(new LinearLayoutManager(getContext()));

        adapter = new DownloadAdapter(getContext(), list);
        adapter.setOnDeleteClick(manga -> {

            new AlertDialog.Builder(requireContext())
                    .setTitle("Xóa truyện")
                    .setMessage("Bạn có chắc muốn xóa truyện đã tải?")
                    .setPositiveButton("Xóa", (d, w) -> {

                        executor.execute(() -> {

                            AppDatabase db = AppDatabase.getInstance(requireContext());


                            Log.d("DB_TEST", db.toString());
                            db.pageDao().clearDownloadedByManga(manga.getId());

                            List<Page> pages = db.pageDao().getAllPages();

                            for(Page p : pages){
                                Log.d("AFTER_DELETE", "id=" + p.getId() + " path=" + p.getLocalPath());
                            }

                            requireActivity().runOnUiThread(this::loadDownloaded);

                        });

                    })
                    .setNegativeButton("Hủy", null)
                    .show();

        });
        rvDownload.setAdapter(adapter);

        loadDownloaded();
    }

    private void loadDownloaded() {

        executor.execute(() -> {

            if (!isAdded()) return;

            AppDatabase db = AppDatabase.getInstance(requireContext());

            List<Integer> chapterIds =
                    db.pageDao().getDownloadedChapters();

            List<Manga> result = new ArrayList<>();

            for(int chapterId : chapterIds){

                Chapter chapter =
                        db.chapterDao().getChapterById(chapterId);

                if(chapter != null){

                    Manga manga =
                            db.mangaDao().getMangaById(chapter.getMangaId());

                    if(manga != null && !result.contains(manga)){
                        result.add(manga);
                    }
                }
            }

            requireActivity().runOnUiThread(() -> {

                list.clear();
                list.addAll(result);

                adapter.notifyDataSetChanged();
            });

        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadDownloaded();
    }
}