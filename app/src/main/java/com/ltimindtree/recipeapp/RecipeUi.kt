package com.ltimindtree.recipeapp

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material.icons.filled.FavoriteBorder
import androidx.compose.material.icons.filled.Search
import androidx.compose.material.icons.filled.Info
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp

// Sample data for demonstration
val sampleRecipes = listOf(
    RecipeDetail(
        id = 1L,
        title = "Spaghetti Carbonara",
        imageUrl = null,
        summaryHtml = "Classic Italian pasta.",
        servings = 4,
        readyInMinutes = 20,
        nutrition = Nutrition("450", "15g", "60g", "20g"),
        ingredients = listOf(
            Ingredient(1, "Spaghetti", 500.0, "g"),
            Ingredient(2, "Eggs", 2.0, "pcs"),
            Ingredient(3, "Cheese", 50.0, "g")
        ),
        steps = listOf(
            InstructionStep(1, "Boil water and cook spaghetti."),
            InstructionStep(2, "Mix eggs and cheese."),
            InstructionStep(3, "Combine with pasta.")
        )
    ),
    RecipeDetail(
        id = 2L,
        title = "Avocado Toast",
        imageUrl = null,
        summaryHtml = "Healthy and quick breakfast.",
        servings = 1,
        readyInMinutes = 10,
        nutrition = Nutrition("250", "5g", "30g", "15g"),
        ingredients = listOf(
            Ingredient(4, "Bread", 1.0, "slice"),
            Ingredient(5, "Avocado", 1.0, "pc")
        ),
        steps = listOf(
            InstructionStep(1, "Toast the bread."),
            InstructionStep(2, "Mash avocado and spread on toast.")
        )
    )
)

@Composable
fun RecipeApp() {
    var selectedRecipe by remember { mutableStateOf<RecipeDetail?>(null) }
    var searchQuery by remember { mutableStateOf("") }
    var selectedCategory by remember { mutableStateOf("All") }
    val favorites = remember { mutableStateListOf<Long>() }
    var showOnlyFavorites by remember { mutableStateOf(false) }

    fun toggleFavorite(id: Long) {
        if (favorites.contains(id)) favorites.remove(id) else favorites.add(id)
    }

    Box(modifier = Modifier.fillMaxSize()) {
        HomeScreen(
            searchQuery = searchQuery,
            onSearchQueryChange = { searchQuery = it },
            selectedCategory = selectedCategory,
            onCategorySelected = { selectedCategory = it },
            onRecipeSelected = { selectedRecipe = it },
            favorites = favorites,
            onToggleFavorite = { toggleFavorite(it) },
            showOnlyFavorites = showOnlyFavorites,
            onToggleShowFavorites = { showOnlyFavorites = it }
        )

        AnimatedVisibility(
            visible = selectedRecipe != null,
            enter = slideInVertically(initialOffsetY = { it }) + fadeIn(),
            exit = slideOutVertically(targetOffsetY = { it }) + fadeOut()
        ) {
            selectedRecipe?.let { recipe ->
                RecipeDetailScreen(
                    recipe = recipe,
                    isFavorite = favorites.contains(recipe.id),
                    onToggleFavorite = { toggleFavorite(recipe.id) },
                    onBack = { selectedRecipe = null }
                )
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    searchQuery: String,
    onSearchQueryChange: (String) -> Unit,
    selectedCategory: String,
    onCategorySelected: (String) -> Unit,
    onRecipeSelected: (RecipeDetail) -> Unit,
    favorites: List<Long>,
    onToggleFavorite: (Long) -> Unit,
    showOnlyFavorites: Boolean,
    onToggleShowFavorites: (Boolean) -> Unit
) {
    Scaffold(
        topBar = {
            CenterAlignedTopAppBar(
                title = { Text("Recipe Finder", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { onToggleShowFavorites(!showOnlyFavorites) }) {
                        Icon(
                            if (showOnlyFavorites) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                            contentDescription = "Favorites",
                            tint = if (showOnlyFavorites) Color.Red else LocalContentColor.current
                        )
                    }
                }
            )
        }
    ) { padding ->
        Column(
            modifier = Modifier
                .padding(padding)
                .fillMaxSize()
                .padding(horizontal = 16.dp)
        ) {
            SearchBar(searchQuery, onSearchQueryChange)
            Spacer(modifier = Modifier.height(16.dp))
            CategoryList(selectedCategory, onCategorySelected)
            Spacer(modifier = Modifier.height(16.dp))
            RecipeList(
                query = searchQuery,
                category = selectedCategory,
                onRecipeSelected = onRecipeSelected,
                favorites = favorites,
                onToggleFavorite = onToggleFavorite,
                showOnlyFavorites = showOnlyFavorites
            )
        }
    }
}

@Composable
fun SearchBar(query: String, onQueryChange: (String) -> Unit) {
    OutlinedTextField(
        value = query,
        onValueChange = onQueryChange,
        modifier = Modifier.fillMaxWidth(),
        placeholder = { Text("Search recipes...") },
        leadingIcon = { Icon(Icons.Default.Search, contentDescription = null) },
        shape = RoundedCornerShape(16.dp),
        singleLine = true,
        colors = OutlinedTextFieldDefaults.colors(
            focusedBorderColor = MaterialTheme.colorScheme.primary,
            unfocusedBorderColor = MaterialTheme.colorScheme.outline
        )
    )
}

@Composable
fun CategoryList(selectedCategory: String, onCategorySelected: (String) -> Unit) {
    val categories = listOf("All", "Breakfast", "Lunch", "Dinner", "Dessert")
    LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
        items(categories) { category ->
            FilterChip(
                selected = selectedCategory == category,
                onClick = { onCategorySelected(category) },
                label = { Text(category) },
                shape = RoundedCornerShape(20.dp)
            )
        }
    }
}

@Composable
fun RecipeList(
    query: String,
    category: String,
    onRecipeSelected: (RecipeDetail) -> Unit,
    favorites: List<Long>,
    onToggleFavorite: (Long) -> Unit,
    showOnlyFavorites: Boolean
) {
    val filteredRecipes = sampleRecipes.filter {
        val matchesSearch = it.title.contains(query, ignoreCase = true)
        val matchesFavorites = !showOnlyFavorites || favorites.contains(it.id)
        matchesSearch && matchesFavorites
    }

    if (filteredRecipes.isEmpty()) {
        Box(modifier = Modifier.fillMaxSize(), contentAlignment = Alignment.Center) {
            Text(
                if (showOnlyFavorites) "No favorite recipes yet" else "No recipes found",
                color = Color.Gray
            )
        }
    } else {
        LazyColumn(
            verticalArrangement = Arrangement.spacedBy(16.dp),
            contentPadding = PaddingValues(bottom = 16.dp)
        ) {
            items(filteredRecipes) { recipe ->
                RecipeCard(
                    recipe = recipe,
                    isFavorite = favorites.contains(recipe.id),
                    onToggleFavorite = { onToggleFavorite(recipe.id) },
                    onRecipeSelected = onRecipeSelected
                )
            }
        }
    }
}

@Composable
fun RecipeCard(
    recipe: RecipeDetail,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onRecipeSelected: (RecipeDetail) -> Unit
) {
    Card(
        modifier = Modifier
            .fillMaxWidth()
            .clickable { onRecipeSelected(recipe) },
        shape = RoundedCornerShape(24.dp),
        elevation = CardDefaults.cardElevation(2.dp)
    ) {
        Column {
            Box {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(200.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Text(recipe.title[0].toString(), style = MaterialTheme.typography.displayLarge)
                    }
                }
                IconButton(
                    onClick = { onToggleFavorite() },
                    modifier = Modifier
                        .align(Alignment.TopEnd)
                        .padding(8.dp)
                        .background(Color.White.copy(alpha = 0.7f), CircleShape)
                ) {
                    Icon(
                        if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                        contentDescription = "Favorite",
                        tint = if (isFavorite) Color.Red else Color.Black
                    )
                }
            }
            Column(modifier = Modifier.padding(16.dp)) {
                Text(
                    recipe.title,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(16.dp)
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Default.Info, contentDescription = null, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text("${recipe.readyInMinutes ?: 0} mins", style = MaterialTheme.typography.bodyMedium)
                    }
                    Text(
                        "${recipe.nutrition?.calories ?: 0} kcal",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.primary,
                        fontWeight = FontWeight.SemiBold
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun RecipeDetailScreen(
    recipe: RecipeDetail,
    isFavorite: Boolean,
    onToggleFavorite: () -> Unit,
    onBack: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxSize(), color = MaterialTheme.colorScheme.background) {
        Scaffold(
            topBar = {
                TopAppBar(
                    title = { },
                    navigationIcon = {
                        IconButton(onClick = onBack) {
                            Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back")
                        }
                    },
                    actions = {
                        IconButton(onClick = onToggleFavorite) {
                            Icon(
                                if (isFavorite) Icons.Default.Favorite else Icons.Default.FavoriteBorder,
                                contentDescription = "Favorite",
                                tint = if (isFavorite) Color.Red else Color.Unspecified
                            )
                        }
                    },
                    colors = TopAppBarDefaults.topAppBarColors(containerColor = Color.Transparent)
                )
            }
        ) { padding ->
            LazyColumn(
                modifier = Modifier.fillMaxSize()
            ) {
                item {
                    Surface(
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(300.dp),
                        color = MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Box(contentAlignment = Alignment.Center) {
                            Text(recipe.title, style = MaterialTheme.typography.headlineLarge)
                        }
                    }
                }
                item {
                    Column(modifier = Modifier.padding(24.dp)) {
                        Text(
                            recipe.title,
                            style = MaterialTheme.typography.headlineMedium,
                            fontWeight = FontWeight.ExtraBold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                            InfoBadge("Recipe")
                            InfoBadge("${recipe.readyInMinutes ?: 0} mins")
                            InfoBadge("${recipe.nutrition?.calories ?: 0} kcal")
                        }
                        
                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            "Ingredients",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        recipe.ingredients.forEach { ingredient ->
                            Row(
                                modifier = Modifier.padding(vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(6.dp)
                                        .background(MaterialTheme.colorScheme.primary, CircleShape)
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(ingredient.name, style = MaterialTheme.typography.bodyLarge)
                            }
                        }

                        Spacer(modifier = Modifier.height(24.dp))
                        Text(
                            "Instructions",
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold
                        )
                        Spacer(modifier = Modifier.height(8.dp))
                        recipe.steps.forEachIndexed { index, step ->
                            Row(modifier = Modifier.padding(vertical = 8.dp)) {
                                Text(
                                    "${index + 1}.",
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.primary
                                )
                                Spacer(modifier = Modifier.width(12.dp))
                                Text(step.description, style = MaterialTheme.typography.bodyLarge)
                            }
                        }
                        Spacer(modifier = Modifier.height(40.dp))
                    }
                }
            }
        }
    }
}

@Composable
fun InfoBadge(text: String) {
    Surface(
        color = MaterialTheme.colorScheme.surfaceVariant,
        shape = RoundedCornerShape(12.dp)
    ) {
        Text(
            text = text,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp),
            style = MaterialTheme.typography.labelLarge
        )
    }
}
