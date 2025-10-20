package com.firsatbilisim.specialnote2kmm.android.category_list

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.firsatbilisim.specialnote2kmm.domain.model.CategoryModel // Gerekli olabilir
import com.firsatbilisim.specialnote2kmm.domain.search.SearchCategories
import com.firsatbilisim.specialnote2kmm.domain.usecase.categories.DeleteCategoryUseCase
import com.firsatbilisim.specialnote2kmm.domain.usecase.categories.GetAllCategoriesFlowUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.launchIn
import kotlinx.coroutines.flow.onEach
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class UiEvent {
    data class ShowToast(val message: String) : UiEvent()
}

@HiltViewModel
class CategoryListViewModel @Inject constructor(
    private val getAllCategories: GetAllCategoriesFlowUseCase,
    private val deleteCategory: DeleteCategoryUseCase,
) : ViewModel() {
    private val searchCategories = SearchCategories()
    private val _state = MutableStateFlow(CategoryListState())
    val state = _state.asStateFlow()

    private val _eventFlow = Channel<UiEvent>()
    val eventFlow = _eventFlow.receiveAsFlow()

    private var allCategoriesCache: List<CategoryModel> = emptyList()

    init {
        _state.update { it.copy(isLoading = true, errorMessage = null) }

        getAllCategories.invoke()
            .onEach { incomingCategories ->
                allCategoriesCache = incomingCategories
                filterCategories(incomingCategories)
            }
            .catch { e ->
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Kategoriler yüklenirken hata oluştu: ${e.localizedMessage}"
                    )
                }
                _eventFlow.send(UiEvent.ShowToast("Kategoriler yüklenirken hata oluştu: ${e.localizedMessage}"))
            }
            .launchIn(viewModelScope)
    }

    private fun filterCategories(categoriesToFilter: List<CategoryModel>) {
        _state.update { currentState ->
            val filtered = searchCategories.execute(categoriesToFilter, currentState.searchText)
            currentState.copy(
                categories = filtered,
                isLoading = false
            )
        }
    }


    fun onSearchTextChange(text: String) {
        _state.update { it.copy(searchText = text) }
        filterCategories(allCategoriesCache)
    }

    fun onToggleSearch() {
        _state.update {
            val newSearchActiveState = !it.isSearchActive
            if (!newSearchActiveState) {
                it.copy(isSearchActive = false, searchText = "")
            } else {
                it.copy(isSearchActive = false)
            }
        }

        if (!_state.value.isSearchActive) {
            filterCategories(allCategoriesCache)
        }
    }

    fun deleteCategoryById(id: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                deleteCategory.invoke(id)
                _eventFlow.send(UiEvent.ShowToast("Kategori başarıyla silindi."))
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Kategori silinirken hata oluştu: ${e.localizedMessage}"
                    )
                }
                _eventFlow.send(UiEvent.ShowToast("Kategori silinirken hata oluştu: ${e.localizedMessage}"))
            } finally {
                // Silme işlemi bittiğinde (hata alsa da almasa da) loading'i kapat
                _state.update { it.copy(isLoading = false) }
            }
        }
    }
}