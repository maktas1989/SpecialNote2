package com.firsatbilisim.specialnote2kmm.domain.usecase.notes

import com.firsatbilisim.specialnote2kmm.domain.model.NoteModel
import com.firsatbilisim.specialnote2kmm.domain.repository.NoteDataSource

class SaveNoteUseCase(
    private val sqlDelightNoteDataSource: NoteDataSource
) {
    suspend operator fun invoke(noteModel: NoteModel): Long {
        return if (noteModel.id == null) {
            sqlDelightNoteDataSource.insertNote(noteModel)
        } else {
            sqlDelightNoteDataSource.updateNoteById(noteModel)
            noteModel.id
        }
    }
}