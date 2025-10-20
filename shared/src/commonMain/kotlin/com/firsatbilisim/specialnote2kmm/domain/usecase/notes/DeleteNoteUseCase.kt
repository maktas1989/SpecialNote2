package com.firsatbilisim.specialnote2kmm.domain.usecase.notes

import com.firsatbilisim.specialnote2kmm.domain.repository.NoteDataSource

class DeleteNoteUseCase(
    private val sqlDelightNoteDataSource: NoteDataSource
) {
    suspend operator fun invoke(id: Long) {
        sqlDelightNoteDataSource.deleteNoteById(id)
    }
}