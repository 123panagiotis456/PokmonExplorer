package com.example.pokemonexplorer.domain.model

data class PokemonItem(
    val id: Int,
    val name: String,
    val imageUrl: String?,
    val hp: Int = 0,
    val attack: Int = 0,
    val defense: Int = 0
)

