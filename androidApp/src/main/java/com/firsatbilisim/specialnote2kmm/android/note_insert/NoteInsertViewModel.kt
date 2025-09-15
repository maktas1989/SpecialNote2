package com.firsatbilisim.specialnote2kmm.android.note_insert

import androidx.lifecycle.SavedStateHandle
import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.firsatbilisim.specialnote2kmm.domain.note.Note
import com.firsatbilisim.specialnote2kmm.domain.note.NoteDataSource
import com.firsatbilisim.specialnote2kmm.domain.notification.AlarmScheduler
import com.firsatbilisim.specialnote2kmm.domain.time.DateTimeUtil
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.channels.Channel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.receiveAsFlow
import kotlinx.coroutines.launch
import kotlinx.datetime.Clock
import kotlinx.datetime.LocalDateTime
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import javax.inject.Inject
import kotlin.random.Random

// UI'a gönderilecek tek seferlik olaylar için Sealed Class
sealed class UiEvent {
    data class ShowToast(val message: String) : UiEvent()
    object NoteSaved : UiEvent()
}

@HiltViewModel
class NoteInsertViewModel @Inject constructor(
    private val noteDataSource: NoteDataSource,
    private val savedStateHandle: SavedStateHandle,
    private val alarmScheduler: AlarmScheduler
) : ViewModel() {

    // Tüm UI durumunu tek bir StateFlow içinde yönetiyoruz
    private val _state = MutableStateFlow(NoteInsertState(
        categoryId = savedStateHandle.get<Long>("categoryId") ?: -1L,
        noteColor = Note.generateRandomColor(), // Başlangıçta rastgele renk ata
        isLoading = false, // Yeni eklendi
        errorMessage = null // Yeni eklendi
    ))
    val state: StateFlow<NoteInsertState> = _state.asStateFlow()

    // Tek seferlik UI olayları için SharedFlow (Toast mesajları, navigasyon vb.)
    private val _eventFlow = Channel<UiEvent>()
    val eventFlow = _eventFlow.receiveAsFlow()

    // Başlık değiştiğinde
    fun onTitleChanged(text: String) {
        _state.value = _state.value.copy(title = text)
    }

    // İçerik değiştiğinde
    fun onContentChanged(text: String) {
        _state.value = _state.value.copy(content = text)
    }

    // Rastgele renk atama fonksiyonu
    fun assignRandomNoteColor() {
        _state.value = _state.value.copy(noteColor = Note.generateRandomColor())
    }

    // Hatırlatıcı aktif/pasif durumu değiştiğinde
    fun onReminderActiveChange(isSet: Boolean) {
        _state.value = _state.value.copy(isReminderActive = isSet)
        if (!isSet) {
            _state.value = _state.value.copy(
                selectedReminderDateMillis = null,
                showDatePicker = false,
                showTimePicker = false
            )
        } else {
            // Hatırlatıcı aktif edildiğinde, tarih/saat seçilmediyse şimdiki zamanı varsay
            if (_state.value.selectedReminderDateMillis == null) {
                _state.value = _state.value.copy(selectedReminderDateMillis = DateTimeUtil.nowEpochMillis())
            }
        }
    }

    // Tarih seçici görünürlüğü değiştiğinde
    fun onDatePickerVisibilityChange(isVisible: Boolean) {
        _state.value = _state.value.copy(showDatePicker = isVisible)
    }

    // Saat seçici görünürlüğü değiştiğinde
    fun onTimePickerVisibilityChange(isVisible: Boolean) {
        _state.value = _state.value.copy(showTimePicker = isVisible)
    }

    // Seçilen hatırlatıcı tarihi güncellendiğinde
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
            Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).time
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

    // Seçilen hatırlatıcı saati güncellendiğinde
    fun onSelectedReminderTime(hour: Int, minute: Int) {
        val currentCombinedDateTimeMillis = _state.value.selectedReminderDateMillis
        val selectedDate = if (currentCombinedDateTimeMillis != null) {
            DateTimeUtil.toLocalDateTime(currentCombinedDateTimeMillis, DateTimeUtil.currentSystemTimeZone()).date
        } else {
            Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault()).date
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

    fun saveNote() {
        viewModelScope.launch {
            _state.value = _state.value.copy(isLoading = true, errorMessage = null) // Kayıt durumunu başlat, hata mesajını temizle

            val title = _state.value.title.trim()
            val content = _state.value.content.trim()
            val noteColor = _state.value.noteColor
            val isReminderActive = _state.value.isReminderActive
            val finalReminderTimeMillis = _state.value.selectedReminderDateMillis
            val categoryId = _state.value.categoryId

            if (title.isBlank() || content.isBlank()) {
                _state.value = _state.value.copy(isLoading = false, errorMessage = "Başlık veya içerik boş olamaz!")
                _eventFlow.send(UiEvent.ShowToast("Başlık veya içerik boş olamaz!"))
                return@launch
            }
            if (categoryId == -1L) {
                _state.value = _state.value.copy(isLoading = false, errorMessage = "Geçersiz kategori bilgisi. Not kaydedilemedi!")
                _eventFlow.send(UiEvent.ShowToast("Geçersiz kategori bilgisi. Not kaydedilemedi!"))
                return@launch
            }

            var reminderRequestId: Long? = null
            var finalReminderLocalDateTime: LocalDateTime? = null

            if (isReminderActive) {
                if (finalReminderTimeMillis == null) {
                    _state.value = _state.value.copy(isLoading = false, errorMessage = "Hatırlatıcı aktifse tarih ve saat seçimi zorunludur!")
                    _eventFlow.send(UiEvent.ShowToast("Hatırlatıcı aktifse tarih ve saat seçimi zorunludur!"))
                    return@launch
                }

                finalReminderLocalDateTime = DateTimeUtil.toLocalDateTime(finalReminderTimeMillis, DateTimeUtil.currentSystemTimeZone())

                val now = Clock.System.now().toLocalDateTime(TimeZone.currentSystemDefault())
                if (finalReminderLocalDateTime < now) {
                    _state.value = _state.value.copy(isLoading = false, errorMessage = "Geçerli bir hatırlatıcı zamanı seçmelisin (geçmişte olamaz)!" +
                            "\n Seçilen zaman: ${DateTimeUtil.formatNoteDateTimeTurkish(finalReminderLocalDateTime)}" +
                            "\n Şu anki zaman: ${DateTimeUtil.formatNoteDateTimeTurkish(now)}")
                    _eventFlow.send(UiEvent.ShowToast("Geçerli bir hatırlatıcı zamanı seçmelisin (geçmişte olamaz)!" +
                            "\n Seçilen zaman: ${DateTimeUtil.formatNoteDateTimeTurkish(finalReminderLocalDateTime)}" +
                            "\n Şu anki zaman: ${DateTimeUtil.formatNoteDateTimeTurkish(now)}"))
                    return@launch
                }

                // Reminder Request ID'yi oluştur
                reminderRequestId = Random.nextInt(1, Int.MAX_VALUE).toLong()
            }

            val noteToSave = Note(
                id = null, // Yeni not olduğu için ID null
                categoryId = categoryId,
                title = title,
                content = content,
                colorHex = noteColor,
                createdAt = DateTimeUtil.now(),
                updatedAt = null,
                reminderTime = finalReminderLocalDateTime,
                isReminderSet = isReminderActive, // State'ten gelen değeri kullan
                reminderRequestId = reminderRequestId // Oluşturulan ID'yi ata
            )

            try {
                val newNoteId = noteDataSource.insertNote(noteToSave)
                println("KMM Debug: insertNote - Veritabanına kaydedilen notun gerçek ID'si: $newNoteId")

                if (isReminderActive && finalReminderTimeMillis != null && reminderRequestId != null) {
                    alarmScheduler.scheduleAlarm(
                        timeInMillis = finalReminderTimeMillis,
                        title = title,
                        content = content,
                        id = reminderRequestId.toInt(), // Long'u Int'e çevir
                        noteId = newNoteId, // Yeni notun gerçek ID'si
                        categoryId = categoryId
                    )
                    _eventFlow.send(UiEvent.ShowToast("Not ve hatırlatıcı başarıyla kaydedildi!"))
                } else {
                    _eventFlow.send(UiEvent.ShowToast("Not başarıyla kaydedildi!"))
                }
                _eventFlow.send(UiEvent.NoteSaved) // Not kaydedildi olayını fırlat

                // Formu temizle
                _state.value = _state.value.copy(
                    title = "",
                    content = "",
                    noteColor = Note.generateRandomColor(),
                    isReminderActive = false,
                    selectedReminderDateMillis = null,
                    showDatePicker = false,
                    showTimePicker = false
                )

            } catch (e: Exception) {
                _state.value = _state.value.copy(errorMessage = "Not eklenirken bir hata oluştu: ${e.localizedMessage}")
                _eventFlow.send(UiEvent.ShowToast("Not eklenirken bir hata oluştu: ${e.localizedMessage}"))
                println("KMM Debug: Not eklenirken hata: ${e.localizedMessage}")
            } finally {
                _state.value = _state.value.copy(isLoading = false)
            }
        }
    }
}
