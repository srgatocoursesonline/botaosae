package com.agzos.admin.data.api

import com.agzos.admin.data.api.models.*
import retrofit2.Response
import retrofit2.http.*

interface AgzosApiService {

    // Auth
    @POST("auth/login")
    suspend fun login(@Body request: LoginRequest): Response<LoginResponse>

    @POST("auth/logout")
    suspend fun logout(): Response<Unit>

    // Dashboard
    @GET("admin/dashboard/stats")
    suspend fun getDashboardStats(): Response<ApiResponse<DashboardStats>>

    // Templates
    @GET("admin/templates")
    suspend fun getTemplates(): Response<ApiResponse<List<Template>>>

    @POST("admin/templates")
    suspend fun createTemplate(@Body request: CreateTemplateRequest): Response<ApiResponse<Template>>

    @PUT("admin/templates/{id}")
    suspend fun updateTemplate(
        @Path("id") id: String,
        @Body request: CreateTemplateRequest
    ): Response<ApiResponse<Template>>

    @DELETE("admin/templates/{id}")
    suspend fun deleteTemplate(@Path("id") id: String): Response<ApiResponse<Unit>>

    @POST("admin/templates/{id}/optimize")
    suspend fun optimizeTemplateWithAI(@Path("id") id: String): Response<ApiResponse<Template>>

    // Feature Flags
    @GET("admin/feature-flags")
    suspend fun getFeatureFlags(): Response<ApiResponse<List<FeatureFlag>>>

    @POST("admin/feature-flags")
    suspend fun createFeatureFlag(@Body request: CreateFeatureFlagRequest): Response<ApiResponse<FeatureFlag>>

    @PUT("admin/feature-flags/{id}")
    suspend fun updateFeatureFlag(
        @Path("id") id: String,
        @Body request: CreateFeatureFlagRequest
    ): Response<ApiResponse<FeatureFlag>>

    @PATCH("admin/feature-flags/{id}/toggle")
    suspend fun toggleFeatureFlag(
        @Path("id") id: String,
        @Body request: UpdateFeatureFlagRequest
    ): Response<ApiResponse<FeatureFlag>>

    @DELETE("admin/feature-flags/{id}")
    suspend fun deleteFeatureFlag(@Path("id") id: String): Response<ApiResponse<Unit>>

    // Versions
    @GET("admin/versions")
    suspend fun getVersions(): Response<ApiResponse<List<ExtensionVersion>>>

    @POST("admin/versions")
    suspend fun createVersion(@Body request: CreateVersionRequest): Response<ApiResponse<ExtensionVersion>>

    @PATCH("admin/versions/{id}/set-current")
    suspend fun setCurrentVersion(@Path("id") id: String): Response<ApiResponse<ExtensionVersion>>

    // Notifications
    @GET("admin/notifications")
    suspend fun getNotifications(): Response<ApiResponse<List<Notification>>>

    @POST("admin/notifications/send")
    suspend fun sendNotification(@Body request: SendNotificationRequest): Response<ApiResponse<Notification>>

    // Links úteis
    @GET("admin/link-categories")
    suspend fun getLinkCategories(): Response<ApiResponse<List<LinkCategory>>>

    @POST("admin/link-categories")
    suspend fun createLinkCategory(@Body request: CreateLinkCategoryRequest): Response<ApiResponse<LinkCategory>>

    @PUT("admin/link-categories/{id}")
    suspend fun updateLinkCategory(
        @Path("id") id: String,
        @Body request: CreateLinkCategoryRequest
    ): Response<ApiResponse<LinkCategory>>

    @DELETE("admin/link-categories/{id}")
    suspend fun deleteLinkCategory(@Path("id") id: String): Response<ApiResponse<Unit>>

    @GET("admin/link-categories/{id}/links")
    suspend fun getCategoryLinks(@Path("id") categoryId: String): Response<ApiResponse<List<UsefulLink>>>

    @POST("admin/links")
    suspend fun createLink(@Body request: CreateLinkRequest): Response<ApiResponse<UsefulLink>>

    @PUT("admin/links/{id}")
    suspend fun updateLink(
        @Path("id") id: String,
        @Body request: CreateLinkRequest
    ): Response<ApiResponse<UsefulLink>>

    @DELETE("admin/links/{id}")
    suspend fun deleteLink(@Path("id") id: String): Response<ApiResponse<Unit>>
}
