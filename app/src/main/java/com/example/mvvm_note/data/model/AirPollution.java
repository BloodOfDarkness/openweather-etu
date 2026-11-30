package com.example.mvvm_note.data.model;

import androidx.annotation.StringRes;

import com.example.mvvm_note.R;
import com.squareup.moshi.Json;

import java.util.List;

public class AirPollution {

    @Json(name = "list")
    private List<AirPollutionItem> liste;

    // L'API renvoie une liste ; pour la qualité de l'air "actuelle",
    // on prend le premier élément.
    public AirPollutionItem getPremier() {
        return (liste == null || liste.isEmpty()) ? null : liste.get(0);
    }

    // Libellé français de l'indice AQI (1 à 5). Renvoie l'id de la
    // ressource string : la traduction reste dans strings.xml.
    @StringRes
    public static int libelleAqi(int aqi) {
        switch (aqi) {
            case 1:  return R.string.aqi_1;   // Bon
            case 2:  return R.string.aqi_2;   // Correct
            case 3:  return R.string.aqi_3;   // Modéré
            case 4:  return R.string.aqi_4;   // Médiocre
            case 5:  return R.string.aqi_5;   // Très mauvais
            default: return R.string.aqi_inconnu;
        }
    }
}

