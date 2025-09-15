package com.firsatbilisim.specialnote2kmm.android.category_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.firsatbilisim.specialnote2kmm.domain.category.CategoryDataSource
import com.firsatbilisim.specialnote2kmm.domain.category.SearchCategories
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject
sealed class UiEvent {
    data class ShowToast(val message: String) : UiEvent()
}

@HiltViewModel
class CategoryListViewModel @Inject constructor(
    private val categoryDataSource: CategoryDataSource,
) : ViewModel() {
    private val searchCategories = SearchCategories()
    private val _state = MutableStateFlow(CategoryListState())
    val state = _state.asStateFlow()

    private val _eventFlow = Channel<UiEvent>()
    val eventFlow = _eventFlow.receiveAsFlow()

    init {
        loadCategories()
    }

    fun loadCategories() {
        if (_state.value.isLoading) return

        _state.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                val allCategories = categoryDataSource.getAllCategories()
                _state.update {
                    it.copy(
                        categories = allCategories,
                        isLoading = false
                    )
                }
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Kategoriler yüklenirken hata oluştu: ${e.localizedMessage}"
                    )
                }
                _eventFlow.send(UiEvent.ShowToast("Kategoriler yüklenirken hata oluştu: ${e.localizedMessage}"))
            }
        }
    }

    fun onSearchTextChange(text: String) {
        _state.update { it.copy(searchText = text) }
        viewModelScope.launch {
            _state.update {
                val allCategories = categoryDataSource.getAllCategories()
                it.copy(
                    categories = searchCategories.execute(allCategories, text)
                )
            }
        }
    }

    fun onToggleSearch() {
        _state.update {
            val newSearchActiveState = !it.isSearchActive
            if (!newSearchActiveState) {
                it.copy(isSearchActive = newSearchActiveState, searchText = "")
            } else {
                it.copy(isSearchActive = newSearchActiveState)
            }
        }
        // Arama kapatıldığında listeyi yeniden yükle
        if (!_state.value.isSearchActive) {
            loadCategories()
        }
    }

    fun deleteCategoryById(id: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                categoryDataSource.deleteCategoryById(id)
                _eventFlow.send(UiEvent.ShowToast("Kategori başarıyla silindi."))
                loadCategories()
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Kategori silinirken hata oluştu: ${e.localizedMessage}"
                    )
                }
                _eventFlow.send(UiEvent.ShowToast("Kategori silinirken hata oluştu: ${e.localizedMessage}"))
            }
        }
    }
}