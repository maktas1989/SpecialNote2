// iosApp/iosApp/note_insert/NoteInsertViewModel.swift

import Foundation
import shared
import SwiftUI
import UserNotifications

@MainActor class NoteInsertViewModel: ObservableObject {
    private let noteDataSource: NoteDataSource = shared.DatabaseModule().noteDataSource

    @Published var state: NoteInsertState

    init(categoryId: Int64) {
        self.state = NoteInsertState(
            categoryId: categoryId,
            noteColor: KotlinLong(value: Int64(shared.ColorsKt.generateRandomNoteColorHex()))
        )
    }

    func onNoteTitleChange(newText: String) {
        state.title = newText
        if state.showAlert && state.alertMessage == "Not başlığı boş olamaz!" {
            state.showAlert = false
            state.alertMessage = ""
        }
    }

    func onNoteContentChange(newText: String) {
        state.content = newText
        if state.showAlert && state.alertMessage == "Not içeriği boş olamaz!" {
            state.showAlert = false
            state.alertMessage = ""
        }
    }

    func assignRandomNoteColor() {
        state.noteColor = KotlinLong(value: Int64(shared.ColorsKt.generateRandomNoteColorHex()))
    }

    func saveNote() {
        guard !state.title.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty else {
            state.alertMessage = "Not başlığı boş olamaz!"
            state.showAlert = true
            return
        }

        guard !state.content.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty else {
            state.alertMessage = "Not içeriği boş olamaz!"
            state.showAlert = true
            return
        }
        
        state.isSaving = true
        state.showAlert = false
        Task { @MainActor in
            do {
                var reminderLocalDateTime: Kotlinx_datetimeLocalDateTime? = nil
                var isReminderSet: Bool = false
                
                var combinedDate: Date? = nil

                if state.hasReminder {
                    if let date = state.reminderDate, let time = state.reminderTime {
                        var calendar = Calendar.current
                        var dateComponents = calendar.dateComponents([.year, .month, .day], from: date)
                        let timeComponents = calendar.dateComponents([.hour, .minute, .second], from: time)
                        dateComponents.hour = timeComponents.hour
                        dateComponents.minute = timeComponents.minute
                        dateComponents.second = timeComponents.second ?? 0
                        combinedDate = calendar.date(from: dateComponents)
                    } else if let dateOnly = state.reminderDate {
                        let calendar = Calendar.current
                        let now = Date()
                        combinedDate = calendar.date(bySettingHour: calendar.component(.hour, from: now),
                                                      minute: calendar.component(.minute, from: now),
                                                      second: calendar.component(.second, from: now),
                                                      of: dateOnly)
                    } else if let timeOnly = state.reminderTime {
                        let now = Date()
                        let calendar = Calendar.current
                        combinedDate = calendar.date(
                            bySettingHour: calendar.component(.hour, from: timeOnly),
                            minute: calendar.component(.minute, from: timeOnly),
                            second: calendar.component(.second, from: timeOnly),
                            of: now
                        )
                    }

                    if let dateToConvert = combinedDate {
                        if dateToConvert < Date() {
                            state.alertMessage = "Hatırlatıcı zamanı geçmiş bir tarih veya saat olamaz!"
                            state.showAlert = true
                            state.isSaving = false
                            return
                        }

                        reminderLocalDateTime = dateToConvert.toKotlinLocalDateTime()
                        isReminderSet = true
                    } else {
                        state.alertMessage = "Hatırlatıcı için geçerli bir tarih ve/veya saat seçmelisiniz."
                        state.showAlert = true
                        state.isSaving = false
                        return
                    }
                }

                let kmmCategoryId: KotlinLong = state.categoryId.toKotlinLong()
                let newNote = shared.Note(
                    id: nil, // Not ID'si veritabanı tarafından atanacak
                    categoryId: kmmCategoryId.int64Value,
                    title: state.title.trimmingCharacters(in: .whitespacesAndNewlines),
                    content: state.content.trimmingCharacters(in: .whitespacesAndNewlines),
                    colorHex: state.noteColor.int64Value,
                    createdAt: shared.DateTimeUtil().now(),
                    updatedAt: nil,
                    reminderTime: reminderLocalDateTime,
                    isReminderSet: isReminderSet,
                    reminderRequestId: nil // Bu alana da hatırlatıcı ID'sini String olarak kaydedebiliriz
                )
                
                // BURADA DEĞİŞİKLİK VAR: insertNote artık kaydedilen notun ID'sini döndürüyor.
                let savedNoteId = try await noteDataSource.insertNote(note: newNote) // <-- ID'yi yakalıyoruz!
                print("SwiftUI VM Debug: noteDataSource.insertNote'dan dönen ID: \(savedNoteId.int64Value)")

                // Eğer hatırlatıcı ayarlıysa, şimdi bildirimi zamanla
                if isReminderSet, let dateToSchedule = combinedDate { // combinedDate olarak adını değiştirdim
                    let notificationIdString = UUID().uuidString // Bildirim request ID'si
                    
                    NotificationManager.shared.requestNotificationPermissions()
                    
                    // BURADA DEĞİŞİKLİK VAR: Yeni parametre isimleri ve tipleri
                    NotificationManager.shared.scheduleNotification(
                        notificationIdentifier: notificationIdString, // Yeni parametre
                        title: state.title,
                        body: state.content,
                        date: dateToSchedule,
                        noteId: savedNoteId.int64Value, // <-- Kaydedilen notun gerçek Int64 ID'si
                        categoryId: state.categoryId // <-- Category ID'si zaten Int64
                    )
                    
                    print("SwiftUI VM: Bildirim planlandı. ID: \(notificationIdString), Not ID: \(savedNoteId)")
                    
                    // Not: Not güncellenirken bu reminderRequestId'yi de kaydetmek isteyebilirsin.
                    // Şu anki akışta sadece yeni not ekliyoruz.
                }

                self.state.isSaving = false
                self.state.noteSavedSuccessfully = true
                self.state.title = ""
                self.state.content = ""
                self.assignRandomNoteColor()
                self.state.hasReminder = false
                self.state.reminderDate = nil
                self.state.reminderTime = nil

            } catch {
                self.state.isSaving = false
                self.state.noteSavedSuccessfully = false
                self.state.alertMessage = "Not eklenirken bir hata oluştu: \(error.localizedDescription)"
                self.state.showAlert = true
            }
        }
    }

    func dismissAlert() {
        state.showAlert = false
        state.alertMessage = ""
    }

    func setHasReminder(newValue: Bool) {
        state.hasReminder = newValue
        if !newValue {
            state.reminderDate = nil
            state.reminderTime = nil
        }
    }

    func setReminderDate(newValue: Date?) {
        state.reminderDate = newValue
    }

    func setReminderTime(newValue: Date?) {
        state.reminderTime = newValue
    }
}
