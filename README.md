# GestionContacts — Application progressive (TP5-2 → TP5-3 → TP5-4)

Application Android en Kotlin avec interfaces XML évoluant progressivement à travers trois TPs :
- **Branche `tp5-2-v2` (tag `v2-tp5-2`)** : TP5-2 — deux activités (`MainActivity`, `DetailActivity`), `ListView` personnalisée, Intents implicites, galerie et caméra.
- **Branche `tp5-3-v3` (tag `v3-tp5-3`)** : TP5-3 — activité unique + fragments dynamiques, `RecyclerView` filtrable, `ContactViewModel` (`StateFlow`), coordonnées GPS et Google Maps.
- **Branche `tp5-4-v4` / `main` (tag `v4-tp5-4`)** : TP5-4 — persistance SQLite native (`contacts.db`), CRUD complet hors thread principal, copie locale des photos dans `filesDir`, et préférences utilisateur (`PreferenceFragmentCompat` + `SharedPreferences`).

## Architecture finale (Version 4)
- `data/` : `Contact`, `ContactContract`, `ContactDbHelper`, `ContactDao`, `PhotoStorageHelper`
- `prefs/` : `PreferencesManager`, `AppPreferences`
- UI / Navigation : `MainActivity`, `ListeContactsFragment`, `DetailContactFragment`, `CarteContactFragment`, `ParametresFragment`, `ContactRecyclerAdapter`, `ContactViewModel`, `ContactValidator`

## Configuration Google Maps (sans secret sur Git)
Ajoutez votre clé API dans `local.properties` (exclu par `.gitignore`) :
```properties
MAPS_API_KEY=VOTRE_CLE_API_GOOGLE_MAPS
```
Un modèle est fourni dans `local.properties.example`.

## Compilation et tests unitaires
```powershell
./gradlew assembleDebug testDebugUnitTest
```
