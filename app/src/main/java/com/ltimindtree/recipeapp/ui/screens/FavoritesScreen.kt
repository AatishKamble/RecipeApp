package com.ltimindtree.recipeapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.grid.GridCells
import androidx.compose.foundation.lazy.grid.LazyVerticalGrid
import androidx.compose.foundation.lazy.grid.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Favorite
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import com.ltimindtree.recipeapp.ui.components.EmptyState
import com.ltimindtree.recipeapp.ui.components.LoadingState
import com.ltimindtree.recipeapp.ui.components.RecipeCard
import com.ltimindtree.recipeapp.viewmodels.FavoriteViewModel

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun FavoritesScreen(
    navController: NavController,
    viewModel: FavoriteViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()

    Scaffold(
        topBar = {
            TopAppBar(title = { Text("My Favorites", fontWeight = FontWeight.Bold) })
        }
    ) { padding ->
        Box(modifier = Modifier.padding(padding)) {
            if (uiState.isLoading) {
                LoadingState()
            } else if (uiState.favoriteRecipes.isEmpty()) {
                EmptyState(
                    message = "You haven't favorited any recipes yet.",
                    icon = Icons.Default.Favorite,
                    onAction = { navController.navigate("search") },
                    actionLabel = "Explore Recipes"
                )
            } else {
                LazyVerticalGrid(
                    columns = GridCells.Fixed(2),
                    contentPadding = PaddingValues(16.dp),
                    horizontalArrangement = Arrangement.spacedBy(16.dp),
                    verticalArrangement = Arrangement.spacedBy(16.dp),
                    modifier = Modifier.fillMaxSize()
                ) {
                    items(uiState.favoriteRecipes) { recipe ->
                        RecipeCard(
                            title = recipe.name,
                            imageUrl = recipe.imageUrl,
                            time = "${recipe.prepTimeMinutes + recipe.cookTimeMinutes}m",
                            rating = recipe.rating,
                            isFavorite = true,
                            onFavoriteClick = { viewModel.toggleFavorite(recipe) },
                            onClick = { navController.navigate("recipe/${recipe.id}") }
                        )
                    }
                }
            }
        }
    }
}
