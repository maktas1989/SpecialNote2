package com.firsatbilisim.specialnote2kmm.android.note_list

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.firsatbilisim.specialnote2kmm.domain.model.NoteModel
import com.firsatbilisim.specialnote2kmm.domain.usecase.categories.GetAllCategoriesFlowUseCase
import com.firsatbilisim.specialnote2kmm.domain.usecase.notes.DeleteNoteUseCase
import com.firsatbilisim.specialnote2kmm.domain.usecase.notes.GetAllNotesFlowUseCase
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
class NoteListViewModel @Inject constructor(
    private val getAllNotesFlowUseCase: GetAllNotesFlowUseCase,
    private val deleteNote: DeleteNoteUseCase,
    private val getAllCategories: GetAllCategoriesFlowUseCase,
    private val savedStateHandle: SavedStateHandle
) : ViewModel() {
    private val _state = MutableStateFlow(NoteListState())
    val state = _state.asStateFlow()

    private val _eventFlow = Channel<UiEvent>()
    val eventFlow = _eventFlow.receiveAsFlow()

    private var notesCache: List<NoteModel> = emptyList()

    init {
        savedStateHandle.get<Long>("categoryId")?.let { id ->
            _state.update { it.copy(selectedCategoryId = if (id == -1L) null else id) }
        }

        _state.update { it.copy(isLoading = true, errorMessage = null) }

        getAllCategories.invoke()
            .onEach { categories ->
                _state.update { it.copy(categories = categories) }
            }
            .catch { e ->
                _eventFlow.send(UiEvent.ShowToast("Kategoriler yüklenirken hata oluştu: ${e.localizedMessage}"))
            }
            .launchIn(viewModelScope)

        getAllNotesFlowUseCase.invoke()
            .onEach { incomingNotes ->
                notesCache = incomingNotes
                filterNotes(incomingNotes)
            }
            .catch { e ->
                _state.update { it.copy(isLoading = false, errorMessage = "Notlar yüklenirken hata oluştu: ${e.localizedMessage}") }
                _eventFlow.send(UiEvent.ShowToast("Notlar yüklenirken hata oluştu: ${e.localizedMessage}"))
            }
            .launchIn(viewModelScope)
    }

    private fun filterNotes(allNotes: List<NoteModel>) {
        _state.update { currentState ->
            val notesToShow = if (currentState.selectedCategoryId == null) {
                allNotes
            } else {
                allNotes.filter { it.categoryId == currentState.selectedCategoryId }
            }

            val filteredBySearch = if (currentState.searchText.isBlank()) {
                notesToShow
            } else {
                notesToShow.filter {
                    it.title.contains(currentState.searchText, ignoreCase = true) ||
                            it.content.contains(currentState.searchText, ignoreCase = true)
                }
            }
            currentState.copy(
                notes = filteredBySearch,
                isLoading = false
            )
        }
    }

    private fun filterNotes() {
        filterNotes(notesCache)
    }

    fun onSearchTextChange(query: String) {
        _state.update { it.copy(searchText = query) }
        filterNotes()
    }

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
                deleteNote.invoke(noteId)
                _eventFlow.send(UiEvent.ShowToast("Not başarıyla silindi."))
            } catch (e: Exception) {
                _state.update {
                    it.copy(
                        isLoading = false,
                        errorMessage = "Not silinirken hata oluştu: ${e.localizedMessage}"
                    )
                }
                _eventFlow.send(UiEvent.ShowToast("Not silinirken hata oluştu: ${e.localizedMessage}"))
            } finally {
                _state.update { it.copy(isLoading = false) }
            }
        }
    }

    fun onCategorySelected(categoryId: Long?) {
        _state.update { it.copy(selectedCategoryId = categoryId) }
        filterNotes()
    }
}