package com.kalo.model

import java.util.Date

data class FoodEntry(
    val id: Long = 0,
    val foodName: String,
    val calories: Int,
    val protein: Int,
    val carbs: Int,
    val fat: Int,
    val timestamp: Long = System.currentTimeMillis(),
    val imageUri: String? = null,
    val latitude: Double? = null,
    val longitude: Double? = null
) {
    fun getDate(): Date = Date(timestamp)

    fun toFoodAnalysis(): FoodAnalysis {
        return FoodAnalysis(
            foodName = foodName,
            confidence = 95,
            ingredients = emptyList(),
            totalCalories = calories,
            dailyLimit = 2200,
            protein = protein,
            carbs = carbs,
            fat = fat
        )
    }
}
