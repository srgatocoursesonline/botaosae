package com.agzos.admin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agzos.admin.data.api.models.ExtensionVersion
import com.agzos.admin.data.repository.VersionsRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class VersionsUiState(
    val isLoading: Boolean = false,
    val versions: List<ExtensionVersion> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class VersionsViewModel @Inject constructor(
    private val repository: VersionsRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(VersionsUiState())
    val uiState: StateFlow<VersionsUiState> = _uiState.asStateFlow()

    init { loadVersions() }

    fun loadVersions() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repository.getVersions().fold(
                onSuccess = { versions ->
                    _uiState.value = _uiState.value.copy(isLoading = false, versions = versions)
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message)
                }
            )
        }
    }

    fun createVersion(version: String, changelog: String) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            repository.createVersion(version, changelog).fold(
                onSuccess = { newVersion ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        versions = listOf(newVersion) + _uiState.value.versions,
                        successMessage = "Versão $version publicada!"
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message)
                }
            )
        }
    }

    fun setCurrentVersion(id: String) {
        viewModelScope.launch {
            repository.setCurrentVersion(id).fold(
                onSuccess = { updated ->
                    _uiState.value = _uiState.value.copy(
                        versions = _uiState.value.versions.map { v ->
                            when {
                                v.id == id -> updated
                                v.isCurrent -> v.copy(isCurrent = false)
                                else -> v
                            }
                        },
                        successMessage = "Versão atual atualizada!"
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
