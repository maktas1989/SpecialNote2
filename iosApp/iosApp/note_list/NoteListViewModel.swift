import Foundation
import shared
import SwiftUI

@MainActor class NoteListViewModel: ObservableObject {
    private let noteDataSource: NoteDataSource = shared.DatabaseModule().noteDataSource
    private let searchNote = SearchNote()

    @Published private(set) var filteredNotes: [shared.Note] = []
    @Published var searchText: String = "" {
        didSet {
            filteredNotes = searchNote.execute(notes: notes, query: searchText)
        }
    }
    @Published private(set) var isLoading: Bool = false
    @Published private(set) var errorMessage: String? = nil
    @Published private(set) var isSearchActive: Bool = false

    private var notes: [shared.Note] = [] {
        didSet {
            filteredNotes = searchNote.execute(notes: notes, query: searchText)
        }
    }
    
    let categoryId: Int64
    init(categoryId: Int64) {
        self.categoryId = categoryId
    }

    func loadNotesForCategory() {
        isLoading = true
        errorMessage = nil
        noteDataSource.getAllNotes { notes, error in
            DispatchQueue.main.async {
                self.isLoading = false
                if let error = error {
                    print("loadNotesForCategory hata: \(error)")
                    self.errorMessage = error.localizedDescription.isEmpty ? "Notlar yüklenemedi: \(error)" : error.localizedDescription
                } else if let notes = notes {
                    print("Notlar yüklendi: \(notes.count) not")
                    self.notes = notes.filter { $0.categoryId == self.categoryId }
                } else {
                    print("loadNotesForCategory: Hiçbir veri dönmedi")
                    self.errorMessage = "Hiçbir veri dönmedi"
                }
            }
        }
    }

    func deleteNoteById(id: Int64) {
        isLoading = true
        errorMessage = nil
        noteDataSource.deleteNoteById(id: id) { error in
            DispatchQueue.main.async {
                if let error = error {
                    print("deleteNoteById hata: \(error)")
                    self.errorMessage = error.localizedDescription.isEmpty ? "Not silinemedi: \(error)" : error.localizedDescription
                } else {
                    print("Not başarıyla silindi")
                    self.loadNotesForCategory()
                }
                self.isLoading = false
            }
        }
    }

    func toggleIsSearchActive() {
        isSearchActive.toggle()
        if !isSearchActive {
            searchText = ""
        }
    }

    func clearErrorMessage() {
        errorMessage = nil
    }
}
