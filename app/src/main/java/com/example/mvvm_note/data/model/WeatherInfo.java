package com.example.mvvm_note.data.model;

import com.squareup.moshi.Json;

public class WeatherInfo {

    @Json(name = "description")
    private String description;

    public String getDescription() { return description; }

    @Json(name = "icon")
    private String icone;

    public String getIcone() { return icone; }
}

