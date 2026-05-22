package com.example.manga.adapter;

import android.app.AlertDialog;
import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.ImageView;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.bumptech.glide.Glide;
import com.example.manga.DetailActivity;
import com.example.manga.R;
import com.example.manga.model.Manga;

import java.util.List;

public class DownloadAdapter
        extends RecyclerView.Adapter<DownloadAdapter.ViewHolder> {

    private Context context;
    private List<Manga> list;
    private OnDeleteClick listener;

    public interface OnDeleteClick {
        void onDelete(Manga manga);
    }

    public DownloadAdapter(Context context, List<Manga> list) {
        this.context = context;
        this.list = list;
    }

    public void setOnDeleteClick(OnDeleteClick listener){
        this.listener = listener;
    }

    @Override
    public ViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_download, parent, false);

        return new ViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ViewHolder holder, int position) {

        Manga manga = list.get(position);

        holder.title.setText(manga.getTitle());
        holder.author.setText(manga.getAuthor());

        Glide.with(holder.itemView)
                .load(manga.getCover())
                .placeholder(R.drawable.loading)
                .error(R.drawable.error)
                .centerCrop()
                .into(holder.cover);
        holder.btnDelete.setVisibility(View.GONE);
        holder.btnDelete.setOnClickListener(v -> {
            if (listener != null) {new AlertDialog.Builder(context)
                    .setTitle("Xóa")
                    .setMessage("Xóa " + manga.getTitle() + "?")
                    .setPositiveButton("Xóa", (d,w)->{
                        if(listener != null){
                            listener.onDelete(manga);
                        }
                    })
                    .setNegativeButton("Hủy", null)
                    .show();
            }
        });

        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, DetailActivity.class);
            intent.putExtra("mangaApiId", manga.getApiId());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return list.size();
    }

    static class ViewHolder extends RecyclerView.ViewHolder {

        ImageView cover, btnDelete;
        TextView title, author;

        public ViewHolder(View itemView) {
            super(itemView);

            cover = itemView.findViewById(R.id.imgCover);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            title = itemView.findViewById(R.id.txtTitle);
            author = itemView.findViewById(R.id.txtAuthor);
        }
    }
}
