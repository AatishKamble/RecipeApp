package com.ltimindtree.recipeapp.di

import com.ltimindtree.recipeapp.data.repository.AuthRepositoryImpl
import com.ltimindtree.recipeapp.data.repository.FavoriteRepositoryImpl
import com.ltimindtree.recipeapp.data.repository.PantryRepositoryImpl
import com.ltimindtree.recipeapp.data.repository.PlannerRepositoryImpl
import com.ltimindtree.recipeapp.data.repository.RecipeRepositoryImpl
import com.ltimindtree.recipeapp.domain.repository.AuthRepository
import com.ltimindtree.recipeapp.domain.repository.FavoriteRepository
import com.ltimindtree.recipeapp.domain.repository.PantryRepository
import com.ltimindtree.recipeapp.domain.repository.PlannerRepository
import com.ltimindtree.recipeapp.domain.repository.RecipeRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {

    @Binds
    @Singleton
    abstract fun bindRecipeRepository(
        recipeRepositoryImpl: RecipeRepositoryImpl
    ): RecipeRepository

    @Binds
    @Singleton
    abstract fun bindAuthRepository(
        authRepositoryImpl: AuthRepositoryImpl
    ): AuthRepository

    @Binds
    @Singleton
    abstract fun bindPantryRepository(
        pantryRepositoryImpl: PantryRepositoryImpl
    ): PantryRepository

    @Binds
    @Singleton
    abstract fun bindPlannerRepository(
        plannerRepositoryImpl: PlannerRepositoryImpl
    ): PlannerRepository

    @Binds
    @Singleton
    abstract fun bindFavoriteRepository(
        favoriteRepositoryImpl: FavoriteRepositoryImpl
    ): FavoriteRepository
}
