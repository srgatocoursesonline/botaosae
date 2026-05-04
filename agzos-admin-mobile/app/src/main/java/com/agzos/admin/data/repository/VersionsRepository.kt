package com.agzos.admin.data.repository

import com.agzos.admin.data.api.AgzosApiService
import com.agzos.admin.data.api.models.CreateVersionRequest
import com.agzos.admin.data.api.models.ExtensionVersion
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class VersionsRepository @Inject constructor(
    private val apiService: AgzosApiService
) {
    suspend fun getVersions(): Result<List<ExtensionVersion>> = runCatching {
        val response = apiService.getVersions()
        if (response.isSuccessful) response.body()?.data ?: emptyList()
        else throw Exception(response.message())
    }

    suspend fun createVersion(version: String, changelog: String): Result<ExtensionVersion> = runCatching {
        val response = apiService.createVersion(CreateVersionRequest(version, changelog))
        if (response.isSuccessful) response.body()?.data ?: throw Exception("Sem dados")
        else throw Exception(response.message())
    }

    suspend fun setCurrentVersion(id: String): Result<ExtensionVersion> = runCatching {
        val response = apiService.setCurrentVersion(id)
        if (response.isSuccessful) response.body()?.data ?: throw Exception("Sem dados")
        else throw Exception(response.message())
    }
}
