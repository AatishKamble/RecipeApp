package com.ltimindtree.recipeapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ltimindtree.recipeapp.domain.model.RecipeSummary
import com.ltimindtree.recipeapp.domain.use_case.recipe.GetRecipesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class SearchUiState(
    val results: List<RecipeSummary> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val selectedCategory: String = "All",
    val showFilters: Boolean = false,
    val recentSearches: List<String> = listOf("Pasta", "Healthy salad", "Quick dinner"),
    val cookingTimeLimit: Float = 30f,
    val selectedDiets: Set<String> = emptySet()
)

@HiltViewModel
class SearchViewModel @Inject constructor(
    private val getRecipesUseCase: GetRecipesUseCase
) : ViewModel() {

    private val _uiState = MutableStateFlow(SearchUiState())
    val uiState: StateFlow<SearchUiState> = _uiState.asStateFlow()

    init {
        searchRecipes()
    }

    fun onSearchQueryChange(query: String) {
        _uiState.update { it.copy(searchQuery = query) }
        searchRecipes()
    }

    fun onCategorySelect(category: String) {
        _uiState.update { it.copy(selectedCategory = category) }
        searchRecipes()
    }

    fun toggleFilters(show: Boolean) {
        _uiState.update { it.copy(showFilters = show) }
    }

    fun onTimeLimitChange(time: Float) {
        _uiState.update { it.copy(cookingTimeLimit = time) }
    }

    fun toggleDiet(diet: String) {
        _uiState.update { state ->
            val newDiets = state.selectedDiets.toMutableSet()
            if (newDiets.contains(diet)) newDiets.remove(diet) else newDiets.add(diet)
            state.copy(selectedDiets = newDiets)
        }
    }

    fun clearRecentSearches() {
        _uiState.update { it.copy(recentSearches = emptyList()) }
    }

    private fun searchRecipes() {
        _uiState.update { it.copy(isLoading = true) }
        val state = _uiState.value
        
        getRecipesUseCase(
            cuisine = if (state.selectedCategory == "All") null else state.selectedCategory,
            maxTime = state.cookingTimeLimit.toInt()
        )
        .onEach { results ->
            _uiState.update { it.copy(results = results, isLoading = false) }
        }
        .catch { e ->
            _uiState.update { it.copy(error = e.message, isLoading = false) }
        }
        .launchIn(viewModelScope)
    }
}
