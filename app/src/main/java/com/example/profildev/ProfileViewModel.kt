package com.example.profildev

import androidx.lifecycle.ViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.update

class ProfileViewModel : ViewModel() {
    private val tousLesProjets = projetsDuProfil()

    private val _uiState = MutableStateFlow(
        ProfileUiState(projects = tousLesProjets)
    )

    val uiState: StateFlow<ProfileUiState> = _uiState.asStateFlow()

    private fun filtrerProjets(
        recherche: String,
        favorisSeulement: Boolean,
        favoris: List<Int>
    ): List<Projet> {
        val texte = recherche.trim()

        return tousLesProjets.filter { projet ->
            val correspondRecherche =
                projet.titre.contains(texte, ignoreCase = true) ||
                        projet.technologies.contains(texte, ignoreCase = true) ||
                        projet.description.contains(texte, ignoreCase = true)

            val correspondFavoris = !favorisSeulement || favoris.contains(projet.id)

            correspondRecherche && correspondFavoris
        }
    }

    fun onSearchQueryChange(newValue: String) {
        _uiState.update { etat ->
            etat.copy(
                searchQuery = newValue,
                projects = filtrerProjets(newValue, etat.showOnlyFavorites, etat.favoriteProjectIds)
            )
        }
    }

    fun onToggleFavoriteFilter() {
        _uiState.update { etat ->
            val favorisSeulement = !etat.showOnlyFavorites

            etat.copy(
                showOnlyFavorites = favorisSeulement,
                projects = filtrerProjets(etat.searchQuery, favorisSeulement, etat.favoriteProjectIds)
            )
        }
    }

    fun onFavoriteClick(projectId: Int) {
        _uiState.update { etat ->
            val favoris = if (etat.favoriteProjectIds.contains(projectId)) {
                etat.favoriteProjectIds - projectId
            } else {
                etat.favoriteProjectIds + projectId
            }

            // La liste visible depend aussi des favoris quand le filtre est actif.
            etat.copy(
                favoriteProjectIds = favoris,
                projects = filtrerProjets(etat.searchQuery, etat.showOnlyFavorites, favoris)
            )
        }
    }
}
