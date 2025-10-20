package com.firsatbilisim.specialnote2kmm.domain.usecase.categories

import com.firsatbilisim.specialnote2kmm.domain.repository.CategoryDataSource

class DeleteCategoryUseCase(
    private val sqlDelightCategoryDataSource: CategoryDataSource
) {
    suspend operator fun invoke(id: Long) {
        sqlDelightCategoryDataSource.deleteCategoryById(id)
    }
}