package com.ltimindtree.recipeapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ltimindtree.recipeapp.domain.model.RecipeSummary
import com.ltimindtree.recipeapp.domain.model.Recipe
import com.ltimindtree.recipeapp.domain.repository.FavoriteRepository
import com.ltimindtree.recipeapp.domain.use_case.recipe.GetRecipeDetailUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class RecipeDetailsUiState(
    val recipe: Recipe? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val servingSize: Int = 1,
    val isFavorite: Boolean = false
)

@HiltViewModel
class RecipeDetailsViewModel @Inject constructor(
    private val getRecipeDetailUseCase: GetRecipeDetailUseCase,
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(RecipeDetailsUiState())
    val uiState: StateFlow<RecipeDetailsUiState> = _uiState.asStateFlow()

    fun loadRecipe(id: String) {
        val intId = id.toIntOrNull() ?: return
        _uiState.update { it.copy(isLoading = true) }
        
        getRecipeDetailUseCase(intId)
            .onEach { recipe ->
                _uiState.update { it.copy(
                    recipe = recipe, 
                    isLoading = false,
                    servingSize = recipe?.servings ?: 1
                ) }
                if (recipe != null) {
                    checkFavoriteStatus(recipe.id)
                }
            }
            .catch { e ->
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            }
            .launchIn(viewModelScope)
    }

    private fun checkFavoriteStatus(recipeId: Int) {
        favoriteRepository.isFavorite(recipeId)
            .onEach { isFav ->
                _uiState.update { it.copy(isFavorite = isFav) }
            }
            .launchIn(viewModelScope)
    }

    fun toggleFavorite() {
        val recipe = _uiState.value.recipe ?: return
        viewModelScope.launch {
            val summary = RecipeSummary(
                id = recipe.id,
                name = recipe.name,
                imageUrl = recipe.image,
                rating = recipe.rating,
                reviewCount = recipe.reviewCount,
                prepTimeMinutes = recipe.prepTimeMinutes,
                cookTimeMinutes = recipe.cookTimeMinutes,
                tags = recipe.tags
            )
            favoriteRepository.toggleFavorite(summary)
        }
    }

    fun updateServingSize(newSize: Int) {
        if (newSize > 0) {
            _uiState.update { it.copy(servingSize = newSize) }
        }
    }
}
