package com.firsatbilisim.specialnote2kmm.android.notification

import android.annotation.SuppressLint
import android.app.AlarmManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.util.Log
import com.firsatbilisim.specialnote2kmm.domain.notification.AlarmScheduler
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject

class AndroidAlarmScheduler @Inject constructor(
    @ApplicationContext private val context: Context
) : AlarmScheduler {

    private val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

    @SuppressLint("ScheduleExactAlarm", "MissingPermission")
    override fun scheduleAlarm(
        timeInMillis: Long,
        title: String,
        content: String,
        id: Int,
        noteId: Long,
        categoryId: Long
    ) {
        Log.d("AlarmScheduler", "Alarm kuruluyor: ID=$id, Zaman=${timeInMillis}, Başlık=$title, İçerik=$content")
        val intent = Intent(context, NotificationReceiver::class.java).apply {
            putExtra("EXTRA_TITLE", title)
            putExtra("EXTRA_CONTENT", content)
            putExtra("EXTRA_NOTIFICATION_ID", id) // Bu hatırlatıcı isteği ID'si
            putExtra("EXTRA_NOTE_ID", noteId)
            putExtra("EXTRA_CATEGORY_ID", categoryId)
        }

        val pendingIntent = PendingIntent.getBroadcast(
            context,
            id?.toInt() ?: 0,
            intent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        alarmManager.setExactAndAllowWhileIdle(
            AlarmManager.RTC_WAKEUP,
            timeInMillis,
            pendingIntent
        )
    }

    override fun cancelAlarm(id: Int) { // 🔥 id zaten Long
        val intent = Intent(context, NotificationReceiver::class.java)
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            id.toInt(), // 🔥 BURADA toInt() ekledik! PendingIntent Int bekler.
            intent,
            PendingIntent.FLAG_NO_CREATE or PendingIntent.FLAG_IMMUTABLE
        )
        pendingIntent?.let {
            alarmManager.cancel(it)
            it.cancel()
        }
    }
}