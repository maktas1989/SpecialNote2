import Foundation
import shared
import SwiftUI

struct CategoryInsertState {
    var categoryTitle: String = ""
    var categoryColor: KotlinLong
    var showAlert: Bool = false
    var alertMessage: String = ""
    var isSaving: Bool = false
    var categorySavedSuccessfully: Bool = false
}
