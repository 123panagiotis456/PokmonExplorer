package com.example.pokemonexplorer.data.api

import com.google.gson.annotations.SerializedName

// Response for GET /type/{name}
data class TypeResponse(
    val id: Int,
    val name: String,
    val pokemon: List<TypePokemonEntry>
)

data class TypePokemonEntry(
    val pokemon: NamedApiResource,
    val slot: Int
)

data class NamedApiResource(
    val name: String,
    val url: String
)

// Response for GET /pokemon/{name}
data class PokemonDetail(
    val id: Int,
    val name: String,
    val sprites: Sprites,
    val stats: List<PokemonStat>
)

data class Sprites(
    val other: OtherSprites?
)

data class OtherSprites(
    @SerializedName("official-artwork")
    val officialArtwork: OfficialArtwork?
)

data class OfficialArtwork(
    @SerializedName("front_default")
    val frontDefault: String?
)

data class PokemonStat(
    @SerializedName("base_stat")
    val baseStat: Int,
    val effort: Int,
    val stat: NamedApiResource
)
