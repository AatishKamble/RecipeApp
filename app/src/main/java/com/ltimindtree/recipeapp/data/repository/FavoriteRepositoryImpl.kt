package com.ltimindtree.recipeapp.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.ltimindtree.recipeapp.domain.model.RecipeSummary
import com.ltimindtree.recipeapp.domain.repository.FavoriteRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class FavoriteRepositoryImpl @Inject constructor(
    private val database: FirebaseDatabase,
    private val auth: FirebaseAuth
) : FavoriteRepository {

    private fun getUserId() = auth.currentUser?.uid ?: "anonymous"
    private fun getFavoritesRef() = database.getReference("users").child(getUserId()).child("favorites")

    override fun getFavoriteRecipes(): Flow<List<RecipeSummary>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val recipes = snapshot.children.mapNotNull { it.getValue(RecipeSummary::class.java) }
                trySend(recipes)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        getFavoritesRef().addValueEventListener(listener)
        awaitClose { getFavoritesRef().removeEventListener(listener) }
    }

    override fun isFavorite(recipeId: Int): Flow<Boolean> = callbackFlow {
        val ref = getFavoritesRef().child(recipeId.toString())
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                trySend(snapshot.exists())
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    override suspend fun toggleFavorite(recipe: RecipeSummary): Result<Unit> = try {
        val ref = getFavoritesRef().child(recipe.id.toString())
        val snapshot = ref.get().await()
        if (snapshot.exists()) {
            ref.removeValue().await()
        } else {
            ref.setValue(recipe).await()
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
