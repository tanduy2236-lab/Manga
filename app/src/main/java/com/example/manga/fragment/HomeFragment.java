package com.example.manga.fragment;

import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.text.Editable;
import android.text.TextWatcher;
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
import com.example.manga.adapter.MangaAdapter;
import com.example.manga.database.AppDatabase;
import com.example.manga.model.LoadingUtil;
import com.example.manga.model.Manga;
import com.example.manga.model.ReadingHistory;
import com.example.manga.remote.AuthManager;
import com.example.manga.repository.MangaRepository;
import com.example.manga.repository.RepoCallback;
import com.example.manga.repository.RepositoryProvider;
import com.google.android.material.search.SearchBar;
import com.google.android.material.search.SearchView;

import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.Set;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class HomeFragment extends Fragment {

    private RecyclerView rvFeatured, rvNew, rvRecommended, rvContinue, rvSearchResult;
    private MangaAdapter featuredAdapter, newAdapter, recommendAdapter, continueAdapter, searchAdapter;
    private SearchBar searchBar;
    private SearchView searchView;
    AuthManager auth;
    private MangaRepository repo;
    private AppDatabase database;
    private Handler sliderHandler;
    private Runnable sliderRunnable;

    private Map<Integer, ReadingHistory> historyMap = new HashMap<>();
    private Map<Integer, Boolean> downloadMap = new HashMap<>();
    private Executor executor = Executors.newSingleThreadExecutor();

    public HomeFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {
        auth = new AuthManager();
        View view = inflater.inflate(R.layout.fragment_home, container, false);

        LoadingUtil.init(view.findViewById(R.id.loadingView));
        rvFeatured = view.findViewById(R.id.rvFeatured);
        rvContinue = view.findViewById(R.id.rvContinue);
        rvSearchResult = view.findViewById(R.id.rvSearchResult);

        repo = RepositoryProvider.get(requireContext());
        repo.init(requireContext());
        database = AppDatabase.getInstance(getContext());
        rvNew = view.findViewById(R.id.rvNew);
        rvRecommended = view.findViewById(R.id.rvRecommended);
        
        searchBar = view.findViewById(R.id.searchBar);
        searchView = view.findViewById(R.id.searchView);
        if (searchView != null && searchBar != null) {
            searchView.setupWithSearchBar(searchBar);
        }

        if (auth.getCurrentUser() != null) {
            repo.syncAllHistoryFromCloud(this::loadContinueReading);
        }

        repo.getMangaFromApi(new RepoCallback<List<Manga>>() {
            @Override
            public void onSuccess(List<Manga> list) {
                if (!isAdded()) return;
                LoadingUtil.hide();
                Log.d("API", "size = " + list.size());
                
                setupRecyclerView(rvFeatured, getFeatured(list));
                setupRecyclerView(rvNew, getNew(list));
                setupRecyclerView(rvRecommended, getRecommended(list));
                
                setupSearch(list);
            }

            @Override
            public void onError(String error) {
                if (!isAdded()) return;
                LoadingUtil.hide();
                Log.e("API", error);
            }
        });

        return view;
    }

    private void setupSearch(List<Manga> list) {
        if (rvSearchResult == null || searchView == null) return;

        searchAdapter = new MangaAdapter(getContext(), new ArrayList<>(list), false, historyMap, downloadMap);
        rvSearchResult.setAdapter(searchAdapter);

        searchView.getEditText().addTextChangedListener(new TextWatcher() {
            @Override public void beforeTextChanged(CharSequence s, int start, int count, int after) {}
            @Override public void onTextChanged(CharSequence s, int start, int before, int count) {
                searchAdapter.getFilter().filter(s);
            }
            @Override public void afterTextChanged(Editable s) {}
        });
    }

    @Override
    public void onViewCreated(@NonNull View view, @Nullable Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        rvContinue = view.findViewById(R.id.rvContinue);
        if (rvContinue != null) {
            rvContinue.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));
            rvContinue.setHasFixedSize(true);
        }
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        if (sliderHandler != null && sliderRunnable != null) {
            sliderHandler.removeCallbacks(sliderRunnable);
        }
    }

    private void setupRecyclerView(RecyclerView rv, List<Manga> list) {
        if (!isAdded() || getContext() == null) return;
        if (rv == null) return;

        rv.setLayoutManager(new LinearLayoutManager(getContext(), LinearLayoutManager.HORIZONTAL, false));

        boolean isContinue = (rv == rvContinue);
        MangaAdapter adapter = new MangaAdapter(getContext(), list, isContinue, historyMap, downloadMap);
        rv.setAdapter(adapter);

        if (rv == rvContinue) {
            continueAdapter = adapter;
        } else if (rv == rvFeatured) {
            featuredAdapter = adapter;
            startAutoSlide(rv, list.size());
        } else if (rv == rvNew) {
            newAdapter = adapter;
        } else if (rv == rvRecommended) {
            recommendAdapter = adapter;
        }
    }

    private void startAutoSlide(RecyclerView rv, int itemCount) {
        if (itemCount == 0) return;
        final Handler handler = new Handler(Looper.getMainLooper());
        final Runnable runnable = new Runnable() {
            int currentPosition = 0;
            @Override
            public void run() {
                if (currentPosition >= itemCount) currentPosition = 0;
                rv.smoothScrollToPosition(currentPosition++);
                handler.postDelayed(this, 3000);
            }
        };
        sliderHandler = handler;
        sliderRunnable = runnable;
        sliderHandler.postDelayed(runnable, 3000);
    }

    private void loadContinueReading() {
        executor.execute(() -> {
            if (!isAdded()) return;
            if (auth.getCurrentUser() == null) return;

            String uid = auth.getCurrentUser().getUid();
            List<ReadingHistory> historyList = database.readingHistoryDao().getAllHistory(uid);
            if (historyList == null) historyList = new ArrayList<>();

            Map<Integer, ReadingHistory> localHistoryMap = new HashMap<>();
            for (ReadingHistory h : historyList) {
                localHistoryMap.put(h.getMangaId(), h);
            }

            List<Manga> list = new ArrayList<>();
            Set<Integer> added = new HashSet<>();
            for (ReadingHistory h : historyList) {
                if (added.contains(h.getMangaId())) continue;
                Manga manga = database.mangaDao().getMangaById(h.getMangaId());
                if (manga != null) {
                    list.add(manga);
                    added.add(h.getMangaId());
                }
            }

            if (getActivity() == null || !isAdded()) return;

            requireActivity().runOnUiThread(() -> {
                if (!isAdded()) return;
                if (continueAdapter == null) {
                    continueAdapter = new MangaAdapter(requireContext(), list, true, localHistoryMap, downloadMap);
                    if (rvContinue != null) rvContinue.setAdapter(continueAdapter);
                } else {
                    continueAdapter.updateData(list, new HashMap<>(localHistoryMap), new HashMap<>(downloadMap));
                }
            });
        });
    }

    @Override
    public void onResume() {
        super.onResume();
        loadContinueReading();
    }

    private List<Manga> getFeatured(List<Manga> list) {
        List<Manga> copy = new ArrayList<>(list);
        Collections.shuffle(copy);
        return copy.subList(0, Math.min(10, copy.size()));
    }

    private List<Manga> getNew(List<Manga> list) {
        List<Manga> copy = new ArrayList<>(list);
        Collections.sort(copy, (a, b) -> b.getId() - a.getId());
        return copy.subList(0, Math.min(10, copy.size()));
    }

    private List<Manga> getRecommended(List<Manga> list) {
        List<Manga> copy = new ArrayList<>(list);
        Collections.shuffle(copy);
        return copy.subList(0, Math.min(10, copy.size()));
    }
}
