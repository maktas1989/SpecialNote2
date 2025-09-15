package com.firsatbilisim.specialnote2kmm.android.category_update

data class CategoryUpdateState(
    val title: String = "",
    val categoryColor: Long = 0xFFFFFF,
    val isLoading: Boolean = false, // Yeni eklendi
    val errorMessage: String? = null // Yeni eklendi
)
