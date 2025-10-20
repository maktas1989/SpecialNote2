package com.firsatbilisim.specialnote2kmm.domain.repository

import com.firsatbilisim.specialnote2kmm.domain.model.CategoryModel
import kotlinx.coroutines.flow.Flow

interface CategoryDataSource {
    suspend fun insertCategory(categoryModel: CategoryModel)
    fun getAllCategories(): Flow<List<CategoryModel>>
    suspend fun getCategoriesById(id: Long): CategoryModel?
    suspend fun updateCategoryById(categoryModel: CategoryModel)
    suspend fun deleteCategoryById(id: Long)
}