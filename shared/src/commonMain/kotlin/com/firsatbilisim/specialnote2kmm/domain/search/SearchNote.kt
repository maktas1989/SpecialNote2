package com.firsatbilisim.specialnote2kmm.domain.search

import com.firsatbilisim.specialnote2kmm.domain.model.NoteModel
import com.firsatbilisim.specialnote2kmm.utils.DateTimeUtil

class SearchNote {
    fun execute(noteModels: List<NoteModel>, query: String): List<NoteModel> {
        if (query.isBlank()) {
            return noteModels
        }
        return noteModels.filter {
            it.title.trim().lowercase().contains(query.lowercase()) || it.content.trim().lowercase().contains(query.lowercase())
        }.sortedBy {
            DateTimeUtil.toEpochMilliseconds(it.createdAt)
        }
    }
}