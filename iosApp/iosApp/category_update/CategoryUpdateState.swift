import Foundation
import shared
import SwiftUI

struct CategoryUpdateState {
    var categoryId: Int64?
    var categoryTitle: String = ""
    var categoryColor: Int64
    var isLoadingCategory: Bool = false
    var isUpdating: Bool = false
    var errorMessage: String? = nil
    var categoryUpdatedSuccessfully: Bool = false
    var showAlert: Bool = false
}
