package com.agzos.admin.data.api.models

import com.google.gson.annotations.SerializedName

// Auth
data class LoginRequest(
    val email: String,
    val password: String
)

data class LoginResponse(
    val token: String,
    val user: AdminUser
)

data class AdminUser(
    val id: String,
    val name: String,
    val email: String,
    val role: String
)

// Generic API response wrapper
data class ApiResponse<T>(
    val success: Boolean,
    val data: T?,
    val message: String?
)

// Templates
data class Template(
    val id: String,
    val label: String,
    val icon: String,
    val category: String,
    val prompt: String,
    @SerializedName("display_order") val displayOrder: Int,
    @SerializedName("is_active") val isActive: Boolean,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("updated_at") val updatedAt: String?
)

data class CreateTemplateRequest(
    val label: String,
    val icon: String,
    val category: String,
    val prompt: String,
    @SerializedName("display_order") val displayOrder: Int,
    @SerializedName("is_active") val isActive: Boolean
)

// Feature Flags
data class FeatureFlag(
    val id: String,
    val name: String,
    val description: String,
    @SerializedName("is_enabled") val isEnabled: Boolean,
    @SerializedName("created_at") val createdAt: String?,
    @SerializedName("updated_at") val updatedAt: String?
)

data class CreateFeatureFlagRequest(
    val name: String,
    val description: String,
    @SerializedName("is_enabled") val isEnabled: Boolean
)

data class UpdateFeatureFlagRequest(
    @SerializedName("is_enabled") val isEnabled: Boolean
)

// Versions
data class ExtensionVersion(
    val id: String,
    val version: String,
    val changelog: String,
    @SerializedName("is_current") val isCurrent: Boolean,
    @SerializedName("released_at") val releasedAt: String?,
    @SerializedName("created_at") val createdAt: String?
)

data class CreateVersionRequest(
    val version: String,
    val changelog: String
)

// Notifications
data class Notification(
    val id: String,
    val title: String,
    val body: String,
    val type: String,
    @SerializedName("sent_at") val sentAt: String?,
    @SerializedName("recipient_count") val recipientCount: Int
)

data class SendNotificationRequest(
    val title: String,
    val body: String,
    val type: String = "broadcast"
)

// Links (úteis)
data class LinkCategory(
    val id: String,
    val title: String,
    val description: String,
    val icon: String,
    @SerializedName("display_order") val displayOrder: Int,
    @SerializedName("is_active") val isActive: Boolean,
    @SerializedName("links_count") val linksCount: Int,
    val links: List<UsefulLink>?
)

data class UsefulLink(
    val id: String,
    val title: String,
    val url: String,
    val description: String?,
    @SerializedName("category_id") val categoryId: String,
    @SerializedName("display_order") val displayOrder: Int,
    @SerializedName("is_active") val isActive: Boolean
)

data class CreateLinkCategoryRequest(
    val title: String,
    val description: String,
    val icon: String,
    @SerializedName("display_order") val displayOrder: Int,
    @SerializedName("is_active") val isActive: Boolean
)

data class CreateLinkRequest(
    val title: String,
    val url: String,
    val description: String?,
    @SerializedName("category_id") val categoryId: String,
    @SerializedName("display_order") val displayOrder: Int,
    @SerializedName("is_active") val isActive: Boolean
)

// Dashboard stats
data class DashboardStats(
    @SerializedName("total_templates") val totalTemplates: Int,
    @SerializedName("active_templates") val activeTemplates: Int,
    @SerializedName("active_feature_flags") val activeFeatureFlags: Int,
    @SerializedName("total_feature_flags") val totalFeatureFlags: Int,
    @SerializedName("current_version") val currentVersion: String,
    @SerializedName("total_links") val totalLinks: Int,
    @SerializedName("active_categories") val activeCategories: Int
)
