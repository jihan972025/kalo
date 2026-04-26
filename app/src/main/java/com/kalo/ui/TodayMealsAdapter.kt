package com.kalo.ui

import android.content.Intent
import android.net.Uri
import android.view.LayoutInflater
import android.view.View
import android.view.ViewGroup
import android.widget.TextView
import androidx.recyclerview.widget.RecyclerView
import com.kalo.R
import com.kalo.model.FoodAnalysis
import com.kalo.model.FoodEntry
import java.text.SimpleDateFormat
import java.util.*

class TodayMealsAdapter(private val meals: List<FoodEntry>) :
    RecyclerView.Adapter<TodayMealsAdapter.MealViewHolder>() {

    class MealViewHolder(itemView: View) : RecyclerView.ViewHolder(itemView) {
        val tvMealTime: TextView = itemView.findViewById(R.id.tvMealTime)
        val tvMealName: TextView = itemView.findViewById(R.id.tvMealName)
        val tvMealCalories: TextView = itemView.findViewById(R.id.tvMealCalories)
        val tvMealNutrients: TextView = itemView.findViewById(R.id.tvMealNutrients)
    }

    override fun onCreateViewHolder(parent: ViewGroup, viewType: Int): MealViewHolder {
        val view = LayoutInflater.from(parent.context)
            .inflate(R.layout.item_meal, parent, false)
        return MealViewHolder(view)
    }

    override fun onBindViewHolder(holder: MealViewHolder, position: Int) {
        val meal = meals[position]

        // Format time
        val timeFormat = SimpleDateFormat("HH:mm", Locale.getDefault())
        holder.tvMealTime.text = timeFormat.format(Date(meal.timestamp))

        // Set meal name
        holder.tvMealName.text = meal.foodName

        // Set calories
        holder.tvMealCalories.text = "${String.format("%,d", meal.calories)} kcal"

        // Set nutrients
        holder.tvMealNutrients.text = holder.itemView.context.getString(
            R.string.meal_nutrients_format,
            meal.protein,
            meal.carbs,
            meal.fat
        )

        // Set click listener to navigate to ResultActivity
        holder.itemView.setOnClickListener {
            val context = holder.itemView.context
            val intent = Intent(context, ResultActivity::class.java)

            // Convert FoodEntry to FoodAnalysis
            val foodAnalysis = FoodAnalysis(
                foodName = meal.foodName,
                confidence = 95,
                ingredients = emptyList(),
                totalCalories = meal.calories,
                dailyLimit = 2200,
                protein = meal.protein,
                carbs = meal.carbs,
                fat = meal.fat
            )

            intent.putExtra("foodAnalysis", foodAnalysis)
            meal.imageUri?.let { uri ->
                intent.putExtra("imageUri", uri)
            }

            context.startActivity(intent)
        }
    }

    override fun getItemCount() = meals.size
}
