package com.example.manga.dao;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import com.example.manga.model.Comment;

import java.util.List;

@Dao
public interface CommentDAO {

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(Comment comment);

    @Query("SELECT * FROM Comment WHERE mangaId = :mangaId ORDER BY timestamp DESC")
    List<Comment> getCommentsByManga(int mangaId);

}