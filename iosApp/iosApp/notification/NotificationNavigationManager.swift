// iosApp/iosApp/notification/NotificationNavigationManager.swift

import Foundation

// NotificationPayload burada TANIMLANMAMALI.
// NotificationPayload.swift dosyasında tanımlı olduğunu varsayıyoruz.

public class NotificationNavigationManager: ObservableObject { // ObservableObject SwiftUI ile state paylaşmak için
    public static let shared = NotificationNavigationManager() // Singleton deseni

    // Bildirimden gelen payload'ı tutan ve UI'ın dinleyeceği bir @Published değişken
    // Bu değişken değiştiğinde ContentView buna göre navigasyon yapacak.
    @Published public var notificationPayload: NotificationPayload? = nil

    private init() {
        print("NotificationNavigationManager başlatıldı.")
    }

    // BURADA DEĞİŞİKLİK YAPILACAK: noteId ve categoryId tiplerini Int64 olarak değiştiriyoruz.
    public func navigateToNoteDetail(noteId: Int64, categoryId: Int64) { // String yerine Int64
        print("NotificationNavigationManager: navigateToNoteDetail çağrıldı, gelen Note ID: \(noteId), Category ID: \(categoryId)")
        // notificationPayload'u güncelliyoruz, bu ContentView'deki .onReceive ile dinlenecek.
        self.notificationPayload = NotificationPayload(noteId: noteId, categoryId: categoryId)
        print("NotificationNavigationManager: notificationPayload güncellendi. Note ID: \(noteId), Category ID: \(categoryId)")
    }

    public func clearPayload() {
        self.notificationPayload = nil
    }
}
