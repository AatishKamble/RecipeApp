package com.ltimindtree.recipeapp.viewmodels

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.ltimindtree.recipeapp.domain.model.MealPlan
import com.ltimindtree.recipeapp.domain.model.MealType
import com.ltimindtree.recipeapp.domain.repository.PlannerRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.*
import javax.inject.Inject

data class PlannerUiState(
    val mealPlans: List<MealPlan> = emptyList(),
    val selectedDate: Long = System.currentTimeMillis(),
    val isLoading: Boolean = false,
    val error: String? = null
)

@HiltViewModel
class PlannerViewModel @Inject constructor(
    private val repository: PlannerRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(PlannerUiState())
    val uiState: StateFlow<PlannerUiState> = _uiState.asStateFlow()

    init {
        loadPlans()
    }

    private fun loadPlans() {
        _uiState.update { it.copy(isLoading = true) }
        repository.getMealPlans()
            .onEach { plans ->
                _uiState.update { it.copy(mealPlans = plans, isLoading = false) }
            }
            .catch { e ->
                _uiState.update { it.copy(error = e.message, isLoading = false) }
            }
            .launchIn(viewModelScope)
    }

    fun onDateSelected(date: Long) {
        _uiState.update { it.copy(selectedDate = date) }
    }

    fun removePlan(id: String) {
        viewModelScope.launch {
            repository.removeFromPlan(id)
        }
    }
    
    // Helper to get meals for current selected date
    fun getMealsForSelectedDate(): List<MealPlan> {
        val selected = Calendar.getInstance().apply { timeInMillis = _uiState.value.selectedDate }
        return _uiState.value.mealPlans.filter { plan ->
            val planDate = Calendar.getInstance().apply { timeInMillis = plan.date }
            planDate.get(Calendar.YEAR) == selected.get(Calendar.YEAR) &&
            planDate.get(Calendar.DAY_OF_YEAR) == selected.get(Calendar.DAY_OF_YEAR)
        }
    }
}
