package com.firsatbilisim.specialnote2kmm.android.category_insert

import kotlinx.datetime.LocalDateTime

data class CategoryInsertState(
    val categoryId: Long? = null,
    val title: String = "",
    val categoryColor: Long = 0xFFFFFF,
    val createdAt: LocalDateTime? = null,
    val isLoading: Boolean = false, // Yeni eklendi
    val errorMessage: String? = null // Yeni eklendi
)
