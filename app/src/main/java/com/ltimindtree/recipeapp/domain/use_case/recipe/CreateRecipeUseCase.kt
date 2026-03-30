package com.ltimindtree.recipeapp.domain.use_case.recipe

import android.net.Uri
import com.ltimindtree.recipeapp.domain.model.Recipe
import com.ltimindtree.recipeapp.domain.repository.RecipeRepository
import javax.inject.Inject

class CreateRecipeUseCase @Inject constructor(
    private val repository: RecipeRepository
) {
    suspend operator fun invoke(recipe: Recipe, imageUris: List<Uri>): Result<String> {
        if (recipe.name.isBlank()) {
            return Result.failure(Exception("Name cannot be empty"))
        }

        val uri = imageUris.firstOrNull()
        val imageUrl = if (uri != null) {
            val uploadResult = repository.uploadImage(uri)
            if (uploadResult.isFailure) {
                return Result.failure(uploadResult.exceptionOrNull() ?: Exception("Please try again later."))
            }
            uploadResult.getOrThrow()
        } else {
            ""
        }

        val recipeWithImage = recipe.copy(image = imageUrl)
        return repository.createRecipe(recipeWithImage)
    }
}
