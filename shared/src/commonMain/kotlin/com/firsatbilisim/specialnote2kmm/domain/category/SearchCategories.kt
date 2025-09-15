package com.firsatbilisim.specialnote2kmm.domain.category

import com.firsatbilisim.specialnote2kmm.domain.time.DateTimeUtil

class SearchCategories {
    fun execute(categories: List<Category>, query: String): List<Category> {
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