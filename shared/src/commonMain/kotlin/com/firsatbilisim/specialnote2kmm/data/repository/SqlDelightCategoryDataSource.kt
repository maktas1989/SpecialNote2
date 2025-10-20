package com.firsatbilisim.specialnote2kmm.data.repository

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import com.firsatbilisim.specialnote2kmm.data.mapper.toCategory
import com.firsatbilisim.specialnote2kmm.data.mapper.toCategoryEntity
import com.firsatbilisim.specialnote2kmm.database.SpecialNoteDatabase
import com.firsatbilisim.specialnote2kmm.domain.model.CategoryModel
import com.firsatbilisim.specialnote2kmm.domain.repository.CategoryDataSource
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class SqlDelightCategoryDataSource(
    db: SpecialNoteDatabase
): CategoryDataSource {
    private val queries = db.categoryQueries

    override suspend fun insertCategory(categoryModel: CategoryModel) {
        queries.insertCategory(
            title = categoryModel.title,
            colorHex = categoryModel.colorHex,
            createdAt = categoryModel.toCategoryEntity().createdAt
        )
    }

    override fun getAllCategories(): Flow<List<CategoryModel>> {
        return queries.getAllCategories().asFlow().mapToList(Dispatchers.IO).map { categoryEntities ->
            categoryEntities.map { it.toCategory() }
        }
    }

    override suspend fun getCategoriesById(id: Long): CategoryModel? {
        return queries.getCategoryById(id = id).executeAsOneOrNull()?.toCategory()
    }

    override suspend fun updateCategoryById(categoryModel: CategoryModel) {
        categoryModel.id?.let {
            queries.updateCategoryById(
                title = categoryModel.title,
                colorHex = categoryModel.colorHex,
                id = it
            )
        }
    }

    override suspend fun deleteCategoryById(id: Long) {
        queries.deleteCategoryById(id = id)
    }
}