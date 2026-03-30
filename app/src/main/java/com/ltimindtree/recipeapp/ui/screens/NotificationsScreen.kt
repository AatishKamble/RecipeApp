package com.ltimindtree.recipeapp.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.ChatBubbleOutline
import androidx.compose.material.icons.filled.Notifications
import androidx.compose.material.icons.filled.RestaurantMenu
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.tooling.preview.Preview
import androidx.compose.ui.unit.dp
import androidx.navigation.NavController
import androidx.navigation.compose.rememberNavController
import com.ltimindtree.recipeapp.ui.theme.RecipeAppTheme

data class NotificationItem(
    val id: String,
    val title: String,
    val message: String,
    val time: String,
    val icon: ImageVector,
    val color: Color,
    val isRead: Boolean = false
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NotificationsScreen(navController: NavController) {
    val notifications = listOf(
        NotificationItem("1", "New Recipe for You", "Try the new Healthy Pasta recipe.", "2h ago", Icons.Default.RestaurantMenu, Color(0xFFE53935)),
        NotificationItem("2", "Meal Plan Reminder", "Time to prepare lunch!", "5h ago", Icons.Default.Notifications, Color(0xFFFFB300)),
        NotificationItem("3", "Comment Reply", "Someone replied to your review.", "1d ago", Icons.Default.ChatBubbleOutline, Color(0xFF43A047), true)
    )

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text("Notifications", fontWeight = FontWeight.Bold) },
                navigationIcon = {
                    IconButton(onClick = { navController.popBackStack() }) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, "Back")
                    }
                },
                actions = {
                    TextButton(onClick = { }) { Text("Mark all read") }
                }
            )
        }
    ) { padding ->
        LazyColumn(modifier = Modifier.padding(padding)) {
            items(notifications) { notification ->
                NotificationRow(notification)
                HorizontalDivider(modifier = Modifier.padding(horizontal = 16.dp), thickness = 0.5.dp, color = Color.LightGray)
            }
        }
    }
}

@Composable
fun NotificationRow(notification: NotificationItem) {
    ListItem(
        headlineContent = { Text(notification.title, fontWeight = if (notification.isRead) FontWeight.Normal else FontWeight.Bold) },
        supportingContent = { Text(notification.message) },
        overlineContent = { Text(notification.time, style = MaterialTheme.typography.labelSmall) },
        leadingContent = {
            Surface(
                shape = CircleShape,
                color = notification.color.copy(alpha = 0.1f),
                modifier = Modifier.size(48.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(notification.icon, null, tint = notification.color, modifier = Modifier.size(24.dp))
                }
            }
        },
        trailingContent = {
            if (!notification.isRead) {
                Box(modifier = Modifier.size(8.dp).background(MaterialTheme.colorScheme.primary, CircleShape))
            }
        },
        colors = ListItemDefaults.colors(containerColor = if (notification.isRead) Color.Transparent else MaterialTheme.colorScheme.primary.copy(alpha = 0.05f))
    )
}

@Preview(showBackground = true)
@Composable
fun NotificationsPreview() {
    RecipeAppTheme {
        NotificationsScreen(rememberNavController())
    }
}
