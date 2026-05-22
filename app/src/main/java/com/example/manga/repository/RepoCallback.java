package com.example.manga.repository;

public interface RepoCallback<T>{
    void onSuccess(T data);

    default void onError(String error){}
}