package com.example.pokemonexplorer.domain.model

enum class PokeType(val displayName: String, val apiName: String) {
    DEFAULT("Select Type", "fire"), // μπορείς να αλλάξεις το default apiName
    FIRE("Fire", "fire"),
    WATER("Water", "water"),
    GRASS("Grass", "grass"),
    ELECTRIC("Electric", "electric"),
    DRAGON("Dragon", "dragon"),
    PSYCHIC("Psychic", "psychic"),
    GHOST("Ghost", "ghost"),
    DARK("Dark", "dark"),
    STEEL("Steel", "steel"),
    FAIRY("Fairy", "fairy");

    companion object {
        val supported = values().filter { it != DEFAULT }
    }
}

