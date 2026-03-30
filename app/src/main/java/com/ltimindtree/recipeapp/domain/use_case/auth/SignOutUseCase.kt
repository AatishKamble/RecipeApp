package com.ltimindtree.recipeapp.domain.use_case.auth

import com.ltimindtree.recipeapp.domain.repository.AuthRepository
import javax.inject.Inject

class SignOutUseCase @Inject constructor(
    private val repository: AuthRepository
) {
    suspend operator fun invoke() {
        repository.signOut()
    }
}
