package com.firsatbilisim.specialnote2kmm.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.firsatbilisim.specialnote2kmm.data.mapper.toNote
import com.firsatbilisim.specialnote2kmm.data.mapper.toNoteEntity
import com.firsatbilisim.specialnote2kmm.database.SpecialNoteDatabase
import com.firsatbilisim.specialnote2kmm.domain.model.NoteModel
import com.firsatbilisim.specialnote2kmm.domain.repository.NoteDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class SqlDelightNoteDataSource(db: SpecialNoteDatabase): NoteDataSource {
    private val queries = db.noteQueries

    override suspend fun insertNote(noteModel: NoteModel): Long {
        val noteEntity = noteModel.toNoteEntity()

        queries.insertNote(
            categoryId = noteEntity.categoryId,
            title = noteEntity.title,
            content = noteEntity.content,
            colorHex = noteEntity.colorHex,
            createdAt = noteEntity.createdAt,
            updatedAt = noteEntity.updatedAt,
            reminderTime = noteEntity.reminderTime,
            isReminderSet = noteEntity.isReminderSet,
            reminderRequestId = noteEntity.reminderRequestId
        )
        val insertedId = queries.selectLastInsertedNoteId().executeAsOne()
        println("KMM Debug: insertNote - Veritabanına kaydedilen notun gerçek ID'si: $insertedId") // Debug için
        return insertedId
    }

    override fun getAllNotes(): Flow<List<NoteModel>> {
        return queries.getAllNotes().asFlow().mapToList(Dispatchers.IO).map { noteEntities ->
            noteEntities.map { it.toNote() }
        }
    }

    override suspend fun getNotesById(id: Long): NoteModel? {
        return queries.getNoteById(id = id).executeAsOneOrNull()?.toNote()
    }

    override suspend fun getNotesByCategoryId(categoryId: Long): List<NoteModel> {
        return queries.getNotesByCategoryId(categoryId).executeAsList().map { it.toNote() }
    }

    override suspend fun updateNoteById(noteModel: NoteModel) {
        noteModel.id?.let { id ->
            val noteEntity = noteModel.toNoteEntity()

            queries.updateNoteById(
                title = noteEntity.title,
                content = noteEntity.content,
                colorHex = noteEntity.colorHex,
                updatedAt = Json.Default.encodeToString(Clock.System.now().toLocalDateTime(TimeZone.Companion.currentSystemDefault())), // Güncelleme zamanını String olarak kaydet
                reminderTime = noteEntity.reminderTime,
                isReminderSet = noteEntity.isReminderSet,
                reminderRequestId = noteEntity.reminderRequestId,
                id = id
            )
        }
    }

    override suspend fun deleteNoteById(id: Long) {
        queries.deleteNoteById(id = id)
    }

    override suspend fun updateReminderForNote(
        reminderTime: LocalDateTime?,
        isReminderSet: Boolean,
        reminderRequestId: Long?,
        noteId: Long
    ) {
        val reminderTimeAsString = reminderTime?.let { Json.Default.encodeToString(it) }

        queries.updateReminderForNote(
            reminderTime = reminderTimeAsString,
            isReminderSet = if (isReminderSet) 1L else 0L,
            reminderRequestId = reminderRequestId,
            id = noteId
        )
    }
}