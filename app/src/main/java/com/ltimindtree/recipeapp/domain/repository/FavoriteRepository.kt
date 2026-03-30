package com.ltimindtree.recipeapp.domain.repository

import com.ltimindtree.recipeapp.domain.model.RecipeSummary
import kotlinx.coroutines.flow.Flow

interface FavoriteRepository {
    fun getFavoriteRecipes(): Flow<List<RecipeSummary>>
    fun isFavorite(recipeId: Int): Flow<Boolean>
    suspend fun toggleFavorite(recipe: RecipeSummary): Result<Unit>
}
