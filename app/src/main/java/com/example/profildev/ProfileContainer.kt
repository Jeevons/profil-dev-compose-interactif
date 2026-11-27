package com.example.profildev

import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel

// Ce composable relie les valeurs du ViewModel a l'ecran.
@Composable
fun ProfileContainer(
    modifier: Modifier = Modifier,
    viewModel: ProfileViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    EcranProfil(
        nom = "Jeevons Eya-Jr Iq",
        role = "Chef de projet IT",
        description = "Passionné de technologie et d'astronomie. Je travaille comme chef de projet IT chez Laval Europe.",
        competences = listOf("Gestion de projet", "Kotlin", "Git", "CI/CD", "Docker"),
        projets = uiState.projects,
        searchQuery = uiState.searchQuery,
        onSearchQueryChange = viewModel::onSearchQueryChange,
        showOnlyFavorites = uiState.showOnlyFavorites,
        onToggleFavoriteFilter = viewModel::onToggleFavoriteFilter,
        favoriteProjectIds = uiState.favoriteProjectIds,
        onFavoriteClick = viewModel::onFavoriteClick,
        contact = "linkedin.com/in/jeevons-e-3660a7297",
        disponibilite = "Ouvert aux échanges sur de nouveaux projets",
        modifier = modifier
    )
}
