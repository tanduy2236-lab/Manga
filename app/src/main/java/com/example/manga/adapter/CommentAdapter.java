package com.example.manga.adapter;

import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;
import android.widget.TextView;

import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

import com.example.manga.R;
import com.example.manga.model.Comment;

import java.util.ArrayList;
import java.util.List;

public class CommentAdapter extends RecyclerView.Adapter<CommentAdapter.CommentViewHolder> {

    private List<Comment> commentList = new ArrayList<>();

    public void submitList(List<Comment> list){
        commentList.clear();
        if(list != null){
            commentList.addAll(list);
        }
        notifyDataSetChanged();
    }

    @NonNull
    @Override
    public CommentViewHolder onCreateViewHolder(@NonNull ViewGroup parent, int viewType) {

        View view = LayoutInflater.from(parent.getContext())
                .inflate(R.layout.item_comment, parent, false);

        return new CommentViewHolder(view);
    }

    @Override
    public void onBindViewHolder(@NonNull CommentViewHolder holder, int position) {

        Comment comment = commentList.get(position);

        holder.txtContent.setText(comment.content);

        if(comment.username != null && !comment.username.isEmpty()){
            holder.txtUser.setText(comment.username);
        } else {
            holder.txtUser.setText("User_" + comment.userId.substring(0,5));
        }

        holder.txtTime.setText(formatTime(comment.timestamp));
    }

    @Override
    public int getItemCount() {
        return commentList.size();
    }

    public static class CommentViewHolder extends RecyclerView.ViewHolder {

        TextView txtUser, txtContent, txtTime;

        public CommentViewHolder(@NonNull View itemView) {
            super(itemView);

            txtUser = itemView.findViewById(R.id.txtUser);
            txtContent = itemView.findViewById(R.id.txtContent);
            txtTime = itemView.findViewById(R.id.txtTime);
        }
    }

    private String formatTime(long timeMillis){
        long now = System.currentTimeMillis();
        long diff = now - timeMillis;

        long minutes = diff / (1000 * 60);
        long hours = diff / (1000 * 60 * 60);
        long days = diff / (1000 * 60 * 60 * 24);

        if(minutes < 1) return "Vừa xong";
        if(minutes < 60) return minutes + " phút trước";
        if(hours < 24) return hours + " giờ trước";
        return days + " ngày trước";
    }
}