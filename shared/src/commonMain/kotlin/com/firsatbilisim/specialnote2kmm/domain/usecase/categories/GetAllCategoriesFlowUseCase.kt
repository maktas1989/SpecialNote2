package com.firsatbilisim.specialnote2kmm.domain.usecase.categories

import com.firsatbilisim.specialnote2kmm.domain.model.CategoryModel
import com.firsatbilisim.specialnote2kmm.domain.repository.CategoryDataSource
import kotlinx.coroutines.flow.Flow

class GetAllCategoriesFlowUseCase(
    private val sqlDelightCategoryDataSource: CategoryDataSource
) {
     operator fun invoke(): Flow<List<CategoryModel>> {
        return sqlDelightCategoryDataSource.getAllCategories()
    }
}