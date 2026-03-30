package com.ltimindtree.recipeapp.domain.model

import kotlinx.serialization.Serializable

@Serializable
data class User(
    val id: String = "",
    val displayName: String = "",
    val photoUrl: String? = null,
    val bio: String = "",
    val following: List<String> = emptyList()
)
