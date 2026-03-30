package com.ltimindtree.recipeapp.ui

import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.unit.dp
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.ltimindtree.recipeapp.ui.screens.*

@Composable
fun RecipeVaultApp() {
    val navController = rememberNavController()
    val navBackStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = navBackStackEntry?.destination?.route

    // Define which routes should show the bottom bar
    val bottomBarRoutes = listOf("home", "search", "ingredients", "favorites", "profile")
    val showBottomBar = currentRoute in bottomBarRoutes

    Scaffold(
        bottomBar = {
            if (showBottomBar) {
                NavigationBar {
                    NavigationBarItem(
                        icon = { Icon(if (currentRoute == "home") Icons.Filled.Home else Icons.Outlined.Home, contentDescription = "Home") },
                        label = { Text("Home") },
                        selected = currentRoute == "home",
                        onClick = { 
                            navController.navigate("home") { 
                                popUpTo("home") { inclusive = true } 
                                launchSingleTop = true
                            } 
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(if (currentRoute == "search") Icons.Filled.Search else Icons.Outlined.Search, contentDescription = "Search") },
                        label = { Text("Search") },
                        selected = currentRoute == "search",
                        onClick = { 
                            navController.navigate("search") {
                                popUpTo("home")
                                launchSingleTop = true
                            }
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(if (currentRoute == "ingredients") Icons.Filled.Kitchen else Icons.Outlined.Kitchen, contentDescription = "Pantry") },
                        label = { Text("Pantry") },
                        selected = currentRoute == "ingredients",
                        onClick = { 
                            navController.navigate("ingredients") {
                                popUpTo("home")
                                launchSingleTop = true
                            }
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(if (currentRoute == "favorites") Icons.Filled.Favorite else Icons.Outlined.Favorite, contentDescription = "Favorites") },
                        label = { Text("Favorites") },
                        selected = currentRoute == "favorites",
                        onClick = { 
                            navController.navigate("favorites") {
                                popUpTo("home")
                                launchSingleTop = true
                            }
                        }
                    )
                    NavigationBarItem(
                        icon = { Icon(if (currentRoute == "profile") Icons.Filled.Person else Icons.Outlined.Person, contentDescription = "Profile") },
                        label = { Text("Profile") },
                        selected = currentRoute == "profile",
                        onClick = { 
                            navController.navigate("profile") {
                                popUpTo("home")
                                launchSingleTop = true
                            }
                        }
                    )
                }
            }
        }
    ) { padding ->
        NavHost(
            navController = navController,
            startDestination = "onboarding",
            modifier = Modifier.padding(if (showBottomBar) padding else PaddingValues(0.dp))
        ) {
            composable("onboarding") { 
                OnboardingScreen(onFinish = { 
                    navController.navigate("auth") {
                        popUpTo("onboarding") { inclusive = true }
                    }
                }) 
            }
            composable("auth") { 
                AuthScreen(onAuthSuccess = { 
                    navController.navigate("home") { 
                        popUpTo("auth") { inclusive = true } 
                    } 
                }) 
            }
            composable("home") { HomeScreen(navController) }
            composable("search") { SearchScreen(navController) }
            composable("add_recipe") { AddRecipeScreen(navController) }
            composable("recipe/{recipeId}", arguments = listOf(navArgument("recipeId") { type = NavType.StringType })) { backStackEntry ->
                val recipeId = backStackEntry.arguments?.getString("recipeId")
                RecipeDetailsScreen(navController, recipeId)
            }
            composable("cooking/{recipeId}", arguments = listOf(navArgument("recipeId") { type = NavType.StringType })) { backStackEntry ->
                val recipeId = backStackEntry.arguments?.getString("recipeId")
                CookingScreen(navController, recipeId)
            }
            composable("ingredients") { PantryScreen() }
            composable("favorites") { FavoritesScreen(navController) }
            composable("planner") { PlannerScreen(navController) }
            composable("profile") { ProfileScreen(navController) }
            composable("settings") { SettingsScreen(navController) }
            composable("notifications") { NotificationsScreen(navController) }
        }
    }
}
