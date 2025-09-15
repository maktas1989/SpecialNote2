import SwiftUI

struct AlertItem: Identifiable {
    let id = UUID()
    let title: String
    let message: String?
    let primaryButton: Alert.Button
    let secondaryButton: Alert.Button?
    
    init(
        title: String,
        message: String? = nil,
        primaryButton: Alert.Button,
        secondaryButton: Alert.Button? = nil
    ) {
        self.title = title
        self.message = message
        self.primaryButton = primaryButton
        self.secondaryButton = secondaryButton
    }
    
    static func deleteConfirmation(
        itemName: String,
        onDelete: @escaping () -> Void,
        onCancel: @escaping () -> Void = {}
    ) -> AlertItem {
        AlertItem(
            title: "\(itemName) Sil",
            message: "\(itemName) silmek istediğinizden emin misiniz?",
            primaryButton: .destructive(Text("Sil"), action: onDelete),
            secondaryButton: .cancel(Text("İptal"), action: onCancel)
        )
    }
    
    static func error(
        message: String,
        onDismiss: @escaping () -> Void = {}
    ) -> AlertItem {
        AlertItem(
            title: "Hata",
            message: message,
            primaryButton: .default(Text("Tamam"), action: onDismiss)
        )
    }
}
