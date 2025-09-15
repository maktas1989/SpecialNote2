package com.firsatbilisim.specialnote2kmm.android.note_update

data class NoteUpdateState(
    val title: String = "",
    val content: String = "",
    val noteColor: Long = 0xFFFFFFL,
    val isReminderActive: Boolean = false,
    val selectedReminderDateMillis: Long? = null,
    val showDatePicker: Boolean = false,
    val showTimePicker: Boolean = false,
    val reminderRequestId: Long? = null,
    val errorMessage: String? = null,
    val isLoading: Boolean = false
)
