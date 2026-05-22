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
import com.example.manga.model.Page;

import java.io.File;
import java.util.List;
public class PageAdapter extends RecyclerView.Adapter<PageAdapter.PageViewHolder> {

    private List<Page> pageList;
    private OnItemClickListener listener;

    public interface OnItemClickListener{
        void onItemClick();
    }
    public PageAdapter(List<Page> pageList) {
        this.pageList = pageList;
    }
    public void setOnItemClickListener(OnItemClickListener listener){
        this.listener = listener;
    }
    @NonNull
    @Override
    public PageViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {
        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_page, parent, false);
        return new PageViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull PageViewHolder holder, int position) {

        Page page = pageList.get(position);

        Context context = holder.imageView.getContext();

        if(page.getLocalPath() != null && !page.getLocalPath().isEmpty()){

            File file = new File(page.getLocalPath());

            if(file.exists()){
                Glide.with(context)
                        .load(page.getImageUrl())
                        .placeholder(R.drawable.loading)
                        .error(R.drawable.error)
                        .into(holder.imageView);
            } else {
                Glide.with(context)
                        .load(page.getImageUrl())
                        .placeholder(R.drawable.loading)
                        .error(R.drawable.error)
                        .into(holder.imageView);
            }

        }else{

            Glide.with(context)
                    .load(page.getImageUrl())
                    .placeholder(R.drawable.loading)
                    .into(holder.imageView);
        }

        holder.pageNumber.setText("Page " + page.getPageNumber());
    }

    @Override
    public int getItemCount() {
        return pageList.size();
    }

    class PageViewHolder extends RecyclerView.ViewHolder {
        ImageView imageView;
        TextView pageNumber;

        public PageViewHolder(@NonNull View itemView) {
            super(itemView);

            imageView = itemView.findViewById(R.id.pageImage);
            pageNumber = itemView.findViewById(R.id.pageNumber);

            itemView.setOnClickListener(v -> {

                if(listener != null){
                    listener.onItemClick();
                }

            });
        }
    }
}