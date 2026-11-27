package com.example.profildev

// Les valeurs que l'ecran devra afficher.
data class ProfileUiState(
    val projects: List<Projet> = emptyList(),
    val searchQuery: String = "",
    val showOnlyFavorites: Boolean = false,
    val favoriteProjectIds: List<Int> = emptyList()
)
