package com.firsatbilisim.specialnote2kmm.android.note_list

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.firsatbilisim.specialnote2kmm.domain.category.CategoryDataSource
import com.firsatbilisim.specialnote2kmm.domain.note.Note
import com.firsatbilisim.specialnote2kmm.domain.note.NoteDataSource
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
class NoteListViewModel @Inject constructor(
    private val noteDataSource: NoteDataSource,
    private val categoryDataSource: CategoryDataSource,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val _state = MutableStateFlow(NoteListState())
    val state = _state.asStateFlow()

    private val _eventFlow = Channel<UiEvent>()
    val eventFlow = _eventFlow.receiveAsFlow()

    private var allNotesCache: List<Note> = emptyList()

    init {
        savedStateHandle.get<Long>("categoryId")?.let { id ->
            _state.update { it.copy(selectedCategoryId = if (id == -1L) null else id) }
        }
        loadNotesAndCategories()
    }

    fun loadNotesAndCategories() {
        if (_state.value.isLoading) return

        _state.update { it.copy(isLoading = true, errorMessage = null) }

        viewModelScope.launch {
            try {
                _state.update { it.copy(categories = categoryDataSource.getAllCategories()) }
                allNotesCache = noteDataSource.getAllNotes()
                filterNotes()
            } catch (e: Exception) {
                _state.update { it.copy(isLoading = false, errorMessage = "Veri yüklenirken hata oluştu: ${e.localizedMessage}") }
                _eventFlow.send(UiEvent.ShowToast("Veri yüklenirken hata oluştu: ${e.localizedMessage}"))
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    private fun filterNotes() {
        _state.update { currentState ->
            val notesToShow = if (currentState.selectedCategoryId == null) {
                allNotesCache
            } else {
                allNotesCache.filter { it.categoryId == currentState.selectedCategoryId }
            }

            val filteredBySearch = if (currentState.searchText.isBlank()) {
                notesToShow
            } else {
                notesToShow.filter {
                    it.title.contains(currentState.searchText, ignoreCase = true) ||
                            it.content.contains(currentState.searchText, ignoreCase = true)
                }
            }
            currentState.copy(notes = filteredBySearch)
        }
    }

    // Arama sorgusu değiştiğinde çağrılır
    fun onSearchTextChange(query: String) {
        _state.update { it.copy(searchText = query) }
        filterNotes()
    }

    // Arama çubuğunun aktiflik durumu değiştiğinde çağrılır
    fun onSearchActiveChange(isActive: Boolean) {
        _state.update { it.copy(isSearchActive = isActive) }
        if (!isActive) {
            _state.update { it.copy(searchText = "") }
            filterNotes()
        }
    }

    fun deleteNoteById(noteId: Long) {
        viewModelScope.launch {
            _state.update { it.copy(isLoading = true, errorMessage = null) }
            try {
                noteDataSource.deleteNoteById(noteId)
                _eventFlow.send(UiEvent.ShowToast("Not başarıyla silindi."))
                _state.update { it.copy(isLoading = false) }
                loadNotesAndCategories()
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Not silinirken hata oluştu: ${e.localizedMessage}"
                    )
                }
                _eventFlow.send(UiEvent.ShowToast("Not silinirken hata oluştu: ${e.localizedMessage}"))
            }
        }
    }

    fun onCategorySelected(categoryId: Long?) {
        _state.update { it.copy(selectedCategoryId = categoryId) }
        filterNotes()
    }
}