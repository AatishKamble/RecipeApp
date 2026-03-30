package com.ltimindtree.recipeapp

import kotlinx.serialization.Serializable

@Serializable
data class RecipeSummary(
    val id: Long,
    val title: String,
    val imageUrl: String?,
    val readyInMinutes: Int? = null,
    val healthScore: Int? = null,
    val summary: String? = null
)

@Serializable
data class Ingredient(
    val id: Long = 0,
    val name: String,
    val amount: Double?,
    val unit: String?,
    val isChecked: Boolean = false
)

@Serializable
data class InstructionStep(
    val number: Int,
    val description: String,
    val minutes: Int? = null
)

@Serializable
data class Nutrition(
    val calories: String?,
    val protein: String?,
    val carbs: String?,
    val fat: String?
)

@Serializable
data class RecipeDetail(
    val id: Long,
    val title: String,
    val imageUrl: String?,
    val summaryHtml: String?,
    val servings: Int?,
    val readyInMinutes: Int?,
    val nutrition: Nutrition?,
    val ingredients: List<Ingredient>,
    val steps: List<InstructionStep>
)

data class ShoppingItem(
    val id: Long = 0,
    val name: String,
    val amount: Double,
    val unit: String,
    val isChecked: Boolean = false
)

data class PantryItem(
    val id: Long = 0,
    val name: String,
    val amount: Double,
    val unit: String,
    val expiryDate: Long? = null
)

data class MealPlan(
    val id: Long = 0,
    val date: Long,
    val mealType: String, // Breakfast, Lunch, Dinner
    val recipeId: Long,
    val recipeTitle: String
)

sealed class UiState<out T> {
    object Idle : UiState<Nothing>()
    object Loading : UiState<Nothing>()
    data class Success<T>(val data: T) : UiState<T>()
    data class Error(val message: String) : UiState<Nothing>()
}
