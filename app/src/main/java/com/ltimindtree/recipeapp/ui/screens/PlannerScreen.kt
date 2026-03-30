package com.ltimindtree.recipeapp.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.ChevronLeft
import androidx.compose.material.icons.filled.ChevronRight
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ShoppingCart
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.ltimindtree.recipeapp.domain.model.MealPlan
import com.ltimindtree.recipeapp.domain.model.MealType
import com.ltimindtree.recipeapp.ui.components.LoadingState
import com.ltimindtree.recipeapp.viewmodels.PlannerViewModel
import java.text.SimpleDateFormat
import java.util.*

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun PlannerScreen(
    navController: NavController,
    viewModel: PlannerViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val dailyMeals = viewModel.getMealsForSelectedDate()
    
    val calendar = Calendar.getInstance().apply { timeInMillis = uiState.selectedDate }
    val monthYear = SimpleDateFormat("MMMM yyyy", Locale.getDefault()).format(calendar.time)

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Meal Planner", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { 
                        calendar.add(Calendar.MONTH, -1)
                        viewModel.onDateSelected(calendar.timeInMillis)
                    }) { Icon(Icons.Default.ChevronLeft, null) }
                    Text(monthYear, style = MaterialTheme.typography.bodyLarge)
                    IconButton(onClick = { 
                        calendar.add(Calendar.MONTH, 1)
                        viewModel.onDateSelected(calendar.timeInMillis)
                    }) { Icon(Icons.Default.ChevronRight, null) }
                }
            )
        },
        floatingActionButton = {
            ExtendedFloatingActionButton(
                onClick = { navController.navigate("ingredients") },
                icon = { Icon(Icons.Default.ShoppingCart, null) },
                text = { Text("Shopping List") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = Color.White
            )
        }
    ) { padding ->
        Column(modifier = Modifier.padding(padding)) {
            WeeklyCalendarStrip(uiState.selectedDate) { viewModel.onDateSelected(it) }

            if (uiState.isLoading) {
                LoadingState()
            } else {
                LazyColumn(
                    modifier = Modifier.fillMaxSize(),
                    contentPadding = PaddingValues(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    val mealTypes = MealType.values()
                    items(mealTypes) { type ->
                        val meal = dailyMeals.find { it.mealType == type }
                        MealSection(
                            type = type.name.lowercase().capitalize(),
                            mealPlan = meal,
                            onAdd = { navController.navigate("search") },
                            onDelete = { meal?.let { viewModel.removePlan(it.id) } }
                        )
                    }
                    
                    item {
                        OutlinedButton(
                            onClick = { navController.navigate("search") },
                            modifier = Modifier.fillMaxWidth().height(56.dp),
                            shape = RoundedCornerShape(16.dp)
                        ) {
                            Icon(Icons.Default.Add, null)
                            Spacer(modifier = Modifier.width(8.dp))
                            Text("Find more recipes")
                        }
                    }
                    
                    item { Spacer(modifier = Modifier.height(80.dp)) }
                }
            }
        }
    }
}

@Composable
fun WeeklyCalendarStrip(selectedDateMillis: Long, onDateSelect: (Long) -> Unit) {
    val calendar = Calendar.getInstance()
    // Find the Monday of the current selected week
    val currentSelected = Calendar.getInstance().apply { timeInMillis = selectedDateMillis }
    calendar.timeInMillis = selectedDateMillis
    calendar.set(Calendar.DAY_OF_WEEK, calendar.firstDayOfWeek)
    
    val weekDates = List(7) {
        val time = calendar.timeInMillis
        calendar.add(Calendar.DAY_OF_YEAR, 1)
        time
    }

    val dayFormat = SimpleDateFormat("EEE", Locale.getDefault())
    val dateFormat = SimpleDateFormat("d", Locale.getDefault())

    LazyRow(
        modifier = Modifier.fillMaxWidth().padding(vertical = 16.dp),
        horizontalArrangement = Arrangement.SpaceEvenly,
        contentPadding = PaddingValues(horizontal = 16.dp)
    ) {
        items(weekDates) { dateMillis ->
            val date = Date(dateMillis)
            val isSelected = isSameDay(dateMillis, selectedDateMillis)

            Column(
                horizontalAlignment = Alignment.CenterHorizontally,
                modifier = Modifier
                    .clip(RoundedCornerShape(12.dp))
                    .background(if (isSelected) MaterialTheme.colorScheme.primaryContainer else Color.Transparent)
                    .clickable { onDateSelect(dateMillis) }
                    .padding(8.dp)
                    .width(42.dp)
            ) {
                Text(dayFormat.format(date), style = MaterialTheme.typography.labelSmall, color = if (isSelected) MaterialTheme.colorScheme.primary else Color.Gray)
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = dateFormat.format(date),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

private fun isSameDay(millis1: Long, millis2: Long): Boolean {
    val cal1 = Calendar.getInstance().apply { timeInMillis = millis1 }
    val cal2 = Calendar.getInstance().apply { timeInMillis = millis2 }
    return cal1.get(Calendar.YEAR) == cal2.get(Calendar.YEAR) &&
           cal1.get(Calendar.DAY_OF_YEAR) == cal2.get(Calendar.DAY_OF_YEAR)
}

@Composable
fun MealSection(type: String, mealPlan: MealPlan?, onAdd: () -> Unit, onDelete: () -> Unit) {
    Card(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(16.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 2.dp)
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (mealPlan?.imageUrl != null) {
                AsyncImage(
                    model = mealPlan.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.size(60.dp).clip(RoundedCornerShape(12.dp)),
                    contentScale = ContentScale.Crop
                )
            } else {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier.size(60.dp)
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(type.take(1), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.onSecondaryContainer)
                    }
                }
            }
            
            Spacer(modifier = Modifier.width(16.dp))
            
            Column(modifier = Modifier.weight(1f)) {
                Text(type, style = MaterialTheme.typography.labelMedium, color = MaterialTheme.colorScheme.primary)
                Text(
                    mealPlan?.recipeTitle ?: "Nothing planned",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (mealPlan == null) Color.Gray else MaterialTheme.colorScheme.onSurface
                )
            }

            if (mealPlan != null) {
                IconButton(onClick = onDelete) {
                    Icon(Icons.Default.DeleteOutline, null, tint = MaterialTheme.colorScheme.error)
                }
            } else {
                IconButton(onClick = onAdd) {
                    Icon(Icons.Default.Add, null, tint = MaterialTheme.colorScheme.primary)
                }
            }
        }
    }
}
