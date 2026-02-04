package com.example.myapplication.data.repository

import com.example.myapplication.data.api.PokeApiService
import com.example.myapplication.data.model.PokemonDetail
import com.example.myapplication.data.model.PokemonListItem

class PokemonRepository(
    private val api: PokeApiService
) {
    
    // Простой кэш последнего результата в памяти
    private var cachedPokemonList: List<PokemonListItem>? = null
    private var cachedPokemonDetails = mutableMapOf<Int, PokemonDetail>()
    
    suspend fun getPokemonList(limit: Int = 50, offset: Int = 0): Result<List<PokemonListItem>> {
        return try {
            val response = api.getPokemonList(limit, offset)
            cachedPokemonList = response.results
            Result.success(response.results)
        } catch (e: Exception) {
            // Возвращаем кэш если есть
            if (cachedPokemonList != null) {
                Result.success(cachedPokemonList!!)
            } else {
                Result.failure(e)
            }
        }
    }
    
    suspend fun getPokemonDetail(id: Int): Result<PokemonDetail> {
        return try {
            // Проверяем кэш
            cachedPokemonDetails[id]?.let {
                return Result.success(it)
            }
            
            val detail = api.getPokemonDetail(id)
            cachedPokemonDetails[id] = detail
            Result.success(detail)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    suspend fun searchPokemonByName(name: String): Result<PokemonDetail> {
        return try {
            val detail = api.getPokemonByName(name.lowercase())
            Result.success(detail)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }
    
    fun getCachedList(): List<PokemonListItem>? = cachedPokemonList
}
