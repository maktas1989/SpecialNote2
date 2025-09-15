package com.firsatbilisim.specialnote2kmm.android.category_insert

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
import kotlinx.datetime.Clock
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject

sealed class UiEvent {
    data class ShowToast(val message: String) : UiEvent()
    object CategorySaved : UiEvent()
}

@HiltViewModel
class CategoryInsertViewModel @Inject constructor(
    private val categoryDataSource: CategoryDataSource,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {

    private val _state = MutableStateFlow(CategoryInsertState(
        title = "",
        categoryColor = Category.generateRandomColor(),
        isLoading = false,
        errorMessage = null
    ))

    val state: StateFlow<CategoryInsertState> = _state.asStateFlow()

    private val _eventFlow = Channel<UiEvent>()

    val eventFlow = _eventFlow.receiveAsFlow()

    fun onCategoryTitleChange(text: String) {
        _state.value = _state.value.copy(title = text)
    }

    fun assignRandomCategoryColor() {
        _state.value = _state.value.copy(categoryColor = Category.generateRandomColor())
    }

    fun saveCategory() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMessage = null)

            val title = _state.value.title.trim()
            val colorHex = _state.value.categoryColor

            if (title.isBlank()) {
                _state.value = _state.value.copy(isLoading = false, errorMessage = "Kategori başlığı boş olamaz!")
                _eventFlow.send(UiEvent.ShowToast("Kategori başlığı boş olamaz!"))
                return@launch
            }

            val newCategory = Category(
                id = null,
                title = title,
                colorHex = colorHex,
                createdAt = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
            )

            try {
                categoryDataSource.insertCategory(newCategory)
                _eventFlow.send(UiEvent.ShowToast("Kategori başarıyla kaydedildi!"))
                _eventFlow.send(UiEvent.CategorySaved)

                // Formu temizle
                _state.value = _state.value.copy(
                    title = "",
                    categoryColor = Category.generateRandomColor()
                )
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, errorMessage = "Kategori kaydedilirken bir hata oluştu: ${e.localizedMessage}")
                _eventFlow.send(UiEvent.ShowToast("Kategori kaydedilirken bir hata oluştu: ${e.localizedMessage}"))
                println("KMM Debug: Kategori kaydedilirken hata: ${e.localizedMessage}")
            } finally {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }
}
