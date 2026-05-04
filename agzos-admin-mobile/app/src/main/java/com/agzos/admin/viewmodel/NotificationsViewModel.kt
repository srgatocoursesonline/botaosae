package com.agzos.admin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agzos.admin.data.api.models.Notification
import com.agzos.admin.data.repository.NotificationsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class NotificationsUiState(
    val isLoading: Boolean = false,
    val isSending: Boolean = false,
    val notifications: List<Notification> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class NotificationsViewModel @Inject constructor(
    private val repository: NotificationsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(NotificationsUiState())
    val uiState: StateFlow<NotificationsUiState> = _uiState.asStateFlow()

    init { loadNotifications() }

    fun loadNotifications() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repository.getNotifications().fold(
                onSuccess = { notifications ->
                    _uiState.value = _uiState.value.copy(isLoading = false, notifications = notifications)
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message)
                }
            )
        }
    }

    fun sendNotification(title: String, body: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isSending = true)
            repository.sendNotification(title, body).fold(
                onSuccess = { notification ->
                    _uiState.value = _uiState.value.copy(
                        isSending = false,
                        notifications = listOf(notification) + _uiState.value.notifications,
                        successMessage = "Notificação enviada com sucesso!"
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(isSending = false, errorMessage = e.message)
                }
            )
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }
}
