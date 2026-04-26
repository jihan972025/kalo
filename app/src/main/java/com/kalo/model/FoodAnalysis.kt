package com.kalo.model

import android.os.Parcelable
import kotlinx.parcelize.Parcelize

@Parcelize
data class FoodAnalysis(
    val foodName: String,
    val confidence: Int,
    val ingredients: List<Ingredient>,
    val totalCalories: Int,
    val dailyLimit: Int = 2200,
    val protein: Int = 0,
    val carbs: Int = 0,
    val fat: Int = 0
) : Parcelable

@Parcelize
data class Ingredient(
    val name: String,
    val calories: Int,
    val icon: String? = "eco"
) : Parcelable
