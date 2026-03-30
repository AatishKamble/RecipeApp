package com.ltimindtree.recipeapp.domain.repository

import com.ltimindtree.recipeapp.domain.model.PantryItem
import kotlinx.coroutines.flow.Flow

interface PantryRepository {
    fun getPantryItems(): Flow<List<PantryItem>>
    fun getShoppingList(): Flow<List<PantryItem>>
    suspend fun addPantryItem(item: PantryItem): Result<Unit>
    suspend fun updatePantryItem(item: PantryItem): Result<Unit>
    suspend fun deletePantryItem(id: String): Result<Unit>
    suspend fun toggleShoppingItem(id: String, isStock: Boolean): Result<Unit>
}
