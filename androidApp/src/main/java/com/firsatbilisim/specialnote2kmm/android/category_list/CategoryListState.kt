package com.firsatbilisim.specialnote2kmm.android.category_list

import com.firsatbilisim.specialnote2kmm.domain.category.Category

data class CategoryListState(
    val categories: List<Category> = emptyList(),
    val searchText: String = "",
    val isSearchActive: Boolean = false,
    val isLoading: Boolean = false, // Bu satırı ekle
    val errorMessage: String? = null, // Bu satırı ekle
    val refreshing: Boolean = false,
)
