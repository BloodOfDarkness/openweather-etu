# User story 2 — Obtenir un avis sur la séance

> **En tant qu'animateur**, je veux un écran « Avis sur la séance », accessible depuis
> l'accueil, qui m'indique si les séances sur terre et sur eau peuvent être maintenues.

## Ce que fait la fonctionnalité

Un nouveau bouton **« Avis séance »** sur l'écran d'accueil ouvre l'écran
« Avis sur la séance ». Celui-ci affiche, pour chaque type de séance,
**« Maintenue »** ou **« Annulée »** :

| Type de séance | Règle de maintien |
|---|---|
| Sur terre | AQI **Bon (1)** ou **Correct (2)** **et** température ≥ **5 °C** |
| Sur eau | AQI **Bon (1)** ou **Correct (2)** **et** température ≥ **10 °C** |

Les données utilisées sont celles déjà chargées par la user story 1 : l'indice AQI
(qualité de l'air) et la température actuelle à Annecy.

## Architecture : la règle de décision est une classe pure

Exigence clé de la story : *« le calcul de l'avis doit pouvoir être testé sans
lancer l'application »*. La logique vit donc dans une classe **sans aucune
dépendance Android** — ni ViewModel, ni Fragment, ni réseau. Les données (AQI,
température) sont passées en paramètres, ce qui la rend testable par un simple
test JUnit.

```
AvisSeance (classe pure : règle métier)   ← testée par AvisSeanceTest (JUnit)
        ▲                       ▲
        │ int aqi, double temp  │
MeteoFragment            AvisSeanceFragment
(bouton « Avis séance »)  (observe la météo et l'air, affiche les verdicts)
```

## Fichiers créés

### `data/model/AvisSeance.java` — la règle métier

Classe pure, deux méthodes statiques :

- `airAcceptable(int aqi)` : vrai si l'indice est Bon (1) ou Correct (2) —
  condition commune aux deux types de séance ;
- `estMaintenue(TypeSeance seance, int aqi, double temperature)` : applique le
  seuil correspondant (`SEUIL_TERRE = 5.0`, `SEUIL_EAU = 10.0`) après la vérification
  de la qualité de l'air.

L'énumération interne `TypeSeance { TERRE, EAU }` désigne le type de séance.

### `data/model/AvisSeanceTest.java` — 13 tests unitaires (JUnit)

Dans `app/src/test/...` : s'exécute sur la JVM, sans émulateur, avec
`./gradlew testDebugUnitTest`. Couverture :

- qualité de l'air : Bon et Correct acceptables, Modéré / Médiocre / Très mauvais refusés ;
- terre : maintien à 18 °C, maintien **exactement à 5.0** (le seuil est inclus),
  annulation à 4.9, annulation si l'air est trop pollué même à 25 °C, annulation au froid ;
- eau : maintien **exactement à 10.0**, annulation à 9.9, annulation si l'air est trop pollué ;
- cas de distinction : à 7 °C avec un air bon, la séance terre est maintenue mais
  pas la séance eau.

Résultat : `tests="13" failures="0" errors="0"`.

### `ui/fragment/AvisSeanceFragment.java` — le nouvel écran

- Crée son `MeteoViewModel` (même pattern que `MeteoDetailsFragment` : Hilt injecte
  le repository, le constructeur du ViewModel déclenche `actualiser()`).
- Observe **les deux** LiveData : `getMeteo()` (température) et `getAir()` (AQI).
  Chaque observer stocke la valeur dans un champ (`temperature`, `aqi`) puis
  appelle `mettreAJour()` qui recalcule les deux verdicts — ainsi l'écran se met à
  jour dès que les deux données sont disponibles, dans n'importe quel ordre.
- Tant qu'une donnée manque (chargement ou échec réseau), les verdicts restent
  vides et un message d'explication s'affiche (`text_avis_indisponible`) au lieu
  d'un verdict erroné.
- Les erreurs réseau sont affichées via `text_erreur` (même traitement que l'accueil).

### `res/layout/fragment_avis_seance.xml`

Titre, deux cartes (`MaterialCardView`) — « Séance sur terre » / « Séance sur eau » —
avec chacune un `TextView` de verdict, plus les TextViews d'indisponibilité et
d'erreur.

## Fichiers modifiés

### `res/navigation/nav_graph.xml`

- Nouvelle destination `avisSeanceFragment` (label `title_avis_seance`) ;
- Nouvelle action `action_meteoFragment_to_avisSeanceFragment` depuis `meteoFragment`.

SafeArgs génère alors `MeteoFragmentDirections.actionMeteoFragmentToAvisSeanceFragment()`.

### `ui/fragment/MeteoFragment.java`

Nouveau listener : le bouton `button_avis_seance` navigue vers le nouvel écran
(aucun argument nécessaire : l'écran relit les données via le ViewModel).

### `res/layout/fragment_meteo.xml`

Bouton pleine largeur `button_avis_seance` sous la rangée « Actualiser / Détails ».

### `res/values/strings.xml`

```xml
<string name="button_avis_seance">Avis séance</string>
<string name="title_avis_seance">Avis sur la séance</string>
<string name="avis_seance_terre">Séance sur terre</string>
<string name="avis_seance_eau">Séance sur eau</string>
<string name="avis_maintenue">Maintenue</string>
<string name="avis_annulee">Annulée</string>
<string name="avis_donnees_manquantes">Données météo ou qualité de l\'air indisponibles…</string>
```

## Vérification

```bash
# Tests unitaires de la règle de décision (sans émulateur)
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 ./gradlew testDebugUnitTest \
    --tests "com.example.mvvm_note.data.model.AvisSeanceTest"

# Build complet
JAVA_HOME=/usr/lib/jvm/java-17-openjdk-amd64 ./gradlew assembleDebug
```

À l'exécution : depuis l'accueil, le bouton « Avis séance » ouvre le nouvel écran ;
chaque carte affiche « Maintenue » ou « Annulée » dès que la météo et la qualité de
l'air sont chargées.

## Limites connues

- L'avis se base sur la météo et la qualité de l'air **actuelles** (et non sur les
  prévisions 5 jours) — conforme à l'énoncé de la story.
- Le ViewModel de `AvisSeanceFragment` est une instance propre au fragment (pattern
  existant du projet) : l'ouverture de l'écran relance une requête. C'est
  acceptable : les données sont de toute façon rafraîchies.
