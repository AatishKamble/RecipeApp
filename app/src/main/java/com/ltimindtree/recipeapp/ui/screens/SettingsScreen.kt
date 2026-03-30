package com.ltimindtree.recipeapp.ui.screens

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.Add
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ltimindtree.recipeapp.ui.theme.RecipeAppTheme

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SettingsScreen(navController: NavController) {
    var isDarkTheme by remember { mutableStateOf(false) }
    var notificationsEnabled by remember { mutableStateOf(true) }
    var selectedUnit by remember { mutableStateOf("Metric (g, ml)") }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Settings", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                }
            )
        }
    ) { padding ->
        LazyColumn(
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(16.dp)
        ) {
            item {
                SettingsSectionHeader("Dietary Preferences")
                DietaryChips()
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                SettingsSectionHeader("Disliked Ingredients")
                DislikedIngredientsInput()
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                SettingsSectionHeader("App Preferences")
                
                ListItem(
                    headlineContent = { Text("Dark Theme") },
                    supportingContent = { Text("Adjust the app's appearance") },
                    trailingContent = {
                        Switch(checked = isDarkTheme, onCheckedChange = { isDarkTheme = it })
                    }
                )

                ListItem(
                    headlineContent = { Text("Notifications") },
                    supportingContent = { Text("Reminders and new recipes") },
                    trailingContent = {
                        Switch(checked = notificationsEnabled, onCheckedChange = { notificationsEnabled = it })
                    }
                )

                ListItem(
                    headlineContent = { Text("Default Units") },
                    supportingContent = { Text(selectedUnit) },
                    modifier = Modifier.fillMaxWidth()
                )
                
                Spacer(modifier = Modifier.height(24.dp))
            }

            item {
                SettingsSectionHeader("Account & Data")
                ListItem(headlineContent = { Text("Export Data") }, trailingContent = { Icon(Icons.Default.Add, null) })
                ListItem(headlineContent = { Text("Privacy Policy") })
                ListItem(headlineContent = { Text("Language") }, supportingContent = { Text("English") })
            }
        }
    }
}

@Composable
fun SettingsSectionHeader(title: String) {
    Text(
        text = title,
        style = MaterialTheme.typography.titleMedium,
        color = MaterialTheme.colorScheme.primary,
        fontWeight = FontWeight.Bold,
        modifier = Modifier.padding(vertical = 8.dp)
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DietaryChips() {
    val diets = listOf("Vegetarian", "Vegan", "Gluten-Free", "Keto", "Dairy-Free", "Nut-Free")
    FlowRow(
        modifier = Modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        diets.forEach { diet ->
            var selected by remember { mutableStateOf(diet == "Vegetarian") }
            FilterChip(
                selected = selected,
                onClick = { selected = !selected },
                label = { Text(diet) },
                shape = RoundedCornerShape(12.dp)
            )
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun DislikedIngredientsInput() {
    var text by remember { mutableStateOf("") }
    val tags = remember { mutableStateListOf("Mushrooms", "Onions") }

    Column {
        FlowRow(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            tags.forEach { tag ->
                InputChip(
                    selected = true,
                    onClick = { tags.remove(tag) },
                    label = { Text(tag) },
                    trailingIcon = { Icon(Icons.Default.Add, null, modifier = Modifier.size(14.dp)) } // Using Add as placeholder for Close
                )
            }
        }
        
        OutlinedTextField(
            value = text,
            onValueChange = { text = it },
            placeholder = { Text("Add ingredient to avoid...") },
            modifier = Modifier.fillMaxWidth().padding(vertical = 8.dp),
            shape = RoundedCornerShape(12.dp),
            trailingIcon = {
                IconButton(onClick = { if (text.isNotBlank()) { tags.add(text); text = "" } }) {
                    Icon(Icons.Default.Add, null)
                }
            }
        )
    }
}

@Preview(showBackground = true)
@Composable
fun SettingsPreview() {
    RecipeAppTheme {
        SettingsScreen(rememberNavController())
    }
}
