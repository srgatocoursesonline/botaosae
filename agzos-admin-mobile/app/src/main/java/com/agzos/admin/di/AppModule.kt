package com.agzos.admin.di

import com.agzos.admin.data.api.AgzosApiService
import com.agzos.admin.data.api.ApiClient
import com.agzos.admin.data.api.AuthInterceptor
import com.agzos.admin.data.local.PreferencesManager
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
    fun provideAuthInterceptor(preferencesManager: PreferencesManager): AuthInterceptor =
        AuthInterceptor(preferencesManager)

    @Provides
    @Singleton
    fun provideApiClient(authInterceptor: AuthInterceptor): ApiClient =
        ApiClient(authInterceptor)

    @Provides
    @Singleton
    fun provideApiService(apiClient: ApiClient): AgzosApiService =
        apiClient.apiService
}
