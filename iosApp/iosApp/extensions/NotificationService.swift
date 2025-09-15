import Foundation
import UserNotifications // Bu framework'ü kullanacağız

class NotificationService {
    static let shared = NotificationService() // Singleton

    private init() {}

    // MARK: - Bildirim Yetkilendirmesi İsteme
    func requestNotificationAuthorization() {
        UNUserNotificationCenter.current().requestAuthorization(options: [.alert, .sound, .badge]) { granted, error in
            if granted {
                print("Bildirim izni verildi.")
            } else if let error = error {
                print("Bildirim izni reddedildi veya hata oluştu: \(error.localizedDescription)")
            }
        }
    }

    // MARK: - Bildirim Planlama
    func scheduleNotification(noteId: String, title: String, body: String, reminderDate: Date) {
        let content = UNMutableNotificationContent()
        content.title = title
        content.body = body
        content.sound = .default

        // Hatırlatıcı tarihini ve saatini alıp takvim bileşenlerine ayır
        let calendar = Calendar.current
        let components = calendar.dateComponents([.year, .month, .day, .hour, .minute], from: reminderDate)

        let trigger = UNCalendarNotificationTrigger(dateMatching: components, repeats: false) // Tek seferlik bildirim
        
        // Bildirimin benzersiz bir kimliği olmalı. noteId'yi kullanabiliriz.
        // Eğer noteId Long ise Swift'e NSNumber olarak gelir, onu String'e çeviririz.
        let requestIdentifier = "note_\(noteId)_reminder"
        let request = UNNotificationRequest(identifier: requestIdentifier, content: content, trigger: trigger)

        UNUserNotificationCenter.current().add(request) { error in
            if let error = error {
                print("Bildirim planlanırken hata oluştu: \(error.localizedDescription)")
            } else {
                print("Bildirim başarıyla planlandı: \(requestIdentifier) - \(reminderDate)")
            }
        }
    }
    
    // MARK: - Bildirimi İptal Etme (Opsiyonel ama önemli)
    func cancelNotification(noteId: String) {
        let requestIdentifier = "note_\(noteId)_reminder"
        UNUserNotificationCenter.current().removePendingNotificationRequests(withIdentifiers: [requestIdentifier])
        print("Planlanmış bildirim iptal edildi: \(requestIdentifier)")
    }
}
