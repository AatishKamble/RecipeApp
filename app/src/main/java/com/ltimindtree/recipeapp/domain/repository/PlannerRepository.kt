package com.ltimindtree.recipeapp.domain.repository

import com.ltimindtree.recipeapp.domain.model.MealPlan
import kotlinx.coroutines.flow.Flow

interface PlannerRepository {
    fun getMealPlans(): Flow<List<MealPlan>>
    suspend fun addToPlan(mealPlan: MealPlan): Result<Unit>
    suspend fun removeFromPlan(id: String): Result<Unit>
}
