package com.agzos.admin.data.repository

import com.agzos.admin.data.api.AgzosApiService
import com.agzos.admin.data.api.models.LoginRequest
import com.agzos.admin.data.api.models.LoginResponse
import com.agzos.admin.data.local.PreferencesManager
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import javax.inject.Inject
import javax.inject.Singleton

sealed class AuthResult<out T> {
    data class Success<T>(val data: T) : AuthResult<T>()
    data class Error(val message: String) : AuthResult<Nothing>()
    data object Loading : AuthResult<Nothing>()
}

@Singleton
class AuthRepository @Inject constructor(
    private val apiService: AgzosApiService,
    private val preferencesManager: PreferencesManager
) {
    val authToken: Flow<String?> = preferencesManager.authToken
    val userName: Flow<String?> = preferencesManager.userName
    val userEmail: Flow<String?> = preferencesManager.userEmail

    suspend fun isLoggedIn(): Boolean = !preferencesManager.authToken.first().isNullOrBlank()

    suspend fun login(email: String, password: String): AuthResult<LoginResponse> {
        return try {
            val response = apiService.login(LoginRequest(email, password))
            if (response.isSuccessful && response.body() != null) {
                val body = response.body()!!
                preferencesManager.saveAuthData(
                    token = body.token,
                    name = body.user.name,
                    email = body.user.email,
                    role = body.user.role
                )
                AuthResult.Success(body)
            } else {
                AuthResult.Error(response.message() ?: "Credenciais inválidas")
            }
        } catch (e: Exception) {
            AuthResult.Error(e.localizedMessage ?: "Erro de conexão")
        }
    }

    suspend fun logout() {
        try { apiService.logout() } catch (_: Exception) {}
        preferencesManager.clearAuthData()
    }
}
