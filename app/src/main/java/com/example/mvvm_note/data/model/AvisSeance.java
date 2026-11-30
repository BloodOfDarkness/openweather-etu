package com.example.mvvm_note.data.model;

// Règle de décision "Avis sur la séance" de l'association Lac & Cimes.
//
// Classe volontairement pure (pas d'Android, pas de réseau) : la logique
// doit pouvoir être testée par un simple test unitaire JUnit, sans lancer
// l'application. Les données (AQI, température) sont passées en paramètres.
public class AvisSeance {

    public enum TypeSeance { TERRE, EAU }

    // Températures minimales de maintien, en °C
    public static final double SEUIL_TERRE = 5.0;
    public static final double SEUIL_EAU = 10.0;

    // Une séance (terre ou eau) n'est maintenue que si la qualité de
    // l'air est Bon (1) ou Correct (2).
    public static boolean airAcceptable(int aqi) {
        return aqi == 1 || aqi == 2;
    }

    // Avis de maintien pour un type de séance :
    //   terre : AQI Bon ou Correct ET température >= 5 °C
    //   eau   : AQI Bon ou Correct ET température >= 10 °C
    public static boolean estMaintenue(TypeSeance seance, int aqi, double temperature) {
        if (!airAcceptable(aqi)) {
            return false;
        }
        double seuil = (seance == TypeSeance.EAU) ? SEUIL_EAU : SEUIL_TERRE;
        return temperature >= seuil;
    }
}
