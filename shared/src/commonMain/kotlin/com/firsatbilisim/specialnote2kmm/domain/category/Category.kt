package com.firsatbilisim.specialnote2kmm.domain.category

import com.firsatbilisim.specialnote2kmm.design.*
import com.firsatbilisim.specialnote2kmm.domain.time.LocalDateTimeSerializer
import kotlinx.datetime.LocalDateTime
import kotlinx.serialization.Serializable


@Serializable
data class Category(
    val id: Long?,
    val title: String,
    val colorHex: Long,
    @Serializable(with = LocalDateTimeSerializer::class)
    val createdAt: LocalDateTime
) {
    companion object {
        private val colors = listOf(NoteRedOrangeHex, NoteRedPinkHex, NoteLightGreenHex, NoteBabyBlueHex, NoteVioletHex)
        fun generateRandomColor() = colors.random()
    }
}