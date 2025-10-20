// shared/src/commonMain/kotlin/com/firsatbilisim.specialnote2kmm.data.note.NoteMappers.kt
package com.firsatbilisim.specialnote2kmm.data.mapper

import com.firsatbilisim.specialnote2kmm.domain.model.NoteModel
import database.NoteEntity
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

fun NoteEntity.toNote(): NoteModel {
    return NoteModel(
        id = id,
        categoryId = categoryId,
        title = title,
        content = content,
        colorHex = colorHex,
        createdAt = Json.decodeFromString(createdAt),
        updatedAt = updatedAt?.let { Json.decodeFromString(it) },
        reminderTime = reminderTime?.let { Json.decodeFromString(it) },
        isReminderSet = isReminderSet == 1L,
        reminderRequestId = reminderRequestId
    )
}

fun NoteModel.toNoteEntity(): NoteEntity {
    return NoteEntity(
        id = id ?: 0,
        categoryId = categoryId,
        title = title,
        content = content,
        colorHex = colorHex,
        createdAt = Json.encodeToString(createdAt),
        updatedAt = updatedAt?.let { Json.encodeToString(it) },
        reminderTime = reminderTime?.let { Json.encodeToString(it) },
        isReminderSet = if (isReminderSet) 1L else 0L,
        reminderRequestId = reminderRequestId
    )
}