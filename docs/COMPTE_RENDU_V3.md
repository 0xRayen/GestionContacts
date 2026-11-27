# Compte Rendu — TP5-3 : Gestion des contacts (Version 3)

## 1. Architecture des Fragments
L'application repose désormais sur une seule activité `MainActivity` contenant un `FragmentContainerView` (`@+id/fragment_container`) et trois fragments dynamiques :
- `ListeContactsFragment` : liste filtrable des contacts.
- `DetailContactFragment` : consultation, modification, actions (Appel, E-mail, Galerie, Caméra) et coordonnées GPS.
- `CarteContactFragment` : carte Google Maps centrée sur le contact.

La navigation utilise `FragmentManager.commit { setReorderingAllowed(true); replace(...); addToBackStack(null) }`. Dans `MainActivity`, l'insertion initiale de `ListeContactsFragment` est protégée par `if (savedInstanceState == null)` afin d'éviter la superposition de fragments lors des rotations. Chaque fragment libère `_binding = null` dans `onDestroyView()`.

## 2. Choix de communication (Bundle + ViewModel partagé)
- **`Bundle`** : transmet l'identifiant stable `contact.id` lors du passage vers `DetailContactFragment` et les coordonnées vers `CarteContactFragment`.
- **`ContactViewModel` (`by activityViewModels()`) + `StateFlow`** : conserve la liste des contacts et la requête de recherche en mémoire au niveau de l'activité. Après modification dans `DetailContactFragment`, `mettreAJourContact()` met à jour le `MutableStateFlow`, et `ListeContactsFragment` collecte automatiquement la nouvelle liste via `repeatOnLifecycle(Lifecycle.State.STARTED)`.

## 3. RecyclerView et stratégie de filtrage
- `ContactRecyclerAdapter` hérite de `ListAdapter<Contact, ContactViewHolder>` avec `DiffUtil.ItemCallback` comparant `oldItem.id == newItem.id` et `oldItem == newItem`.
- Dans `ContactViewModel`, `contactsFiltres` combine `_contacts` et `_requete` (`combine(...)` + `stateIn(...)`). Le filtrage (`ContactValidator.matchesFilter`) recherche insensiblement à la casse sur `nom`, `prenom` et `telephone`. Effacer la recherche réaffiche tous les contacts ; un résultat vide affiche `tvVide`. Le clic transmet l'objet `contact` (et donc `contact.id`), jamais la position de ligne.

## 4. Intégration de Google Maps et sécurité de la clé API
- Modèle `Contact` étendu avec `latitude: Double?` et `longitude: Double?`.
- Validation stricte dans `ContactValidator` : latitude dans `[-90.0, 90.0]`, longitude dans `[-180.0, 180.0]`, gestion des champs partiels ou non numériques.
- `CarteContactFragment` affiche un message explicite + bouton Retour si les coordonnées sont absentes/invalides, sinon instancie `SupportMapFragment` dans `childFragmentManager`, ajoute un marqueur au nom du contact et centre la caméra (`newLatLngZoom(position, 14f)`).
- **Protection de la clé API** : `app/build.gradle.kts` lit `MAPS_API_KEY` depuis `local.properties` (exclu par `.gitignore`) et l'injecte dans `AndroidManifest.xml` via `manifestPlaceholders["MAPS_API_KEY"]`. Le fichier modèle `local.properties.example` documente la configuration sans exposer de secret.

## 5. Tests et vérification
- Tests unitaires `ContactValidatorTest` (JUnit 4) validant : coordonnées vides, limites exactes (`-90..90`, `-180..180`), valeurs hors bornes/non numériques/partielles, virgule décimale, et filtrage insensible à la casse sur nom, prénom et téléphone.

## 6. Réponses aux questions de compréhension
1. **Différence entre Activity et Fragment** : une `Activity` est un composant applicatif autonome qui gère une fenêtre entière ; un `Fragment` est un composant d'interface modulaire et réutilisable hébergé par une `Activity` (ou un fragment parent), avec un cycle de vie propre et un cycle de vie distinct pour sa vue (`onCreateView` / `onDestroyView`).
2. **Pourquoi `FragmentContainerView` et `addToBackStack()`** : `FragmentContainerView` est le conteneur officiel corrigé pour les fragments (meilleure gestion des animations, du z-order et de la restauration d'état par rapport à `FrameLayout`). `addToBackStack()` enregistre la transaction dans la pile de retour pour que le bouton Retour restaure le fragment précédent au lieu de fermer l'application.
3. **Rôle de `RecyclerView.Adapter` et `ViewHolder`** : l'Adapter relie la source de données à la `RecyclerView`, crée les vues (`onCreateViewHolder`) et y lie les données (`onBindViewHolder`) ; le `ViewHolder` mémorise les références aux vues d'une ligne afin d'éviter des appels répétés à `findViewById` lors du recyclage au défilement.
4. **Comment éviter une erreur d'indice après filtrage** : en ne stockant jamais l'indice de la liste filtrée pour retrouver un contact dans la liste source, mais en passant l'objet `Contact` affiché dans `getItem(position)` ou son identifiant unique `id`.
5. **Pourquoi transmettre l'identifiant plutôt que la position** : la position dépend du filtrage ou du tri courant, alors que l'`id` identifie de façon stable et unique le contact dans le dépôt de données.
6. **Comment garantir qu'une clé Google Maps n'est pas exposée dans GitHub** : stocker la clé uniquement dans `local.properties` (ou `secrets.properties`), exclure ce fichier dans `.gitignore`, l'injecter à la compilation via `manifestPlaceholders` dans `build.gradle.kts`, et fournir un `.example` sans secret dans le dépôt.
