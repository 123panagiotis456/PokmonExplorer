package com.example.pokemonexplorer.data.repository

import com.example.pokemonexplorer.data.api.PokeApiService
import com.example.pokemonexplorer.domain.model.PokemonItem
import com.example.pokemonexplorer.domain.model.PokeType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory

object PokemonRepository {
    // Retrofit API instance
    private val api: PokeApiService by lazy {
        Retrofit.Builder()
            .baseUrl("https://pokeapi.co/api/v2/")
            .addConverterFactory(GsonConverterFactory.create())
            .build()
            .create(PokeApiService::class.java)
    }

    // Cache Pokémon names per type
    private val typeCache = mutableMapOf<PokeType, List<String>>()

    // Cache detailed Pokémon data
    private val pokemonCache = mutableMapOf<String, PokemonItem>()

    // Ensure Pokémon names for a type are cached
    suspend fun ensureTypeIndex(type: PokeType) = withContext(Dispatchers.IO) {
        if (typeCache[type] == null) {
            val resp = api.getType(type.apiName)
            typeCache[type] = resp.pokemon.map { it.pokemon.name }
        }
    }

    // Return total Pokémon count for a given type
    suspend fun listCount(type: PokeType, query: String?): Int {
        ensureTypeIndex(type)
        val base = typeCache[type] ?: emptyList()
        return base.filterByQuery(query).size
    }

    // Load paginated Pokémon batch (offset/limit)
    suspend fun loadBatch(
        type: PokeType,
        query: String?,
        offset: Int,
        limit: Int
    ): List<PokemonItem> = withContext(Dispatchers.IO) {
        ensureTypeIndex(type)
        val source = typeCache[type]!!.filterByQuery(query)
        val slice = source.drop(offset).take(limit)

        slice.mapNotNull { name ->
            // Use cached Pokémon if available
            pokemonCache[name]?.let { return@mapNotNull it }

            try {
                val d = api.getPokemon(name)
                val image = d.sprites.other?.officialArtwork?.frontDefault
                val hp = d.stats.firstOrNull { it.stat.name == "hp" }?.baseStat ?: 0
                val atk = d.stats.firstOrNull { it.stat.name == "attack" }?.baseStat ?: 0
                val def = d.stats.firstOrNull { it.stat.name == "defense" }?.baseStat ?: 0

                val item = PokemonItem(
                    id = d.id,
                    name = d.name.replaceFirstChar { if (it.isLowerCase()) it.titlecase() else it.toString() },
                    imageUrl = image,
                    hp = hp,
                    attack = atk,
                    defense = def
                )

                pokemonCache[name] = item
                item
            } catch (e: Exception) {
                null // Skip Pokémon if fetching fails
            }
        }
    }

}

// Filter helper for Pokémon name search
private fun List<String>.filterByQuery(query: String?): List<String> =
    if (query.isNullOrBlank()) this
    else this.filter { it.contains(query.trim(), ignoreCase = true) }
