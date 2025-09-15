package com.firsatbilisim.specialnote2kmm.domain.category

interface CategoryDataSource {
    suspend fun insertCategory(category: Category)
    suspend fun getAllCategories(): List<Category>
    suspend fun getCategoriesById(id: Long): Category?
    suspend fun updateCategoryById(category: Category)
    suspend fun deleteCategoryById(id: Long)
}