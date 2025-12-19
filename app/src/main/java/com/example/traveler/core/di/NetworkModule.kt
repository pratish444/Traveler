package com.example.traveler.core.di


import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent

@Module
@InstallIn(SingletonComponent::class)
object NetworkModule {
    // Network-related dependencies can be added here if needed
    // For Firebase, everything is handled in AppModule
}