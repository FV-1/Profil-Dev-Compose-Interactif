package fr.exemple.profil

data class Projet(
    val id: Int,
    val titre: String,
    val description: String,
    val technologies: List<String>
)

data class Profil(
    val nom: String,
    val role: String,
    val description: String,
    val disponibilite: String,
    val localisation: String,
    val competences: List<String>,
    val email: String
)

val camille = Profil(
    nom = "Camille Laurent",
    role = "Développeuse Android junior",
    description = "Je crée des applications mobiles accessibles et faciles à prendre en main.",
    disponibilite = "Disponible pour un stage à Lyon",
    localisation = "Lyon, Rhône",
    competences = listOf("Kotlin", "Jetpack Compose", "Git", "Material 3"),
    email = "camille@example.com"
)

val projetsCamille = listOf(
    Projet(
        id = 1,
        titre = "Carnet de randonnée",
        description = "Fiche de parcours avec distance, durée et difficulté.",
        technologies = listOf("Kotlin", "Jetpack Compose")
    ),
    Projet(
        id = 2,
        titre = "Fiche Profil développeur",
        description = "Écran de présentation avec cartes et thèmes clair et sombre.",
        technologies = listOf("Jetpack Compose", "Material 3")
    ),
    Projet(
        id = 3,
        titre = "Minuteur de révisions",
        description = "Sessions de travail chronométrées avec pauses courtes.",
        technologies = listOf("Kotlin", "ViewModel")
    ),
    Projet(
        id = 4,
        titre = "Site du club de basket",
        description = "Calendrier des matchs et résultats de la saison.",
        technologies = listOf("HTML", "CSS", "JavaScript")
    ),
    Projet(
        id = 5,
        titre = "Liste de courses partagée",
        description = "Liste triée par rayon que toute la famille peut consulter.",
        technologies = listOf("Kotlin", "Git")
    )
)
