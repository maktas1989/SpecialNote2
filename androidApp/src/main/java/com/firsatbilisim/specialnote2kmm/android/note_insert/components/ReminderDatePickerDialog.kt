package com.firsatbilisim.specialnote2kmm.android.note_insert.components

import android.app.DatePickerDialog
import android.widget.DatePicker
import androidx.compose.runtime.Composable
import androidx.compose.ui.platform.LocalContext
import com.firsatbilisim.specialnote2kmm.domain.time.DateTimeUtil
import kotlinx.datetime.Instant
import kotlinx.datetime.toLocalDateTime

@Composable
fun ReminderDatePickerDialog(
    initialDateMillis: Long,
    onDateSelected: (Long?) -> Unit,
    onDismiss: () -> Unit
) {
    val context = LocalContext.current
    val initialDateTime = Instant.fromEpochMilliseconds(initialDateMillis).toLocalDateTime(DateTimeUtil.currentSystemTimeZone())

    DatePickerDialog(
        context,
        { _: DatePicker, year: Int, month: Int, dayOfMonth: Int ->
            val selectedDateWithCurrentTimeMillis = DateTimeUtil.combineDateAndZeroTimeMillis(
                year = year,
                monthNumber = month + 1,
                dayOfMonth = dayOfMonth
            )
            onDateSelected(selectedDateWithCurrentTimeMillis)
        },
        initialDateTime.year,
        initialDateTime.monthNumber - 1,
        initialDateTime.dayOfMonth
    ).apply {
        setOnDismissListener { onDismiss() }
        show()
    }
}