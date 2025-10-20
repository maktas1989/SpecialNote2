package com.firsatbilisim.specialnote2kmm.android.category_update

import kotlinx.datetime.LocalDateTime

data class CategoryUpdateState(
    val categoryId: Long? = null,
    val title: String = "",
    val categoryColor: Long = 0xFFFFFF,
    val createdAt: LocalDateTime? = null,
    val isLoading: Boolean = false, // Yeni eklendi
    val errorMessage: String? = null // Yeni eklendi
)
