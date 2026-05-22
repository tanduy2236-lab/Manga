package com.example.manga.adapter;

import android.content.Context;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.manga.R;
import com.example.manga.model.Favorite;
import com.example.manga.model.Manga;
import com.example.manga.repository.MangaRepository;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class FavoriteAdapter extends RecyclerView.Adapter<FavoriteAdapter.FavViewHolder> {

    public interface OnFavoriteClickListener {
        void onRemove(Favorite favorite);
        void onOpen(Favorite favorite);
    }

    private Context context;
    private List<Favorite> favoriteList;
    private MangaRepository repo;
    private OnFavoriteClickListener listener;

    public FavoriteAdapter(Context context,
                           List<Favorite> favoriteList,
                           MangaRepository repo,
                           OnFavoriteClickListener listener) {
        this.context = context;
        this.favoriteList = favoriteList;
        this.repo = repo;
        this.listener = listener;
    }

    @NonNull
    @Override
    public FavViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_favorite, parent, false);
        return new FavViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull FavViewHolder holder, int position) {

        Favorite favorite = favoriteList.get(position);

        Manga manga = repo.getMangaById(favorite.getMangaId());

        if(manga == null) return;

        holder.tvTitle.setText(manga.title);

        Glide.with(context)
                .load(manga.getCover())
                .placeholder(R.drawable.placeholder)
                .into(holder.imgCover);


        holder.itemView.setOnClickListener(v -> {

            if(listener != null){
                listener.onOpen(favorite);
            }

        });

        holder.btnRemove.setVisibility(View.GONE);
        holder.btnRemove.setOnClickListener(v -> {

            if(listener != null){
                listener.onRemove(favorite);
            }

        });


    }

    @Override
    public int getItemCount() {
        return favoriteList.size();
    }

    public void updateList(List<Favorite> newList){

        this.favoriteList.clear();

        this.favoriteList.addAll(newList);

        notifyDataSetChanged();

    }

    public static class FavViewHolder extends RecyclerView.ViewHolder {
        ImageView imgCover;
        TextView tvTitle;
        MaterialButton btnRemove;

        public FavViewHolder(@NonNull View itemView) {
            super(itemView);
            imgCover = itemView.findViewById(R.id.imgCover);
            tvTitle = itemView.findViewById(R.id.tvTitle);
            btnRemove = itemView.findViewById(R.id.btnRemoveFavorite);
        }
    }
}