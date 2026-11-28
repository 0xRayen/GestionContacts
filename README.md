# GestionContacts — TP5-2 → TP5-3 → TP5-4 (Application progressive)

## Identification des TPs
- **Projet progressif unique** : `Mes contacts` (`com.example.gestioncontacts`)
- **Branches & Tags Git préservés** :
  - `tp5-2-v2` (tag `v2-tp5-2`) : **TP5-2** — deux activités, `ListView` personnalisée, Intents, galerie et caméra
  - `tp5-3-v3` (tag `v3-tp5-3`) : **TP5-3** — Fragments dynamiques, `RecyclerView` filtrable, `ViewModel` (`StateFlow`) et Google Maps
  - `tp5-4-v4` / `main` (tag `v4-tp5-4`) : **TP5-4** — Persistance SQLite native (`contacts.db`), CRUD complet hors thread principal, stockage interne des photos et préférences utilisateur (`PreferenceFragmentCompat`)

## Description de l'application (Version 4 finale)
Application complète de gestion de contacts en Kotlin avec interfaces XML, utilisant une base SQLite locale native (sans Room), des coroutines pour les opérations disque, une carte Google Maps pour les coordonnées GPS, la gestion interne des photos et un écran de préférences appliqué dynamiquement à l'interface.

## Fonctionnalités implémentées
- **Architecture mono-activité + Fragments** (`MainActivity`, `ListeContactsFragment`, `DetailContactFragment`, `CarteContactFragment`, `ParametresFragment`).
- **Persistance SQLite native (`contacts.db`)** dans le package `data/` :
  - `ContactContract`, `ContactDbHelper` (`SQLiteOpenHelper` singleton avec `applicationContext`, 6 contacts initiaux dont 2 sans GPS), `ContactDao` (CRUD avec arguments `?`, `Cursor.use { }`, `getColumnIndexOrThrow`, tri `COLLATE NOCASE`).
  - Exécution asynchrone hors thread UI via `ContactViewModel` (`AndroidViewModel`, `viewModelScope`, `withContext(Dispatchers.IO)`).
- **CRUD complet & validation** : ajout via bouton flottant `+`, consultation, modification, suppression avec dialogue de confirmation `MaterialAlertDialogBuilder`.
- **Photos persistantes (`PhotoStorageHelper`)** : copie redimensionnée dans `filesDir/photos/` (avec prise en compte EXIF via `ImageDecoder` sous Android 9+).
- **Préférences utilisateur (`prefs/PreferencesManager`)** :
  - `taille_police` (`14 sp`, `16 sp`, `20 sp`), `couleur_preferee` (`#000000`..`#6A1B9A`, adaptée aussi au mode sombre), `appel_depuis_liste` (bouton Appeler par ligne via `ACTION_DIAL`).
  - Application immédiate dans `onResume()` sans redémarrer l'application.
- **Google Maps & Actions externes** : `ACTION_DIAL`, `ACTION_SENDTO` (`mailto:`), `OpenDocument`, `TakePicture` + `FileProvider`, validation GPS (`[-90, 90]`, `[-180, 180]`) et `SupportMapFragment`.

## Ouverture dans Android Studio
1. Ouvrir Android Studio → **File > Open** → `C:\Users\black\AndroidStudioProjects\GestionContacts`.
2. La branche par défaut `main` contient la **Version 4 (TP5-4)** complète. Pour inspecter une version antérieure :
   - `git checkout tp5-2-v2` (V2) ou `git checkout tp5-3-v3` (V3), puis `git checkout main` pour revenir à la V4.

## Compilation et tests
```powershell
./gradlew assembleDebug testDebugUnitTest
```
L'APK de debug est généré dans `app/build/outputs/apk/debug/app-debug.apk`.

## Dépendances principales
- `androidx.preference:preference-ktx` (`1.2.1`)
- `androidx.fragment:fragment-ktx` (`1.8.6`)
- `androidx.recyclerview:recyclerview` (`1.4.0`)
- `androidx.lifecycle:lifecycle-viewmodel-ktx` & `lifecycle-runtime-ktx` (`2.10.0`)
- `kotlinx.coroutines:kotlinx-coroutines-android` (`1.9.0`)
- `com.google.android.gms:play-services-maps` (`19.0.0`)
- `androidx.core:core-ktx` (`1.19.1`), `androidx.appcompat` (`1.8.0`), `material` (`1.14.0`), `constraintlayout` (`2.2.2`)

## Configuration requise (Google Maps)
- `local.properties` (non suivi par Git) doit contenir `sdk.dir=...` et, pour afficher les tuiles Google Maps sur téléphone, votre clé API :
```properties
MAPS_API_KEY=VOTRE_CLE_API_GOOGLE_MAPS
```
- Modèle fourni dans `local.properties.example`. Sans clé, l'application compile et toutes les autres fonctionnalités (SQLite, CRUD, photos, préférences, appel, e-mail) fonctionnent normalement, seule la carte Maps reste vide.

## Documentation et captures
- Comptes rendus conservés séparément :
  - `docs/COMPTE_RENDU_V2.md` (TP5-2)
  - `docs/COMPTE_RENDU_V3.md` (TP5-3)
  - `docs/COMPTE_RENDU_V4.md` (TP5-4)
- Dossier réservé aux captures manuelles sur téléphone : `captures/`
