package com.ltimindtree.recipeapp.ui.screens

import androidx.compose.animation.*
import androidx.compose.animation.core.*
import androidx.compose.foundation.*
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.lazy.rememberLazyListState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardActions
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material.icons.outlined.*
import androidx.compose.material.icons.rounded.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.navigation.NavController
import coil.compose.AsyncImage
import com.ltimindtree.recipeapp.domain.model.RecipeSummary
import com.ltimindtree.recipeapp.ui.components.*
import com.ltimindtree.recipeapp.viewmodels.HomeViewModel
import java.util.Calendar

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeScreen(
    navController: NavController,
    viewModel: HomeViewModel = hiltViewModel()
) {
    val uiState by viewModel.uiState.collectAsState()
    val scrollState = rememberLazyListState()
    
    val greeting = remember {
        val hour = Calendar.getInstance().get(Calendar.HOUR_OF_DAY)
        when (hour) {
            in 0..11 -> "Good Morning"
            in 12..16 -> "Good Afternoon"
            else -> "Good Evening"
        }
    }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(
                onClick = { navController.navigate("add_recipe") },
                containerColor = MaterialTheme.colorScheme.primary,
                contentColor = MaterialTheme.colorScheme.onPrimary,
                shape = CircleShape,
                modifier = Modifier.padding(bottom = 16.dp)
            ) {
                Icon(Icons.Default.Add, "Add Recipe")
            }
        },
        containerColor = MaterialTheme.colorScheme.background,
        topBar = {
            HomeTopBar(
                onProfileClick = { navController.navigate("profile") },
                onNotificationsClick = { navController.navigate("notifications") }
            )
        }
    ) { padding ->
        LazyColumn(
            state = scrollState,
            modifier = Modifier
                .fillMaxSize()
                .padding(padding),
            contentPadding = PaddingValues(bottom = 100.dp)
        ) {
            // 1. Personalized Greeting
            item {
                GreetingHeader(greeting = greeting) 
            }

            // 2. Interactive Search
            item {
                Box(modifier = Modifier.padding(horizontal = SpacingNormal, vertical = 8.dp)) {
                    ModernSearchBar(
                        query = uiState.searchQuery,
                        onQueryChange = { viewModel.onSearchQueryChange(it) },
                        onSearchAction = { navController.navigate("search") }
                    )
                }
            }

            // 3. Category Pills
            item {
                CategoryPills(
                    selectedCategory = uiState.selectedPersona,
                    onCategoryClick = { viewModel.onPersonaSelected(it) }
                )
            }

            // 4. Featured Hero Section
            item {
                SectionHeader(title = "Featured Recipes", onSeeAllClick = {})
                FeaturedCarousel(
                    featuredRecipes = uiState.trendingRecipes.take(3),
                    onRecipeClick = { id -> navController.navigate("recipe/$id") }
                )
            }

            // 5. Smart Recommendations
            item {
                SectionHeader(
                    title = "Picked For You", 
                    onSeeAllClick = { navController.navigate("search") }
                )
            }
            
            item {
                AnimatedContent(
                    targetState = uiState.isLoading,
                    label = "content_transition"
                ) { loading ->
                    if (loading) {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = SpacingNormal),
                            horizontalArrangement = Arrangement.spacedBy(SpacingNormal)
                        ) {
                            items(3) { RecipeCardShimmer() }
                        }
                    } else if (uiState.filteredRecipes.isEmpty()) {
                        EmptyStatePlaceholder()
                    } else {
                        LazyRow(
                            contentPadding = PaddingValues(horizontal = SpacingNormal),
                            horizontalArrangement = Arrangement.spacedBy(SpacingNormal)
                        ) {
                            items(uiState.filteredRecipes, key = { it.id }) { recipe ->
                                ModernRecipeCard(recipe) {
                                    navController.navigate("recipe/${recipe.id}")
                                }
                            }
                        }
                    }
                }
            }

            // 6. Quick Tools
            item {
                QuickToolsSection(
                    onScanClick = { navController.navigate("ingredients") },
                    onPlannerClick = { navController.navigate("planner") }
                )
            }

            // 7. Trending List
            item {
                SectionHeader(
                    title = "Trending Now", 
                    onSeeAllClick = { navController.navigate("search") }
                )
            }
            
            items(uiState.trendingRecipes.take(5)) { recipe ->
                TrendingListItem(recipe) {
                    navController.navigate("recipe/${recipe.id}")
                }
            }
        }
    }
}

@Composable
fun GreetingHeader(greeting: String) {
    Column(modifier = Modifier.padding(horizontal = SpacingNormal, vertical = 20.dp)) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                text = greeting,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.secondary,
                fontWeight = FontWeight.Medium
            )
            Spacer(modifier = Modifier.width(8.dp))
            Icon(
                imageVector = Icons.Rounded.WavingHand,
                contentDescription = null,
                tint = Color(0xFFFBC02D),
                modifier = Modifier.size(20.dp)
            )
        }
        Text(
            text = "What would you like to cook today?",
            style = MaterialTheme.typography.headlineMedium.copy(
                fontWeight = FontWeight.ExtraBold,
                letterSpacing = (-0.5).sp,
                lineHeight = 32.sp
            ),
            color = MaterialTheme.colorScheme.onSurface,
            modifier = Modifier.padding(top = 4.dp)
        )
    }
}

@Composable
fun FeaturedCarousel(featuredRecipes: List<RecipeSummary>, onRecipeClick: (Int) -> Unit) {
    if (featuredRecipes.isEmpty()) return
    
    LazyRow(
        contentPadding = PaddingValues(horizontal = SpacingNormal),
        horizontalArrangement = Arrangement.spacedBy(SpacingNormal)
    ) {
        items(featuredRecipes) { recipe ->
            Card(
                modifier = Modifier
                    .width(320.dp)
                    .height(200.dp)
                    .clickable { onRecipeClick(recipe.id) }
                    .shadow(8.dp, RoundedCornerShape(CornerLarge)),
                shape = RoundedCornerShape(CornerLarge),
                elevation = CardDefaults.cardElevation(defaultElevation = 0.dp)
            ) {
                Box {
                    AsyncImage(
                        model = recipe.imageUrl,
                        contentDescription = null,
                        modifier = Modifier.fillMaxSize(),
                        contentScale = ContentScale.Crop
                    )
                    Box(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(
                                Brush.verticalGradient(
                                    colors = listOf(Color.Transparent, Color.Black.copy(alpha = 0.8f)),
                                    startY = 200f
                                )
                            )
                    )
                    
                    Surface(
                        modifier = Modifier.padding(16.dp).align(Alignment.TopStart),
                        shape = RoundedCornerShape(8.dp),
                        color = MaterialTheme.colorScheme.secondary.copy(alpha = 0.9f)
                    ) {
                        Text(
                            text = "Featured",
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }

                    Column(
                        modifier = Modifier
                            .align(Alignment.BottomStart)
                            .padding(16.dp)
                    ) {
                        Text(
                            text = recipe.name,
                            style = MaterialTheme.typography.headlineSmall,
                            color = Color.White,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Rounded.Timer, null, modifier = Modifier.size(14.dp), tint = Color.White.copy(alpha = 0.7f))
                            Spacer(modifier = Modifier.width(4.dp))
                            val info = buildString {
                                append("${recipe.prepTimeMinutes + recipe.cookTimeMinutes} mins")
                                recipe.tags.firstOrNull()?.let { append(" • $it") }
                            }
                            Text(
                                text = info,
                                style = MaterialTheme.typography.labelMedium,
                                color = Color.White.copy(alpha = 0.7f)
                            )
                        }
                    }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CategoryPills(selectedCategory: String, onCategoryClick: (String) -> Unit) {
    val categories = listOf(
        "For You" to Icons.Rounded.AutoAwesome,
        "Breakfast" to Icons.Rounded.Egg,
        "Lunch" to Icons.Rounded.Restaurant,
        "Dinner" to Icons.Rounded.DinnerDining,
        "Desserts" to Icons.Rounded.Cake,
        "Vegan" to Icons.Rounded.Eco
    )
    
    LazyRow(
        contentPadding = PaddingValues(horizontal = SpacingNormal, vertical = 12.dp),
        horizontalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        items(categories) { (name, icon) ->
            val isSelected = name == selectedCategory
            Surface(
                onClick = { onCategoryClick(name) },
                shape = RoundedCornerShape(CornerLarge),
                color = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                border = if (!isSelected) BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.3f)) else null,
                tonalElevation = if (isSelected) 4.dp else 0.dp
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 16.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        icon, 
                        null, 
                        modifier = Modifier.size(18.dp),
                        tint = if (isSelected) Color.White else MaterialTheme.colorScheme.primary
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(
                        text = name,
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        }
    }
}

@Composable
fun QuickToolsSection(onScanClick: () -> Unit, onPlannerClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(SpacingNormal),
        horizontalArrangement = Arrangement.spacedBy(SpacingNormal)
    ) {
        QuickToolCard(
            modifier = Modifier.weight(1f),
            title = "Pantry Scan",
            subtitle = "Cook with what you have",
            icon = Icons.Rounded.Kitchen,
            containerColor = MaterialTheme.colorScheme.primaryContainer,
            iconColor = MaterialTheme.colorScheme.primary,
            onClick = onScanClick
        )
        QuickToolCard(
            modifier = Modifier.weight(1f),
            title = "Meal Planner",
            subtitle = "Schedule your week",
            icon = Icons.Rounded.CalendarMonth,
            containerColor = MaterialTheme.colorScheme.secondaryContainer,
            iconColor = MaterialTheme.colorScheme.secondary,
            onClick = onPlannerClick
        )
    }
}

@Composable
fun QuickToolCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    containerColor: Color,
    iconColor: Color,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier.height(110.dp),
        shape = RoundedCornerShape(CornerLarge),
        color = containerColor,
        onClick = onClick
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Surface(
                shape = CircleShape,
                color = Color.White.copy(alpha = 0.5f),
                modifier = Modifier.size(36.dp)
            ) {
                Box(contentAlignment = Alignment.Center) {
                    Icon(
                        imageVector = icon, 
                        contentDescription = null, 
                        tint = iconColor,
                        modifier = Modifier.size(20.dp)
                    )
                }
            }
            Column {
                Text(
                    text = title, 
                    style = MaterialTheme.typography.titleSmall, 
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = subtitle, 
                    style = MaterialTheme.typography.labelSmall, 
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun ModernSearchBar(query: String, onQueryChange: (String) -> Unit, onSearchAction: () -> Unit) {
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(CornerMedium),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.2f)),
        shadowElevation = 2.dp
    ) {
        TextField(
            value = query,
            onValueChange = onQueryChange,
            modifier = Modifier.fillMaxWidth(),
            placeholder = { Text("Search 10,000+ recipes...", style = MaterialTheme.typography.bodyMedium) },
            leadingIcon = { Icon(Icons.Rounded.Search, null, tint = MaterialTheme.colorScheme.primary) },
            trailingIcon = {
                IconButton(onClick = { /* Open Filters */ }) {
                    Icon(Icons.Rounded.Tune, null, tint = MaterialTheme.colorScheme.primary)
                }
            },
            singleLine = true,
            keyboardOptions = KeyboardOptions(imeAction = ImeAction.Search),
            keyboardActions = KeyboardActions(onSearch = { onSearchAction() }),
            colors = TextFieldDefaults.colors(
                focusedContainerColor = Color.Transparent,
                unfocusedContainerColor = Color.Transparent,
                disabledContainerColor = Color.Transparent,
                focusedIndicatorColor = Color.Transparent,
                unfocusedIndicatorColor = Color.Transparent,
            )
        )
    }
}

@Composable
fun ModernRecipeCard(recipe: RecipeSummary, onClick: () -> Unit) {
    Card(
        modifier = Modifier
            .width(190.dp)
            .clickable { onClick() }
            .padding(bottom = 8.dp),
        shape = RoundedCornerShape(CornerLarge),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        elevation = CardDefaults.cardElevation(defaultElevation = 4.dp)
    ) {
        Column {
            Box(modifier = Modifier.height(140.dp)) {
                AsyncImage(
                    model = recipe.imageUrl,
                    contentDescription = null,
                    modifier = Modifier.fillMaxSize(),
                    contentScale = ContentScale.Crop
                )
                
                Surface(
                    modifier = Modifier.padding(10.dp).align(Alignment.TopEnd),
                    shape = RoundedCornerShape(6.dp),
                    color = Color.White.copy(alpha = 0.9f)
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(Icons.Rounded.Star, null, modifier = Modifier.size(12.dp), tint = Color(0xFFFFA000))
                        Text(
                            text = " ${recipe.rating}", 
                            color = Color.Black, 
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold
                        )
                    }
                }
            }
            Column(modifier = Modifier.padding(12.dp)) {
                Text(
                    text = recipe.name,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Rounded.Timer, null, modifier = Modifier.size(14.dp), tint = MaterialTheme.colorScheme.secondary)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "${recipe.prepTimeMinutes + recipe.cookTimeMinutes}m", 
                            style = MaterialTheme.typography.labelSmall, 
                            color = MaterialTheme.colorScheme.secondary,
                            fontWeight = FontWeight.Medium
                        )
                    }
                    recipe.tags.firstOrNull()?.let {
                        Text(
                            text = it,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
fun TrendingListItem(recipe: RecipeSummary, onClick: () -> Unit) {
    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = SpacingNormal, vertical = 8.dp)
            .clickable { onClick() }
            .shadow(2.dp, RoundedCornerShape(CornerMedium)),
        shape = RoundedCornerShape(CornerMedium),
        color = MaterialTheme.colorScheme.surface
    ) {
        Row(
            modifier = Modifier.padding(12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AsyncImage(
                model = recipe.imageUrl,
                contentDescription = null,
                modifier = Modifier
                    .size(70.dp)
                    .clip(RoundedCornerShape(CornerSmall)),
                contentScale = ContentScale.Crop
            )
            Spacer(modifier = Modifier.width(16.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = recipe.name, 
                    style = MaterialTheme.typography.titleMedium, 
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(verticalAlignment = Alignment.CenterVertically) {
                    val tag = recipe.tags.firstOrNull()
                    if (tag != null) {
                        Surface(
                            color = MaterialTheme.colorScheme.primaryContainer,
                            shape = RoundedCornerShape(4.dp)
                        ) {
                            Text(
                                text = tag,
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.primary,
                                fontWeight = FontWeight.Bold
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                    }
                    Text(
                        text = "${recipe.prepTimeMinutes + recipe.cookTimeMinutes} min • ⭐ ${recipe.rating}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }
            Icon(
                imageVector = Icons.Rounded.ArrowForwardIos, 
                contentDescription = null, 
                tint = MaterialTheme.colorScheme.outline, 
                modifier = Modifier.size(16.dp)
            )
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun HomeTopBar(onProfileClick: () -> Unit, onNotificationsClick: () -> Unit) {
    CenterAlignedTopAppBar(
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    Icons.Rounded.RestaurantMenu, 
                    null, 
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "RecipeVault",
                    style = MaterialTheme.typography.titleLarge.copy(
                        fontWeight = FontWeight.ExtraBold,
                        letterSpacing = (-0.5).sp
                    ),
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        },
        navigationIcon = {
            IconButton(
                onClick = onProfileClick,
                modifier = Modifier.padding(start = 8.dp)
            ) {
                AsyncImage(
                    model = "https://images.unsplash.com/photo-1438761681033-6461ffad8d80",
                    contentDescription = "Profile",
                    modifier = Modifier.size(36.dp).clip(CircleShape).border(2.dp, MaterialTheme.colorScheme.primary, CircleShape),
                    contentScale = ContentScale.Crop
                )
            }
        },
        actions = {
            IconButton(onClick = onNotificationsClick, modifier = Modifier.padding(end = 8.dp)) {
                BadgedBox(badge = { Badge { Text("2") } }) {
                    Icon(
                        Icons.Rounded.NotificationsNone, 
                        null,
                        tint = MaterialTheme.colorScheme.onSurface
                    )
                }
            }
        },
        colors = TopAppBarDefaults.centerAlignedTopAppBarColors(
            containerColor = MaterialTheme.colorScheme.background
        )
    )
}

@Composable
fun EmptyStatePlaceholder() {
    Column(
        modifier = Modifier.fillMaxWidth().padding(40.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Icon(
            imageVector = Icons.Rounded.SearchOff, 
            contentDescription = null, 
            modifier = Modifier.size(64.dp), 
            tint = MaterialTheme.colorScheme.outline.copy(alpha = 0.5f)
        )
        Spacer(modifier = Modifier.height(16.dp))
        Text(
            text = "No recipes found", 
            style = MaterialTheme.typography.titleMedium, 
            fontWeight = FontWeight.Bold,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Text(
            text = "Try searching for something else", 
            style = MaterialTheme.typography.bodySmall, 
            color = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.7f)
        )
    }
}
