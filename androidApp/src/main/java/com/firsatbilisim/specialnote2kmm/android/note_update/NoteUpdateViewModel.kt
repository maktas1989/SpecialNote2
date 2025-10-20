package com.firsatbilisim.specialnote2kmm.android.note_update

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.firsatbilisim.specialnote2kmm.domain.model.NoteModel
import com.firsatbilisim.specialnote2kmm.domain.notification.AlarmScheduler
import com.firsatbilisim.specialnote2kmm.domain.repository.NoteDataSource
import com.firsatbilisim.specialnote2kmm.utils.DateTimeUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject
import kotlin.random.Random

sealed class UiEvent {
    data class ShowToast(val message: String) : UiEvent()
    object NoteUpdated : UiEvent()
    object NoteDeleted : UiEvent()
}

@HiltViewModel
class NoteUpdateViewModel @Inject constructor(
    private val noteDataSource: NoteDataSource,
    private val savedStateHandle: SavedStateHandle,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    private val existingNoteId: Long = savedStateHandle.get<Long>("noteId") ?: -1L
    private val currentCategoryId: Long = savedStateHandle.get<Long>("categoryId") ?: -1L

    private val _state = MutableStateFlow(NoteUpdateState(
        isLoading = true,
        errorMessage = null
    ))
    val state: StateFlow<NoteUpdateState> = _state.asStateFlow()

    private val _eventFlow = Channel<UiEvent>()
    val eventFlow = _eventFlow.receiveAsFlow()

    init {
        if (existingNoteId != -1L) {
            viewModelScope.launch {
                _state.value = _state.value.copy(isLoading = true, errorMessage = null)
                try {
                    val note = noteDataSource.getNotesById(existingNoteId)
                    if (note != null) {
                        _state.value = _state.value.copy(
                            title = note.title,
                            content = note.content,
                            noteColor = note.colorHex,
                            isReminderActive = note.isReminderSet,
                            selectedReminderDateMillis = note.reminderTime?.let {
                                DateTimeUtil.toEpochMilliseconds(it, DateTimeUtil.currentSystemTimeZone())
                            },
                            reminderRequestId = note.reminderRequestId,
                            isLoading = false
                        )
                    } else {
                        _state.value = _state.value.copy(
                            isLoading = false,
                            errorMessage = "Hata: Not bulunamadı."
                        )
                        _eventFlow.send(UiEvent.ShowToast("Güncellenecek not bulunamadı!"))
                    }
                } catch (e: Exception) {
                    _state.value = _state.value.copy(
                        isLoading = false,
                        errorMessage = "Hata: Not yüklenirken hata oluştu: ${e.localizedMessage}"
                    )
                    _eventFlow.send(UiEvent.ShowToast("Not yüklenirken hata oluştu: ${e.localizedMessage}"))
                }
            }
        } else {
            viewModelScope.launch {
                _state.value = _state.value.copy(
                    isLoading = false,
                    errorMessage = "Hata: Geçersiz not ID'si."
                )
                _eventFlow.send(UiEvent.ShowToast("Geçersiz not ID'si"))
            }
        }
    }

    fun onTitleChanged(text: String) {
        _state.value = _state.value.copy(title = text)
    }

    fun onContentChanged(text: String) {
        _state.value = _state.value.copy(content = text)
    }

    fun assignRandomNoteColor() {
        _state.value = _state.value.copy(noteColor = NoteModel.generateRandomColor())
    }

    fun onReminderActiveChange(isActive: Boolean) {
        _state.value = _state.value.copy(isReminderActive = isActive)
        if (!isActive) {
            _state.value = _state.value.copy(
                selectedReminderDateMillis = null,
                showDatePicker = false,
                showTimePicker = false
            )
            _state.value.reminderRequestId?.let { requestId ->
                alarmScheduler.cancelAlarm(requestId.toInt())
                println("NoteUpdateViewModel: Eski alarm iptal edildi (pasifize edildi): $requestId")
            }
            _state.value = _state.value.copy(reminderRequestId = null)
        } else {
            if (_state.value.selectedReminderDateMillis == null) {
                _state.value = _state.value.copy(selectedReminderDateMillis = DateTimeUtil.nowEpochMillis())
            }
        }
    }

    fun onDatePickerVisibilityChange(isVisible: Boolean) {
        _state.value = _state.value.copy(showDatePicker = isVisible)
    }

    fun onTimePickerVisibilityChange(isVisible: Boolean) {
        _state.value = _state.value.copy(showTimePicker = isVisible)
    }

    fun onSelectedReminderDate(dateMillis: Long?) {
        if (dateMillis == null) {
            _state.value = _state.value.copy(
                selectedReminderDateMillis = null,
                showDatePicker = false
            )
            return
        }

        val selectedDate = DateTimeUtil.toLocalDateTime(dateMillis, DateTimeUtil.currentSystemTimeZone()).date
        val currentCombinedDateTimeMillis = _state.value.selectedReminderDateMillis
        val selectedTime = if (currentCombinedDateTimeMillis != null) {
            DateTimeUtil.toLocalDateTime(currentCombinedDateTimeMillis, DateTimeUtil.currentSystemTimeZone()).time
        } else {
            LocalDateTime(1,1,1,0,0,0,0).time // Sadece saat bileşenini almak için
        }

        val combinedDateTime = LocalDateTime(
            year = selectedDate.year,
            monthNumber = selectedDate.monthNumber,
            dayOfMonth = selectedDate.dayOfMonth,
            hour = selectedTime.hour,
            minute = selectedTime.minute,
            second = selectedTime.second,
            nanosecond = selectedTime.nanosecond
        )

        _state.value = _state.value.copy(
            selectedReminderDateMillis = DateTimeUtil.toEpochMilliseconds(combinedDateTime, DateTimeUtil.currentSystemTimeZone()),
            showDatePicker = false
        )
    }

    fun onSelectedReminderTime(hour: Int, minute: Int) {
        val currentCombinedDateTimeMillis = _state.value.selectedReminderDateMillis
        val selectedDate = if (currentCombinedDateTimeMillis != null) {
            DateTimeUtil.toLocalDateTime(currentCombinedDateTimeMillis, DateTimeUtil.currentSystemTimeZone()).date
        } else {
            DateTimeUtil.toLocalDateTime(DateTimeUtil.nowEpochMillis(), DateTimeUtil.currentSystemTimeZone()).date
        }

        val combinedDateTime = LocalDateTime(
            year = selectedDate.year,
            monthNumber = selectedDate.monthNumber,
            dayOfMonth = selectedDate.dayOfMonth,
            hour = hour,
            minute = minute,
            second = 0,
            nanosecond = 0
        )

        _state.value = _state.value.copy(
            selectedReminderDateMillis = DateTimeUtil.toEpochMilliseconds(combinedDateTime, DateTimeUtil.currentSystemTimeZone()),
            showTimePicker = false
        )
    }

    fun updateNote() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMessage = null)

            val title = _state.value.title.trim()
            val content = _state.value.content.trim()
            val noteColor = _state.value.noteColor
            val isReminderActive = _state.value.isReminderActive
            val finalReminderTimeMillis = _state.value.selectedReminderDateMillis
            val currentReminderRequestId = _state.value.reminderRequestId

            if (title.isBlank() || content.isBlank()) {
                _state.value = _state.value.copy(isLoading = false, errorMessage = "Başlık ve içerik boş bırakılamaz.")
                _eventFlow.send(UiEvent.ShowToast("Başlık ve içerik boş bırakılamaz."))
                return@launch
            }

            val noteIdToUpdate = existingNoteId
            if (noteIdToUpdate == -1L) {
                _state.value = _state.value.copy(isLoading = false, errorMessage = "Güncelleme hatası: Geçersiz not ID'si.")
                _eventFlow.send(UiEvent.ShowToast("Güncelleme hatası: Geçersiz not ID'si."))
                return@launch
            }

            val currentNoteInDb = noteDataSource.getNotesById(noteIdToUpdate)
            if (currentNoteInDb == null) {
                _state.value = _state.value.copy(isLoading = false, errorMessage = "Güncellenecek not veritabanında bulunamadı.")
                _eventFlow.send(UiEvent.ShowToast("Güncellenecek not veritabanında bulunamadı."))
                return@launch
            }

            var finalReminderLocalDateTime: LocalDateTime? = null
            var finalReminderRequestId: Long? = currentReminderRequestId

            if (isReminderActive) {
                if (finalReminderTimeMillis == null) {
                    _state.value = _state.value.copy(isLoading = false, errorMessage = "Hatırlatıcı aktifse tarih ve saat seçimi zorunludur.")
                    _eventFlow.send(UiEvent.ShowToast("Hatırlatıcı aktifse tarih ve saat seçimi zorunludur."))
                    return@launch
                }
                finalReminderLocalDateTime = DateTimeUtil.toLocalDateTime(finalReminderTimeMillis, DateTimeUtil.currentSystemTimeZone())

                val now = Clock.System.now().toLocalDateTime(DateTimeUtil.currentSystemTimeZone())
                if (finalReminderLocalDateTime <= now) {
                    _state.value = _state.value.copy(isLoading = false, errorMessage = "Hatırlatıcı geçmiş bir zamana ayarlanamaz.")
                    _eventFlow.send(UiEvent.ShowToast("Hatırlatıcı geçmiş bir zamana ayarlanamaz." +
                            "\n Seçilen zaman: ${DateTimeUtil.formatNoteDateTimeTurkish(finalReminderLocalDateTime)}" +
                            "\n Şu anki zaman: ${DateTimeUtil.formatNoteDateTimeTurkish(now)}"))
                    return@launch
                }

                val oldReminderTimeEpochMillis: Long? = currentNoteInDb.reminderTime?.let {
                    DateTimeUtil.toEpochMilliseconds(it, DateTimeUtil.currentSystemTimeZone())
                }
                val newReminderTimeEpochMillis: Long = DateTimeUtil.toEpochMilliseconds(finalReminderLocalDateTime, DateTimeUtil.currentSystemTimeZone())

                if (finalReminderRequestId == null ||
                    oldReminderTimeEpochMillis != newReminderTimeEpochMillis ||
                    currentNoteInDb.reminderRequestId != finalReminderRequestId) {

                    // Eski alarmı iptal et (varsa)
                    currentNoteInDb.reminderRequestId?.let { requestId ->
                        alarmScheduler.cancelAlarm(requestId.toInt())
                        println("NoteUpdateViewModel: Eski alarm iptal edildi (zaman veya ID değişimi): $requestId")
                    }
                    // Yeni bir ID oluştur
                    finalReminderRequestId = Random.nextInt(1, Int.MAX_VALUE).toLong()
                    println("NoteUpdateViewModel: Yeni alarm ID'si oluşturuldu: $finalReminderRequestId")
                } else {
                    println("NoteUpdateViewModel: Alarm zamanı veya ID değişmedi, mevcut ID kullanıldı: $finalReminderRequestId")
                }

            } else { // Hatırlatıcı pasifse
                currentNoteInDb.reminderRequestId?.let { requestId ->
                    alarmScheduler.cancelAlarm(requestId.toInt())
                    println("NoteUpdateViewModel: Alarm kapatıldığı için iptal edildi: $requestId")
                }
                finalReminderLocalDateTime = null
                finalReminderRequestId = null
            }

            val updatedNote = currentNoteInDb.copy(
                id = noteIdToUpdate,
                title = title,
                content = content,
                colorHex = noteColor,
                reminderTime = finalReminderLocalDateTime,
                reminderRequestId = finalReminderRequestId,
                isReminderSet = isReminderActive,
                updatedAt = DateTimeUtil.now()
            )

            try {
                noteDataSource.updateNoteById(updatedNote)

                if (isReminderActive && finalReminderLocalDateTime != null && finalReminderRequestId != null) {
                    alarmScheduler.scheduleAlarm(
                        timeInMillis = DateTimeUtil.toEpochMilliseconds(finalReminderLocalDateTime, DateTimeUtil.currentSystemTimeZone()),
                        title = updatedNote.title,
                        content = updatedNote.content,
                        id = finalReminderRequestId.toInt(),
                        noteId = updatedNote.id!!,
                        categoryId = currentCategoryId
                    )
                    _eventFlow.send(UiEvent.ShowToast("Not ve hatırlatıcı başarıyla güncellendi!"))
                    println("NoteUpdateViewModel: Alarm kuruldu/güncellendi: Not ID: ${updatedNote.id}, Request ID: $finalReminderRequestId")
                } else {
                    _eventFlow.send(UiEvent.ShowToast("Not başarıyla güncellendi!"))
                }

                _eventFlow.send(UiEvent.NoteUpdated)
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, errorMessage = "Not güncellenirken bir hata oluştu: ${e.localizedMessage}")
                _eventFlow.send(UiEvent.ShowToast("Not güncellenirken bir hata oluştu: ${e.localizedMessage}"))
                println("NoteUpdateViewModel: Güncelleme hatası: ${e.stackTraceToString()}")
            } finally {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }

    fun deleteNote() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMessage = null)
            try {
                if (existingNoteId != -1L) {
                    // Notu silmeden önce hatırlatıcıyı iptal et
                    _state.value.reminderRequestId?.let { requestId ->
                        alarmScheduler.cancelAlarm(requestId.toInt())
                        println("NoteUpdateViewModel: Not silindiği için alarm iptal edildi: $requestId")
                    }
                    noteDataSource.deleteNoteById(existingNoteId)
                    _eventFlow.send(UiEvent.ShowToast("Not başarıyla silindi."))
                    _eventFlow.send(UiEvent.NoteDeleted) // Not silindi olayını fırlat
                } else {
                    _state.value = _state.value.copy(isLoading = false, errorMessage = "Silinecek not bulunamadı.")
                    _eventFlow.send(UiEvent.ShowToast("Silinecek not bulunamadı."))
                }
            } catch (e: Exception) {
                _state.value = _state.value.copy(isLoading = false, errorMessage = "Not silinirken bir hata oluştu: ${e.localizedMessage}")
                _eventFlow.send(UiEvent.ShowToast("Not silinirken bir hata oluştu: ${e.localizedMessage}"))
                println("NoteUpdateViewModel: Silme hatası: ${e.stackTraceToString()}")
            } finally {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }
}
