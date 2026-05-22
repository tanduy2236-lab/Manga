package com.example.manga.model;


import com.google.gson.JsonElement;

import java.util.List;
import java.util.Map;

public class Attributes {
    public Map<String, String> title;
    public JsonElement description;

    public String status;

    public List<Tag> tags;
}
