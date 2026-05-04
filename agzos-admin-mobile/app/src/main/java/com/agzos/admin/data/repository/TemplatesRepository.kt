package com.agzos.admin.data.repository

import com.agzos.admin.data.api.AgzosApiService
import com.agzos.admin.data.api.models.CreateTemplateRequest
import com.agzos.admin.data.api.models.Template
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TemplatesRepository @Inject constructor(
    private val apiService: AgzosApiService
) {
    suspend fun getTemplates(): Result<List<Template>> = runCatching {
        val response = apiService.getTemplates()
        if (response.isSuccessful) response.body()?.data ?: emptyList()
        else throw Exception(response.message())
    }

    suspend fun createTemplate(request: CreateTemplateRequest): Result<Template> = runCatching {
        val response = apiService.createTemplate(request)
        if (response.isSuccessful) response.body()?.data ?: throw Exception("Sem dados")
        else throw Exception(response.message())
    }

    suspend fun updateTemplate(id: String, request: CreateTemplateRequest): Result<Template> = runCatching {
        val response = apiService.updateTemplate(id, request)
        if (response.isSuccessful) response.body()?.data ?: throw Exception("Sem dados")
        else throw Exception(response.message())
    }

    suspend fun deleteTemplate(id: String): Result<Unit> = runCatching {
        val response = apiService.deleteTemplate(id)
        if (!response.isSuccessful) throw Exception(response.message())
    }

    suspend fun optimizeWithAI(id: String): Result<Template> = runCatching {
        val response = apiService.optimizeTemplateWithAI(id)
        if (response.isSuccessful) response.body()?.data ?: throw Exception("Sem dados")
        else throw Exception(response.message())
    }
}
