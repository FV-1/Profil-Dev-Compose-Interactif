package fr.exemple.profil

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

data class ProfilUiState(
    val projets: List<Projet> = emptyList(),
    val recherche: String = "",
    val favorisUniquement: Boolean = false,
    val idsFavoris: Set<Int> = emptySet()
) {
    val projetsAffiches: List<Projet>
        get() = projets.filter { projet ->
            val correspond = recherche.isBlank() ||
                projet.titre.contains(recherche.trim(), ignoreCase = true) ||
                projet.description.contains(recherche.trim(), ignoreCase = true) ||
                projet.technologies.any { it.contains(recherche.trim(), ignoreCase = true) }
            correspond && (!favorisUniquement || projet.id in idsFavoris)
        }
}

class ProfilViewModel : ViewModel() {

    private val _etat = MutableStateFlow(ProfilUiState(projets = projetsCamille))
    val etat: StateFlow<ProfilUiState> = _etat.asStateFlow()

    fun modifierRecherche(texte: String) {
        _etat.update { it.copy(recherche = texte) }
    }

    fun basculerFiltreFavoris() {
        _etat.update { it.copy(favorisUniquement = !it.favorisUniquement) }
    }

    fun basculerFavori(idProjet: Int) {
        _etat.update { etat ->
            val favoris = if (idProjet in etat.idsFavoris) {
                etat.idsFavoris - idProjet
            } else {
                etat.idsFavoris + idProjet
            }
            etat.copy(idsFavoris = favoris)
        }
    }
}
