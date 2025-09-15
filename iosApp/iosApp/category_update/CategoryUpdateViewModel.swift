import Foundation
import shared
import SwiftUI

@MainActor class CategoryUpdateViewModel: ObservableObject {
    private let categoryDataSource: CategoryDataSource = shared.DatabaseModule().categoryDataSource
    
    @Published var state: CategoryUpdateState
    init(categoryId: Int64?) {
        self.state = CategoryUpdateState(
            categoryId: categoryId,
            categoryTitle: "",
            categoryColor: Int64(shared.ColorsKt.generateRandomNoteColorHex()),
            isLoadingCategory: false,
            isUpdating: false,
            errorMessage: nil,
            categoryUpdatedSuccessfully: false,
            showAlert: false
        )

        if let id = categoryId {
            loadCategory(id: id)
        } else {
            state.errorMessage = "Kategori ID'si sağlanmadı. Güncelleme yapılamıyor."
            state.showAlert = true
        }
    }

    func loadCategory(id: Int64) {
        state.isLoadingCategory = true
        state.errorMessage = nil

        Task { @MainActor in
            do {
                let category: shared.Category? = try await categoryDataSource.getCategoriesById(id: id)

                if let actualCategory = category {
                    self.state.categoryTitle = actualCategory.title
                    self.state.categoryColor = actualCategory.colorHex
                } else {
                    self.state.errorMessage = "Kategori bulunamadı."
                    self.state.showAlert = true
                }

            } catch {
                self.state.errorMessage = "Kategori yüklenirken hata: \(error.localizedDescription)"
                self.state.showAlert = true
                print("Kategori yüklenirken hata: \(error.localizedDescription)")
            }
            self.state.isLoadingCategory = false
        }
    }

    func onCategoryTitleChange(newText: String) {
        state.categoryTitle = newText
        if state.showAlert && state.errorMessage == "Kategori başlığı boş olamaz!" {
            state.showAlert = false
            state.errorMessage = nil
        }
    }

    func assignRandomCategoryColor() {
        state.categoryColor = Int64(shared.ColorsKt.generateRandomNoteColorHex())
    }

    func updateCategory() {
        guard let categoryId = state.categoryId else {
            state.errorMessage = "Güncellenecek kategori ID'si bulunamadı."
            state.showAlert = true
            return
        }

        guard !state.categoryTitle.trimmingCharacters(in: .whitespacesAndNewlines).isEmpty else {
            state.errorMessage = "Kategori başlığı boş olamaz!"
            state.showAlert = true
            return
        }

        state.isUpdating = true
        state.errorMessage = nil

        let updatedCategory = shared.Category(
            id: KotlinLong(value: categoryId),
            title: state.categoryTitle.trimmingCharacters(in: .whitespacesAndNewlines),
            colorHex: state.categoryColor,
            createdAt: shared.DateTimeUtil().now()
        )
        categoryDataSource.updateCategoryById(category: updatedCategory) { [weak self] error in
            guard let self = self else { return }
            self.state.isUpdating = false

            if let error = error {
                self.state.errorMessage = "Kategori güncellenirken bir hata oluştu: \(error.localizedDescription)"
                self.state.categoryUpdatedSuccessfully = false
                self.state.showAlert = true
            } else {
                self.state.categoryUpdatedSuccessfully = true
                self.state.errorMessage = nil
            }
        }
    }
}
