package com.example.myapplication.ui.detail

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.example.myapplication.data.api.RetrofitInstance
import com.example.myapplication.data.repository.PokemonRepository
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

class PokemonDetailViewModel(
    private val repository: PokemonRepository = PokemonRepository(RetrofitInstance.api)
) : ViewModel() {
    
    private var _uiState = androidx.compose.runtime.mutableStateOf<PokemonDetailUiState>(PokemonDetailUiState.Loading)
    val uiState: androidx.compose.runtime.State<PokemonDetailUiState> = _uiState
    
    fun onEvent(event: PokemonDetailEvent) {
        when (event) {
            is PokemonDetailEvent.LoadPokemonDetail -> loadPokemonDetail(event.pokemonId)
            is PokemonDetailEvent.Retry -> loadPokemonDetail((event as? PokemonDetailEvent.LoadPokemonDetail)?.pokemonId ?: 0)
        }
    }
    
    fun loadPokemonDetail(pokemonId: Int) {
        viewModelScope.launch {
            _uiState.value = PokemonDetailUiState.Loading
            
            // Задержка для скриншота Loading состояния
            delay(1500) // 1.5 секунды
            
            val result = repository.getPokemonDetail(pokemonId)
            
            _uiState.value = result.fold(
                onSuccess = { detail ->
                    PokemonDetailUiState.Success(pokemon = detail)
                },
                onFailure = { error ->
                    PokemonDetailUiState.Error(
                        message = error.message ?: "Unknown error occurred"
                    )
                }
            )
        }
    }
}

sealed class PokemonDetailEvent {
    data class LoadPokemonDetail(val pokemonId: Int) : PokemonDetailEvent()
    data class Retry(val pokemonId: Int) : PokemonDetailEvent()
}
