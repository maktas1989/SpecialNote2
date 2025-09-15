import Foundation

public struct NotificationPayload: Hashable, Identifiable {
    public let id = UUID() // 🔥 Unique ID için (Identifiable uyumluluğu)
    public let noteId: Int64 // 🔥 Not ID'si (Int64 olmalı, KMM ile uyumlu)
    public let categoryId: Int64 // 🔥 Kategori ID'si
    
    // 🔥 Custom init ekliyoruz (opsiyonel ama iyi practice)
    public init(noteId: Int64, categoryId: Int64) {
        self.noteId = noteId
        self.categoryId = categoryId
    }
}
