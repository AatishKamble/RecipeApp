package com.ltimindtree.recipeapp.domain.use_case.auth

import com.ltimindtree.recipeapp.domain.repository.AuthRepository
import javax.inject.Inject

class SignUpUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke(email: String, pass: String, name: String): Result<Unit> {
        if (email.isBlank() || pass.isBlank() || name.isBlank()) {
            return Result.failure(Exception("All fields are required"))
        }
        if (pass.length < 6) {
            return Result.failure(Exception("Password must be at least 6 characters"))
        }
        return repository.signUpWithEmail(email, pass, name)
    }
}
