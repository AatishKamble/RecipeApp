package com.ltimindtree.recipeapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ltimindtree.recipeapp.domain.model.RecipeSummary
import com.ltimindtree.recipeapp.domain.repository.FavoriteRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FavoriteUiState(
    val favoriteRecipes: List<RecipeSummary> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class FavoriteViewModel @Inject constructor(
    private val favoriteRepository: FavoriteRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FavoriteUiState())
    val uiState: StateFlow<FavoriteUiState> = _uiState.asStateFlow()

    init {
        loadFavorites()
    }

    private fun loadFavorites() {
        _uiState.update { it.copy(isLoading = true) }
        favoriteRepository.getFavoriteRecipes()
            .onEach { favorites ->
                _uiState.update { it.copy(favoriteRecipes = favorites, isLoading = false) }
            }
            .catch { e ->
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            }
            .launchIn(viewModelScope)
    }

    fun toggleFavorite(recipe: RecipeSummary) {
        viewModelScope.launch {
            favoriteRepository.toggleFavorite(recipe)
        }
    }
}
