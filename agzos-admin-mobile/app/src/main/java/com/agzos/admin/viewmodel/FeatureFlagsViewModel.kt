package com.agzos.admin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agzos.admin.data.api.models.CreateFeatureFlagRequest
import com.agzos.admin.data.api.models.FeatureFlag
import com.agzos.admin.data.repository.FeatureFlagsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class FeatureFlagsUiState(
    val isLoading: Boolean = false,
    val flags: List<FeatureFlag> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class FeatureFlagsViewModel @Inject constructor(
    private val repository: FeatureFlagsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(FeatureFlagsUiState())
    val uiState: StateFlow<FeatureFlagsUiState> = _uiState.asStateFlow()

    init { loadFlags() }

    fun loadFlags() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repository.getFeatureFlags().fold(
                onSuccess = { flags ->
                    _uiState.value = _uiState.value.copy(isLoading = false, flags = flags)
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message)
                }
            )
        }
    }

    fun createFlag(name: String, description: String, isEnabled: Boolean) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            repository.createFeatureFlag(CreateFeatureFlagRequest(name, description, isEnabled)).fold(
                onSuccess = { flag ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        flags = _uiState.value.flags + flag,
                        successMessage = "Flag criada!"
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message)
                }
            )
        }
    }

    fun toggleFlag(id: String, isEnabled: Boolean) {
        viewModelScope.launch {
            repository.toggleFeatureFlag(id, isEnabled).fold(
                onSuccess = { updated ->
                    _uiState.value = _uiState.value.copy(
                        flags = _uiState.value.flags.map { if (it.id == id) updated else it }
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(errorMessage = e.message)
                }
            )
        }
    }

    fun deleteFlag(id: String) {
        viewModelScope.launch {
            repository.deleteFeatureFlag(id).fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        flags = _uiState.value.flags.filter { it.id != id },
                        successMessage = "Flag excluída!"
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(errorMessage = e.message)
                }
            )
        }
    }

    fun clearMessages() {
        _uiState.value = _uiState.value.copy(errorMessage = null, successMessage = null)
    }
}
