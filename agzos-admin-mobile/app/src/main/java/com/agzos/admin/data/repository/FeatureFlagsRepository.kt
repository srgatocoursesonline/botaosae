package com.agzos.admin.data.repository

import com.agzos.admin.data.api.AgzosApiService
import com.agzos.admin.data.api.models.CreateFeatureFlagRequest
import com.agzos.admin.data.api.models.FeatureFlag
import com.agzos.admin.data.api.models.UpdateFeatureFlagRequest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class FeatureFlagsRepository @Inject constructor(
    private val apiService: AgzosApiService
) {
    suspend fun getFeatureFlags(): Result<List<FeatureFlag>> = runCatching {
        val response = apiService.getFeatureFlags()
        if (response.isSuccessful) response.body()?.data ?: emptyList()
        else throw Exception(response.message())
    }

    suspend fun createFeatureFlag(request: CreateFeatureFlagRequest): Result<FeatureFlag> = runCatching {
        val response = apiService.createFeatureFlag(request)
        if (response.isSuccessful) response.body()?.data ?: throw Exception("Sem dados")
        else throw Exception(response.message())
    }

    suspend fun updateFeatureFlag(id: String, request: CreateFeatureFlagRequest): Result<FeatureFlag> = runCatching {
        val response = apiService.updateFeatureFlag(id, request)
        if (response.isSuccessful) response.body()?.data ?: throw Exception("Sem dados")
        else throw Exception(response.message())
    }

    suspend fun toggleFeatureFlag(id: String, isEnabled: Boolean): Result<FeatureFlag> = runCatching {
        val response = apiService.toggleFeatureFlag(id, UpdateFeatureFlagRequest(isEnabled))
        if (response.isSuccessful) response.body()?.data ?: throw Exception("Sem dados")
        else throw Exception(response.message())
    }

    suspend fun deleteFeatureFlag(id: String): Result<Unit> = runCatching {
        val response = apiService.deleteFeatureFlag(id)
        if (!response.isSuccessful) throw Exception(response.message())
    }
}
