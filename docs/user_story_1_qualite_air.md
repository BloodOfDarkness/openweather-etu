# User story 1 — Consulter la qualité de l'air

> **En tant qu'animateur**, je veux voir sur l'écran d'accueil la qualité de l'air actuelle
> à Annecy, afin de connaître le niveau de pollution avant ma séance.

## Ce que fait la fonctionnalité

L'écran d'accueil (`MeteoFragment`) affiche désormais, sous la météo actuelle :

- le **libellé français** de l'indice de qualité de l'air (AQI) : Bon, Correct, Modéré,
  Médiocre ou Très mauvais ;
- la **concentration PM2,5 en µg/m³**.

Les données proviennent de l'API
[OpenWeatherMap Air Pollution](https://openweathermap.org/api/air_pollution)
pour les coordonnées d'Annecy (45.899, 6.129).

## Architecture : flux de données (MVVM)

```
OpenWeatherService          (endpoint Retrofit air_pollution)
        │  Call<AirPollution>
        ▼
MeteoRepository             (enqueue → MutableLiveData<AirPollution>)
        │  LiveData<AirPollution>
        ▼
MeteoViewModel              (expose getAir(), lance le chargement)
        │  observe()
        ▼
MeteoFragment               (met à jour fragment_meteo.xml)
```

Le flux suit exactement le pattern déjà en place pour la météo actuelle
(`getCurrentWeather`) et les prévisions (`getForecastFiveDays`) : Hilt injecte le
service dans le repository, le repository expose des `LiveData`, le ViewModel les
relaie, le Fragment observe.

## Fichiers créés

### `data/model/AirPollution.java`

Racine de la réponse JSON de l'API. Mappe le tableau `list` (Moshi, champ renommé
`liste`) et expose :

- `getPremier()` : renvoie le premier élément de la liste — c'est la mesure actuelle —
  ou `null` si la liste est vide ;
- `libelleAqi(int aqi)` : méthode **statique** qui traduit l'index 1–5 de l'API en
  identifiant de ressource string (voir plus bas). Le libellé reste dans
  `strings.xml`, la classe ne contient pas de texte en dur.

### `data/model/AirPollutionItem.java`

Un élément de `list`. Contient deux objets :

- `main` → `AirPollutionMain` (indice global) ;
- `components` → `AirPollutionComponents` (concentrations).

### `data/model/AirPollutionMain.java`

L'objet `main` de la réponse : un seul champ `aqi`, un **entier de 1 à 5**
(contrairement à un nombre décimal — la doc de l'API renvoie un entier).

### `data/model/AirPollutionComponents.java`

Les concentrations de polluants. Seul `pm2_5` nous intéresse pour cette user story :

```java
@Json(name = "pm2_5")   // "pm2_5" n'est pas un identifiant Java valide
private double pm25;
```

### À propos des annotations `@Json`

Moshi mappe par défaut chaque champ Java sur la clé JSON de même nom. L'annotation
`@Json(name = "...")` n'est nécessaire que lorsque les noms diffèrent :

| Clé JSON | Champ Java | Annotation |
|---|---|---|
| `aqi` | `aqi` | non (noms identiques) |
| `pm2_5` | `pm25` | **oui** (`2_5` interdit en Java) |
| `list` | `liste` | **oui** |
| `name` | `ville` | **oui** (déjà le cas dans `Weather.java`) |

## Fichiers modifiés

### `data/api/OpenWeatherService.java`

Nouvelle méthode, sur le modèle des deux existantes :

```java
// GET https://api.openweathermap.org/data/2.5/air_pollution?lat=...&lon=...&appid=...
// Pas d'unités ni de langue : l'AQI est un index 1-5 et les
// concentrations sont toujours en µg/m³.
@GET("air_pollution")
Call<AirPollution> getAirPollution(
        @Query("lat") double lat,
        @Query("lon") double lon,
        @Query("appid") String apiKey);
```

Deux points importants :

- l'endpoint relatif est **`air_pollution`** (avec un underscore) — le `BASE_URL` de
  `NetworkModule` finissant par `/data/2.5/`, l'URL complète est correcte ;
- **pas de paramètres `units` ni `lang`** : contrairement à `weather` et `forecast`,
  cette API n'en propose pas (l'AQI est un index, les concentrations sont toujours
  en µg/m³).

### `data/repository/MeteoRepository.java`

- Nouvelle `MutableLiveData<AirPollution> air` + getter `getAir()`.
- Nouvelle méthode `chargerAir(double lat, double lon)` : prépare la requête avec
  `BuildConfig.OWM_API_KEY` puis `enqueue` avec le même traitement que les autres
  méthodes — `onResponse` pousse le résultat dans `air` (ou le code HTTP dans
  `erreur`), `onFailure` pousse le message réseau dans `erreur`. L'erreur est
  partagée avec la météo et les prévisions, comme avant.

### `viewmodel/MeteoViewModel.java`

- `actualiser()` lance aussi `repository.chargerAir(ANNECY_LAT, ANNECY_LON)` ;
  la qualité de l'air se charge donc à l'ouverture de l'écran et au clic sur
  « Actualiser », sans code supplémentaire.
- Getter `getAir()` qui relaie la LiveData du repository.

### `res/values/strings.xml`

Nouvelles ressources :

```xml
<string name="titre_qualite_air">Qualité de l\'air</string>
<string name="aqi_1">Bon</string>
<string name="aqi_2">Correct</string>
<string name="aqi_3">Modéré</string>
<string name="aqi_4">Médiocre</string>
<string name="aqi_5">Très mauvais</string>
<string name="aqi_inconnu">Inconnue</string>
<string name="format_pm25">PM2,5 : %1$.1f µg/m³</string>
```

### `res/layout/fragment_meteo.xml`

Dans la carte de la météo actuelle, sous `text_details` :

- `text_qualite_air_titre` — titre fixe « Qualité de l'air » ;
- `text_aqi` — libellé de l'indice (rempli par le code) ;
- `text_pm25` — concentration PM2,5 (remplie par le code).

Des `tools:text` permettent la prévisualisation dans Android Studio.

### `ui/fragment/MeteoFragment.java`

Nouvel observer dans `onViewCreated`, sur le même modèle que ceux de la météo :

```java
viewModel.getAir().observe(getViewLifecycleOwner(), air -> {
    AirPollutionItem item = air.getPremier();
    if (item == null || item.getMain() == null
            || item.getComponents() == null) {
        binding.textAqi.setText(R.string.aqi_inconnu);
        binding.textPm25.setText("");
        return;
    }
    binding.textAqi.setText(AirPollution.libelleAqi(item.getMain().getAqi()));
    binding.textPm25.setText(getString(R.string.format_pm25,
            item.getComponents().getPm25()));
});
```

Si les données sont absentes ou incomplètes, l'écran affiche « Inconnue » au lieu
de planter.

## Table de correspondance de l'indice AQI

| Index API | Libellé affiché | Signification OWM |
|---|---|---|
| 1 | Bon | Good |
| 2 | Correct | Fair |
| 3 | Modéré | Moderate |
| 4 | Médiocre | Poor |
| 5 | Très mauvais | Very Poor |

## Vérification

- `./gradlew assembleDebug` compile sans erreur (JDK 17 requis :
  `JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64`).
- À l'exécution : le libellé et le PM2,5 apparaissent dès l'ouverture de l'écran
  d'accueil et se rafraîchissent avec le bouton « Actualiser ».
- En debug, `HttpLoggingInterceptor` (niveau `BODY`) journalise l'URL appelée et le
  JSON reçu dans Logcat, ce qui permet de vérifier le mapping Moshi
  (`aqi`, `pm2_5`).

## Limites connues / suite

- La user story 2 (« Avis sur la séance ») réutilisera `libelleAqi` et la règle de
  décision (AQI Bon/Correct + seuils 5 °C terre / 10 °C eau), à implémenter dans une
  classe pure pour être testable sans lancer l'application.
- Le PM10 et les autres polluants ne sont pas mappés : seule la donnée demandée
  par la story (`pm2_5`) est conservée.
