package com.firsatbilisim.specialnote2kmm.domain.note

import com.firsatbilisim.specialnote2kmm.design.NoteBabyBlueHex
import com.firsatbilisim.specialnote2kmm.design.NoteLightGreenHex
import com.firsatbilisim.specialnote2kmm.design.NoteRedOrangeHex
import com.firsatbilisim.specialnote2kmm.design.NoteRedPinkHex
import com.firsatbilisim.specialnote2kmm.design.NoteVioletHex
import com.firsatbilisim.specialnote2kmm.domain.time.LocalDateTimeSerializer
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Serializable
data class Note(
    val id: Long?,
    val categoryId: Long,
    val title: String,
    val content: String,
    val colorHex: Long,
    @Serializable(with = LocalDateTimeSerializer::class)
    val createdAt: LocalDateTime,
    @Serializable(with = LocalDateTimeSerializer::class)
    val updatedAt: LocalDateTime?,
    val reminderTime: LocalDateTime?,
    val isReminderSet: Boolean,
    val reminderRequestId: Long?
) {
    companion object {
        private val colors = listOf(NoteRedOrangeHex, NoteRedPinkHex, NoteLightGreenHex, NoteBabyBlueHex, NoteVioletHex)
        fun generateRandomColor() = colors.random()
    }
}