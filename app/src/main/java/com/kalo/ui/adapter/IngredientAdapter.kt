package com.kalo.ui.adapter

import android.view.LayoutInflater
import android.view.ViewGroup
import androidx.recyclerview.widget.RecyclerView
import com.kalo.R
import com.kalo.databinding.ItemIngredientBinding
import com.kalo.model.Ingredient

class IngredientAdapter(
    private val ingredients: List<Ingredient>
) : RecyclerView.Adapter<IngredientAdapter.IngredientViewHolder>() {

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): IngredientViewHolder {
        val binding = ItemIngredientBinding.inflate(
            LayoutInflater.from(parent.context),
            parent,
            false
        )
        return IngredientViewHolder(binding)
    }

    override fun onBindViewHolder(holder: IngredientViewHolder, position: Int) {
        holder.bind(ingredients[position])
    }

    override fun getItemCount(): Int = ingredients.size

    class IngredientViewHolder(
        private val binding: ItemIngredientBinding
    ) : RecyclerView.ViewHolder(binding.root) {

        fun bind(ingredient: Ingredient) {
            binding.ingredientName.text = ingredient.name
            binding.ingredientCalories.text = "${ingredient.calories} kcal"

            // Set icon based on ingredient icon name
            val iconRes = when (ingredient.icon) {
                "eco" -> R.drawable.ic_eco
                "set_meal" -> R.drawable.ic_meal
                "grain" -> R.drawable.ic_grain
                else -> R.drawable.ic_eco
            }
            binding.ingredientIcon.setImageResource(iconRes)
        }
    }
}
