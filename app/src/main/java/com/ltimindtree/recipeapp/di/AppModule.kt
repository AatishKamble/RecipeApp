package com.ltimindtree.recipeapp.di

import com.ltimindtree.recipeapp.data.remote.FakeRecipeApi
import com.ltimindtree.recipeapp.data.remote.RecipeApi
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideRecipeApi(): RecipeApi {
        return FakeRecipeApi()
    }
}
