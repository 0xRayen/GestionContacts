# Compte Rendu — TP5-2 : Liste de contacts (Version 2)

## 1. Travail réalisé
- Création de deux activités : `MainActivity` (liste des contacts) et `DetailActivity` (consultation et modification).
- Modèle `Contact` regroupant `id`, `nom`, `prenom`, `telephone`, `email` et `photoUri`.
- `ListView` personnalisée alimentée par `ContactListAdapter` (`ArrayAdapter<Contact>` réutilisant les vues via `ItemContactBinding` dans `convertView.tag`).

## 2. Principales étapes techniques
1. **Navigation aller-retour** : `MainActivity` lance `DetailActivity` via `registerForActivityResult(ActivityResultContracts.StartActivityForResult())` avec un `Intent` explicite transportant les champs du contact. Au clic sur **Enregistrer**, `DetailActivity` renvoie `RESULT_OK` et les nouvelles valeurs ; `MainActivity` retrouve le contact par `id` et appelle `notifyDataSetChanged()`. Au clic sur **Annuler** ou retour, `RESULT_CANCELED` conserve les données initiales.
2. **Intents implicites** :
   - **Appeler** : `Intent(Intent.ACTION_DIAL, Uri.parse("tel:..."))` protégé par `try/catch (ActivityNotFoundException)` (aucune permission `CALL_PHONE` requise).
   - **Envoyer un e-mail** : `Intent(Intent.ACTION_SENDTO, Uri.parse("mailto:..."))` avec `Intent.EXTRA_EMAIL` et gestion de l'absence d'application de messagerie.
3. **Galerie et Caméra** :
   - Galerie via `ActivityResultContracts.OpenDocument()` (`image/*`) avec `takePersistableUriPermission` et gestion de l'annulation (`uri == null`).
   - Caméra via `ActivityResultContracts.TakePicture()` associée à un `FileProvider` déclaré dans `AndroidManifest.xml` et `res/xml/file_paths.xml`, après vérification matérielle (`FEATURE_CAMERA_ANY`) et demande de permission `CAMERA`.

## 3. Tests prévus (à exécuter sur émulateur/appareil)
- Modification des champs d'un contact puis retour et vérification de la mise à jour immédiate.
- Ouverture du composeur téléphonique et du client mail.
- Sélection d'une photo depuis la galerie et prise de photo avec la caméra.
- Annulation de modification et annulation de galerie/caméra sans perte ni plantage.
- Validation des champs obligatoires vides (`nom`, `prenom`, `telephone`) et du format e-mail.

## 4. Captures d'écran
Les captures réelles réalisées lors des tests sur émulateur/téléphone sont à déposer dans le dossier `captures/`.
