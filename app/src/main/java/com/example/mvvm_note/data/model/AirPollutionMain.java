package com.example.mvvm_note.data.model;

import com.squareup.moshi.Json;

// Indice de qualité de l'air OpenWeatherMap : entier de 1 à 5
// 1 = Good, 2 = Fair, 3 = Moderate, 4 = Poor, 5 = Very Poor
public class AirPollutionMain {

    @Json(name = "aqi")
    private int aqi;

    public int getAqi() { return aqi; }
}
