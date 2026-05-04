package com.agzos.admin.viewmodel

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.agzos.admin.data.api.models.*
import com.agzos.admin.data.repository.LinksRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

data class LinksUiState(
    val isLoading: Boolean = false,
    val categories: List<LinkCategory> = emptyList(),
    val selectedCategoryLinks: List<UsefulLink> = emptyList(),
    val errorMessage: String? = null,
    val successMessage: String? = null
)

@HiltViewModel
class LinksViewModel @Inject constructor(
    private val repository: LinksRepository
) : ViewModel() {

    private val _uiState = MutableStateFlow(LinksUiState())
    val uiState: StateFlow<LinksUiState> = _uiState.asStateFlow()

    init { loadCategories() }

    fun loadCategories() {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true, errorMessage = null)
            repository.getLinkCategories().fold(
                onSuccess = { cats ->
                    _uiState.value = _uiState.value.copy(isLoading = false, categories = cats)
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message)
                }
            )
        }
    }

    fun createCategory(title: String, description: String, icon: String, order: Int, isActive: Boolean) {
        viewModelScope.launch {
            _uiState.value = _uiState.value.copy(isLoading = true)
            repository.createLinkCategory(CreateLinkCategoryRequest(title, description, icon, order, isActive)).fold(
                onSuccess = { cat ->
                    _uiState.value = _uiState.value.copy(
                        isLoading = false,
                        categories = _uiState.value.categories + cat,
                        successMessage = "Categoria criada!"
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(isLoading = false, errorMessage = e.message)
                }
            )
        }
    }

    fun deleteCategory(id: String) {
        viewModelScope.launch {
            repository.deleteLinkCategory(id).fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        categories = _uiState.value.categories.filter { it.id != id },
                        successMessage = "Categoria excluída!"
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(errorMessage = e.message)
                }
            )
        }
    }

    fun loadCategoryLinks(categoryId: String) {
        viewModelScope.launch {
            repository.getCategoryLinks(categoryId).fold(
                onSuccess = { links ->
                    _uiState.value = _uiState.value.copy(selectedCategoryLinks = links)
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(errorMessage = e.message)
                }
            )
        }
    }

    fun createLink(title: String, url: String, description: String?, categoryId: String, order: Int) {
        viewModelScope.launch {
            repository.createLink(CreateLinkRequest(title, url, description, categoryId, order, true)).fold(
                onSuccess = { link ->
                    _uiState.value = _uiState.value.copy(
                        selectedCategoryLinks = _uiState.value.selectedCategoryLinks + link,
                        successMessage = "Link adicionado!"
                    )
                },
                onFailure = { e ->
                    _uiState.value = _uiState.value.copy(errorMessage = e.message)
                }
            )
        }
    }

    fun deleteLink(id: String) {
        viewModelScope.launch {
            repository.deleteLink(id).fold(
                onSuccess = {
                    _uiState.value = _uiState.value.copy(
                        selectedCategoryLinks = _uiState.value.selectedCategoryLinks.filter { it.id != id }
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
