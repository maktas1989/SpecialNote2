package com.firsatbilisim.specialnote2kmm.android.note_list

import com.firsatbilisim.specialnote2kmm.domain.model.CategoryModel
import com.firsatbilisim.specialnote2kmm.domain.model.NoteModel

data class NoteListState(
    val notes: List<NoteModel> = emptyList(),
    val searchText: String = "",
    val isSearchActive: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val categories: List<CategoryModel> = emptyList(),
    val selectedCategoryId: Long? = null
)