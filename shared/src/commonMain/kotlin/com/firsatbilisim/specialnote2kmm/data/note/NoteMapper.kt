// shared/src/commonMain/kotlin/com/firsatbilisim.specialnote2kmm.data.note.NoteMappers.kt
package com.firsatbilisim.specialnote2kmm.data.note

import com.firsatbilisim.specialnote2kmm.domain.note.Note
import database.NoteEntity
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

fun NoteEntity.toNote(): Note {
    return Note(
        id = id,
        categoryId = categoryId,
        title = title,
        content = content,
        colorHex = colorHex,
        createdAt = Json.decodeFromString(createdAt),
        updatedAt = updatedAt?.let { Json.decodeFromString(it) },
        reminderTime = reminderTime?.let { Json.decodeFromString(it) },
        isReminderSet = isReminderSet == 1L, // Long'dan Boolean'a dönüşüm
        reminderRequestId = reminderRequestId // 🔥 BURADA DÖNÜŞÜM YOK! DİREKT ATAMA.
    )
}

fun Note.toNoteEntity(): NoteEntity {
    return NoteEntity(
        id = id ?: 0,
        categoryId = categoryId,
        title = title,
        content = content,
        colorHex = colorHex,
        createdAt = Json.encodeToString(createdAt),
        updatedAt = updatedAt?.let { Json.encodeToString(it) },
        reminderTime = reminderTime?.let { Json.encodeToString(it) },
        isReminderSet = if (isReminderSet) 1L else 0L, // Boolean'dan Long'a dönüşüm
        reminderRequestId = reminderRequestId // 🔥 BURADA DÖNÜŞÜM YOK! DİREKT ATAMA.
    )
}