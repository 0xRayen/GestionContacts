# GestionContacts — TP5-2 (Version 2)

## Identification du TP
- **TP** : TP5-2 — Liste de contacts (Version 2) (`TP5-2_Android_Contacts_V2_Enonce_Etudiant.docx`)
- **Application** : `Mes contacts` (`com.example.gestioncontacts`)
- **Branche / Tag Git** : `tp5-2-v2` / `v2-tp5-2`
- **Langage / UI** : Kotlin, XML Views (`ListView`, deux activités), View Binding

## Description de l'application
Application Android à deux activités permettant d'afficher une liste de contacts personnalisée, d'ouvrir la fiche détaillée d'un contact, de modifier ses informations et sa photo (galerie ou appareil photo), et de déclencher un appel ou un e-mail via des Intents implicites.

## Fonctionnalités implémentées
- `MainActivity` avec `ListView` personnalisée (`ContactListAdapter` sur `ArrayAdapter<Contact>` avec réutilisation de `ItemContactBinding` via `convertView.tag`).
- Ouverture de `DetailActivity` via `Intent` explicite et retour de résultat avec `ActivityResultContracts.StartActivityForResult`.
- Modification de `nom`, `prenom`, `telephone`, `email` et `photoUri`, validation des champs obligatoires et bouton **Annuler**.
- Actions externes par Intents implicites : **Appeler** (`Intent.ACTION_DIAL`) et **Envoyer un e-mail** (`Intent.ACTION_SENDTO` `mailto:`).
- Sélection d'image depuis la galerie (`ActivityResultContracts.OpenDocument`) et prise de photo avec la caméra (`ActivityResultContracts.TakePicture` + `FileProvider` + permission `CAMERA`), avec gestion des annulations et indisponibilités.

## Ouverture dans Android Studio
1. Positionner le dépôt sur la branche V2 : `git checkout tp5-2-v2` (ou revenir sur `main` pour la V4).
2. Ouvrir Android Studio → **File > Open** → `C:\Users\black\AndroidStudioProjects\GestionContacts`.
3. Attendre la synchronisation Gradle.

## Compilation et tests
```powershell
./gradlew assembleDebug testDebugUnitTest
```
L'APK de debug est généré dans `app/build/outputs/apk/debug/app-debug.apk`.

## Dépendances principales
- `androidx.core:core-ktx` (`1.19.1`)
- `androidx.appcompat:appcompat` (`1.8.0`)
- `com.google.android.material:material` (`1.14.0`)
- `androidx.activity:activity-ktx` (`1.13.0`)
- `androidx.constraintlayout:constraintlayout` (`2.2.2`)
- `junit:junit` (`4.13.2`)

## Configuration requise
- `minSdk = 24`, `compileSdk = 37`, `targetSdk = 37`.
- `local.properties` doit pointer vers votre Android SDK local (`sdk.dir=...`). Aucune clé API externe n'est requise en V2.

## Documentation et captures
- Compte rendu V2 : `docs/COMPTE_RENDU_V2.md`
- Dossier réservé aux captures manuelles sur téléphone : `captures/`
