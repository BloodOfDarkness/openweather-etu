package com.example.mvvm_note.data.model;

import com.squareup.moshi.Json;

public class AirPollutionItem {

    @Json(name = "main")
    private AirPollutionMain main;

    @Json(name = "components")
    private AirPollutionComponents components;

    public AirPollutionMain getMain() { return main; }
    public AirPollutionComponents getComponents() { return components; }
}
