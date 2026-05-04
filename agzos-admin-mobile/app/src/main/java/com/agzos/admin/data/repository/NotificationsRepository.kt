package com.agzos.admin.data.repository

import com.agzos.admin.data.api.AgzosApiService
import com.agzos.admin.data.api.models.Notification
import com.agzos.admin.data.api.models.SendNotificationRequest
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NotificationsRepository @Inject constructor(
    private val apiService: AgzosApiService
) {
    suspend fun getNotifications(): Result<List<Notification>> = runCatching {
        val response = apiService.getNotifications()
        if (response.isSuccessful) response.body()?.data ?: emptyList()
        else throw Exception(response.message())
    }

    suspend fun sendNotification(title: String, body: String, type: String = "broadcast"): Result<Notification> = runCatching {
        val response = apiService.sendNotification(SendNotificationRequest(title, body, type))
        if (response.isSuccessful) response.body()?.data ?: throw Exception("Sem dados")
        else throw Exception(response.message())
    }
}
