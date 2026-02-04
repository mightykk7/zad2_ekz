package com.example.zad2

data class PokemonData(
    val id: Int,
    val name: String,
    val types: List<String>,
    val imageUrl: String,
    val weight: Int,
    val height: Int,
    val searchDate: String = ""
)