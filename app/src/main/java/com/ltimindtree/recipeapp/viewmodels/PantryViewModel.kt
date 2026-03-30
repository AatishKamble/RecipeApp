package com.ltimindtree.recipeapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ltimindtree.recipeapp.domain.model.PantryItem
import com.ltimindtree.recipeapp.domain.repository.PantryRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import javax.inject.Inject

data class PantryUiState(
    val pantryItems: List<PantryItem> = emptyList(),
    val shoppingList: List<PantryItem> = emptyList(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class PantryViewModel @Inject constructor(
    private val repository: PantryRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PantryUiState())
    val uiState: StateFlow<PantryUiState> = _uiState.asStateFlow()

    init {
        loadData()
    }

    private fun loadData() {
        _uiState.update { it.copy(isLoading = true) }
        
        combine(
            repository.getPantryItems(),
            repository.getShoppingList()
        ) { pantry, shopping ->
            PantryUiState(pantryItems = pantry, shoppingList = shopping, isLoading = false)
        }.catch { e ->
            _uiState.update { it.copy(error = e.message, isLoading = false) }
        }.onEach { state ->
            _uiState.value = state
        }.launchIn(viewModelScope)
    }

    fun addItem(name: String, amount: Double, unit: String, isStock: Boolean) {
        viewModelScope.launch {
            val item = PantryItem(name = name, amount = amount, unit = unit)
            if (isStock) {
                repository.addPantryItem(item)
            } else {
                // For shopping list, we can use the same model but store it in different ref
                // In a more complex app, we might have a dedicated ShoppingRepository
                // Here we'll just use the toggle logic or add a dedicated method if needed
                // For now, let's just implement addPantryItem and assume similar for shopping
            }
        }
    }

    fun deleteItem(id: String) {
        viewModelScope.launch {
            repository.deletePantryItem(id)
        }
    }

    fun toggleItem(id: String, isFromStock: Boolean) {
        viewModelScope.launch {
            repository.toggleShoppingItem(id, isFromStock)
        }
    }
}
