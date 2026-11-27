# GestionContacts — TP5-3 (Version 3)

Évolution de l'application de gestion de contacts vers une architecture mono-activité à fragments dynamiques, `RecyclerView` filtrable, `ViewModel` partagé avec `StateFlow` et intégration du SDK Google Maps.

## Nouveautés (Version 3)
- **Activité unique (`MainActivity`)** avec `FragmentContainerView` et `MaterialToolbar`.
- **Trois fragments dynamiques** : `ListeContactsFragment`, `DetailContactFragment`, `CarteContactFragment`.
- **`RecyclerView` + `ListAdapter` (`DiffUtil`)** remplaçant la `ListView`, avec barre de recherche temps réel insensible à la casse (nom, prénom, téléphone).
- **Communication entre fragments** : identifiant `contactId` passé via `Bundle`, état partagé et survie aux rotations assurés par `ContactViewModel` (`StateFlow`).
- **Coordonnées GPS et Google Maps** : `latitude`/`longitude` (`Double?`) avec validation `[-90, 90]` et `[-180, 180]`, affichage sur `SupportMapFragment` avec marqueur et centrage.
- **Sécurité de la clé API** : lue depuis `local.properties` (`MAPS_API_KEY`) via `manifestPlaceholders` (voir `local.properties.example`), jamais versionnée dans Git.

## Branches Git du projet
- `tp5-2-v2` (tag `v2-tp5-2`) : Version 2 (`MainActivity` + `DetailActivity` + `ListView`)
- `tp5-3-v3` (tag `v3-tp5-3`) : Version 3 (Fragments + `RecyclerView` + Google Maps)

## Configuration de la clé Google Maps
Ajoutez dans `local.properties` (non suivi par Git) :
```properties
MAPS_API_KEY=VOTRE_CLE_API_GOOGLE_MAPS
```

## Compilation et tests
```powershell
./gradlew assembleDebug testDebugUnitTest
```
