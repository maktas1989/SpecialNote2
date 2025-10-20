package com.firsatbilisim.specialnote2kmm.domain.model

import com.firsatbilisim.specialnote2kmm.utils.NoteBabyBlueHex
import com.firsatbilisim.specialnote2kmm.utils.NoteLightGreenHex
import com.firsatbilisim.specialnote2kmm.utils.NoteRedOrangeHex
import com.firsatbilisim.specialnote2kmm.utils.NoteRedPinkHex
import com.firsatbilisim.specialnote2kmm.utils.NoteVioletHex
import com.firsatbilisim.specialnote2kmm.utils.LocalDateTimeSerializer
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable

@Serializable
data class NoteModel(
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
    companion object Companion {
        private val colors = listOf(
            NoteRedOrangeHex,
            NoteRedPinkHex,
            NoteLightGreenHex,
            NoteBabyBlueHex,
            NoteVioletHex
        )
        fun generateRandomColor() = colors.random()
    }
}