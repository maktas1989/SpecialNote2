package com.firsatbilisim.specialnote2kmm.android.category_update

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.firsatbilisim.specialnote2kmm.domain.model.CategoryModel
import com.firsatbilisim.specialnote2kmm.domain.usecase.categories.DeleteCategoryUseCase
import com.firsatbilisim.specialnote2kmm.domain.usecase.categories.GetCategoryByIdUseCase
import com.firsatbilisim.specialnote2kmm.domain.usecase.categories.SaveCategoryUseCase
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import javax.inject.Inject

sealed class UiEvent {
    data class ShowToast(val message: String) : UiEvent()
    object CategoryUpdated : UiEvent()
    object CategoryDeleted : UiEvent()
}

@HiltViewModel
class CategoryUpdateViewModel @Inject constructor(
    private val saveCategory: SaveCategoryUseCase,           // Güncelleme için
    private val getCategoryById: GetCategoryByIdUseCase,     // Detay çekmek için
    private val deleteCategory: DeleteCategoryUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val existingCategoryId: Long = savedStateHandle.get<Long>("categoryId") ?: -1L
    private val _state = MutableStateFlow(CategoryUpdateState(
        isLoading = true,
        errorMessage = null
    ))
    val state: StateFlow<CategoryUpdateState> = _state.asStateFlow()

    private val _eventFlow = Channel<UiEvent>()
    val eventFlow = _eventFlow.receiveAsFlow()

    init {
        if (existingCategoryId != -1L) {
            viewModelScope.launch {
                _state.value = _state.value.copy(isLoading = true, errorMessage = null)
                try {
                    val category = getCategoryById.invoke(existingCategoryId)

                    if (category != null) {
                        _state.value = _state.value.copy(
                            categoryId = category.id, // State'e eklenmeli!
                            title = category.title,
                            categoryColor = category.colorHex,
                            createdAt = category.createdAt, // State'e eklenmeli!
                            isLoading = false
                        )
                    } else {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            errorMessage = "Hata: Kategori bulunamadı."
                        )
                        _eventFlow.send(UiEvent.ShowToast("Güncellenecek kategori bulunamadı!"))
                    }
                } catch (e: Exception) {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        errorMessage = "Hata: Kategori yüklenirken hata oluştu: ${e.localizedMessage}"
                    )
                    _eventFlow.send(UiEvent.ShowToast("Kategori yüklenirken hata oluştu: ${e.localizedMessage}"))
                }
            }
        } else {
            viewModelScope.launch {
                _state.value = _state.value.copy(
                    isLoading = false,
                    errorMessage = "Hata: Geçersiz kategori ID'si."
                )
                _eventFlow.send(UiEvent.ShowToast("Geçersiz kategori ID'si"))
            }
        }
    }

    fun onCategoryTitleChange(text: String) {
        _state.value = _state.value.copy(title = text)
    }

    fun assignRandomCategoryColor() {
        _state.value = _state.value.copy(categoryColor = CategoryModel.generateRandomColor())
    }

    fun updateCategory() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMessage = null)

            val title = _state.value.title.trim()
            val colorHex = _state.value.categoryColor

            val categoryToSave = CategoryModel(
                id = existingCategoryId,
                title = title,
                colorHex = colorHex,
                createdAt = _state.value.createdAt!! // State'te mevcut olmalı
            )

            try {
                saveCategory.invoke(categoryToSave)
                _eventFlow.send(UiEvent.ShowToast("Kategori başarıyla güncellendi!"))
                _eventFlow.send(UiEvent.CategoryUpdated)
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, errorMessage = "Kategori silinirken bir hata oluştu: ${e.localizedMessage}")

                _eventFlow.send(UiEvent.ShowToast("Kategori silinirken bir hata oluştu: ${e.localizedMessage}"))

                println("KMM Debug: Kategori silinirken hata: ${e.stackTraceToString()}")
            } finally {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    fun deleteCategory() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMessage = null)
            try {
                if (existingCategoryId != -1L) {
                    // Use Case'i çağır!
                    deleteCategory.invoke(existingCategoryId)
                    _eventFlow.send(UiEvent.ShowToast("Kategori başarıyla silindi."))
                    _eventFlow.send(UiEvent.CategoryDeleted)
                } else {

                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, errorMessage = "Kategori silinirken bir hata oluştu: ${e.localizedMessage}")

                _eventFlow.send(UiEvent.ShowToast("Kategori silinirken bir hata oluştu: ${e.localizedMessage}"))

                println("KMM Debug: Kategori silinirken hata: ${e.stackTraceToString()}")
            } finally {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }


}
