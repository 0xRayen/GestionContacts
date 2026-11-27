# GestionContacts — TP5-2 (Version 2)

Application Android de gestion de contacts développée en Kotlin avec interfaces XML.

## Fonctionnalités (Version 2)
- `MainActivity` avec `ListView` personnalisée (`ContactListAdapter` + View Binding).
- Navigation explicite vers `DetailActivity` avec retour de résultat (`ActivityResultContracts.StartActivityForResult`).
- Modification du nom, prénom, téléphone, e-mail et photo du contact.
- Appels téléphoniques (`Intent.ACTION_DIAL`) et envoi d'e-mail (`Intent.ACTION_SENDTO` `mailto:`).
- Choix de photo depuis la galerie (`OpenDocument`) et prise de photo via caméra (`TakePicture` + `FileProvider` + demande de permission).
- Validation des champs obligatoires et gestion des annulations / applications indisponibles.
