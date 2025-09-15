package com.firsatbilisim.specialnote2kmm.android.notification

import android.Manifest
import android.annotation.SuppressLint
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.net.Uri // 🔥 Bu import'u ekle!
import android.os.Build
import android.util.Log
import androidx.core.app.ActivityCompat
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import com.firsatbilisim.specialnote2kmm.other_files.R
import com.firsatbilisim.specialnote2kmm.other_files.MainActivity

class NotificationReceiver : BroadcastReceiver() {

    companion object {
        private const val CHANNEL_ID = "special_note_channel"
        private const val CHANNEL_NAME = "Özel Not Hatırlatıcıları"
        private const val CHANNEL_DESCRIPTION = "Önemli notlar için hatırlatıcılar"
    }

    override fun onReceive(context: Context?, intent: Intent?) {
        if (context == null || intent == null) return

        val title = intent.getStringExtra("EXTRA_TITLE") ?: "Hatırlatıcı"
        val content = intent.getStringExtra("EXTRA_CONTENT") ?: "Zamanı geldi!"
        val notificationId = intent.getIntExtra("EXTRA_NOTIFICATION_ID", 0) // Bu, AlarmScheduler'dan gelen reminderRequestId

        // 🔥 BURASI KRİTİK: Gerçek Note ID ve Category ID'yi al
        val noteId = intent.getLongExtra("EXTRA_NOTE_ID", -1L)
        val categoryId = intent.getLongExtra("EXTRA_CATEGORY_ID", -1L)

        Log.d("NotificationReceiver", "Bildirim verileri: ID=$notificationId, Başlık=$title, Not ID=$noteId, Kategori ID=$categoryId")

        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
            val hasPermission = ActivityCompat.checkSelfPermission(
                context,
                Manifest.permission.POST_NOTIFICATIONS
            ) == PackageManager.PERMISSION_GRANTED
            if (!hasPermission) {
                Log.e("NotificationReceiver", "POST_NOTIFICATIONS izni yok.")
                return
            }
        }

        val notificationManager = NotificationManagerCompat.from(context)
        createNotificationChannel(context, notificationManager)

        // 🔥🔥🔥 BURASI KRİTİK DEĞİŞİKLİK: Deep link URI'si oluştur! 🔥🔥🔥
        val notificationIntent: Intent

        if (noteId != -1L && categoryId != -1L) {
            // Eğer noteId ve categoryId geçerliyse, deep link ile not detayına git
            val deepLinkUri = "android-app://com.firsatbilisim.specialnote2kmm/note_update/$noteId/$categoryId"
            notificationIntent = Intent(Intent.ACTION_VIEW, Uri.parse(deepLinkUri)).apply {
                flags = Intent.FLAG_ACTIVITY_SINGLE_TOP or Intent.FLAG_ACTIVITY_CLEAR_TASK or Intent.FLAG_ACTIVITY_NEW_TASK
            }
            Log.d("NotificationReceiver", "Deep link URI oluşturuldu: $deepLinkUri")
        } else {
            // Not ID'si veya Kategori ID'si yoksa, sadece ana ekrana yönlendir.
            // Bu durumda not detayı açılmaz, uygulama ana ekrandan başlar.
            Log.w("NotificationReceiver", "Note ID veya Category ID eksik, ana ekrana yönlendiriliyor.")
            notificationIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TASK
            }
        }

        val pendingIntent = PendingIntent.getActivity(
            context,
            notificationId, // Alarm Request ID'yi kullanmaya devam et
            notificationIntent,
            PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        )

        val builder = NotificationCompat.Builder(context, CHANNEL_ID)
            .setSmallIcon(R.drawable.ic_app_notification)
            .setContentTitle(title)
            .setContentText(content)
            .setPriority(NotificationCompat.PRIORITY_HIGH)
            .setAutoCancel(true)
            .setContentIntent(pendingIntent)
            .setCategory(NotificationCompat.CATEGORY_REMINDER)

        notificationManager.notify(notificationId, builder.build())
    }

    @SuppressLint("ObsoleteSdkInt")
    private fun createNotificationChannel(
        context: Context,
        notificationManager: NotificationManagerCompat
    ) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val channel = NotificationChannel(
                CHANNEL_ID,
                CHANNEL_NAME,
                NotificationManager.IMPORTANCE_HIGH
            ).apply {
                description = CHANNEL_DESCRIPTION
            }
            val systemNotificationManager =
                context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            systemNotificationManager.createNotificationChannel(channel)
        }
    }
}