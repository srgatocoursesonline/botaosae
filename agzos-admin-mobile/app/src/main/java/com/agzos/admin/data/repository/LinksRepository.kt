package com.agzos.admin.data.repository

import com.agzos.admin.data.api.AgzosApiService
import com.agzos.admin.data.api.models.*
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class LinksRepository @Inject constructor(
    private val apiService: AgzosApiService
) {
    suspend fun getLinkCategories(): Result<List<LinkCategory>> = runCatching {
        val response = apiService.getLinkCategories()
        if (response.isSuccessful) response.body()?.data ?: emptyList()
        else throw Exception(response.message())
    }

    suspend fun createLinkCategory(request: CreateLinkCategoryRequest): Result<LinkCategory> = runCatching {
        val response = apiService.createLinkCategory(request)
        if (response.isSuccessful) response.body()?.data ?: throw Exception("Sem dados")
        else throw Exception(response.message())
    }

    suspend fun updateLinkCategory(id: String, request: CreateLinkCategoryRequest): Result<LinkCategory> = runCatching {
        val response = apiService.updateLinkCategory(id, request)
        if (response.isSuccessful) response.body()?.data ?: throw Exception("Sem dados")
        else throw Exception(response.message())
    }

    suspend fun deleteLinkCategory(id: String): Result<Unit> = runCatching {
        val response = apiService.deleteLinkCategory(id)
        if (!response.isSuccessful) throw Exception(response.message())
    }

    suspend fun getCategoryLinks(categoryId: String): Result<List<UsefulLink>> = runCatching {
        val response = apiService.getCategoryLinks(categoryId)
        if (response.isSuccessful) response.body()?.data ?: emptyList()
        else throw Exception(response.message())
    }

    suspend fun createLink(request: CreateLinkRequest): Result<UsefulLink> = runCatching {
        val response = apiService.createLink(request)
        if (response.isSuccessful) response.body()?.data ?: throw Exception("Sem dados")
        else throw Exception(response.message())
    }

    suspend fun updateLink(id: String, request: CreateLinkRequest): Result<UsefulLink> = runCatching {
        val response = apiService.updateLink(id, request)
        if (response.isSuccessful) response.body()?.data ?: throw Exception("Sem dados")
        else throw Exception(response.message())
    }

    suspend fun deleteLink(id: String): Result<Unit> = runCatching {
        val response = apiService.deleteLink(id)
        if (!response.isSuccessful) throw Exception(response.message())
    }
}
