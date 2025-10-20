package com.firsatbilisim.specialnote2kmm.domain.repository

import com.firsatbilisim.specialnote2kmm.domain.model.NoteModel
import kotlinx.coroutines.flow.Flow
import kotlinx.datetime.LocalDateTime

interface NoteDataSource {
    suspend fun insertNote(noteModel: NoteModel): Long
    fun getAllNotes(): Flow<List<NoteModel>>
    suspend fun getNotesById(id: Long): NoteModel?
    suspend fun getNotesByCategoryId(categoryId: Long): List<NoteModel>
    suspend fun updateNoteById(noteModel: NoteModel)
    suspend fun deleteNoteById(id: Long)
    //suspend fun getNotesWithReminders(): List<Note>

    suspend fun updateReminderForNote(
        reminderTime: LocalDateTime?,
        isReminderSet: Boolean,
        reminderRequestId: Long?,
        noteId: Long
    )
}