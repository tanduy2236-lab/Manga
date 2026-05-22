package com.example.manga.fragment;

import android.content.Context;
import android.content.Intent;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.GridLayoutManager;
import androidx.recyclerview.widget.RecyclerView;

import android.util.Log;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import com.example.manga.MangaByCategoryActivity;
import com.example.manga.R;
import com.example.manga.adapter.CategoryAdapter;
import com.example.manga.database.AppDatabase;
import com.example.manga.model.Category;
import com.example.manga.model.Manga;
import com.example.manga.repository.MangaRepository;
import com.example.manga.repository.RepoCallback;
import com.example.manga.repository.RepositoryProvider;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

public class CategoryFragment extends Fragment {

    private RecyclerView rvCategory;

    public CategoryFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater, ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(R.layout.fragment_category, container, false);

        rvCategory = view.findViewById(R.id.rvCategory);
        rvCategory.setLayoutManager(new GridLayoutManager(getContext(), 2));
        List<Category> categoryList =
                AppDatabase.getInstance(requireContext())
                        .categoryDao()
                        .getAllUnique();

        CategoryAdapter adapter = new CategoryAdapter(
                requireContext(),
                categoryList,
                category -> {

                    Intent intent = new Intent(
                            requireContext(),
                            MangaByCategoryActivity.class
                    );

                    intent.putExtra("categoryId", category.getId());
                    intent.putExtra("categoryName", category.getName());

                    startActivity(intent);
                });

        rvCategory.setAdapter(adapter);


        return view;
    }
    @Override
    public void onResume() {
        super.onResume();

        List<Category> list =
                AppDatabase.getInstance(requireContext())
                        .categoryDao()
                        .getAllUnique();

        rvCategory.setAdapter(
                new CategoryAdapter(requireContext(), list, category -> {
                    Intent intent = new Intent(getContext(), MangaByCategoryActivity.class);
                    intent.putExtra("categoryId", category.getId());
                    intent.putExtra("categoryName", category.getName());
                    startActivity(intent);
                })
        );
    }
}