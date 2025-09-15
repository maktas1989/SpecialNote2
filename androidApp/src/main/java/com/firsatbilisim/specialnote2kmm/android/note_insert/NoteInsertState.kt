package com.firsatbilisim.specialnote2kmm.android.note_insert

data class NoteInsertState(
    val categoryId: Long = -1L, // categoryId'yi ekledik
    val title: String = "",
    val content: String = "",
    val noteColor: Long = 0xFFFFFF,
    val selectedReminderDateMillis: Long? = null,
    val isReminderActive: Boolean = false,
    val showDatePicker: Boolean = false,
    val showTimePicker: Boolean = false,
    val isLoading: Boolean = false, // Yeni eklendi
    val errorMessage: String? = null // Yeni eklendi
)