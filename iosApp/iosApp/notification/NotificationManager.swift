import Foundation
import UserNotifications
import shared

class NotificationManager {
    static let shared = NotificationManager() // Singleton pattern

    private init() {
        // Başlatma sırasında bildirim izni istemek yerine, bunu ayrı bir fonksiyona taşıdık.
    }

    func requestNotificationPermissions() {
        UNUserNotificationCenter.current().requestAuthorization(options: [.alert, .sound, .badge]) { granted, error in
            if granted {
                print("Bildirim izni başarıyla verildi.")
            } else if let error = error {
                print("Bildirim izni reddedildi veya hata oluştu: \(error.localizedDescription)")
            }
        }
    }

    // KRİTİK: Parametre adı 'notificationIdentifier' olduğundan emin ol.
    func scheduleNotification(notificationIdentifier: String, title: String, body: String, date: Date, noteId: Int64, categoryId: Int64) {
        let content = UNMutableNotificationContent()
        content.title = title
        content.body = body
        content.sound = UNNotificationSound.default

        content.userInfo = [
            "noteId": noteId,
            "categoryId": categoryId
        ]

        let calendar = Calendar.current
        let components = calendar.dateComponents([.year, .month, .day, .hour, .minute, .second], from: date)

        let trigger = UNCalendarNotificationTrigger(dateMatching: components, repeats: false)
        // UNNotificationRequest başlatıcısında 'identifier' parametresi kullanılıyor.
        let request = UNNotificationRequest(identifier: notificationIdentifier, content: content, trigger: trigger)

        UNUserNotificationCenter.current().add(request) { error in
            if let error = error {
                print("HATA: Bildirim planlanırken hata oluştu: \(error.localizedDescription)")
            } else {
                print("Bildirim başarıyla planlandı: \(notificationIdentifier)")
            }
        }
    }

    func cancelNotification(identifier: String) {
        UNUserNotificationCenter.current().removePendingNotificationRequests(withIdentifiers: [identifier])
        print("Bildirim iptal edildi: \(identifier)")
    }

    func cancelAllPendingNotifications() {
        UNUserNotificationCenter.current().removeAllPendingNotificationRequests()
        print("Tüm bekleyen bildirimler iptal edildi.")
    }
}

