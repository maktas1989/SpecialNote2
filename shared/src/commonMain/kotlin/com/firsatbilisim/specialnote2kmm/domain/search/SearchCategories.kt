package com.firsatbilisim.specialnote2kmm.domain.search

import com.firsatbilisim.specialnote2kmm.domain.model.CategoryModel
import com.firsatbilisim.specialnote2kmm.utils.DateTimeUtil

class SearchCategories {
    fun execute(categories: List<CategoryModel>, query: String): List<CategoryModel> {
        if (query.isBlank()) {
            return categories
        }
        return categories.filter {
            it.title.trim().lowercase().contains(query.lowercase())
        }.sortedBy {
            DateTimeUtil.toEpochMilliseconds(it.createdAt)
        }
    }
}