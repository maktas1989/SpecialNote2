import Foundation
import shared

struct NoteUpdateState: Equatable {
    var noteId: Int64?
    var categoryId: Int64
    var title: String = ""
    var content: String = ""
    var noteColor: Int64
    var isLoading: Bool = false
    var errorMessage: String?
    var isOperationSuccessful: Bool = false
    var noteFound: Bool = false
    var hasReminder: Bool = false
    var reminderDate: Date? = nil
    var reminderTime: Date? = nil
    var showDatePicker: Bool = false
    var showTimePicker: Bool = false
    var reminderRequestId: Int64?
}
