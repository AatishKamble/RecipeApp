package com.ltimindtree.recipeapp.data.repository

import android.net.Uri
import com.cloudinary.android.MediaManager
import com.cloudinary.android.callback.ErrorInfo
import com.cloudinary.android.callback.UploadCallback
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.ValueEventListener
import com.ltimindtree.recipeapp.domain.model.Comment
import com.ltimindtree.recipeapp.domain.model.Recipe
import com.ltimindtree.recipeapp.domain.model.RecipeSummary
import com.ltimindtree.recipeapp.domain.repository.RecipeRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.tasks.await
import javax.inject.Inject
import kotlin.coroutines.resume

class RecipeRepositoryImpl @Inject constructor(
    private val database: FirebaseDatabase
) : RecipeRepository {

    private val recipesRef = database.getReference("recipes")

    private fun mapSnapshotToRecipe(snapshot: DataSnapshot): Recipe? {
        return try {
            // Safely map fields to handle potential type mismatches (e.g., Long vs Int, or Long vs String for userId)
            Recipe(
                id = (snapshot.child("id").value as? Long)?.toInt() ?: 0,
                name = snapshot.child("name").value as? String ?: "",
                description = snapshot.child("description").value as? String ?: "",
                ingredients = snapshot.child("ingredients").children.mapNotNull { it.value as? String },
                instructions = snapshot.child("instructions").children.mapNotNull { it.value as? String },
                prepTimeMinutes = (snapshot.child("prepTimeMinutes").value as? Long)?.toInt() ?: 0,
                cookTimeMinutes = (snapshot.child("cookTimeMinutes").value as? Long)?.toInt() ?: 0,
                servings = (snapshot.child("servings").value as? Long)?.toInt() ?: 0,
                difficulty = snapshot.child("difficulty").value as? String ?: "",
                cuisine = snapshot.child("cuisine").value as? String ?: "",
                caloriesPerServing = (snapshot.child("caloriesPerServing").value as? Long)?.toInt() ?: 0,
                tags = snapshot.child("tags").children.mapNotNull { it.value as? String },
                userId = snapshot.child("userId").value?.toString() ?: "", // Handle both String and Long
                image = snapshot.child("image").value as? String ?: "",
                rating = (snapshot.child("rating").value as? Number)?.toDouble() ?: 0.0,
                reviewCount = (snapshot.child("reviewCount").value as? Long)?.toInt() ?: 0,
                mealType = snapshot.child("mealType").children.mapNotNull { it.value as? String },
                createdAt = (snapshot.child("createdAt").value as? Long) ?: System.currentTimeMillis()
            )
        } catch (e: Exception) {
            e.printStackTrace()
            null
        }
    }

    override fun getRealtimeRecipes(
        query: String?,
        cuisine: String?,
        diet: String?,
        maxTime: Int?
    ): Flow<List<RecipeSummary>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val recipes = snapshot.children.mapNotNull { child ->
                    val recipe = mapSnapshotToRecipe(child)
                    recipe?.let {
                        // Filtering logic
                        if (query != null && !it.name.contains(query, ignoreCase = true)) return@mapNotNull null
                        if (cuisine != null && !it.cuisine.contains(cuisine, ignoreCase = true) && !it.tags.any { tag -> tag.contains(cuisine, ignoreCase = true) }) return@mapNotNull null
                        if (maxTime != null && (it.prepTimeMinutes + it.cookTimeMinutes) > maxTime) return@mapNotNull null
                        if (diet != null && !it.tags.any { tag -> tag.contains(diet, ignoreCase = true) }) return@mapNotNull null
                        
                        RecipeSummary(
                            id = it.id,
                            name = it.name,
                            imageUrl = it.image,
                            rating = it.rating,
                            reviewCount = it.reviewCount,
                            prepTimeMinutes = it.prepTimeMinutes,
                            cookTimeMinutes = it.cookTimeMinutes,
                            difficulty = it.difficulty,
                            cuisine = it.cuisine,
                            caloriesPerServing = it.caloriesPerServing,
                            tags = it.tags
                        )
                    }
                }
                trySend(recipes)
            }

            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        recipesRef.addValueEventListener(listener)
        awaitClose { recipesRef.removeEventListener(listener) }
    }

    override fun getRecipeDetail(id: Int): Flow<Recipe?> = callbackFlow {
        val query = recipesRef.orderByChild("id").equalTo(id.toDouble())
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val recipe = snapshot.children.firstOrNull()?.let { mapSnapshotToRecipe(it) }
                trySend(recipe)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        query.addValueEventListener(listener)
        awaitClose { query.removeEventListener(listener) }
    }

    override fun getComments(recipeId: Int): Flow<List<Comment>> = callbackFlow {
        val ref = database.getReference("comments").child(recipeId.toString())
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val comments = snapshot.children.mapNotNull { child ->
                    try {
                        Comment(
                            id = child.key ?: "",
                            userId = child.child("userId").value?.toString() ?: "",
                            text = child.child("text").value as? String ?: "",
                            createdAt = (child.child("createdAt").value as? Long) ?: System.currentTimeMillis()
                        )
                    } catch (e: Exception) {
                        null
                    }
                }
                trySend(comments)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        ref.addValueEventListener(listener)
        awaitClose { ref.removeEventListener(listener) }
    }

    override suspend fun createRecipe(recipe: Recipe): Result<String> = try {
        val newRef = recipesRef.child(recipe.id.toString())
        newRef.setValue(recipe).await()
        Result.success(recipe.id.toString())
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun updateRecipe(recipe: Recipe): Result<Unit> = try {
        recipesRef.child(recipe.id.toString()).setValue(recipe).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun addComment(recipeId: Int, text: String): Result<Unit> = try {
        val ref = database.getReference("comments").child(recipeId.toString()).push()
        val comment = Comment(id = ref.key ?: "", text = text, userId = "currentUser")
        ref.setValue(comment).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun rateRecipe(recipeId: Int, rating: Int): Result<Unit> = try {
        val recipeRef = recipesRef.child(recipeId.toString())
        val snapshot = recipeRef.get().await()
        val recipe = mapSnapshotToRecipe(snapshot)
        recipe?.let {
            val newCount = it.reviewCount + 1
            val newAvg = ((it.rating * it.reviewCount) + rating) / newCount
            recipeRef.child("reviewCount").setValue(newCount).await()
            recipeRef.child("rating").setValue(newAvg).await()
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun uploadImage(uri: Uri): Result<String> = suspendCancellableCoroutine { continuation ->
        MediaManager.get().upload(uri)
            .callback(object : UploadCallback {
                override fun onStart(requestId: String?) {}
                override fun onProgress(requestId: String?, bytes: Long, totalBytes: Long) {}
                override fun onSuccess(requestId: String?, resultData: Map<*, *>?) {
                    val url = resultData?.get("secure_url") as? String
                    if (url != null) {
                        continuation.resume(Result.success(url))
                    } else {
                        continuation.resume(Result.failure(Exception("Cloudinary upload failed: no URL")))
                    }
                }
                override fun onError(requestId: String?, error: ErrorInfo?) {
                    continuation.resume(Result.failure(Exception(error?.description ?: "Unknown Cloudinary error")))
                }
                override fun onReschedule(requestId: String?, error: ErrorInfo?) {}
            })
            .dispatch()
    }
}
