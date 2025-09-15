import Foundation
import shared

struct NoteListState {
    var notesNotes: [shared.Note] = []
    var isLoading: Bool = false
    var categoryId: Int64? = nil
    var searchText: String = ""
    var isSearchActive: Bool = false
    var errorMessage: String? = nil
}
