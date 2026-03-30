package com.ltimindtree.recipeapp.domain.model

data class MealPlan(
    val id: String = "",
    val date: Long = 0,
    val mealType: MealType = MealType.BREAKFAST,
    val recipeId: String = "",
    val recipeTitle: String = "",
    val imageUrl: String? = null
)

enum class MealType { BREAKFAST, LUNCH, DINNER }
