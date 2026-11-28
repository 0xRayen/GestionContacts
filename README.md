# GestionContacts — TP5-3 (Version 3)

## Identification du TP
- **TP** : TP5-3 — Gestion des contacts Version 3 (`TP5-3_Android_Contacts_V3_Enonce_Etudiant.docx`)
- **Application** : `Mes contacts` (`com.example.gestioncontacts`)
- **Branche / Tag Git** : `tp5-3-v3` / `v3-tp5-3`
- **Langage / UI** : Kotlin, XML Views, Fragments dynamiques, `RecyclerView`, View Binding

## Description de l'application
Évolution vers une architecture mono-activité (`MainActivity`) hébergeant des fragments dynamiques (`ListeContactsFragment`, `DetailContactFragment`, `CarteContactFragment`), une `RecyclerView` filtrable en temps réel, un `ViewModel` partagé (`StateFlow`) et l'affichage cartographique Google Maps des coordonnées GPS.

## Fonctionnalités implémentées
- **Architecture mono-activité + Fragments** dans `FragmentContainerView` avec `FragmentManager`, `replace()`, `addToBackStack()` et conservation de l'état au retour et à la rotation.
- **`RecyclerView` + `ListAdapter` (`DiffUtil`)** (`ContactRecyclerAdapter`) remplaçant la `ListView` et identifiant chaque contact par son `id` stable.
- **Filtrage temps réel** insensible à la casse sur `nom`, `prenom` et `telephone` avec message si la liste filtrée est vide.
- **Toutes les fonctionnalités V2 conservées** : consultation/modification, validation des champs, appel (`ACTION_DIAL`), e-mail (`ACTION_SENDTO`), galerie (`OpenDocument`), caméra (`TakePicture` + `FileProvider`), bouton **Annuler**.
- **Coordonnées GPS & Google Maps** : champs `latitude` (`-90` à `90`) et `longitude` (`-180` à `180`), bouton **Voir sur la carte**, centrage et marqueur sur `SupportMapFragment`, message explicite si coordonnées absentes ou invalides.

## Ouverture dans Android Studio
1. Positionner le dépôt sur la branche V3 : `git checkout tp5-3-v3` (ou revenir sur `main` pour la V4).
2. Ouvrir Android Studio → **File > Open** → `C:\Users\black\AndroidStudioProjects\GestionContacts`.
3. Attendre la synchronisation Gradle.

## Compilation et tests
```powershell
./gradlew assembleDebug testDebugUnitTest
```
L'APK de debug est généré dans `app/build/outputs/apk/debug/app-debug.apk`.

## Dépendances principales
- `androidx.fragment:fragment-ktx` (`1.8.6`)
- `androidx.recyclerview:recyclerview` (`1.4.0`)
- `androidx.lifecycle:lifecycle-viewmodel-ktx` & `lifecycle-runtime-ktx` (`2.10.0`)
- `kotlinx.coroutines:kotlinx-coroutines-android` (`1.9.0`)
- `com.google.android.gms:play-services-maps` (`19.0.0`)
- `androidx.core:core-ktx` (`1.19.1`), `androidx.appcompat` (`1.8.0`), `material` (`1.14.0`)

## Configuration requise (Google Maps)
- `local.properties` (non suivi par Git) doit contenir `sdk.dir=...` et votre clé API Google Maps :
```properties
MAPS_API_KEY=VOTRE_CLE_API_GOOGLE_MAPS
```
- Un fichier modèle est disponible dans `local.properties.example`. Sans clé configurée, le projet compile avec un placeholder vide, mais la carte Google Maps affichera un écran vide sans tuiles.

## Documentation et captures
- Compte rendu V3 : `docs/COMPTE_RENDU_V3.md`
- Dossier réservé aux captures manuelles sur téléphone : `captures/`
