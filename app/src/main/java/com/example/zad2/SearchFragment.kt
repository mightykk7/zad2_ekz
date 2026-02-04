package com.example.zad2


import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment
import androidx.navigation.fragment.findNavController
import com.bumptech.glide.Glide
import kotlinx.coroutines.MainScope
import kotlinx.coroutines.launch
import java.text.SimpleDateFormat
import java.util.*

class SearchFragment : Fragment() {

    private val scope = MainScope()

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_search, container, false)

        val editText = view.findViewById<EditText>(R.id.editTextPokemon)
        val buttonSearch = view.findViewById<Button>(R.id.buttonSearch)
        val buttonHistory = view.findViewById<Button>(R.id.buttonHistory)
        val textLast = view.findViewById<TextView>(R.id.textLastPokemon)
        val textInfo = view.findViewById<TextView>(R.id.textPokemonInfo)
        val imageView = view.findViewById<ImageView>(R.id.imagePokemon)

        // Показываем последнего сохранённого покемона
        val lastPokemon = PokemonUtils.getLastPokemon(requireContext())
        if (lastPokemon != null) {
            showPokemonInfo(lastPokemon, textLast, textInfo, imageView)
        }

        buttonSearch.setOnClickListener {
            val input = editText.text.toString().trim()
            if (input.isEmpty()) {
                Toast.makeText(context, "Введите имя или ID", Toast.LENGTH_SHORT).show()
                return@setOnClickListener
            }
            fetchPokemon(input, view)
        }

        buttonHistory.setOnClickListener {
            findNavController().navigate(R.id.action_to_history)
        }

        return view
    }

    private fun fetchPokemon(input: String, view: View) {
        scope.launch {
            try {
                val response = ApiClient.pokeApi.getPokemon(input.lowercase())

                val types = response.types.map { it.type.name }
                val pokemonData = PokemonData(
                    id = response.id,
                    name = response.name.replaceFirstChar { it.uppercase() },
                    types = types,
                    imageUrl = response.sprites.front_default,
                    weight = response.weight,
                    height = response.height
                )

                // Сохраняем покемона
                PokemonUtils.saveLastPokemon(requireContext(), pokemonData)

                // Показываем на экране
                activity?.runOnUiThread {
                    val textLast = view.findViewById<TextView>(R.id.textLastPokemon)
                    val textInfo = view.findViewById<TextView>(R.id.textPokemonInfo)
                    val imageView = view.findViewById<ImageView>(R.id.imagePokemon)
                    showPokemonInfo(pokemonData, textLast, textInfo, imageView)
                    Toast.makeText(context, "Покемон сохранён!", Toast.LENGTH_SHORT).show()
                }
            } catch (e: Exception) {
                activity?.runOnUiThread {
                    Toast.makeText(context, "Покемон не найден!", Toast.LENGTH_SHORT).show()
                }
            }
        }
    }

    private fun showPokemonInfo(
        pokemon: PokemonData,
        textViewTitle: TextView,
        textViewInfo: TextView,
        imageView: ImageView
    ) {
        textViewTitle.visibility = View.VISIBLE
        textViewTitle.text = "Последний найденный: ${pokemon.name}"

        val info = """
            ID: ${pokemon.id}
            Имя: ${pokemon.name}
            Типы: ${pokemon.types.joinToString(", ")}
            Вес: ${pokemon.weight} кг
            Рост: ${pokemon.height} см
        """.trimIndent()

        textViewInfo.text = info
        textViewInfo.visibility = View.VISIBLE

        if (pokemon.imageUrl.isNotEmpty()) {
            Glide.with(this)
                .load(pokemon.imageUrl)
                .into(imageView)
            imageView.visibility = View.VISIBLE
        }
    }
}