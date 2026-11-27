package com.example.profildev

import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class ProfileViewModelTest {
    @Test
    fun rechercheDansTitreTechnologiesEtDescription() {
        val viewModel = ProfileViewModel()
        assertEquals(listOf(1, 2), viewModel.uiState.value.projects.map { it.id })

        viewModel.onSearchQueryChange("  PRODUCT  ")
        assertEquals(listOf(2), viewModel.uiState.value.projects.map { it.id })

        viewModel.onSearchQueryChange("kOtLiN")
        assertEquals(listOf(1, 2), viewModel.uiState.value.projects.map { it.id })

        viewModel.onSearchQueryChange("composants")
        assertEquals(listOf(1), viewModel.uiState.value.projects.map { it.id })

        viewModel.onSearchQueryChange("introuvable")
        assertTrue(viewModel.uiState.value.projects.isEmpty())

        viewModel.onSearchQueryChange("")
        assertEquals(2, viewModel.uiState.value.projects.size)
    }

    @Test
    fun retraitFavoriMetAJourLeFiltreActif() {
        val viewModel = ProfileViewModel()
        viewModel.onToggleFavoriteFilter()
        assertTrue(viewModel.uiState.value.projects.isEmpty())

        viewModel.onFavoriteClick(1)
        viewModel.onFavoriteClick(2)
        viewModel.onSearchQueryChange("Product")
        assertEquals(listOf(2), viewModel.uiState.value.projects.map { it.id })

        viewModel.onFavoriteClick(2)
        assertTrue(viewModel.uiState.value.projects.isEmpty())
        assertEquals(listOf(1), viewModel.uiState.value.favoriteProjectIds)

        viewModel.onToggleFavoriteFilter()
        assertEquals(listOf(2), viewModel.uiState.value.projects.map { it.id })
    }

    @Test
    fun rechercheNeSupprimePasLesFavoris() {
        val viewModel = ProfileViewModel()
        val etatInitial = viewModel.uiState.value
        viewModel.onFavoriteClick(1)
        viewModel.onSearchQueryChange("Product")
        assertEquals(listOf(1), viewModel.uiState.value.favoriteProjectIds)

        viewModel.onSearchQueryChange("")
        viewModel.onToggleFavoriteFilter()
        assertEquals(listOf(1), viewModel.uiState.value.projects.map { it.id })

        assertTrue(etatInitial.favoriteProjectIds.isEmpty())
        assertEquals(2, etatInitial.projects.size)
    }
}
