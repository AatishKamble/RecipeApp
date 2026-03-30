package com.ltimindtree.recipeapp.domain.use_case.auth

import com.ltimindtree.recipeapp.domain.repository.AuthRepository
import javax.inject.Inject

class SignInUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, pass: String): Result<Unit> {
        if (email.isBlank() || pass.isBlank()) {
            return Result.failure(Exception("Email and password cannot be empty"))
        }
        return repository.signInWithEmail(email, pass)
    }
}
