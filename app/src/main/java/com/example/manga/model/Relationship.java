package com.example.manga.model;

import com.google.gson.JsonObject;
import com.google.gson.annotations.SerializedName;

public class Relationship {
    public String type;

    @SerializedName("attributes")
    public JsonObject attributes;


}