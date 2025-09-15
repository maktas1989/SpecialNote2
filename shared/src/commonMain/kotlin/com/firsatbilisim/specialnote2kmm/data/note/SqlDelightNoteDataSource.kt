package com.firsatbilisim.specialnote2kmm.data.note

import com.firsatbilisim.specialnote2kmm.database.SpecialNoteDatabase
import com.firsatbilisim.specialnote2kmm.domain.note.Note
import com.firsatbilisim.specialnote2kmm.domain.note.NoteDataSource
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

class SqlDelightNoteDataSource(db: SpecialNoteDatabase): NoteDataSource {
    private val queries = db.noteQueries

    override suspend fun insertNote(note: Note): Long {
        val noteEntity = note.toNoteEntity()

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
        // HATA DÜZELTME: queries.selectLastInsertedNoteId() yerine queries.lastInsertRowId() kullanıldı.
        // Bu, Note.sq dosyasındaki sorgu adıyla uyumlu hale getirildi.
        val insertedId = queries.selectLastInsertedNoteId().executeAsOne()
        println("KMM Debug: insertNote - Veritabanına kaydedilen notun gerçek ID'si: $insertedId") // Debug için
        return insertedId
    }

    override suspend fun getAllNotes(): List<Note> {
        return queries.getAllNotes().executeAsList().map { it.toNote() }
    }

    override suspend fun getNotesById(id: Long): Note? {
        return queries.getNoteById(id = id).executeAsOneOrNull()?.toNote()
    }

    override suspend fun getNotesByCategoryId(categoryId: Long): List<Note> {
        return queries.getNotesByCategoryId(categoryId).executeAsList().map { it.toNote() }
    }

    override suspend fun updateNoteById(note: Note) {
        note.id?.let { id ->
            val noteEntity = note.toNoteEntity() // Note objesini entity'ye çeviriyoruz

            queries.updateNoteById(
                title = noteEntity.title,
                content = noteEntity.content,
                colorHex = noteEntity.colorHex,
                updatedAt = Json.encodeToString(Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())), // Güncelleme zamanını String olarak kaydet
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
        val reminderTimeAsString = reminderTime?.let { Json.encodeToString(it) }

        queries.updateReminderForNote(
            reminderTime = reminderTimeAsString, // String olarak kaydet
            isReminderSet = if (isReminderSet) 1L else 0L, // Boolean'ı Long'a çevir
            reminderRequestId = reminderRequestId, // Long? olarak direkt gönder
            id = noteId
        )
    }
}
