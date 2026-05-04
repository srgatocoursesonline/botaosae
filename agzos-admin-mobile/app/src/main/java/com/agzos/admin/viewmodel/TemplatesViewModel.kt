package com.agzos.admin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agzos.admin.data.api.models.CreateTemplateRequest
import com.agzos.admin.data.api.models.Template
import com.agzos.admin.data.repository.TemplatesRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class TemplatesUiState(
    val isLoading: Boolean = false,
    val templates: List<Template> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class TemplatesViewModel @Inject constructor(
    private val repository: TemplatesRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(TemplatesUiState())
    val uiState: StateFlow<TemplatesUiState> = _uiState.asStateFlow()

    init { loadTemplates() }

    fun loadTemplates() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repository.getTemplates().fold(
                onSuccess = { templates ->
                    _uiState.value = _uiState.value.copy(isLoading = false, templates = templates)
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message)
                }
            )
        }
    }

    fun createTemplate(label: String, icon: String, category: String, prompt: String, order: Int, isActive: Boolean) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val request = CreateTemplateRequest(label, icon, category, prompt, order, isActive)
            repository.createTemplate(request).fold(
                onSuccess = { newTemplate ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        templates = _uiState.value.templates + newTemplate,
                        successMessage = "Template criado com sucesso!"
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message)
                }
            )
        }
    }

    fun updateTemplate(id: String, label: String, icon: String, category: String, prompt: String, order: Int, isActive: Boolean) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            val request = CreateTemplateRequest(label, icon, category, prompt, order, isActive)
            repository.updateTemplate(id, request).fold(
                onSuccess = { updated ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        templates = _uiState.value.templates.map { if (it.id == id) updated else it },
                        successMessage = "Template atualizado!"
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message)
                }
            )
        }
    }

    fun deleteTemplate(id: String) {
        viewModelScope.launch {
            repository.deleteTemplate(id).fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        templates = _uiState.value.templates.filter { it.id != id },
                        successMessage = "Template excluído!"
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
