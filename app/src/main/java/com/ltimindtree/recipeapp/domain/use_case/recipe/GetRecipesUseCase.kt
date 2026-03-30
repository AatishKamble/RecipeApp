package com.ltimindtree.recipeapp.domain.use_case.recipe

import com.ltimindtree.recipeapp.domain.model.RecipeSummary
import com.ltimindtree.recipeapp.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetRecipesUseCase @Inject constructor(
    private val repository: RecipeRepository
) {
    operator fun invoke(
        query: String? = null,
        cuisine: String? = null,
        diet: String? = null,
        maxTime: Int? = null
    ): Flow<List<RecipeSummary>> {
        return repository.getRealtimeRecipes(
            query = query,
            cuisine = cuisine,
            diet = diet,
            maxTime = maxTime
        )
    }
}
