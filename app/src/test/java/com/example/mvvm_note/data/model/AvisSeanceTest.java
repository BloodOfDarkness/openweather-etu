package com.example.mvvm_note.data.model;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import org.junit.Test;

// Tests de la règle de décision "Avis sur la séance".
// Test unitaire pur : aucune dépendance Android, s'exécute sans lancer l'app.
public class AvisSeanceTest {

    // ---- Qualité de l'air ----

    @Test
    public void airBon_estAcceptable() {
        assertTrue(AvisSeance.airAcceptable(1));
    }

    @Test
    public void airCorrect_estAcceptable() {
        assertTrue(AvisSeance.airAcceptable(2));
    }

    @Test
    public void airModere_nEstPasAcceptable() {
        assertFalse(AvisSeance.airAcceptable(3));
    }

    @Test
    public void airMedocreEtPire_neSontPasAcceptables() {
        assertFalse(AvisSeance.airAcceptable(4));
        assertFalse(AvisSeance.airAcceptable(5));
    }

    // ---- Séance sur terre (seuil 5 °C) ----

    @Test
    public void terre_airBonEtChaud_estMaintenue() {
        assertTrue(AvisSeance.estMaintenue(
                AvisSeance.TypeSeance.TERRE, 1, 18.0));
    }

    @Test
    public void terre_airCorrectEtExactement5degres_estMaintenue() {
        assertTrue(AvisSeance.estMaintenue(
                AvisSeance.TypeSeance.TERRE, 2, 5.0));
    }

    @Test
    public void terre_airCorrectEtJusteSous5degres_estAnnulee() {
        assertFalse(AvisSeance.estMaintenue(
                AvisSeance.TypeSeance.TERRE, 2, 4.9));
    }

    @Test
    public void terre_airTropPollue_estAnnuleeQuoiQueFasseLaTemperature() {
        assertFalse(AvisSeance.estMaintenue(
                AvisSeance.TypeSeance.TERRE, 3, 25.0));
    }

    @Test
    public void terre_airBonEtFroid_estAnnulee() {
        assertFalse(AvisSeance.estMaintenue(
                AvisSeance.TypeSeance.TERRE, 1, -2.0));
    }

    // ---- Séance sur eau (seuil 10 °C) ----

    @Test
    public void eau_airBonEtExactement10degres_estMaintenue() {
        assertTrue(AvisSeance.estMaintenue(
                AvisSeance.TypeSeance.EAU, 1, 10.0));
    }

    @Test
    public void eau_airBonEtJusteSous10degres_estAnnulee() {
        assertFalse(AvisSeance.estMaintenue(
                AvisSeance.TypeSeance.EAU, 2, 9.9));
    }

    @Test
    public void eau_airTropPollue_estAnnuleeQuoiQueFasseLaTemperature() {
        assertFalse(AvisSeance.estMaintenue(
                AvisSeance.TypeSeance.EAU, 4, 20.0));
    }

    // ---- Le seuil terre ne suffit pas pour l'eau ----

    @Test
    public void memeConditions_maintienTerreMaisPasEau() {
        // Entre 5 et 10 °C inclus : terre maintenue, eau annulée
        double temp = 7.0;
        assertTrue(AvisSeance.estMaintenue(
                AvisSeance.TypeSeance.TERRE, 1, temp));
        assertFalse(AvisSeance.estMaintenue(
                AvisSeance.TypeSeance.EAU, 1, temp));
    }
}
