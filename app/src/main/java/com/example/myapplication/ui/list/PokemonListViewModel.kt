package com.example.myapplication.ui.list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.api.RetrofitInstance
import com.example.myapplication.data.repository.PokemonRepository
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class PokemonListViewModel(
    private val repository: PokemonRepository = PokemonRepository(RetrofitInstance.api)
) : ViewModel() {
    
    private var _uiState = androidx.compose.runtime.mutableStateOf<PokemonListUiState>(PokemonListUiState.Loading)
    val uiState: androidx.compose.runtime.State<PokemonListUiState> = _uiState
    
    private var _favorites = androidx.compose.runtime.mutableStateOf<Set<Int>>(emptySet())
    val favorites: androidx.compose.runtime.State<Set<Int>> = _favorites
    
    private var searchJob: Job? = null
    
    init {
        loadPokemonList()
    }
    
    fun onEvent(event: PokemonListEvent) {
        when (event) {
            is PokemonListEvent.LoadPokemonList -> loadPokemonList()
            is PokemonListEvent.SearchPokemon -> searchPokemon(event.query)
            is PokemonListEvent.ToggleFavorite -> toggleFavorite(event.pokemonId)
            is PokemonListEvent.Refresh -> refresh()
        }
    }
    
    private fun loadPokemonList() {
        viewModelScope.launch {
            _uiState.value = PokemonListUiState.Loading
            
            // Задержка для скриншота Loading состояния
            delay(2000) // 2 секунды
            
            val result = repository.getPokemonList(limit = 151, offset = 0)
            
            _uiState.value = result.fold(
                onSuccess = { list ->
                    if (list.isEmpty()) {
                        PokemonListUiState.Empty
                    } else {
                        PokemonListUiState.Success(pokemonList = list)
                    }
                },
                onFailure = { error ->
                    PokemonListUiState.Error(
                        message = error.message ?: "Unknown error occurred"
                    )
                }
            )
        }
    }
    
    private fun searchPokemon(query: String) {
        // Отменяем предыдущий поиск
        searchJob?.cancel()
        
        // Debounce: задержка 500ms перед поиском
        searchJob = viewModelScope.launch {
            delay(500)
            
            val currentState = _uiState.value
            if (currentState is PokemonListUiState.Success) {
                if (query.isBlank()) {
                    // Показываем весь список
                    val result = repository.getPokemonList(limit = 151, offset = 0)
                    result.onSuccess { list ->
                        _uiState.value = currentState.copy(
                            pokemonList = list,
                            searchQuery = query
                        )
                    }
                } else {
                    // Фильтруем список
                    val filtered = currentState.pokemonList.filter {
                        it.name.contains(query, ignoreCase = true) ||
                        it.id.toString().contains(query)
                    }
                    _uiState.value = if (filtered.isEmpty()) {
                        PokemonListUiState.Empty
                    } else {
                        currentState.copy(
                            pokemonList = filtered,
                            searchQuery = query
                        )
                    }
                }
            }
        }
    }
    
    private fun toggleFavorite(pokemonId: Int) {
        val currentFavorites = _favorites.value.toMutableSet()
        if (currentFavorites.contains(pokemonId)) {
            currentFavorites.remove(pokemonId)
        } else {
            currentFavorites.add(pokemonId)
        }
        _favorites.value = currentFavorites
    }
    
    private fun refresh() {
        viewModelScope.launch {
            val currentState = _uiState.value
            if (currentState is PokemonListUiState.Success) {
                _uiState.value = currentState.copy(isRefreshing = true)
            }
            
            // Задержка для демонстрации обновления
            delay(1500)
            
            val result = repository.getPokemonList(limit = 151, offset = 0)
            
            _uiState.value = result.fold(
                onSuccess = { list ->
                    if (list.isEmpty()) {
                        PokemonListUiState.Empty
                    } else {
                        PokemonListUiState.Success(pokemonList = list, isRefreshing = false)
                    }
                },
                onFailure = { error ->
                    PokemonListUiState.Error(
                        message = error.message ?: "Unknown error occurred"
                    )
                }
            )
        }
    }
}

sealed class PokemonListEvent {
    object LoadPokemonList : PokemonListEvent()
    data class SearchPokemon(val query: String) : PokemonListEvent()
    data class ToggleFavorite(val pokemonId: Int) : PokemonListEvent()
    object Refresh : PokemonListEvent()
}
