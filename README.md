# Profil développeur interactif

Application Android en Jetpack Compose qui présente Camille Laurent, une développeuse Android junior fictive, sous forme de petit portfolio interactif. On peut rechercher un projet par titre, description ou technologie, marquer des projets en favoris, n'afficher que les favoris et voir le nombre de projets affichés. Les informations de contact peuvent être affichées ou masquées. Les données sont définies localement dans le code Kotlin.

## États gérés par l'application

| État | Où il est géré |
| --- | --- |
| Texte de recherche (`recherche`) | `ProfilViewModel` |
| Filtre « favoris uniquement » (`favorisUniquement`) | `ProfilViewModel` |
| Identifiants des projets favoris (`idsFavoris`) | `ProfilViewModel` |
| Liste des projets affichés (`projetsAffiches`) | Calculée dans `ProfilUiState` à partir des trois états précédents |
| Affichage des informations de contact (`contactVisible`) | État local dans `ZoneContact` |

## État local

> Quel état avez-vous conservé directement dans un composable et pourquoi ?

`ZoneContact` garde `contactVisible` avec `rememberSaveable { mutableStateOf(false) }`. Le bouton « Afficher les informations de contact » affiche l'e-mail, la localisation et le bouton « Contacter Camille ».

Cet état ne concerne que l'affichage de cette zone. Aucun autre composable et aucune donnée de l'écran n'en dépendent, il n'a donc pas sa place dans le ViewModel. `rememberSaveable` conserve la valeur si l'activité est recréée, par exemple lors d'une rotation.

## State Hoisting

> Pourquoi votre composable d'écran principal peut-il être considéré comme stateless ?

`EcranProfil` ne contient aucun `remember` ni aucun ViewModel. Il reçoit les valeurs à afficher en paramètres : le profil, `projetsAffiches`, `recherche`, `favorisUniquement` et `idsFavoris`. Il reçoit aussi les actions utilisateur en callbacks : `onRechercheChange`, `onFiltreFavorisClick`, `onFavoriClick` et `onContact`.

Quand l'utilisateur tape une recherche ou touche un cœur, l'écran ne modifie rien lui-même. Il signale seulement l'événement au parent. C'est pour cela que les deux previews peuvent l'afficher dans des états différents sans ViewModel.

## ViewModel

> Quel est le rôle de votre ViewModel dans cette application ?

`ProfilViewModel` est la source de vérité de l'écran. Il contient l'état principal (recherche, filtre, favoris, liste des projets) et expose trois actions : `modifierRecherche`, `basculerFiltreFavoris` et `basculerFavori`. Chaque action produit un nouvel état avec `copy`.

Le ViewModel ne dépend d'aucun composant Compose. Il survit aux changements de configuration : la recherche et les favoris restent en place quand on passe du thème clair au thème sombre ou qu'on tourne le téléphone.

## StateFlow

> Comment l'interface est-elle informée lorsqu'un état change ?

Le ViewModel garde un `MutableStateFlow<ProfilUiState>` privé (`_etat`) et n'expose qu'un `StateFlow` en lecture seule (`etat`). Seul le ViewModel peut donc modifier l'état.

`ConteneurProfil` lit ce flux avec `collectAsState()`. À chaque nouvelle valeur publiée par le ViewModel, Compose reçoit le nouvel état et recompose `EcranProfil` avec les nouvelles valeurs. La liste, le compteur et les icônes de favoris se mettent alors à jour.

```
Utilisateur → callback → ProfilViewModel → nouvel état dans le StateFlow
           → collectAsState() dans ConteneurProfil → EcranProfil recomposé
```

## Organisation du code

| Élément | Fichier | Rôle |
| --- | --- | --- |
| `Projet`, `Profil`, `camille`, `projetsCamille` | `Donnees.kt` | Données locales. Chaque projet a un `id` unique. |
| `ProfilUiState` | `ProfilViewModel.kt` | Regroupe l'état de l'écran et calcule `projetsAffiches` (recherche + filtre favoris). |
| `ProfilViewModel` | `ProfilViewModel.kt` | Gère l'état avec un `StateFlow` et expose les actions utilisateur. |
| `ConteneurProfil` | `MainActivity.kt` | Récupère le ViewModel, collecte le `StateFlow` et transmet valeurs et callbacks à l'écran. |
| `EcranProfil` | `MainActivity.kt` | Écran principal stateless. |
| `ChampRecherche` | `MainActivity.kt` | Champ de recherche avec bouton pour effacer. |
| `BarreFiltre` | `MainActivity.kt` | Nombre de projets affichés et filtre « Favoris uniquement ». |
| `CarteProjet` | `MainActivity.kt` | Carte d'un projet avec bouton favori (cœur plein ou vide). |
| `ZoneContact` | `MainActivity.kt` | Zone de contact avec son état local d'affichage. |
| `EnteteProfil`, `TitreSection`, `Pastille` | `MainActivity.kt` | Composants d'affichage repris du devoir précédent. |

## Previews

Les deux previews utilisent directement `EcranProfil` avec un `ProfilUiState` construit à la main, sans ViewModel :

- **Tous les projets, aucun favori** (thème clair) : recherche vide, filtre désactivé, 5 projets affichés.
- **Recherche Kotlin, favoris uniquement** (thème sombre) : recherche « Kotlin », filtre activé, trois favoris, dont deux correspondent à la recherche.

## Captures d'écran

| Favoris ajoutés (clair) | Recherche « Kotlin » + favoris uniquement (sombre) |
| --- | --- |
| ![Liste complète avec deux projets en favoris](docs/app-favoris-clair.png) | ![Recherche Kotlin avec le filtre favoris activé](docs/app-recherche-sombre.png) |

## Lancer le projet

Ouvrir ce dossier dans Android Studio avec un JDK 17 ou 21 et le SDK Android 35, puis lancer la configuration `app`. Les previews sont dans `MainActivity.kt`, en mode **Split** ou **Design**.
