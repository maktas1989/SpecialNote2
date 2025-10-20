package com.firsatbilisim.specialnote2kmm.utils

import kotlinx.datetime.Clock
import kotlinx.datetime.Instant
import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.LocalTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toInstant
import kotlinx.datetime.toLocalDateTime

object DateTimeUtil {

    fun currentSystemTimeZone(): TimeZone {
        return TimeZone.Companion.currentSystemDefault()
    }

    fun createLocalDateTime(
        year: Int,
        month: Int,
        dayOfMonth: Int,
        hour: Int,
        minute: Int,
        second: Int = 0, // Varsayılan saniye değeri ekledik
        nanosecond: Int = 0 // Varsayılan nanosaniye değeri ekledik
    ): LocalDateTime {
        val date = LocalDate(year, month, dayOfMonth)
        val time = LocalTime(hour, minute, second, nanosecond)
        return LocalDateTime(date, time)
    }

    fun now(): LocalDateTime {
        return Clock.System.now().toLocalDateTime(currentSystemTimeZone())
    }

    fun toEpochMilliseconds(dateTime: LocalDateTime, timeZone: TimeZone = currentSystemTimeZone()): Long {
        return dateTime.toInstant(timeZone).toEpochMilliseconds()
    }

    // YENİ EKLEYECEĞİN FONKSİYON: Swift'in kullanacağı helper
    fun getCurrentSystemTimeZone(): TimeZone {
        return TimeZone.Companion.currentSystemDefault()
    }

    fun toLocalDateTime(epochMillis: Long?, timeZone: TimeZone = currentSystemTimeZone()): LocalDateTime {
        return Instant.Companion.fromEpochMilliseconds(epochMillis!!).toLocalDateTime(timeZone)
    }

    fun formatNoteDate(dateTime: LocalDateTime): String {
        val month = dateTime.month.name.lowercase().take(3).replaceFirstChar { it.uppercase() }
        val day = if(dateTime.dayOfMonth < 10) "0${dateTime.dayOfMonth}" else "${dateTime.dayOfMonth}"
        val year = dateTime.year

        return "$month $day, $year"
    }

    fun formatNoteTime(dateTime: LocalDateTime): String {
        val hour = if(dateTime.hour < 10) "0${dateTime.hour}" else "${dateTime.hour}"
        val minute = if(dateTime.minute < 10) "0${dateTime.minute}" else "${dateTime.minute}"
        return "$hour:$minute"
    }

    fun formatNoteTime(epochMillis: Long?): String {
        if (epochMillis == null) {
            return ""
        }
        val dateTime = toLocalDateTime(epochMillis, currentSystemTimeZone())
        return formatNoteTime(dateTime)
    }

    fun combineDateAndZeroTimeMillis(
        year: Int,
        monthNumber: Int,
        dayOfMonth: Int,
        timeZone: TimeZone = currentSystemTimeZone()
    ): Long {
        val combinedDateTime = LocalDateTime(
            year = year,
            monthNumber = monthNumber,
            dayOfMonth = dayOfMonth,
            hour = 0,
            minute = 0,
            second = 0,
            nanosecond = 0
        )
        return toEpochMilliseconds(combinedDateTime, timeZone)
    }

    fun nowEpochMillis(): Long {
        return Clock.System.now().toEpochMilliseconds()
    }

    fun formatNoteDateTimeTurkish(dateTime: LocalDateTime): String {
        val day = dateTime.dayOfMonth.toString().padStart(2, '0')
        val month = dateTime.monthNumber.toString().padStart(2, '0')
        val year = dateTime.year
        val hour = dateTime.hour.toString().padStart(2, '0')
        val minute = dateTime.minute.toString().padStart(2, '0')

        return "$day.$month.$year $hour:$minute"
    }


}