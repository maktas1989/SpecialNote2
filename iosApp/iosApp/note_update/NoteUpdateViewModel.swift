import Foundation
import shared
import SwiftUI
import UserNotifications

@MainActor class NoteUpdateViewModel: ObservableObject {

    @Published var state: NoteUpdateState

    private let noteDataSource: NoteDataSource
    private let initialCategoryId: Int64
    private let initialNoteId: Int64
    private var loadedNoteCreatedAt: Kotlinx_datetimeLocalDateTime? // Notun orijinal oluşturulma tarihini saklamak için

    init(noteDataSource: NoteDataSource, noteId: Int64, categoryId: Int64) {
        self.noteDataSource = noteDataSource
        self.initialNoteId = noteId
        self.initialCategoryId = categoryId
        self.state = NoteUpdateState(
            noteId: noteId,
            categoryId: categoryId,
            noteColor: 0, // Varsayılan renk, yüklendiğinde güncellenecek
            isLoading: false,
            isOperationSuccessful: false
        )
        loadNote(id: noteId)
    }

    func assignRandomNoteColor() {
        state.noteColor = shared.ColorsKt.generateRandomNoteColorHex()
    }

    func loadNote(id: Int64) {
        state.isLoading = true
        Task { @MainActor in
            do {
                if let note = try await noteDataSource.getNotesById(id: id) {
                    self.state.noteId = note.id?.int64Value ?? self.initialNoteId
                    self.state.title = note.title
                    self.state.content = note.content
                    self.state.noteColor = note.colorHex
                    self.state.categoryId = note.categoryId

                    self.loadedNoteCreatedAt = note.createdAt
                    self.state.hasReminder = note.isReminderSet
                    if let reminderKMMDate = note.reminderTime {
                        self.state.reminderDate = reminderKMMDate.toSwiftDate()
                        self.state.reminderTime = reminderKMMDate.toSwiftDate()
                    } else {
                        self.state.reminderDate = nil
                        self.state.reminderTime = nil
                    }
                    // KRİTİK: KMM'den gelen KotlinLong? tipini Swift Int64?'e çeviriyoruz
                    self.state.reminderRequestId = note.reminderRequestId?.int64Value

                    self.state.noteFound = true
                    self.state.isLoading = false
                    print("DEBUG: Not başarıyla yüklendi - Başlık: \(self.state.title), Renk: \(self.state.noteColor), Kategori ID: \(self.state.categoryId), Hatırlatıcı ID: \(self.state.reminderRequestId.map(String.init) ?? "Yok")")
                } else {
                    self.state.noteFound = false
                    self.state.isLoading = false
                    self.state.errorMessage = "Not bulunamadı: \(id). Güncelleme yapılamaz."
                    print("HATA: Güncellenmek istenen not bulunamadı. ID: \(id)")
                }
            } catch {
                self.state.isLoading = false
                self.state.errorMessage = "Not yüklenirken hata oluştu: \(error.localizedDescription)"
                print("HATA: Not yüklenirken beklenmedik bir hata oluştu: \(error.localizedDescription)")
            }
        }
    }

    // Setter fonksiyonları
    func setTitle(title: String) { state.title = title }
    func setContent(content: String) { state.content = content }
    func setNoteColor(color: Int64) { state.noteColor = color }

    // Hatırlatıcı durumu değiştiğinde tarih ve saat sıfırlansın
    func setHasReminder(newValue: Bool) {
        state.hasReminder = newValue
        if !newValue {
            state.reminderDate = nil
            state.reminderTime = nil
        }
    }

    func setReminderDate(newValue: Date?) { state.reminderDate = newValue; state.showDatePicker = false }
    func setReminderTime(newValue: Date?) { state.reminderTime = newValue; state.showTimePicker = false }
    func toggleDatePicker() { state.showDatePicker.toggle(); state.showTimePicker = false }
    func toggleTimePicker() { state.showTimePicker.toggle(); state.showDatePicker = false }
    func setCategoryId(id: Int64) { state.categoryId = id }

    // MARK: - Not Güncelleme Fonksiyonu
    func updateNote() {
        state.errorMessage = nil
        if state.title.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
            state.errorMessage = "Başlık boş olamaz."
            print("HATA: Güncelleme sırasında başlık boş.")
            return
        }
        if state.content.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty {
            state.errorMessage = "İçerik boş olamaz."
            print("HATA: Güncelleme sırasında içerik boş.")
            return
        }

        let kmmCategoryId: KotlinLong = state.categoryId.toKotlinLong()
        state.isLoading = true
        state.isOperationSuccessful = false

        Task { @MainActor in
            do {
                let existingNoteId = self.initialNoteId // Güncellenen notun ID'si
                guard let existingCreatedAt = self.loadedNoteCreatedAt else {
                    throw NSError(domain: "", code: 0, userInfo: [NSLocalizedDescriptionKey: "Mevcut notun oluşturma tarihi bulunamadı. Güncelleme yapılamaz."])
                }

                var reminderKMMTime: Kotlinx_datetimeLocalDateTime? = nil
                // Bildirim ID'si olarak notun kendi Int64 ID'sini kullanıyoruz
                var newReminderRequestId: Int64? = nil

                if state.hasReminder {
                    // Hatırlatıcı ayarlıysa, zamanı birleştir ve geçmiş tarih kontrolü yap
                    guard let scheduledDate = getCombinedReminderDate() else {
                        state.errorMessage = "Hatırlatıcı için geçerli bir tarih ve/veya saat seçmelisiniz."
                        state.isLoading = false
                        print("HATA: Güncelleme sırasında hatırlatıcı için geçerli tarih/saat seçilmedi.")
                        return
                    }

                    if scheduledDate < Date() {
                        state.errorMessage = "Hatırlatıcı zamanı geçmiş bir tarih veya saat olamaz!"
                        state.isLoading = false
                        print("HATA: Güncelleme sırasında hatırlatıcı zamanı geçmiş.")
                        return
                    }

                    reminderKMMTime = scheduledDate.toKotlinLocalDateTime()

                    // Bildirim ID'si olarak notun kendi ID'sini kullan
                    newReminderRequestId = existingNoteId

                } else {
                    // Hatırlatıcı kaldırıldıysa, ID'yi sıfırla
                    newReminderRequestId = nil
                }

                print("DEBUG: Mevcut not güncelleniyor - ID: \(existingNoteId)")
                let updatedNote = shared.Note(
                    id: existingNoteId.toKotlinLong(),
                    categoryId: kmmCategoryId.int64Value,
                    title: state.title.trimmingCharacters(in: .whitespacesAndNewlines),
                    content: state.content.trimmingCharacters(in: .whitespacesAndNewlines),
                    colorHex: state.noteColor,
                    createdAt: existingCreatedAt,
                    updatedAt: DateTimeUtil().now(),
                    reminderTime: reminderKMMTime,
                    isReminderSet: state.hasReminder,
                    reminderRequestId: newReminderRequestId?.toKotlinLong() // Int64?'i KotlinLong?'a çevir
                )

                // Notu veritabanında güncelle
                try await noteDataSource.updateNoteById(note: updatedNote)

                // MARK: - Bildirim Yönetimi
                if state.hasReminder {
                    if let scheduledDate = getCombinedReminderDate() {
                        // Önceki bildirimi iptal et (varsa) - UNUserNotificationCenter String ID bekler
                        if let oldRequestId = state.reminderRequestId {
                            NotificationManager.shared.cancelNotification(identifier: String(oldRequestId))
                            print("DEBUG: Eski bildirim iptal edildi: \(oldRequestId)")
                        }

                        // Yeni bildirimi planla - UNUserNotificationCenter String ID bekler
                        if let requestId = newReminderRequestId {
                            NotificationManager.shared.scheduleNotification(
                                notificationIdentifier: String(requestId), // Int64'i String'e çevir
                                title: state.title,
                                body: state.content,
                                date: scheduledDate,
                                noteId: existingNoteId,
                                categoryId: state.categoryId
                            )
                            print("DEBUG: Yeni bildirim planlandı/güncellendi: ID=\(requestId), Not ID=\(existingNoteId), Kategori ID=\(state.categoryId)")
                        } else {
                             print("UYARI: newReminderRequestId nil olduğu için yeni bildirim planlanamadı. Bu durum oluşmamalıdır.")
                        }
                    }
                } else {
                    // Hatırlatıcı kaldırıldıysa, mevcut bildirimi iptal et
                    if let oldRequestId = state.reminderRequestId {
                        NotificationManager.shared.cancelNotification(identifier: String(oldRequestId)) // Int64'i String'e çevir
                        print("DEBUG: Hatırlatıcı kaldırıldığı için eski bildirim iptal edildi: \(oldRequestId)")
                    }
                }

                // State'deki reminderRequestId'yi güncellenmiş değerle eşle
                self.state.reminderRequestId = newReminderRequestId

                print("DEBUG: Not başarıyla güncellendi. ID: \(existingNoteId)")
                self.state.isOperationSuccessful = true
                self.state.isLoading = false

            } catch {
                self.state.errorMessage = "Not güncellenirken hata oluştu: \(error.localizedDescription)"
                self.state.isLoading = false
                print("HATA: Not güncellenirken beklenmedik bir hata oluştu: \(error.localizedDescription)")
            }
        }
    }

    func dismissAlert() {
        state.errorMessage = nil
        state.isOperationSuccessful = false
    }

    // MARK: - Yardımcı Fonksiyonlar

    private func getCombinedReminderDate() -> Date? {
        let calendar = Calendar.current
        var combinedDate: Date? = nil

        if let date = state.reminderDate, let time = state.reminderTime {
            var dateComponents = calendar.dateComponents([.year, .month, .day], from: date)
            let timeComponents = calendar.dateComponents([.hour, .minute, .second], from: time)
            dateComponents.hour = timeComponents.hour
            dateComponents.minute = timeComponents.minute
            dateComponents.second = timeComponents.second
            combinedDate = calendar.date(from: dateComponents)
        } else if let dateOnly = state.reminderDate {
            let currentTime = Date()
            var dateComponents = calendar.dateComponents([.year, .month, .day], from: dateOnly)
            let timeComponents = calendar.dateComponents([.hour, .minute, .second], from: currentTime)
            dateComponents.hour = timeComponents.hour
            dateComponents.minute = timeComponents.minute
            dateComponents.second = timeComponents.second
            combinedDate = calendar.date(from: dateComponents)
        } else if let timeOnly = state.reminderTime {
            let today = Date()
            var dateComponents = calendar.dateComponents([.year, .month, .day], from: today)
            let timeComponents = calendar.dateComponents([.hour, .minute, .second], from: timeOnly)
            dateComponents.hour = timeComponents.hour
            dateComponents.minute = timeComponents.minute
            dateComponents.second = timeComponents.second
            combinedDate = calendar.date(from: dateComponents)
        }
        return combinedDate
    }

    private func getReminderKMMTime() -> Kotlinx_datetimeLocalDateTime? {
        return getCombinedReminderDate()?.toKotlinLocalDateTime()
    }
}
