package com.ltimindtree.recipeapp.data.remote

import com.ltimindtree.recipeapp.domain.model.Recipe
import com.ltimindtree.recipeapp.domain.model.RecipeSummary
import kotlinx.coroutines.delay

interface RecipeApi {
    suspend fun searchRecipes(
        query: String,
        cuisine: String?,
        diet: String?,
        intolerances: String?,
        type: String?,
        maxTime: Int?,
        offset: Int,
        number: Int
    ): List<RecipeSummary>

    suspend fun getRecipeInformation(id: Int): Recipe
    suspend fun getSimilarRecipes(id: Int): List<RecipeSummary>
    suspend fun getAutocompleteSuggestions(query: String): List<String>
}

class FakeRecipeApi : RecipeApi {
    private val fakeSummaries = listOf(
        RecipeSummary(
            id = 1, 
            name = "Pasta Carbonara", 
            imageUrl = "", 
            rating = 4.5, 
            reviewCount = 80, 
            prepTimeMinutes = 10, 
            cookTimeMinutes = 15, 
            difficulty = "Easy", 
            cuisine = "Italian", 
            caloriesPerServing = 450, 
            tags = listOf("Italian")
        ),
        RecipeSummary(
            id = 2, 
            name = "Chicken Curry", 
            imageUrl = "", 
            rating = 4.0, 
            reviewCount = 70, 
            prepTimeMinutes = 15, 
            cookTimeMinutes = 30, 
            difficulty = "Medium", 
            cuisine = "Indian", 
            caloriesPerServing = 550, 
            tags = listOf("Indian")
        ),
        RecipeSummary(
            id = 3, 
            name = "Greek Salad", 
            imageUrl = "", 
            rating = 4.8, 
            reviewCount = 95, 
            prepTimeMinutes = 10, 
            cookTimeMinutes = 5, 
            difficulty = "Easy", 
            cuisine = "Greek", 
            caloriesPerServing = 250, 
            tags = listOf("Greek")
        )
    )

    override suspend fun searchRecipes(
        query: String, cuisine: String?, diet: String?, 
        intolerances: String?, type: String?, maxTime: Int?, 
        offset: Int, number: Int
    ): List<RecipeSummary> {
        delay(1000)
        return fakeSummaries.filter { it.name.contains(query, ignoreCase = true) }
    }

    override suspend fun getRecipeInformation(id: Int): Recipe {
        delay(800)
        return Recipe(
            id = id,
            name = "Fake Recipe $id",
            ingredients = emptyList(),
            instructions = emptyList(),
            prepTimeMinutes = 10,
            cookTimeMinutes = 20,
            servings = 4,
            difficulty = "Medium",
            cuisine = "International",
            caloriesPerServing = 300,
            tags = emptyList(),
            userId = "1",
            image = "",
            rating = 4.5,
            reviewCount = 10,
            mealType = emptyList()
        )
    }

    override suspend fun getSimilarRecipes(id: Int): List<RecipeSummary> = fakeSummaries
    override suspend fun getAutocompleteSuggestions(query: String): List<String> = listOf("Pasta", "Chicken", "Salad")
}
