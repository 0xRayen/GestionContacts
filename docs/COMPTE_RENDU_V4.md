# Compte Rendu — TP5-4 : Persistance SQLite et Préférences utilisateur (Version 4)

## 1. Schéma de la base SQLite et choix des types (`contacts.db`)
La base locale `contacts.db` (version 1) contient la table `contacts` définie dans `ContactContract` et créée dans `ContactDbHelper` :

| Colonne | Type SQLite | Contrainte | Rôle / Justification |
| --- | --- | --- | --- |
| `_id` | `INTEGER` | `PRIMARY KEY AUTOINCREMENT` | Identifiant unique et stable exigé par Android (`BaseColumns._ID`). |
| `nom` | `TEXT` | `NOT NULL` | Nom de famille obligatoire. |
| `prenom` | `TEXT` | `NOT NULL` | Prénom obligatoire. |
| `telephone` | `TEXT` | `NOT NULL` | Stocké en `TEXT` (et non `INTEGER`) pour préserver le `0` initial, l'indicatif `+216` et les espaces. |
| `email` | `TEXT` | `NULL` autorisé | Adresse e-mail optionnelle. |
| `photo_uri` | `TEXT` | `NULL` autorisé | Chemin interne du fichier image copié dans `filesDir/photos/`. |
| `latitude` | `REAL` | `NULL` autorisé | Coordonnée GPS décimale (`Double?`), `NULL` si absente. |
| `longitude` | `REAL` | `NULL` autorisé | Coordonnée GPS décimale (`Double?`), `NULL` si absente. |

## 2. Architecture d'accès aux données (Helper, DAO et Threads)
- **`ContactContract`** : centralise les noms de table et colonnes pour éviter toute faute de frappe.
- **`ContactDbHelper` (`SQLiteOpenHelper`)** : singleton thread-safe initialisé avec `context.applicationContext` afin d'éviter une fuite mémoire d'activité et les conflits de connexions (`database is locked`). `onCreate()` crée la table et insère 6 contacts de démonstration (dont 2 sans GPS) une seule fois lors de la création initiale de `contacts.db`.
- **`ContactDao`** : seule classe contenant du SQL. Toutes les méthodes (`insert`, `update`, `delete`, `getAll`, `getById`, `search`) utilisent des arguments paramétrés `?` (`selectionArgs`), ferment systématiquement chaque `Cursor` avec `.use { }`, et lisent les index avec `getColumnIndexOrThrow()` (avec vérification `isNull()` pour les colonnes optionnelles).
- **Exécution hors thread principal** : `ContactViewModel` (`AndroidViewModel`) exécute tous les appels au `ContactDao` dans `viewModelScope.launch` avec `withContext(Dispatchers.IO)` afin de ne jamais bloquer le thread UI (évitant tout ANR).

## 3. Choix du filtrage et gestion des photos
- **Filtrage SQL (`LIKE` + `COLLATE NOCASE`)** : le filtrage est exécuté directement en SQL via `ContactDao.search(texte)` avec `WHERE nom LIKE ? OR prenom LIKE ? OR telephone LIKE ?` et trié par `nom COLLATE NOCASE ASC, prenom COLLATE NOCASE ASC`. L'utilisation de `selectionArgs` (`?`) protège contre l'injection SQL et accepte sans erreur les apostrophes (ex. `O'Neil`, `L'Ariana`, `'`).
- **Persistance des photos (`PhotoStorageHelper`)** : lors d'une sélection depuis la galerie ou d'une capture caméra, l'image est redimensionnée (max 800 px) et copiée en JPEG dans `filesDir/photos/` sur `Dispatchers.IO`. Enregistrer ce chemin interne en base garantit que l'image reste lisible après redémarrage du téléphone (contrairement à une URI temporaire de galerie).

## 4. Préférences utilisateur (`SharedPreferences` + `PreferenceFragmentCompat`)
- `res/xml/preferences.xml` et `res/values/arrays.xml` définissent trois préférences :
  - `taille_police` (`ListPreference` : Petite `14`, Moyenne `16`, Grande `20`, défaut `16`).
  - `couleur_preferee` (`ListPreference` : Noir, Bleu, Vert, Rouge, Violet, défaut `#000000`).
  - `appel_depuis_liste` (`SwitchPreferenceCompat`, défaut `false`).
- `PreferencesManager` centralise la lecture via `PreferenceManager.getDefaultSharedPreferences(applicationContext)`, convertit la taille et la couleur (avec adaptation automatique pour rester lisible en thème sombre), et transmet un objet `AppPreferences` à `ContactRecyclerAdapter` et `DetailContactFragment`.
- Dans `ListeContactsFragment.onResume()` et `DetailContactFragment.onResume()`, les préférences sont relues afin d'appliquer immédiatement les changements au retour de `ParametresFragment` sans redémarrer l'application.
- Lorsque `appel_depuis_liste` est activé, chaque ligne affiche un bouton **Appeler** qui lance `Intent.ACTION_DIAL` sans déclencher l'ouverture du détail.

## 5. Tests vérifiés (JUnit) et tests manuels à réaliser sur émulateur/appareil
- **Tests unitaires automatisés (`./gradlew testDebugUnitTest`)** :
  - `ContactValidatorTest` : validation des limites GPS (`-90..90`, `-180..180`), valeurs non numériques/partielles/vides, filtrage insensible à la casse.
  - `PreferencesLogicTest` : conversion sécurisée de `taille_police` et `couleur_preferee` (modes clair et sombre).
- **Tests manuels à valider sur émulateur/appareil** : premier lancement vs relance (pas de doublon des données démo), CRUD persistant après fermeture complète, saisie/filtre avec apostrophe, champs obligatoires vides, persistance photo après redémarrage, coordonnées GPS invalides, changement des 3 préférences et application immédiate, rotation d'écran et inspection via **Database Inspector**.

## 6. Réponses aux questions de compréhension (TP5-4 §10)
1. **Quand `onCreate` et `onUpgrade` sont-elles appelées ?** `onCreate` est appelée une seule fois lorsque le fichier `contacts.db` n'existe pas encore au premier accès (`writableDatabase`/`readableDatabase`). `onUpgrade` est appelée lorsque le numéro `DATABASE_VERSION` dans le code est strictement supérieur à celui stocké dans le fichier existant. Si l'on modifie `onCreate` sans changer la version (ni désinstaller l'app), la base existante conserve l'ancien schéma et les requêtes sur de nouvelles colonnes échouent.
2. **Pourquoi utiliser des arguments `?` plutôt que concaténer** : cela protège contre l'injection SQL et empêche les plantages liés aux caractères spéciaux. Par exemple, un nom ou un filtre comme `O'Neil` ou `'` casse une requête concaténée (`... LIKE '%O'Neil%'`) avec une erreur de syntaxe SQLite, alors qu'il passe sans problème avec `?`.
3. **Valeurs de retour de `insert()`, `update()` et `delete()`** : `insert()` renvoie l'`_id` de la nouvelle ligne (ou `-1L` en cas d'échec) ; `update()` et `delete()` renvoient le nombre de lignes affectées (`Int`). L'interface teste `!= -1L` ou `> 0` pour afficher un message de confirmation ou d'erreur.
4. **Pourquoi éviter le thread principal et comment l'éviter** : les opérations disque SQLite peuvent bloquer l'interface et provoquer un dialogue ANR au-delà d'environ 5 secondes. Elles sont exécutées hors du thread UI via `viewModelScope.launch` et `withContext(Dispatchers.IO)`.
5. **Pourquoi un helper unique avec `applicationContext`** : une instance unique (singleton) évite l'ouverture de connexions concurrentes qui déclenchent des erreurs `database is locked`, et `applicationContext` évite de retenir une `Activity` détruite (fuite mémoire).
6. **Choix entre `SharedPreferences` et `SQLite`** : `SharedPreferences` convient aux petits réglages simples clé/valeur (taille, couleur, interrupteur), tandis que `SQLite` est adapté aux données structurées nombreuses nécessitant requêtes, tri (`ORDER BY`), filtrage (`LIKE`) et opérations CRUD (les contacts).
7. **Application immédiate des préférences sans redémarrage** : au retour depuis `ParametresFragment`, la méthode `onResume()` de `ListeContactsFragment` et de `DetailContactFragment` relit les préférences via `PreferencesManager` et appelle `adapter.mettreAJourPreferences(...)` (`notifyDataSetChanged()`).
8. **Différence entre `ACTION_DIAL` et `ACTION_CALL`** : `ACTION_DIAL` ouvre simplement le composeur téléphonique prérempli avec le numéro et laisse l'utilisateur lancer l'appel (aucune permission requise), tandis que `ACTION_CALL` déclenche directement l'appel et exige la permission sensible `CALL_PHONE`.
9. **Désinstallation vs effacement des données** : la base SQLite (`contacts.db`), les photos dans `filesDir` et les `SharedPreferences` résident dans le stockage privé de l'application ; ils sont tous supprimés lorsque l'utilisateur efface les données de l'application ou la désinstalle (sauf restauration éventuelle via sauvegarde Android si `allowBackup` est actif).
