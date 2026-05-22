package com.example.manga.model;

import com.google.gson.annotations.SerializedName;

import java.util.List;

public class ChapterData {
    public String hash;

    @SerializedName("data")
    public List<String> data;

    @SerializedName("dataSaver")
    public List<String> dataSaver;
}