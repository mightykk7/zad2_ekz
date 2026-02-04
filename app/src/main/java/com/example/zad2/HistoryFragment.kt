package com.example.zad2

import android.app.AlertDialog
import android.os.Bundle
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.*
import androidx.fragment.app.Fragment

class HistoryFragment : Fragment() {

    private lateinit var adapter: ArrayAdapter<PokemonData>
    private lateinit var listView: ListView

    override fun onCreateView(
        inflater: LayoutInflater,
        container: ViewGroup?,
        savedInstanceState: Bundle?
    ): View? {
        val view = inflater.inflate(R.layout.fragment_history, container, false)

        listView = view.findViewById(R.id.listViewHistory)
        val buttonClear = view.findViewById<Button>(R.id.buttonClear)

        adapter = object : ArrayAdapter<PokemonData>(
            requireContext(),
            R.layout.pokemon_item,
            mutableListOf()
        ) {
            override fun getView(position: Int, convertView: View?, parent: ViewGroup): View {
                val itemView = convertView ?: LayoutInflater.from(context)
                    .inflate(R.layout.pokemon_item, parent, false)

                val pokemon = getItem(position)!!
                val textName = itemView.findViewById<TextView>(R.id.textPokemonName)
                val textDetails = itemView.findViewById<TextView>(R.id.textPokemonDetails)
                val textDate = itemView.findViewById<TextView>(R.id.textSearchDate)

                textName.text = "#${pokemon.id} ${pokemon.name}"
                textDetails.text = "Типы: ${pokemon.types.joinToString(", ")} | Вес: ${pokemon.weight} кг | Рост: ${pokemon.height} см"
                textDate.text = "Найден: ${pokemon.searchDate}"

                return itemView
            }
        }

        listView.adapter = adapter
        loadHistory()

        // При долгом нажатии - редактирование
        listView.onItemLongClickListener = AdapterView.OnItemLongClickListener { _, _, position, _ ->
            showEditDialog(adapter.getItem(position)!!, position)
            true
        }

        buttonClear.setOnClickListener {
            AlertDialog.Builder(requireContext())
                .setTitle("Очистка истории")
                .setMessage("Удалить всю историю поиска?")
                .setPositiveButton("Да") { _, _ ->
                    PokemonUtils.clearHistory(requireContext())
                    loadHistory()
                    Toast.makeText(context, "История очищена", Toast.LENGTH_SHORT).show()
                }
                .setNegativeButton("Нет", null)
                .show()
        }

        return view
    }

    private fun loadHistory() {
        val history = PokemonUtils.getHistory(requireContext()).reversed() // Новые сверху
        adapter.clear()
        adapter.addAll(history)
        adapter.notifyDataSetChanged()
    }

    private fun showEditDialog(pokemon: PokemonData, position: Int) {
        val dialogView = LayoutInflater.from(context).inflate(R.layout.dialog_edit, null)
        val editName = dialogView.findViewById<EditText>(R.id.editName)
        val editWeight = dialogView.findViewById<EditText>(R.id.editWeight)
        val editHeight = dialogView.findViewById<EditText>(R.id.editHeight)

        editName.setText(pokemon.name)
        editWeight.setText(pokemon.weight.toString())
        editHeight.setText(pokemon.height.toString())

        AlertDialog.Builder(requireContext())
            .setTitle("Редактировать покемона")
            .setView(dialogView)
            .setPositiveButton("Сохранить") { _, _ ->
                val newName = editName.text.toString().trim()
                val newWeight = editWeight.text.toString().toIntOrNull() ?: pokemon.weight
                val newHeight = editHeight.text.toString().toIntOrNull() ?: pokemon.height

                if (newName.isNotEmpty()) {
                    val updatedPokemon = pokemon.copy(
                        name = newName,
                        weight = newWeight,
                        height = newHeight
                    )
                    PokemonUtils.updatePokemonInHistory(requireContext(), pokemon, updatedPokemon)
                    loadHistory()
                    Toast.makeText(context, "Изменения сохранены", Toast.LENGTH_SHORT).show()
                }
            }
            .setNegativeButton("Отмена", null)
            .show()
    }
}