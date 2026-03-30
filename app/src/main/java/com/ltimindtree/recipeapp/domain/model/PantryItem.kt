package com.ltimindtree.recipeapp.domain.model

data class PantryItem(
    val id: String = "",
    val name: String = "",
    val amount: Double = 0.0,
    val unit: String = "",
    val expiryDate: Long? = null
)
