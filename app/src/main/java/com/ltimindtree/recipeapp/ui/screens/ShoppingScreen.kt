package com.ltimindtree.recipeapp.ui.screens

import androidx.compose.animation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.ltimindtree.recipeapp.domain.model.ShoppingItem
import java.util.UUID

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShoppingScreen() {
    var items by remember { mutableStateOf(listOf(
        ShoppingItem("1", "Spaghetti", 200.0, "g", false),
        ShoppingItem("2", "Eggs", 2.0, "pcs", true),
        ShoppingItem("3", "Cheese", 50.0, "g", false),
        ShoppingItem("4", "Tomato Sauce", 1.0, "jar", false)
    )) }

    var showAddDialog by remember { mutableStateOf(false) }

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Shopping List", fontWeight = FontWeight.Bold) },
                actions = {
                    IconButton(onClick = { items = items.filter { !it.isChecked } }) {
                        Icon(Icons.Outlined.Delete, contentDescription = "Clear Checked")
                    }
                }
            )
        },
        floatingActionButton = {
            Column(horizontalAlignment = Alignment.End) {
                SmallFloatingActionButton(
                    onClick = { showAddDialog = true },
                    containerColor = MaterialTheme.colorScheme.secondaryContainer,
                    contentColor = MaterialTheme.colorScheme.onSecondaryContainer
                ) {
                    Icon(Icons.Default.Add, contentDescription = "Add Item")
                }
                Spacer(modifier = Modifier.height(16.dp))
                ExtendedFloatingActionButton(
                    onClick = { 
                        // Implementation for moving to pantry
                        items = items.filter { !it.isChecked }
                    },
                    icon = { Icon(Icons.Default.Inventory, contentDescription = null) },
                    text = { Text("Move to Pantry") }
                )
            }
        }
    ) { padding ->
        if (items.isEmpty()) {
            Box(modifier = Modifier.fillMaxSize().padding(padding), contentAlignment = Alignment.Center) {
                Text("Your shopping list is empty", style = MaterialTheme.typography.bodyLarge, color = MaterialTheme.colorScheme.outline)
            }
        } else {
            LazyColumn(
                modifier = Modifier.fillMaxSize().padding(padding),
                contentPadding = PaddingValues(bottom = 80.dp)
            ) {
                items(items, key = { it.id }) { item ->
                    ShoppingListItem(
                        item = item,
                        onCheckedChange = { checked ->
                            items = items.map { if (it.id == item.id) it.copy(isChecked = checked) else it }
                        },
                        onDelete = {
                            items = items.filter { it.id != item.id }
                        }
                    )
                }
            }
        }
    }

    if (showAddDialog) {
        AddItemDialog(
            onDismiss = { showAddDialog = false },
            onConfirm = { name, amount, unit ->
                val newItem = ShoppingItem(
                    id = UUID.randomUUID().toString(),
                    name = name,
                    amount = amount.toDoubleOrNull() ?: 0.0,
                    unit = unit
                )
                items = items + newItem
                showAddDialog = false
            }
        )
    }
}

@Composable
fun ShoppingListItem(
    item: ShoppingItem,
    onCheckedChange: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    ListItem(
        headlineContent = { 
            Text(
                text = item.name,
                style = MaterialTheme.typography.bodyLarge.copy(
                    fontWeight = if (item.isChecked) FontWeight.Normal else FontWeight.Medium
                )
            ) 
        },
        supportingContent = { Text("${item.amount} ${item.unit}") },
        leadingContent = {
            Checkbox(
                checked = item.isChecked,
                onCheckedChange = onCheckedChange
            )
        },
        trailingContent = {
            IconButton(onClick = onDelete) {
                Icon(Icons.Default.Close, contentDescription = "Remove", tint = MaterialTheme.colorScheme.error)
            }
        }
    )
}

@Composable
fun AddItemDialog(onDismiss: () -> Unit, onConfirm: (String, String, String) -> Unit) {
    var name by remember { mutableStateOf("") }
    var amount by remember { mutableStateOf("") }
    var unit by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Shopping Item") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text("Item Name") })
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = amount, 
                        onValueChange = { amount = it }, 
                        label = { Text("Amount") },
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = unit, 
                        onValueChange = { unit = it }, 
                        label = { Text("Unit") },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        },
        confirmButton = {
            Button(onClick = { onConfirm(name, amount, unit) }, enabled = name.isNotBlank()) {
                Text("Add")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}
