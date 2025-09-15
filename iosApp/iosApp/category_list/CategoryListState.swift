import Foundation
import shared

struct CategoryListState {
    var categories: [shared.Category] = []
    var searchText: String = ""
    var isSearchActive: Bool = false
    var isLoading: Bool = false
    var errorMessage: String? = nil
}
