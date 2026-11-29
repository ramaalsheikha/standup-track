package com.example.standuptrackapp.di

import com.example.standuptrackapp.utils.ApiErrorHandler
import com.example.standuptrackapp.utils.ResourceProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object ApiErrorHandlerModule {

    @Provides
    @Singleton
    fun provideApiErrorHandler(
        resourceProvider: ResourceProvider
    ): ApiErrorHandler {
        return ApiErrorHandler(resourceProvider)
    }
}