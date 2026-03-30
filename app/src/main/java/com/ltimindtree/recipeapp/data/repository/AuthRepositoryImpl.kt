package com.ltimindtree.recipeapp.data.repository

import com.google.firebase.auth.FirebaseAuth
import com.google.firebase.auth.UserProfileChangeRequest
import com.google.firebase.database.DataSnapshot
import com.google.firebase.database.DatabaseError
import com.google.firebase.database.FirebaseDatabase
import com.google.firebase.database.ValueEventListener
import com.ltimindtree.recipeapp.domain.model.User
import com.ltimindtree.recipeapp.domain.repository.AuthRepository
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.tasks.await
import javax.inject.Inject

class AuthRepositoryImpl @Inject constructor(
    private val auth: FirebaseAuth,
    private val db: FirebaseDatabase
) : AuthRepository {

    override val currentUser: Flow<User?> = callbackFlow {
        val authListener = FirebaseAuth.AuthStateListener { firebaseAuth ->
            val firebaseUser = firebaseAuth.currentUser
            if (firebaseUser == null) {
                trySend(null)
            } else {
                val userRef = db.getReference("users").child(firebaseUser.uid)
                val dbListener = object : ValueEventListener {
                    override fun onDataChange(snapshot: DataSnapshot) {
                        val user = snapshot.getValue(User::class.java) ?: User(
                            id = firebaseUser.uid,
                            displayName = firebaseUser.displayName ?: "User",
                            photoUrl = firebaseUser.photoUrl?.toString()
                        )
                        trySend(user)
                    }
                    override fun onCancelled(error: DatabaseError) {
                        // Handle error
                    }
                }
                userRef.addValueEventListener(dbListener)
            }
        }
        auth.addAuthStateListener(authListener)
        awaitClose { auth.removeAuthStateListener(authListener) }
    }

    override suspend fun signInWithEmail(email: String, pass: String): Result<Unit> = try {
        auth.signInWithEmailAndPassword(email, pass).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun signUpWithEmail(email: String, pass: String, name: String): Result<Unit> = try {
        val authResult = auth.createUserWithEmailAndPassword(email, pass).await()
        val firebaseUser = authResult.user
        val profileUpdates = UserProfileChangeRequest.Builder()
            .setDisplayName(name)
            .build()
        firebaseUser?.updateProfile(profileUpdates)?.await()
        
        // Save to Realtime Database
        val user = User(id = firebaseUser?.uid ?: "", displayName = name)
        db.getReference("users").child(user.id).setValue(user).await()
        
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun signOut() {
        auth.signOut()
    }

    override suspend fun resetPassword(email: String): Result<Unit> = try {
        auth.sendPasswordResetEmail(email).await()
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }

    override suspend fun updateProfile(displayName: String, bio: String, photoUrl: String?): Result<Unit> = try {
        val firebaseUser = auth.currentUser
        val profileUpdates = UserProfileChangeRequest.Builder()
            .setDisplayName(displayName)
            .build()
        firebaseUser?.updateProfile(profileUpdates)?.await()
        
        // Update in Realtime Database
        val updates = mapOf(
            "displayName" to displayName,
            "bio" to bio
        )
        db.getReference("users").child(firebaseUser?.uid ?: "").updateChildren(updates).await()
        
        Result.success(Unit)
    } catch (e: Exception) {
        Result.failure(e)
    }
}
