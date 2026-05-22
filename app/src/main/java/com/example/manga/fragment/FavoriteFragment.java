package com.example.manga.fragment;
import android.os.Bundle;
import androidx.fragment.app.Fragment;
import androidx.recyclerview.widget.LinearLayoutManager;
import androidx.recyclerview.widget.RecyclerView;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import com.example.manga.R;

import com.example.manga.model.Manga;
import com.example.manga.repository.MangaRepository;

import java.util.List;

import com.example.manga.dao.*;
import com.example.manga.model.*;
import android.content.Intent;

import com.example.manga.DetailActivity;

import com.example.manga.adapter.FavoriteAdapter;
import com.example.manga.database.AppDatabase;
import com.example.manga.model.Favorite;
import com.example.manga.repository.RepositoryProvider;
import com.google.firebase.auth.FirebaseAuth;

public class FavoriteFragment extends Fragment {

    private RecyclerView rvFavorite;
    private FavoriteAdapter adapter;
    private MangaRepository repo;
    private AppDatabase db;

    private String uid;

    public FavoriteFragment() {}

    @Override
    public View onCreateView(LayoutInflater inflater,
                             ViewGroup container,
                             Bundle savedInstanceState) {

        View view = inflater.inflate(
                R.layout.fragment_favorite,
                container,
                false
        );

        rvFavorite =
                view.findViewById(R.id.rvFavorite);

        rvFavorite.setLayoutManager(
                new LinearLayoutManager(requireContext())
        );

        repo =
                RepositoryProvider.get(requireContext());

        repo.init(requireContext());

        db =
                AppDatabase.getInstance(requireContext());


        uid =
                FirebaseAuth.getInstance()
                        .getCurrentUser()
                        .getUid();


        loadFavorites();

        return view;
    }


    private void loadFavorites(){

        List<Favorite> favList =
                db.favoriteDao()
                        .getFavoritesByUser(uid);

        if(adapter==null){

            adapter =
                    new FavoriteAdapter(

                            requireContext(),
                            favList,
                            repo,

                            new FavoriteAdapter
                                    .OnFavoriteClickListener(){

                                @Override
                                public void onRemove(
                                        Favorite favorite){

                                    db.favoriteDao()
                                            .deleteByMangaId(
                                                    favorite.getMangaId(),
                                                    uid
                                            );

                                    refreshFavorites();
                                }

                                @Override
                                public void onOpen(
                                        Favorite favorite){

                                    Manga m =
                                            repo.getMangaById(
                                                    favorite.getMangaId()
                                            );

                                    if(m!=null){

                                        Intent intent =
                                                new Intent(
                                                        requireContext(),
                                                        DetailActivity.class
                                                );

                                        intent.putExtra(
                                                "mangaId",
                                                m.getId()
                                        );

                                        startActivity(intent);

                                    }
                                }

                            });

            rvFavorite.setAdapter(adapter);

        }
        else{

            adapter.updateList(favList);

        }

    }


    public void refreshFavorites(){

        if(adapter!=null){

            loadFavorites();

        }

    }

    public void onResume(){

        super.onResume();

        refreshFavorites();

    }

}