package com.firsatbilisim.specialnote2kmm.domain.usecase.categories

import com.firsatbilisim.specialnote2kmm.domain.model.CategoryModel
import com.firsatbilisim.specialnote2kmm.domain.repository.CategoryDataSource

class GetCategoryByIdUseCase(
    private val sqlDelightCategoryDataSource: CategoryDataSource
) {
    suspend operator fun invoke(id: Long): CategoryModel? {
        return sqlDelightCategoryDataSource.getCategoriesById(id)
    }
}