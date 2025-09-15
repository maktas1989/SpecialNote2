import Foundation
import shared
import SwiftUI

@MainActor class CategoryInsertViewModel: ObservableObject {
    private let categoryDataSource: CategoryDataSource = shared.DatabaseModule().categoryDataSource

    @Published var state: CategoryInsertState

    init() {
        self.state = CategoryInsertState(
            categoryColor: KotlinLong(value: Int64(shared.ColorsKt.generateRandomNoteColorHex())),
            categorySavedSuccessfully: false
        )
    }

    func onCategoryTitleChange(newText: String) {
        state.categoryTitle = newText
        if state.showAlert && state.alertMessage == "Kategori başlığı boş olamaz!" {
            state.showAlert = false
            state.alertMessage = ""
        }
    }

    func assignRandomCategoryColor() {
        state.categoryColor = KotlinLong(value: Int64(shared.ColorsKt.generateRandomNoteColorHex()))
    }

    func saveCategory() { 
        guard !state.categoryTitle.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty else {
            state.alertMessage = "Kategori başlığı boş olamaz!"
            state.showAlert = true
            return
        }

        state.isSaving = true
        state.showAlert = false
        Task { @MainActor in
            do {
                let newCategory = shared.Category(
                    id: nil,
                    title: state.categoryTitle.trimmingCharacters(in: .whitespacesAndNewlines),
                    colorHex: state.categoryColor.int64Value,
                    createdAt: shared.DateTimeUtil().now()
                )
                try await categoryDataSource.insertCategory(category: newCategory)
                self.state.isSaving = false
                self.state.categorySavedSuccessfully = true
                self.state.categoryTitle = ""
                self.assignRandomCategoryColor()
            } catch {
                self.state.isSaving = false // Kaydetme durumunu sıfırla
                self.state.categorySavedSuccessfully = false // Başarısız olduğunu belirt
                self.state.alertMessage = "Kategori eklenirken bir hata oluştu: \(error.localizedDescription)"
                self.state.showAlert = true
            }
        }
    }

    func dismissAlert() {
        state.showAlert = false
        state.alertMessage = ""
    }
}
