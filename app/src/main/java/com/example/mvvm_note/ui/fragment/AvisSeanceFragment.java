package com.example.mvvm_note.ui.fragment;

import android.os.Bundle;
import android.view.LayoutInflater;
import android.view.View;
import android.view.ViewGroup;

import androidx.annotation.NonNull;
import androidx.annotation.Nullable;
import androidx.fragment.app.Fragment;
import androidx.lifecycle.ViewModelProvider;

import com.example.mvvm_note.R;
import com.example.mvvm_note.data.model.AirPollution;
import com.example.mvvm_note.data.model.AirPollutionItem;
import com.example.mvvm_note.data.model.AvisSeance;
import com.example.mvvm_note.data.model.Weather;
import com.example.mvvm_note.databinding.FragmentAvisSeanceBinding;
import com.example.mvvm_note.viewmodel.MeteoViewModel;

import dagger.hilt.android.AndroidEntryPoint;

@AndroidEntryPoint
public class AvisSeanceFragment extends Fragment {

    private FragmentAvisSeanceBinding binding;
    private MeteoViewModel viewModel;

    // Dernières valeurs reçues : les deux observers alimentent ces
    // champs, puis mettreAJour() recalcule les deux verdicts.
    private Double temperature;
    private Integer aqi;

    @Override
    public View onCreateView(@NonNull LayoutInflater inflater,
                             @Nullable ViewGroup container,
                             @Nullable Bundle savedInstanceState) {
        binding = FragmentAvisSeanceBinding.inflate(inflater, container, false);
        return binding.getRoot();
    }

    @Override
    public void onViewCreated(@NonNull View view, Bundle savedInstanceState) {
        super.onViewCreated(view, savedInstanceState);
        viewModel = new ViewModelProvider(this).get(MeteoViewModel.class);

        // Température actuelle (nécessaire aux seuils 5 °C / 10 °C)
        viewModel.getMeteo().observe(getViewLifecycleOwner(), meteo -> {
            temperature = lireTemperature(meteo);
            mettreAJour();
        });

        // Indice AQI actuel (nécessaire à la qualité de l'air)
        viewModel.getAir().observe(getViewLifecycleOwner(), air -> {
            aqi = lireAqi(air);
            mettreAJour();
        });

        // Erreur : on affiche le message, ou on le masque (null)
        viewModel.getErreur().observe(getViewLifecycleOwner(), msg -> {
            binding.textErreur.setText(msg);
            binding.textErreur.setVisibility(
                    msg == null ? View.GONE : View.VISIBLE);
        });
    }

    private Double lireTemperature(Weather meteo) {
        if (meteo == null || meteo.getMain() == null) {
            return null;
        }
        return meteo.getMain().getTemperature();
    }

    private Integer lireAqi(AirPollution air) {
        if (air == null) {
            return null;
        }
        AirPollutionItem item = air.getPremier();
        if (item == null || item.getMain() == null) {
            return null;
        }
        return item.getMain().getAqi();
    }

    // Recalcule les deux verdicts dès qu'une donnée arrive.
    private void mettreAJour() {
        if (temperature == null || aqi == null) {
            // Données pas encore chargées (ou échec réseau) :
            // on affiche l'explication plutôt que des verdicts erronés.
            binding.textAvisIndisponible.setVisibility(View.VISIBLE);
            binding.textVerdictTerre.setText("");
            binding.textVerdictEau.setText("");
            return;
        }
        binding.textAvisIndisponible.setVisibility(View.GONE);
        binding.textVerdictTerre.setText(verdict(
                AvisSeance.estMaintenue(AvisSeance.TypeSeance.TERRE,
                        aqi, temperature)));
        binding.textVerdictEau.setText(verdict(
                AvisSeance.estMaintenue(AvisSeance.TypeSeance.EAU,
                        aqi, temperature)));
    }

    private String verdict(boolean maintenue) {
        return maintenue ? getString(R.string.avis_maintenue)
                : getString(R.string.avis_annulee);
    }

    @Override
    public void onDestroyView() {
        super.onDestroyView();
        binding = null;
    }
}
