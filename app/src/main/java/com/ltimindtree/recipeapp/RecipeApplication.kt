package com.ltimindtree.recipeapp

import android.app.Application
import com.cloudinary.android.MediaManager
import dagger.hilt.android.HiltAndroidApp

@HiltAndroidApp
class RecipeApplication : Application() {
    override fun onCreate() {
        super.onCreate()


        // Configuration for Cloudinary
        val config = mapOf(
            "cloud_name" to "dnphyfald", // Replace with your cloud name
            "api_key" to "636193156849258",       // Replace with your api key
            "api_secret" to "2SL3FTsStpDZfIelhByNu6Vq0z0"  // Replace with your api secret
        )
        MediaManager.init(this, config)
    }
}
