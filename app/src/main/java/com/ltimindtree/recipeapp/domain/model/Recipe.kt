package com.ltimindtree.recipeapp.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Recipe(
    val id: Int = 0,
    val name: String = "",
    val description: String = "",
    val ingredients: List<String> = emptyList(),
    val instructions: List<String> = emptyList(),
    val prepTimeMinutes: Int = 0,
    val cookTimeMinutes: Int = 0,
    val servings: Int = 0,
    val difficulty: String = "",
    val cuisine: String = "",
    val caloriesPerServing: Int = 0,
    val tags: List<String> = emptyList(),
    val userId: String = "",
    val image: String = "",
    val rating: Double = 0.0,
    val reviewCount: Int = 0,
    val mealType: List<String> = emptyList(),
    val createdAt: Long = System.currentTimeMillis()
)

data class RecipeSummary(
    val id: Int = 0,
    val name: String = "",
    val imageUrl: String = "",
    val rating: Double = 0.0,
    val reviewCount: Int = 0,
    val prepTimeMinutes: Int = 0,
    val cookTimeMinutes: Int = 0,
    val difficulty: String = "Medium",
    val cuisine: String = "International",
    val caloriesPerServing: Int = 0,
    val tags: List<String> = emptyList()
)
