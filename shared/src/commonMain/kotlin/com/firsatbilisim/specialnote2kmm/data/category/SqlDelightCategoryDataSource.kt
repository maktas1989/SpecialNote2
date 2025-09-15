package com.firsatbilisim.specialnote2kmm.data.category

import com.firsatbilisim.specialnote2kmm.database.SpecialNoteDatabase
import com.firsatbilisim.specialnote2kmm.domain.category.Category
import com.firsatbilisim.specialnote2kmm.domain.category.CategoryDataSource

class SqlDelightCategoryDataSource(db: SpecialNoteDatabase): CategoryDataSource {
    private val queries = db.categoryQueries

    override suspend fun insertCategory(category: Category) {
        queries.insertCategory(
            title = category.title,
            colorHex = category.colorHex,
            createdAt = category.toCategoryEntity().createdAt
        )
    }

    override suspend fun getAllCategories(): List<Category> {
        return queries.getAllCategories().executeAsList().map { it.toCategory() }
    }

    override suspend fun getCategoriesById(id: Long): Category? {
        return queries.getCategoryById(id = id).executeAsOneOrNull()?.toCategory()
    }

    override suspend fun updateCategoryById(category: Category) {
        category.id?.let {
            queries.updateCategoryById(
                title = category.title,
                colorHex = category.colorHex,
                id = it
            )
        }
    }

    override suspend fun deleteCategoryById(id: Long) {
        queries.deleteCategoryById(id = id)
    }
}