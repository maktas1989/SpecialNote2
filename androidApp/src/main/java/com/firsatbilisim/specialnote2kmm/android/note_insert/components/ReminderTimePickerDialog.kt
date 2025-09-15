package com.firsatbilisim.specialnote2kmm.android.note_insert.components

import android.app.TimePickerDialog
import android.widget.TimePicker
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.firsatbilisim.specialnote2kmm.domain.time.DateTimeUtil
import kotlinx.datetime.Instant
import kotlinx.datetime.toLocalDateTime

@Composable
fun ReminderTimePickerDialog(
    initialTimeMillis: Long,
    onTimeSelected: (hour: Int, minute: Int) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    // initialTimeMillis'i LocalDateTime objesine çeviriyoruz
    val initialDateTime = Instant.fromEpochMilliseconds(initialTimeMillis).toLocalDateTime(DateTimeUtil.currentSystemTimeZone())

    // Android'in yerleşik TimePickerDialog'unu kullanıyoruz
    TimePickerDialog(
        context,
        { _: TimePicker, hourOfDay: Int, minute: Int ->
            // Kullanıcı saat seçtiğinde, seçilen saat ve dakikayı ViewModel'e gönderiyoruz
            onTimeSelected(hourOfDay, minute)
        },
        initialDateTime.hour,
        initialDateTime.minute,
        true // true = 24 saatlik format, false = AM/PM formatı
    ).apply {
        // Dialog kapatıldığında ViewModel'e haber veriyoruz
        setOnDismissListener { onDismiss() }
        show() // Dialog'u göster
    }
}