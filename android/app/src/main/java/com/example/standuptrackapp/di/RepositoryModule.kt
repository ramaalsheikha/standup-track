package com.example.standuptrackapp.di

import com.example.standuptrackapp.data.local.TokenManager
import com.example.standuptrackapp.data.remote.ApiService
import com.example.standuptrackapp.data.repository.AuthRepository
import com.example.standuptrackapp.data.repository.DashboardRepository
import com.example.standuptrackapp.data.repository.ReportRepository
import com.example.standuptrackapp.data.repository.UserRepository
import com.example.standuptrackapp.utils.ApiErrorHandler
import com.example.standuptrackapp.utils.ResourceProvider
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object RepositoryModule {

    @Provides
    @Singleton
    fun provideAuthRepository(
        apiService: ApiService,
        tokenManager: TokenManager,
        resourceProvider: ResourceProvider,
        apiErrorHandler: ApiErrorHandler
    ): AuthRepository {
        return AuthRepository(apiService, tokenManager, resourceProvider, apiErrorHandler)
    }

    @Provides
    @Singleton
    fun provideUserRepository(
        apiService: ApiService,
        resourceProvider: ResourceProvider,
        apiErrorHandler: ApiErrorHandler  // Added missing parameter
    ): UserRepository {
        return UserRepository(apiService, resourceProvider, apiErrorHandler)
    }

    @Provides
    @Singleton
    fun provideReportRepository(
        apiService: ApiService,
        resourceProvider: ResourceProvider,
        apiErrorHandler: ApiErrorHandler  // Added missing parameter
    ): ReportRepository {
        return ReportRepository(apiService, resourceProvider, apiErrorHandler)
    }

    @Provides
    @Singleton
    fun provideDashboardRepository(
        apiService: ApiService,
        resourceProvider: ResourceProvider,
        apiErrorHandler: ApiErrorHandler  // Added missing parameter
    ): DashboardRepository {
        return DashboardRepository(apiService, resourceProvider, apiErrorHandler)
    }
}