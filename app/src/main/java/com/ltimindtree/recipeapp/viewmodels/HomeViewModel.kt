package com.ltimindtree.recipeapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ltimindtree.recipeapp.domain.model.RecipeSummary
import com.ltimindtree.recipeapp.domain.use_case.recipe.GetRecipesUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import javax.inject.Inject

data class HomeUiState(
    val recipes: List<RecipeSummary> = emptyList(),
    val filteredRecipes: List<RecipeSummary> = emptyList(),
    val trendingRecipes: List<RecipeSummary> = emptyList(),
    val featuredRecipe: RecipeSummary? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val searchQuery: String = "",
    val selectedPersona: String = "For You"
)

@HiltViewModel
class HomeViewModel @Inject constructor(
    private val getRecipesUseCase: GetRecipesUseCase
) : ViewModel() {

    private val _searchQuery = MutableStateFlow("")
    private val _selectedPersona = MutableStateFlow("For You")
    
    private val _uiState = MutableStateFlow(HomeUiState(isLoading = true))
    val uiState: StateFlow<HomeUiState> = _uiState.asStateFlow()

    init {
        loadAndFilterData()
    }

    private fun loadAndFilterData() {
        combine(
            _searchQuery,
            _selectedPersona,
            getRecipesUseCase()
        ) { query, persona, recipes ->
            val filtered = recipes.filter { recipe ->
                val matchesSearch = recipe.name.contains(query, ignoreCase = true) || 
                                   recipe.tags.any { it.contains(query, ignoreCase = true) }
                
                // Filtering based on persona using both tags and mealType logic from your database
                val matchesPersona = when (persona) {
                    "For You" -> true
                    "Breakfast" -> recipe.tags.any { it.contains("Breakfast", true) }
                    "Lunch" -> recipe.tags.any { it.contains("Lunch", true) }
                    "Dinner" -> recipe.tags.any { it.contains("Dinner", true) }
                    "Desserts" -> recipe.tags.any { it.contains("Dessert", true) }
                    else -> true
                }
                matchesSearch && matchesPersona
            }
            
            _uiState.update { it.copy(
                recipes = recipes,
                filteredRecipes = filtered,
                trendingRecipes = recipes.sortedByDescending { it.rating }.take(5),
                featuredRecipe = recipes.maxByOrNull { it.rating } ?: recipes.firstOrNull(),
                searchQuery = query,
                selectedPersona = persona,
                isLoading = false,
                error = null
            ) }
        }.catch { e ->
            _uiState.update { it.copy(error = e.message, isLoading = false) }
        }.launchIn(viewModelScope)
    }

    fun onSearchQueryChange(query: String) {
        _searchQuery.value = query
    }

    fun onPersonaSelected(persona: String) {
        _selectedPersona.value = persona
    }
    
    fun onShortcutSelected(shortcut: String) {
        val query = when(shortcut) {
            "Quick" -> "Easy"
            "Veggie" -> "Vegetarian"
            "Protein" -> "Chicken"
            "Budget" -> "Pizza"
            else -> shortcut
        }
        _searchQuery.value = query
    }
}
