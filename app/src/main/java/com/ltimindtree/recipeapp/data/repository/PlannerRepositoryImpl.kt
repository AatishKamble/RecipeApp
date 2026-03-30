package com.ltimindtree.recipeapp.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.ltimindtree.recipeapp.domain.model.MealPlan
import com.ltimindtree.recipeapp.domain.repository.PlannerRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class PlannerRepositoryImpl @Inject constructor(
    private val database: FirebaseDatabase,
    private val auth: FirebaseAuth
) : PlannerRepository {

    private fun getUserId() = auth.currentUser?.uid ?: "anonymous"
    private fun getPlannerRef() = database.getReference("users").child(getUserId()).child("mealPlans")

    override fun getMealPlans(): Flow<List<MealPlan>> = callbackFlow {
        val listener = object : ValueEventListener {
            override fun onDataChange(snapshot: DataSnapshot) {
                val plans = snapshot.children.mapNotNull { it.getValue(MealPlan::class.java)?.copy(id = it.key ?: "") }
                trySend(plans)
            }
            override fun onCancelled(error: DatabaseError) {
                close(error.toException())
            }
        }
        getPlannerRef().addValueEventListener(listener)
        awaitClose { getPlannerRef().removeEventListener(listener) }
    }

    override suspend fun addToPlan(mealPlan: MealPlan): Result<Unit> = try {
        val ref = getPlannerRef().push()
        ref.setValue(mealPlan.copy(id = ref.key ?: "")).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun removeFromPlan(id: String): Result<Unit> = try {
        getPlannerRef().child(id).removeValue().await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
