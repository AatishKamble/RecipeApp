package com.ltimindtree.recipeapp.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.ltimindtree.recipeapp.domain.model.PantryItem
import com.ltimindtree.recipeapp.domain.repository.PantryRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class PantryRepositoryImpl @Inject constructor(
    private val database: FirebaseDatabase,
    private val auth: FirebaseAuth
) : PantryRepository {

    private fun getUserId() = auth.currentUser?.uid ?: "anonymous"
    private fun getPantryRef() = database.getReference("users").child(getUserId()).child("pantry")
    private fun getShoppingRef() = database.getReference("users").child(getUserId()).child("shoppingList")

    override fun getPantryItems(): Flow<List<PantryItem>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val items = snapshot.children.mapNotNull { it.getValue(PantryItem::class.java)?.copy(id = it.key ?: "") }
                trySend(items)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        getPantryRef().addValueEventListener(listener)
        awaitClose { getPantryRef().removeEventListener(listener) }
    }

    override fun getShoppingList(): Flow<List<PantryItem>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val items = snapshot.children.mapNotNull { it.getValue(PantryItem::class.java)?.copy(id = it.key ?: "") }
                trySend(items)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        getShoppingRef().addValueEventListener(listener)
        awaitClose { getShoppingRef().removeEventListener(listener) }
    }

    override suspend fun addPantryItem(item: PantryItem): Result<Unit> = try {
        val ref = getPantryRef().push()
        ref.setValue(item.copy(id = ref.key ?: "")).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun updatePantryItem(item: PantryItem): Result<Unit> = try {
        getPantryRef().child(item.id).setValue(item).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun deletePantryItem(id: String): Result<Unit> = try {
        getPantryRef().child(id).removeValue().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun toggleShoppingItem(id: String, isStock: Boolean): Result<Unit> = try {
        val sourceRef = if (isStock) getPantryRef().child(id) else getShoppingRef().child(id)
        val targetRef = if (isStock) getShoppingRef() else getPantryRef()
        
        val snapshot = sourceRef.get().await()
        val item = snapshot.getValue(PantryItem::class.java)
        
        if (item != null) {
            val newRef = targetRef.push()
            newRef.setValue(item.copy(id = newRef.key ?: "")).await()
            sourceRef.removeValue().await()
        }
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
