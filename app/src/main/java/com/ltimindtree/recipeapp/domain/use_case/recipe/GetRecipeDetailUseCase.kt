package com.ltimindtree.recipeapp.domain.use_case.recipe

import com.ltimindtree.recipeapp.domain.model.Recipe
import com.ltimindtree.recipeapp.domain.repository.RecipeRepository
import kotlinx.coroutines.flow.Flow
import javax.inject.Inject

class GetRecipeDetailUseCase @Inject constructor(
    private val repository: RecipeRepository
) {
    operator fun invoke(id: Int): Flow<Recipe?> {
        return repository.getRecipeDetail(id)
    }
}
