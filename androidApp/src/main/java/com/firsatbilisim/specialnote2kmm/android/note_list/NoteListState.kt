package com.firsatbilisim.specialnote2kmm.android.note_list

import com.firsatbilisim.specialnote2kmm.domain.category.Category
import com.firsatbilisim.specialnote2kmm.domain.note.Note

data class NoteListState(
    val notes: List<Note> = emptyList(),
    val searchText: String = "",
    val isSearchActive: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val categories: List<Category> = emptyList(),
    val selectedCategoryId: Long? = null
)