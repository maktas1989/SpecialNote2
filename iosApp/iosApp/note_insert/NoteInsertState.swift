import Foundation
import shared

struct NoteInsertState {
    var title: String = ""
    var content: String = ""
    var categoryId: Int64
    var noteColor: KotlinLong // Notun arka plan rengi
    var isSaving: Bool = false
    var showAlert: Bool = false
    var alertMessage: String = ""
    var noteSavedSuccessfully: Bool = false
    // Add these for reminder functionality
    var hasReminder: Bool = false
    var reminderDate: Date? = nil
    var reminderTime: Date? = nil
}
