package com.example.manga.adapter;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.os.Handler;
import android.os.Looper;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;
import android.widget.ImageView;
import android.widget.Filter;
import android.widget.Filterable;
import com.bumptech.glide.Glide;
import androidx.recyclerview.widget.RecyclerView;
import android.content.Intent;

import com.example.manga.R;

import com.example.manga.ReaderActivity;
import com.example.manga.database.AppDatabase;
import com.example.manga.model.Chapter;
import com.example.manga.model.Manga;
import com.example.manga.DetailActivity;
import com.example.manga.model.ReadingHistory;
import com.example.manga.remote.AuthManager;

import java.util.HashMap;
import java.util.List;
import java.util.ArrayList;
import java.util.Map;
import java.util.concurrent.Executor;
import java.util.concurrent.Executors;

public class MangaAdapter
        extends RecyclerView.Adapter<MangaAdapter.MangaViewHolder>
        implements Filterable {
    private final Context context;
    TextView txtStatusDownload;
    private boolean isClicking = false;
    private Map<Integer, ReadingHistory> historyMap = new HashMap<>();
    private List<Manga> filteredList = new ArrayList<>();
    private final Executor executor = Executors.newFixedThreadPool(2);

    private List<Manga> mangaList;

    private boolean isContinueMode = false;
    private List<Manga> mangaListFull;
    private Map<Integer, Boolean> downloadMap = new HashMap<>();
    private long lastClickTime = 0;
    public MangaAdapter(
            Context context,
            List<Manga> mangaList,
            boolean isContinueMode,
            Map<Integer, ReadingHistory> historyMap,
            Map<Integer, Boolean> downloadMap

    ) {
        this.context = context;
        this.mangaList = mangaList;
        this.isContinueMode = isContinueMode;

        this.historyMap = historyMap != null ? historyMap : new HashMap<>();
        this.downloadMap = downloadMap != null ? downloadMap : new HashMap<>();

        this.mangaListFull = new ArrayList<>(mangaList);
    }




    @Override
    public MangaViewHolder onCreateViewHolder(
            ViewGroup parent,
            int viewType){

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_manga, parent, false);

        return new MangaViewHolder(view);
    }

    @Override
    public void onBindViewHolder(MangaViewHolder holder, int position){

        Manga manga = mangaList.get(position);

        holder.title.setText(manga.getTitle());
        holder.author.setText(manga.getAuthor());
        holder.status.setText(manga.getStatus());


        Glide.with(holder.itemView)
                .load(manga.getCover() != null ? manga.getCover() : R.drawable.placeholder)
                .placeholder(R.drawable.loading)
                .error(R.drawable.error)
                .centerCrop()
                .into(holder.cover);

        holder.txtProgress.setVisibility(View.GONE);
        holder.txtProgress.setText("");

        holder.txtStatusDownload.setVisibility(View.GONE);
        holder.txtStatusDownload.setText("");

        ReadingHistory history = null;

        if (historyMap != null) {
            history = historyMap.get(manga.getId());
        }

        if (history != null) {
            final ReadingHistory finalHistory = history;
            final int mangaId = manga.getId();
            executor.execute(() -> {
                String chapDisplay = finalHistory.getChapterNumber();
                new Handler(Looper.getMainLooper()).post(() -> {
                    int currentPos = holder.getAdapterPosition();
                    if (currentPos != RecyclerView.NO_POSITION && mangaList.get(currentPos).getId() == mangaId) {
                        holder.txtProgress.setText(
                                "Chap " + chapDisplay +
                                        " - Trang " + (finalHistory.getPage() + 1)
                        );
                        holder.txtProgress.setVisibility(View.VISIBLE);
                    }
                });
            });
        }

        Boolean downloaded = null;

        if (downloadMap != null) {
            downloaded = downloadMap.get(manga.getId());
        }

        if (Boolean.TRUE.equals(downloaded)) {
            holder.txtStatusDownload.setVisibility(View.VISIBLE);
        }

        holder.itemView.setOnClickListener(v -> {

            long now = System.currentTimeMillis();
            if (now - lastClickTime < 500) return;
            lastClickTime = now;

            int pos = holder.getAdapterPosition();
            if (pos == RecyclerView.NO_POSITION) return;

            Manga currentManga = mangaList.get(pos);

            AuthManager auth = new AuthManager();

            if (auth.getCurrentUser() == null) {
                openDetail(v.getContext(), currentManga);
                return;
            }

            String uid = auth.getCurrentUser().getUid();

            executor.execute(() -> {
                AppDatabase db = AppDatabase.getInstance(v.getContext());
                ReadingHistory dbHistory = db.readingHistoryDao().getHistory(currentManga.getId(), uid);
                
                new Handler(Looper.getMainLooper()).post(() -> {

                    if (dbHistory != null) {
                        String chapDisplay = dbHistory.getChapterNumber();
                        new AlertDialog.Builder(v.getContext())
                                .setTitle("Tiếp tục đọc?")
                                .setMessage("Bạn muốn đến chap " + chapDisplay + " không?")

                                .setPositiveButton("Có", (d, w) ->
                                        openReader(v.getContext(), currentManga,
                                                dbHistory.getChapterNumber(), dbHistory.getPage()))

                                .setNegativeButton("Không", (d, w) ->
                                        openDetail(v.getContext(), currentManga))

                                .show();

                    } else {
                        openDetail(v.getContext(), currentManga);
                    }

                });

            });

        });
    }
    private void openReader(Context ctx, Manga manga, String chapterNumber, int page){

        long now = System.currentTimeMillis();
        if(now - lastOpenTime < 500) return;
        lastOpenTime = now;

        Intent intent = new Intent(ctx, ReaderActivity.class);

        intent.putExtra("mangaId", manga.getId());
        intent.putExtra("chapterNumber", chapterNumber);
        intent.putExtra("page", page);

        ctx.startActivity(intent);
    }


    private long lastOpenTime = 0;

    private void openDetail(Context ctx, Manga manga){

        long now = System.currentTimeMillis();
        if(now - lastOpenTime < 500) return;
        lastOpenTime = now;

        Intent intent = new Intent(ctx, DetailActivity.class);
        intent.addFlags(Intent.FLAG_ACTIVITY_SINGLE_TOP);
        if(manga.getId() != 0){
            intent.putExtra("mangaId", manga.getId());
        } else {
            intent.putExtra("api_id", manga.getApiId());
        }

        ctx.startActivity(intent);
    }
    @Override
    public int getItemCount(){

        if(mangaList==null){

            return 0;

        }

        return mangaList.size();

    }

    public static class MangaViewHolder
            extends RecyclerView.ViewHolder{

        TextView title;

        TextView author;

        TextView status;
        TextView txtProgress;
        ImageView cover;
        TextView txtStatus;

        TextView txtStatusDownload;
        public MangaViewHolder(
                View itemView){

            super(itemView);

            title =
                    itemView.findViewById(
                            R.id.txtName
                    );

            author =
                    itemView.findViewById(
                            R.id.txtAuthor
                    );

            status =
                    itemView.findViewById(
                            R.id.txtStatus
                    );


            cover =
                    itemView.findViewById(
                            R.id.imgCover
                    );
            txtStatusDownload = itemView.findViewById(R.id.txtStatusDownload);
            txtProgress = itemView.findViewById(R.id.txtProgress);
        }

    }

    @Override
    public Filter getFilter(){

        return mangaFilter;

    }

    private Filter mangaFilter =
            new Filter(){

                @Override
                protected FilterResults performFiltering(
                        CharSequence constraint){

                    List<Manga> filteredList =
                            new ArrayList<>();

                    if(constraint==null
                            || constraint.length()==0){

                        filteredList.addAll(
                                mangaListFull
                        );

                    }
                    else{

                        String pattern =
                                constraint
                                        .toString()
                                        .toLowerCase()
                                        .trim();

                        for(Manga item :
                                mangaListFull){

                            if(item.getTitle()
                                    .toLowerCase()
                                    .contains(pattern)

                                    || item.getAuthor()
                                    .toLowerCase()
                                    .contains(pattern)

                                    || item.getStatus()
                                    .toLowerCase()
                                    .contains(pattern)){

                                filteredList.add(item);

                            }

                        }

                    }

                    FilterResults results =
                            new FilterResults();

                    results.values =
                            filteredList;

                    return results;

                }

                @Override
                protected void publishResults(
                        CharSequence constraint,
                        FilterResults results){

                    mangaList.clear();

                    mangaList.addAll(
                            (List)results.values
                    );

                    notifyDataSetChanged();

                }

            };

    public void updateData(
            List<Manga> newList,
            Map<Integer, ReadingHistory> newHistory,
            Map<Integer, Boolean> newDownload
    ) {
        if (newList == null) newList = new ArrayList<>();
        if (newHistory == null) newHistory = new HashMap<>();
        if (newDownload == null) newDownload = new HashMap<>();

        mangaList.clear();
        mangaList.addAll(newList);

        mangaListFull.clear();
        mangaListFull.addAll(newList);

        historyMap.clear();
        historyMap.putAll(newHistory);

        downloadMap.clear();
        downloadMap.putAll(newDownload);

        notifyDataSetChanged();

        if (!isContinueMode) {
            mangaListFull.clear();
            mangaListFull.addAll(newList);
        }
    }
    public void preloadHistory(){

        executor.execute(() -> {

            AuthManager auth = new AuthManager();

            if(auth.getCurrentUser() == null) return;

            String uid = auth.getCurrentUser().getUid();

            AppDatabase db = AppDatabase.getInstance(context);

            List<ReadingHistory> list =
                    db.readingHistoryDao().getAllHistory(uid);

            for(ReadingHistory h : list){
                historyMap.put(h.getMangaId(), h);
            }

            new Handler(Looper.getMainLooper()).post(() -> {
                isContinueMode = true;
                notifyDataSetChanged();
            });

        });
    }
    private boolean isDownloaded(Manga manga){
        AppDatabase db = AppDatabase.getInstance(context);

        List<Chapter> chapters =
                db.chapterDao().getChaptersByManga(manga.getId());

        for(Chapter c : chapters){
            int count =
                    db.pageDao().countPages(c.getId());

            if(count > 0){
                return true;
            }
        }
        return false;
    }
    public void preloadDownload(){

        executor.execute(() -> {

            AppDatabase db = AppDatabase.getInstance(context);

            for(Manga manga : mangaList){

                boolean downloaded = false;

                List<Chapter> chapters =
                        db.chapterDao().getChaptersByManga(manga.getId());

                for(Chapter c : chapters){
                    int count = db.pageDao().countPages(c.getId());
                    if(count > 0){
                        downloaded = true;
                        break;
                    }
                }

                downloadMap.put(manga.getId(), downloaded);
            }

            new Handler(Looper.getMainLooper()).post(this::notifyDataSetChanged);
        });
    }
}
