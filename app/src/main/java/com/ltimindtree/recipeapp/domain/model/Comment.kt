package com.ltimindtree.recipeapp.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class Comment(
    val id: String = "",
    val userId: String = "",
    val text: String = "",
    val createdAt: Long = System.currentTimeMillis()
)
