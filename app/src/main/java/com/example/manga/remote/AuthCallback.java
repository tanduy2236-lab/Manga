package com.example.manga.remote;

public interface AuthCallback {

    void onSuccess();

    void onError(String error);

}