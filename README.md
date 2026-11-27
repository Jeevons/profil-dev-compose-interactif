# Profil développeur interactif

## Description de l'application

Cette application Android est un petit portfolio réalisé avec Jetpack Compose. Elle présente mon profil, mes compétences et mes projets.
On peut rechercher un projet par son titre, ses technologies ou sa description, le marquer comme favori et afficher seulement les favoris. Le nombre de projets visibles change avec la liste.
Un bouton permet aussi d'afficher ou de masquer le contact et la disponibilité.

Les projets sont écrits dans le code Kotlin. La recherche ignore les majuscules et les espaces au début ou à la fin du texte.
Cette version reprend [le précédent devoir UI](https://github.com/Jeevons/profil-dev-compose-ui) dans un nouveau dépôt, avec son historique Git.

[Dépôt public du devoir interactif](https://github.com/Jeevons/profil-dev-compose-interactif)

## États gérés par l'application

`ProfileUiState` regroupe les valeurs principales :

- `searchQuery` : le texte saisi dans la recherche.
- `showOnlyFavorites` : indique si le filtre favoris est actif.
- `favoriteProjectIds` : les identifiants des projets favoris.
- `projects` : la liste des projets actuellement visibles.

Le compteur utilise la taille de `projects`. Il n'a pas besoin d'être stocké séparément.

## État local

J'ai conservé `contactVisible` dans le composable `ContactProfil`. Ce booléen indique seulement si la zone de contact est ouverte.
Il utilise `rememberSaveable` pour garder ce choix après une rotation.
Je ne l'ai pas mis dans le ViewModel parce qu'il concerne uniquement l'affichage de cette petite zone et n'intervient pas dans les projets ou les favoris.

## State Hoisting

`EcranProfil` reçoit les données à afficher et les actions sous forme de callbacks. Il ne conserve pas lui-même la recherche, le filtre ou les favoris, et ne récupère pas de ViewModel.
Quand on saisit du texte, l'écran appelle `onSearchQueryChange`. Quand on clique sur un favori, la carte appelle le callback reçu du parent.
Le petit état local du contact est placé dans un composable enfant, séparé de l'état principal.
C'est pour cela que l'écran principal et `CarteProjet` sont stateless pour les données du portfolio.

## ViewModel

`ProfileViewModel` garde la liste complète des projets et gère les trois actions : modifier la recherche, changer le filtre et ajouter ou retirer un favori.
Il calcule la liste à afficher en combinant la recherche et le filtre favoris.
Il recalcule aussi cette liste quand on retire un favori : si le filtre est actif, le projet retiré disparaît immédiatement.

## StateFlow

Le ViewModel garde un `MutableStateFlow` privé et expose un `StateFlow` en lecture seule avec `asStateFlow()`.
Une action produit une nouvelle version de `ProfileUiState` avec `update` et `copy`.

`ProfileContainer` observe ce flux avec `collectAsState()` et transmet les valeurs à `EcranProfil`.
Quand le flux change, Compose reçoit les nouvelles valeurs et met à jour l'affichage. Je modifie donc l'état dans le ViewModel, plutôt que de modifier directement les textes ou les cartes à l'écran.

## Organisation du code

Les fichiers Kotlin principaux sont dans `app/src/main/java/com/example/profildev/` :

- `MainActivity.kt` lance le thème, le `Scaffold` et `ProfileContainer`.
- `ProfileViewModel.kt` contient l'état principal et les actions de recherche et de favoris.
- `ProfileUiState.kt` décrit les valeurs de l'écran dans une `data class`.
- `ProfileContainer.kt` récupère le ViewModel, collecte son flux et transmet les valeurs et callbacks à l'écran.
- `EcranProfil.kt` contient l'écran stateless, la fiche, les composants réutilisables et les previews.
- `CarteProjet`, dans `EcranProfil.kt`, affiche un projet, son état favori et son bouton d'action.
- `ContactProfil.kt` conserve le petit état local d'affichage du contact.
- `Projet.kt` contient le modèle avec ses identifiants et la fonction locale `projetsDuProfil()`.
- `ui/theme/` contient les deux palettes bleues, la typographie et les formes.

## Captures d'écran

Ces captures proviennent de l'application lancée sur un émulateur Android.
La fiche défile verticalement pour accéder à tous les projets et au contact.

Au lancement, tous les projets sont affichés et aucun n'est favori :

<img src="images/profil-interactif.png" alt="Profil interactif avec la recherche et les deux projets affichés" width="300" />

Ici, le filtre favoris est actif, un projet est visible et le contact est ouvert :

<img src="images/favoris-contact.png" alt="Un projet favori affiché avec le compteur et les coordonnées ouvertes" width="300" />

## Lancement et previews

Ouvrir le dossier racine `profil-dev-compose-interactif` dans Android Studio, attendre la synchronisation Gradle puis lancer la configuration `app` avec ▶.
L'application s'appelle « Profil interactif » et peut être installée à côté de la version précédente.

Les deux previews sont dans `EcranProfil.kt`. Ouvrir ce fichier en mode Split et utiliser Build & Refresh :

- `ProfilChefDeProjetPreview` : recherche vide, filtre désactivé, deux projets et aucun favori, en thème clair.
- `ProfilFullStackPreview` : recherche « React », filtre favoris actif et un projet déjà favori pour un profil fictif, en thème sombre.

Elles appellent directement `EcranProfil`, sans ViewModel. Les valeurs de recherche et de favoris sont fixes ; les callbacks correspondants sont vides.
Le contact peut être ouvert et fermé en mode interactif grâce à son état local. Pour tester l'ensemble des actions, lancer l'application avec ▶.

## Vérifications

Trois tests dans `ProfileViewModelTest` vérifient la recherche, la combinaison recherche/favoris et la conservation des favoris pendant les recherches.
Ils incluent le retrait d'un favori avec le filtre actif.

Sur émulateur, les contrôles ont porté sur :

- la recherche par titre, technologie et description, avec ou sans majuscules ;
- l'ajout et le retrait d'un favori, le filtre et le compteur ;
- le cas où aucun résultat ou aucun favori n'est disponible ;
- l'affichage et le masquage du contact ;
- la conservation du contact ouvert, du filtre et du favori après une rotation ;
- les deux previews et le thème sombre avec texte agrandi.

Les données principales sont conservées en mémoire par le ViewModel pendant la vie de l'écran. Les favoris ne sont pas enregistrés durablement.
Le dossier `.etapes/` est un suivi local ignoré par Git.

---

<details>
<summary>Historique conservé : entraînement, amélioration UI et étapes du devoir</summary>

# Profil développeur Compose

## Description

Cette appli Android affiche une fiche "Profil développeur" faite avec Jetpack Compose.
On y voit un nom, un rôle, une petite description, une liste de compétences, un contact et une disponibilité.
Il y a un bouton "Me contacter" et une zone cliquable pour la disponibilité.
Les clics ne changent rien à l'écran pour l'instant, ils appellent juste un callback vide.
Deux previews montrent deux profils différents avec le même code.

## Notions utilisées

- fonctions composables (`@Composable`)
- paramètres
- `Modifier` et chaînage de modifiers
- padding externe / padding interne
- callbacks (`onClick`)
- `Scaffold` et `innerPadding`
- previews (`@Preview`)
- accessibilité de base (`Role.Button`, `contentDescription`)

## Explication

**1. Quels composables avez-vous créés ?**
`EcranProfil`, `FicheProfil`, `EnTeteProfil`, `Competence`, `InfoSecondaire`, `ZoneDisponibilite` et `BoutonAction` (plus les deux previews).

**2. Quel composable représente l'écran principal ?**
`EcranProfil`. C'est lui qui est appelé dans `setContent` depuis `MainActivity`.

**3. Où utilisez-vous un padding externe ?**
Dans `EcranProfil` : il donne `.padding(16.dp)` à `FicheProfil` pour l'écarter des bords de l'écran. C'est le parent qui décide où se place la fiche. Pareil quand `FicheProfil` met un `padding(top = ...)` sur `Competence`, `InfoSecondaire` ou `BoutonAction` pour les espacer entre eux.

**4. Où utilisez-vous un padding interne ?**
Dans `FicheProfil`, la `Column` a un `padding(20.dp)` pour que le texte ne colle pas au bord de la fiche. Dans `Competence` et `ZoneDisponibilite`, le `Text` a aussi un padding à l'intérieur de la `Surface`.

**5. Quel composant reçoit un callback ?**
`BoutonAction` et `ZoneDisponibilite` reçoivent un `onClick`. `FicheProfil` reçoit `onContacterClick` et `onDisponibiliteClick` et les passe plus bas. Les composants signalent juste le clic, c'est `EcranProfil` qui décide quoi faire (pour l'instant rien).

**6. Quelle information d'accessibilité avez-vous ajoutée ?**
`ZoneDisponibilite` est une `Surface` rendue cliquable à la main, donc j'ai ajouté `role = Role.Button` dans `clickable` et une `contentDescription` avec `semantics`. Comme ça un lecteur d'écran annonce que c'est un bouton et dit à quoi il sert. Pour `BoutonAction` je n'en ai pas eu besoin parce que `Button` est déjà reconnu comme un bouton.

**7. Pourquoi vos composants peuvent-ils être considérés comme réutilisables ?**
Ils prennent leurs données en paramètres au lieu d'avoir du texte écrit en dur, et ils acceptent tous un `modifier: Modifier = Modifier`. On peut donc afficher un autre profil sans toucher au code, ce que montrent les deux previews.

## Capture

![Preview du profil](capture-preview.png)

## Lien du dépôt

https://github.com/Jeevons/profil-dev-compose

---

## Évolution : devoir d’amélioration UI

La présentation ci-dessus correspond au premier entraînement et est conservée pour garder une trace de cette version.
Les sections suivantes décrivent l’application après les améliorations de ce devoir.

### Description

Cette application Android présente une fiche de profil réalisée avec Jetpack Compose.
Elle affiche un avatar, un nom, un rôle, une description, des compétences, des projets et un contact.
Un bouton « Me contacter » et une zone de disponibilité sont cliquables. Leurs callbacks restent vides pour ce devoir.

Les données sont écrites directement dans le code Kotlin. Il n'y a pas d'API distante, de base de données ou de navigation entre plusieurs écrans.
Cette version reprend le premier entraînement dans un nouveau dépôt. L'ancien projet est conservé.

### Composants Compose utilisés

- `Text` : les titres, les descriptions et les informations du profil.
- `Image` : l'avatar placeholder chargé depuis une ressource locale.
- `Icon` : la bulle de discussion à côté du texte « Me contacter ».
- `Button` : l'action principale du profil.
- `Card` : les cartes des projets.
- `OutlinedTextField` : le contact, avec `readOnly = true` pour empêcher sa modification.
- `Surface` : le fond, la fiche, les compétences et la disponibilité.
- `Scaffold` : la structure de l'activité, avec `innerPadding` pour respecter les barres du système.

### Layouts utilisés

- `Column` organise la fiche et les informations des projets verticalement.
- `Row` place l'avatar à côté du nom et du rôle.
- `Box` centre l'image dans le fond rond de l'avatar.
- `Spacer` sépare l'avatar des textes et l'icône du texte du bouton.

Les `Modifier` servent à régler la taille et les espacements. Par exemple, la fiche a un padding externe de `16.dp` et un padding interne de `20.dp`.

### Listes et composants réutilisables

Les compétences sont affichées avec une `LazyRow`. La fonction `items(competences)` appelle le composable `Competence` pour chaque élément.
La liste défile horizontalement pour accéder aux compétences qui dépassent la largeur de l'écran.

Les projets sont stockés dans une `List<Projet>`. La classe `Projet` contient un titre, une description et les technologies utilisées.
Une boucle `for` appelle `CarteProjet` pour chaque projet. Le même composable peut donc afficher plusieurs projets en recevant des données différentes.

La `Column` de la fiche utilise `verticalScroll(rememberScrollState())` pour garder le contact et le bouton accessibles sur un petit écran.

### Choix de thème

L'application utilise Material Design 3 avec deux palettes bleues : une claire et une sombre.
`isSystemInDarkTheme()` permet de suivre le réglage du téléphone.

Les composants utilisent `MaterialTheme.colorScheme`. Par exemple, les compétences utilisent `primaryContainer` pour leur fond et `onPrimaryContainer` pour leur texte.
La disponibilité utilise `secondaryContainer` et `onSecondaryContainer`, ce qui évite de garder un fond vert fixe en mode sombre.

`MaterialTheme.typography` distingue le nom, les titres des sections et le texte courant.
`MaterialTheme.shapes` définit des arrondis communs de `8.dp`, `12.dp` et `16.dp`.

### Previews et lancement

Deux previews sont présentes dans `MainActivity.kt` :

- `ProfilChefDeProjetPreview` : mon profil en thème clair.
- `ProfilFullStackPreview` : un profil fictif en thème sombre.

Pour ouvrir le projet, sélectionner son dossier racine dans Android Studio, attendre la synchronisation Gradle, puis lancer l'application sur un émulateur ou un téléphone.
Pour voir les previews, ouvrir `MainActivity.kt` en mode Split et utiliser Build & Refresh.
Si le bouton est sous la zone visible, faire défiler l'application ou utiliser le mode interactif de la preview.

### Captures d'écran

Les captures suivantes montrent le même profil dans les deux thèmes, sur un émulateur Android.

![Profil développeur en thème clair](capture-clair.png)![Profil développeur en thème sombre](capture-sombre.png)

### Quelles notions du chapitre Compose UI ont été réutilisées ?

Les notions réutilisées sont les composables avec paramètres, les callbacks, les modifiers, les layouts, les listes modernes et les composants Material Design 3.
Les données sont transmises aux composants réutilisables, comme `Competence` et `CarteProjet`. Les previews permettent de vérifier deux profils et les thèmes clair et sombre.

### Dépôts

- [Dépôt de cette version](https://github.com/Jeevons/profil-dev-compose-ui)
- [Premier entraînement conservé](https://github.com/Jeevons/profil-dev-compose)

---

## Évolution : Devoir profil développeur interactif

### Étape 1 : données et gestion de l'état

Les projets ont maintenant un identifiant `id`. La fonction locale `projetsDuProfil()` fournit la même liste à l'interface existante et au ViewModel, sans dupliquer les données.

`ProfileUiState` regroupe les projets affichés, le texte de recherche, le filtre « favoris uniquement » et les identifiants favoris.
`ProfileViewModel` garde la liste complète et expose un `StateFlow` en lecture seule. Ses actions créent un nouvel état avec `update` et `copy`.

La recherche porte sur le titre, les technologies et la description. Elle ignore les majuscules et les espaces au début ou à la fin de la saisie.
Le filtre combine cette recherche avec les identifiants favoris. Retirer un favori recalcule aussi la liste visible : le projet disparaît si « favoris uniquement » est actif.
Trois tests unitaires vérifient ces comportements.

Les dépendances Lifecycle et ViewModel Compose sont alignées sur `2.9.4`, la version sélectionnée pour rester cohérente avec les bibliothèques Compose du projet.
L'application possède un identifiant distinct (`com.example.profildev.interactif`) et le nom « Profil interactif » pour pouvoir être installée à côté de la version précédente.

La première étape a préparé et testé le ViewModel. Son branchement à l'écran est réalisé à l'étape 2 ci-dessous.
Le dossier `.etapes/` sert au suivi local et est ignoré par Git.

### Étape 2 : rendre les projets interactifs

`MainActivity` affiche maintenant `ProfileContainer`. Le conteneur récupère le ViewModel, collecte son `StateFlow` avec `collectAsState()` et fournit les valeurs et callbacks à `EcranProfil`.

`EcranProfil` et `CarteProjet` affichent les valeurs reçues. Ils ne stockent ni la recherche, ni le filtre, ni la liste des favoris.
La présentation et les composants existants se trouvent désormais dans `EcranProfil.kt`, pour garder `MainActivity` courte. Les deux previews sont aussi dans ce fichier.

La section Projets contient un champ de recherche, un bouton pour basculer entre tous les projets et les favoris, et le nombre de projets visibles.
Chaque carte possède un bouton et un cœur vide ou plein pour afficher son état favori. Les icônes sont des ressources vectorielles locales, comme les icônes déjà présentes dans le projet.

Le compteur est calculé avec la taille de la liste reçue : il n'a pas besoin d'un état supplémentaire. Un message indique quand la recherche ne donne aucun résultat ou quand aucun projet n'est favori.
L'étape 3 ci-dessous ajoute le petit état local pour la zone de contact.


### Étape 3 : état local et previews de différents états

`ContactProfil` possède un booléen `contactVisible`, conservé avec `rememberSaveable`. Le bouton « Afficher le contact » devient « Masquer le contact » et affiche les coordonnées et la disponibilité.
Cet état est local parce qu'il concerne seulement l'ouverture de cette zone. Il n'a aucun effet sur la recherche, les favoris ou le filtrage des projets. `rememberSaveable` permet de conserver ce choix après une rotation.
La disponibilité est une information affichée avec le contact, sans action au clic.

L'écran principal reste stateless : l'état principal vient toujours de ses paramètres et de ses callbacks. Le petit état d'affichage est placé dans un composable enfant.

Les deux previews de `EcranProfil.kt` appellent directement `EcranProfil`, sans ViewModel :

- `ProfilChefDeProjetPreview` : thème clair, recherche vide, deux projets, aucun favori, filtre désactivé.
- `ProfilFullStackPreview` : profil fictif en thème sombre, recherche « React », filtre favoris activé, projet déjà favori.

Les valeurs de recherche et de favoris y sont fixes et les callbacks associés sont vides : ces previews servent à comparer le rendu de deux états. Le bouton du contact peut fonctionner en mode interactif car son état est local à `ContactProfil`.
Pour tester toutes les interactions, lancer l'application avec ▶.

</details>
