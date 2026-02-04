package com.example.myapplication.ui.list

import com.example.myapplication.data.model.PokemonListItem

sealed class PokemonListUiState {
    object Loading : PokemonListUiState()
    data class Success(
        val pokemonList: List<PokemonListItem>,
        val searchQuery: String = "",
        val isRefreshing: Boolean = false
    ) : PokemonListUiState()
    data class Error(val message: String) : PokemonListUiState()
    object Empty : PokemonListUiState()
}
