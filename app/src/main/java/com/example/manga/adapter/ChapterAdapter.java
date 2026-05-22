package com.example.manga.adapter;


import android.content.Context;
import android.content.Intent;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.recyclerview.widget.RecyclerView;

import com.example.manga.R;
import com.example.manga.ReaderActivity;
import com.example.manga.model.Chapter;
import com.google.android.material.button.MaterialButton;

import java.util.List;

public class ChapterAdapter extends RecyclerView.Adapter<ChapterAdapter.ChapterViewHolder> {

    private Context context;
    private List<Chapter> chapterList;
    private int mangaId;

    public ChapterAdapter(Context context, List<Chapter> chapterList, int mangaId) {
        this.context = context;
        this.chapterList = chapterList;
        this.mangaId = mangaId;
    }

    @Override
    public ChapterViewHolder onCreateViewHolder(ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(context).inflate(R.layout.item_chapter, parent, false);
        return new ChapterViewHolder(view);
    }

    @Override
    public void onBindViewHolder(ChapterViewHolder holder, int position) {
        Chapter chapter = chapterList.get(position);

        holder.title.setText(chapter.getTitle());
        holder.chapternumber.setText(chapter.getChapterNumber());


        holder.itemView.setOnClickListener(v -> {
            Intent intent = new Intent(context, ReaderActivity.class);
            intent.putExtra("mangaId", chapter.getMangaId());
            intent.putExtra("chapterId", chapter.getId());
            intent.putExtra("chapterApiId", chapter.getApiId());
            intent.putExtra("chapterNumber", chapter.getChapterNumber());
            context.startActivity(intent);
        });
    }

    @Override
    public int getItemCount() {
        return chapterList == null ? 0 : chapterList.size();
    }

    public static class ChapterViewHolder extends RecyclerView.ViewHolder {
        MaterialButton btnDownload;
        MaterialButton btnDelete;
        TextView title;
        TextView chapternumber;

        public ChapterViewHolder(View itemView) {
            super(itemView);
            title = itemView.findViewById(R.id.txtChapter);
            chapternumber = itemView.findViewById(R.id.txtNumber);
            btnDelete = itemView.findViewById(R.id.btnDelete);
            btnDownload = itemView.findViewById(R.id.btnDownload);
        }
    }
}