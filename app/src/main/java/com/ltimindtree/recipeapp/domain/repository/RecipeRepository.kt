package com.ltimindtree.recipeapp.domain.repository

import com.ltimindtree.recipeapp.domain.model.Comment
import com.ltimindtree.recipeapp.domain.model.Recipe
import com.ltimindtree.recipeapp.domain.model.RecipeSummary
import kotlinx.coroutines.flow.Flow

interface RecipeRepository {
    fun getRealtimeRecipes(
        query: String? = null,
        cuisine: String? = null,
        diet: String? = null,
        maxTime: Int? = null
    ): Flow<List<RecipeSummary>>
    
    fun getRecipeDetail(id: Int): Flow<Recipe?>
    
    fun getComments(recipeId: Int): Flow<List<Comment>>
    
    suspend fun createRecipe(recipe: Recipe): Result<String>
    
    suspend fun updateRecipe(recipe: Recipe): Result<Unit>
    
    suspend fun addComment(recipeId: Int, text: String): Result<Unit>
    
    suspend fun rateRecipe(recipeId: Int, rating: Int): Result<Unit>
    
    suspend fun uploadImage(uri: android.net.Uri): Result<String>
}
