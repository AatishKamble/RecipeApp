package com.ltimindtree.recipeapp.viewmodels

import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ltimindtree.recipeapp.domain.model.*
import com.ltimindtree.recipeapp.domain.repository.AuthRepository
import com.ltimindtree.recipeapp.domain.use_case.recipe.CreateRecipeUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class AddRecipeUiState(
    val name: String = "",
    val description: String = "",
    val cuisine: String = "",
    val servings: String = "1",
    val prepTime: String = "",
    val cookTime: String = "",
    val difficulty: String = "Medium",
    val ingredients: List<String> = emptyList(),
    val instructions: List<String> = emptyList(),
    val image: Uri? = null,
    val isLoading: Boolean = false,
    val error: String? = null,
    val isSuccess: Boolean = false
)

@HiltViewModel
class AddRecipeViewModel @Inject constructor(
    private val createRecipeUseCase: CreateRecipeUseCase,
    private val authRepository: AuthRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(AddRecipeUiState())
    val uiState: StateFlow<AddRecipeUiState> = _uiState.asStateFlow()

    private var currentUserId: String = "anonymous"

    init {
        viewModelScope.launch {
            authRepository.currentUser.collect { user ->
                currentUserId = user?.id ?: "anonymous"
            }
        }
    }

    fun onNameChange(name: String) { _uiState.update { it.copy(name = name) } }
    fun onDescriptionChange(description: String) { _uiState.update { it.copy(description = description) } }
    fun onCuisineChange(cuisine: String) { _uiState.update { it.copy(cuisine = cuisine) } }
    fun onPrepTimeChange(time: String) { _uiState.update { it.copy(prepTime = time) } }
    fun onCookTimeChange(time: String) { _uiState.update { it.copy(cookTime = time) } }
    fun onServingsChange(servings: String) { _uiState.update { it.copy(servings = servings) } }
    fun onDifficultyChange(diff: String) { _uiState.update { it.copy(difficulty = diff) } }
    
    fun addIngredient(ingredient: String) {
        _uiState.update { it.copy(ingredients = it.ingredients + ingredient) }
    }

    fun removeIngredient(index: Int) {
        _uiState.update { it.copy(ingredients = it.ingredients.toMutableList().apply { removeAt(index) }) }
    }

    fun addInstruction(instruction: String) {
        _uiState.update { it.copy(instructions = it.instructions + instruction) }
    }

    fun removeInstruction(index: Int) {
        _uiState.update { it.copy(instructions = it.instructions.toMutableList().apply { removeAt(index) }) }
    }

    fun setImage(uri: Uri) {
        _uiState.update { it.copy(image = uri) }
    }

    fun saveRecipe() {
        val state = _uiState.value
        if (state.name.isBlank() || state.description.isBlank()) {
            _uiState.update { it.copy(error = "Please fill in all required fields") }
            return
        }

        if (state.image == null) {
            _uiState.update { it.copy(error = "Please select an image") }
            return
        }

        viewModelScope.launch {
            _uiState.update { it.copy(isLoading = true, error = null) }
            
            val recipe = Recipe(
                name = state.name,
                description = state.description,
                ingredients = state.ingredients,
                instructions = state.instructions,
                prepTimeMinutes = state.prepTime.toIntOrNull() ?: 0,
                cookTimeMinutes = state.cookTime.toIntOrNull() ?: 0,
                servings = state.servings.toIntOrNull() ?: 1,
                difficulty = state.difficulty,
                cuisine = state.cuisine,
                userId = currentUserId,
                createdAt = System.currentTimeMillis()
            )

            val imageUris = listOf(state.image)

            createRecipeUseCase(recipe, imageUris).onSuccess {
                _uiState.update { it.copy(isLoading = false, isSuccess = true) }
            }.onFailure { e ->
                _uiState.update { it.copy(isLoading = false, error = e.message ?: "Please try again later.") }
            }
        }
    }
}
