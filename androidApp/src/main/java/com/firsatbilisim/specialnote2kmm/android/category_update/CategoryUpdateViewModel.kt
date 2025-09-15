package com.firsatbilisim.specialnote2kmm.android.category_update

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.firsatbilisim.specialnote2kmm.domain.category.Category
import com.firsatbilisim.specialnote2kmm.domain.category.CategoryDataSource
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
    private val categoryDataSource: CategoryDataSource,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val existingCategoryId: Long = savedStateHandle.get<Long>("categoryId") ?: -1L
    private val _state = MutableStateFlow(CategoryUpdateState(
        isLoading = true,
        errorMessage = null
    ))
    val state: StateFlow<CategoryUpdateState> = _state.asStateFlow()

    // Tek seferlik UI olayları için SharedFlow (Toast mesajları, navigasyon vb.)
    private val _eventFlow = Channel<UiEvent>()
    val eventFlow = _eventFlow.receiveAsFlow()

    init {
        // Kategori ID'si geçerliyse kategoriyi yükle
        if (existingCategoryId != -1L) {
            viewModelScope.launch {
                _state.value = _state.value.copy(isLoading = true, errorMessage = null)
                try {
                    val category = categoryDataSource.getCategoriesById(existingCategoryId)
                    if (category != null) {
                        _state.value = _state.value.copy(
                            title = category.title,
                            categoryColor = category.colorHex,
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
            viewModelScope.launch { // Coroutine scope içinde olmalı
                _state.value = _state.value.copy(
                    isLoading = false,
                    errorMessage = "Hata: Geçersiz kategori ID'si."
                )
                _eventFlow.send(UiEvent.ShowToast("Geçersiz kategori ID'si"))
            }
        }
    }

    // Kategori başlığı değiştiğinde
    fun onCategoryTitleChange(text: String) {
        _state.value = _state.value.copy(title = text)
    }

    // Rastgele kategori rengi atama fonksiyonu
    fun assignRandomCategoryColor() {
        _state.value = _state.value.copy(categoryColor = Category.generateRandomColor())
    }

    fun updateCategory() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMessage = null)

            val title = _state.value.title.trim()
            val colorHex = _state.value.categoryColor

            if (title.isBlank()) {
                _state.value = _state.value.copy(isLoading = false, errorMessage = "Kategori başlığı boş olamaz!")
                _eventFlow.send(UiEvent.ShowToast("Kategori başlığı boş olamaz!"))
                return@launch
            }

            if (existingCategoryId == -1L) {
                _state.value = _state.value.copy(isLoading = false, errorMessage = "Güncelleme hatası: Geçersiz kategori ID'si.")
                _eventFlow.send(UiEvent.ShowToast("Güncelleme hatası: Geçersiz kategori ID'si."))
                return@launch
            }

            val currentCategoryInDb = categoryDataSource.getCategoriesById(existingCategoryId)
            if (currentCategoryInDb == null) {
                _state.value = _state.value.copy(isLoading = false, errorMessage = "Güncellenecek kategori veritabanında bulunamadı.")
                _eventFlow.send(UiEvent.ShowToast("Güncellenecek kategori veritabanında bulunamadı."))
                return@launch
            }

            val updatedCategory = currentCategoryInDb.copy(
                id = existingCategoryId,
                title = title,
                colorHex = colorHex,
                createdAt = currentCategoryInDb.createdAt // Oluşturulma zamanı değişmez
            )

            try {
                categoryDataSource.updateCategoryById(updatedCategory)
                _eventFlow.send(UiEvent.ShowToast("Kategori başarıyla güncellendi!"))
                _eventFlow.send(UiEvent.CategoryUpdated) // Kategori güncellendi olayını fırlat
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, errorMessage = "Kategori güncellenirken bir hata oluştu: ${e.localizedMessage}")
                _eventFlow.send(UiEvent.ShowToast("Kategori güncellenirken bir hata oluştu: ${e.localizedMessage}"))
                println("KMM Debug: Kategori güncellenirken hata: ${e.stackTraceToString()}")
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
                    categoryDataSource.deleteCategoryById(existingCategoryId)
                    _eventFlow.send(UiEvent.ShowToast("Kategori başarıyla silindi."))
                    _eventFlow.send(UiEvent.CategoryDeleted) // Kategori silindi olayını fırlat
                } else {
                    _state.value = _state.value.copy(isLoading = false, errorMessage = "Silinecek kategori bulunamadı.")
                    _eventFlow.send(UiEvent.ShowToast("Silinecek kategori bulunamadı."))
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
