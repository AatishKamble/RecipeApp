package com.ltimindtree.recipeapp.ui.components

import androidx.compose.animation.core.*
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.runtime.Composable
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.unit.dp

@Composable
fun ShimmerItem(
    modifier: Modifier = Modifier
) {
    val shimmerColors = listOf(
        Color.LightGray.copy(alpha = 0.6f),
        Color.LightGray.copy(alpha = 0.2f),
        Color.LightGray.copy(alpha = 0.6f),
    )

    val transition = rememberInfiniteTransition(label = "shimmer")
    val translateAnim = transition.animateFloat(
        initialValue = 0f,
        targetValue = 1000f,
        animationSpec = infiniteRepeatable(
            animation = tween(durationMillis = 1000, easing = FastOutSlowInEasing),
            repeatMode = RepeatMode.Restart
        ),
        label = "shimmer"
    )

    val brush = Brush.linearGradient(
        colors = shimmerColors,
        start = Offset.Zero,
        end = Offset(x = translateAnim.value, y = translateAnim.value)
    )

    Box(
        modifier = modifier
            .background(brush, shape = RoundedCornerShape(16.dp))
    )
}

@Composable
fun RecipeCardShimmer() {
    Column(modifier = Modifier.width(200.dp).padding(8.dp)) {
        ShimmerItem(modifier = Modifier.fillMaxWidth().height(120.dp))
        Spacer(modifier = Modifier.height(8.dp))
        ShimmerItem(modifier = Modifier.fillMaxWidth(0.7f).height(20.dp))
        Spacer(modifier = Modifier.height(4.dp))
        ShimmerItem(modifier = Modifier.fillMaxWidth(0.4f).height(16.dp))
    }
}
