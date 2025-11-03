package com.example.pokemonexplorer.data.api

import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor
import retrofit2.Retrofit
import retrofit2.converter.gson.GsonConverterFactory
import retrofit2.http.GET
import retrofit2.http.Path

interface PokeApiService {

    // Fetch Pokémon by type
    @GET("type/{type}")
    suspend fun getType(@Path("type") type: String): TypeResponse

    // Fetch Pokémon details by name
    @GET("pokemon/{name}")
    suspend fun getPokemon(@Path("name") name: String): PokemonDetail

    companion object {
        fun create(): PokeApiService {
            // Basic HTTP logger for debugging
            val logger = HttpLoggingInterceptor().apply {
                level = HttpLoggingInterceptor.Level.BASIC
            }

            val client = OkHttpClient.Builder()
                .addInterceptor(logger)
                .build()

            return Retrofit.Builder()
                .baseUrl("https://pokeapi.co/api/v2/")
                .client(client)
                .addConverterFactory(GsonConverterFactory.create())
                .build()
                .create(PokeApiService::class.java)
        }
    }
}
