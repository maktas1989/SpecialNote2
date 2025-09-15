package com.firsatbilisim.specialnote2kmm.domain.notification

interface AlarmScheduler {
    fun scheduleAlarm(timeInMillis: Long, title: String, content: String, id: Int, noteId: Long, categoryId: Long)
    fun cancelAlarm(id: Int)
}