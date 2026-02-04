package com.example.zad2

import retrofit2.http.GET
import retrofit2.http.Path

// Ответ от PokeAPI
data class PokemonResponse(
    val id: Int,
    val name: String,
    val types: List<TypeSlot>,
    val sprites: Sprites,
    val weight: Int,
    val height: Int
)

data class TypeSlot(val type: Type)
data class Type(val name: String)
data class Sprites(val front_default: String)

interface PokeApi {
    @GET("pokemon/{nameOrId}")
    suspend fun getPokemon(
        @Path("nameOrId") nameOrId: String
    ): PokemonResponse
}