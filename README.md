# Profil développeur interactif

## Description

Application Android en Jetpack Compose qui présente le profil de Camille Laurent, une développeuse Android junior (profil fictif). C'est la suite du devoir précédent : la fiche est maintenant un petit portfolio interactif.

On peut rechercher un projet, mettre des projets en favoris, afficher seulement les favoris et voir combien de projets sont affichés. Les données sont écrites directement dans le code Kotlin (pas d'API, pas de base de données).

## Fonctionnalités

- **Recherche** : un champ de recherche filtre les projets par titre, description ou technologie (ex : `Kotlin`, `HTML`). La liste se met à jour à chaque lettre tapée.
- **Favoris** : chaque projet a un cœur pour l'ajouter ou le retirer des favoris (cœur plein = favori).
- **Favoris uniquement** : un bouton pour afficher tous les projets ou seulement les favoris.
- **Nombre de projets** : l'écran affiche `5 projets affichés`, `1 projet affiché`, etc. Le nombre change avec la recherche et le filtre.
- **Contact** : un bouton pour afficher ou masquer l'e-mail et la localisation.

---

## États gérés par l'application

- le texte de recherche (`recherche`)
- le filtre favoris (`favorisUniquement`)
- les projets favoris (`idsFavoris`, les id des projets)
- la liste affichée (`projetsAffiches`, calculée à partir des 3 états du dessus)
- l'affichage des infos de contact (`contactVisible`, état local)

Les 4 premiers sont dans le ViewModel, le dernier est dans un composable.

## État local

**Quel état avez-vous conservé directement dans un composable et pourquoi ?**

J'ai gardé `contactVisible` dans le composable `ZoneContact`, avec `rememberSaveable { mutableStateOf(false) }`. C'est lui qui affiche ou masque les informations de contact.

Cet état sert seulement à cette zone, aucun autre composable n'en a besoin, donc pas besoin de le mettre dans le ViewModel. J'ai utilisé `rememberSaveable` plutôt que `remember` pour que la valeur soit gardée si l'écran est recréé (rotation par exemple).

## State Hoisting

**Pourquoi votre composable d'écran principal peut-il être considéré comme stateless ?**

`EcranProfil` ne stocke aucun état : pas de `remember`, et il ne connaît pas le ViewModel. Il reçoit tout en paramètres :

- les valeurs : `profil`, `projetsAffiches`, `recherche`, `favorisUniquement`, `idsFavoris`
- les actions (callbacks) : `onRechercheChange`, `onFiltreFavorisClick`, `onFavoriClick`, `onContact`

Quand on tape une recherche ou qu'on clique sur un cœur, l'écran ne change rien lui-même, il appelle juste le callback. C'est pour ça que les previews peuvent l'afficher avec des états différents sans ViewModel.

## ViewModel

**Quel est le rôle de votre ViewModel dans cette application ?**

`ProfilViewModel` garde l'état principal de l'écran : la recherche, le filtre, les favoris et la liste des projets. Il a 3 fonctions qui modifient l'état :

- `modifierRecherche(texte)`
- `basculerFiltreFavoris()`
- `basculerFavori(idProjet)`

Il ne dépend d'aucun composant Compose. Et comme il survit aux changements de configuration, la recherche et les favoris ne sont pas perdus quand on passe en thème sombre ou qu'on tourne le téléphone.

## StateFlow

**Comment l'interface est-elle informée lorsqu'un état change ?**

Dans le ViewModel il y a un `MutableStateFlow` privé (`_etat`) que seul le ViewModel peut modifier, et un `StateFlow` public en lecture seule (`etat`) que l'interface observe.

`ConteneurProfil` récupère cet état avec `collectAsState()`. Quand le ViewModel publie un nouvel état, Compose le reçoit et redessine `EcranProfil` avec les nouvelles valeurs (la liste, le nombre de projets, les cœurs...).

En résumé :

1. L'utilisateur fait une action (ex : clic sur un cœur)
2. Le callback appelle une fonction du ViewModel
3. Le ViewModel met à jour l'état dans le `StateFlow`
4. `collectAsState()` récupère le nouvel état
5. L'écran se met à jour

---

## Organisation du code

### Donnees.kt

- **`Projet`** : un projet (`id`, `titre`, `description`, `technologies`)
- **`Profil`** : les infos du profil (nom, rôle, compétences, contact...)
- **`camille`** et **`projetsCamille`** : les données locales (5 projets)

### ProfilViewModel.kt

- **`ProfilUiState`** : la classe qui regroupe l'état de l'écran. Elle calcule aussi `projetsAffiches` en appliquant la recherche et le filtre favoris.
- **`ProfilViewModel`** : gère l'état avec le `StateFlow` et les actions de l'utilisateur.

### MainActivity.kt

- **`ConteneurProfil`** : fait le lien entre le ViewModel et Compose (récupère le ViewModel, collecte le `StateFlow`, passe les valeurs et les fonctions à l'écran).
- **`EcranProfil`** : l'écran principal, stateless.
- **`ChampRecherche`** : le champ de recherche, avec une croix pour effacer.
- **`BarreFiltre`** : le nombre de projets affichés et le bouton « Favoris uniquement ».
- **`CarteProjet`** : la carte d'un projet avec son bouton favori.
- **`ZoneContact`** : la zone de contact avec son état local.
- **`EnteteProfil`**, **`TitreSection`**, **`Pastille`** : composants repris du devoir précédent.

## Previews

Les 2 previews utilisent directement `EcranProfil` (sans ViewModel) :

- **Tous les projets, aucun favori** (thème clair) : recherche vide, filtre désactivé, les 5 projets sont affichés.
- **Recherche Kotlin, favoris uniquement** (thème sombre) : recherche `Kotlin`, filtre activé, 3 favoris dont 2 qui correspondent à la recherche.

## Captures d'écran

| Favoris ajoutés (clair) | Recherche Kotlin + favoris uniquement (sombre) |
| --- | --- |
| ![Liste complète avec deux projets en favoris](docs/app-favoris-clair.png) | ![Recherche Kotlin avec le filtre favoris activé](docs/app-recherche-sombre.png) |

---

## Installation

### Prérequis

- Android Studio
- JDK 17 ou 21
- SDK Android 35

### Lancer le projet

1. Clonez ce repository :
    ```bash
    git clone https://github.com/FV-1/Profil-Dev-Compose-Interactif.git
    ```
2. Ouvrez le dossier dans Android Studio et attendez la synchronisation Gradle
3. Lancez la configuration `app` sur un émulateur ou un téléphone

Les previews sont dans `MainActivity.kt` (mode **Split** ou **Design**).
