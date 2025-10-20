package com.firsatbilisim.specialnote2kmm.domain.usecase.notes

import com.firsatbilisim.specialnote2kmm.domain.model.NoteModel
import com.firsatbilisim.specialnote2kmm.domain.repository.NoteDataSource
import kotlinx.coroutines.flow.Flow

class GetAllNotesFlowUseCase(
    private val sqlDelightNoteDataSource: NoteDataSource
) {
    operator fun invoke(): Flow<List<NoteModel>> {
        return sqlDelightNoteDataSource.getAllNotes()
    }
}