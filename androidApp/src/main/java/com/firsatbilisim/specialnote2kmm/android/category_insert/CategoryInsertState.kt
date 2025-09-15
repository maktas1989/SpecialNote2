package com.firsatbilisim.specialnote2kmm.android.category_insert

data class CategoryInsertState(
    val title: String = "",
    val categoryColor: Long = 0xFFFFFF,
    val isLoading: Boolean = false, // Yeni eklendi
    val errorMessage: String? = null // Yeni eklendi
)
