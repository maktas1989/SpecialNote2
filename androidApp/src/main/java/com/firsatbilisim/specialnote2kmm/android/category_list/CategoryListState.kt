package com.firsatbilisim.specialnote2kmm.android.category_list

import com.firsatbilisim.specialnote2kmm.domain.model.CategoryModel

data class CategoryListState(
    val categories: List<CategoryModel> = emptyList(),
    val searchText: String = "",
    val isSearchActive: Boolean = false,
    val isLoading: Boolean = false,
    val errorMessage: String? = null,
    val refreshing: Boolean = false,
)
