package com.example.zad2


import android.content.Context
import com.google.gson.Gson
import com.google.gson.reflect.TypeToken
import java.text.SimpleDateFormat
import java.util.*

object PokemonUtils {
    private const val PREFS = "pokemon_prefs"
    private const val KEY_HISTORY = "history"
    private const val KEY_LAST = "last_pokemon"

    fun saveLastPokemon(context: Context, data: PokemonData) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val json = Gson().toJson(data)
        prefs.edit().putString(KEY_LAST, json).apply()

        // Также добавляем в историю
        val history = getHistory(context)
        val dateFormat = SimpleDateFormat("dd.MM.yyyy HH:mm", Locale.getDefault())
        val pokemonWithDate = data.copy(searchDate = dateFormat.format(Date()))
        history.add(pokemonWithDate)
        val historyJson = Gson().toJson(history)
        prefs.edit().putString(KEY_HISTORY, historyJson).apply()
    }

    fun getLastPokemon(context: Context): PokemonData? {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_LAST, null)
        return if (!json.isNullOrEmpty()) {
            Gson().fromJson(json, PokemonData::class.java)
        } else {
            null
        }
    }

    fun getHistory(context: Context): MutableList<PokemonData> {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        val json = prefs.getString(KEY_HISTORY, "[]")
        return Gson().fromJson(json, object : TypeToken<MutableList<PokemonData>>() {}.type) ?: mutableListOf()
    }

    fun clearHistory(context: Context) {
        val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
        prefs.edit().remove(KEY_HISTORY).remove(KEY_LAST).apply()
    }

    fun updatePokemonInHistory(context: Context, oldPokemon: PokemonData, newPokemon: PokemonData) {
        val history = getHistory(context)
        val index = history.indexOfFirst { it.id == oldPokemon.id && it.searchDate == oldPokemon.searchDate }
        if (index != -1) {
            history[index] = newPokemon.copy(searchDate = oldPokemon.searchDate)
            val prefs = context.getSharedPreferences(PREFS, Context.MODE_PRIVATE)
            val json = Gson().toJson(history)
            prefs.edit().putString(KEY_HISTORY, json).apply()
        }
    }
}