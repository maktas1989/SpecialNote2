// shared/src/commonMain/kotlin/com/firsatbilisim/specialnote2kmm/domain/note/NoteDataSource.kt
package com.firsatbilisim.specialnote2kmm.domain.note

import kotlinx.datetime.LocalDateTime

interface NoteDataSource {
    suspend fun insertNote(note: Note): Long
    suspend fun getAllNotes(): List<Note>
    suspend fun getNotesById(id: Long): Note?
    suspend fun getNotesByCategoryId(categoryId: Long): List<Note>
    suspend fun updateNoteById(note: Note)
    suspend fun deleteNoteById(id: Long)
    //suspend fun getNotesWithReminders(): List<Note> // Bu da olmalıydı

    suspend fun updateReminderForNote(
        reminderTime: LocalDateTime?,
        isReminderSet: Boolean,
        reminderRequestId: Long?,
        noteId: Long
    )
}