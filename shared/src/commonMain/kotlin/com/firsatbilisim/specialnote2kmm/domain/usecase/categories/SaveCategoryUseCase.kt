package com.firsatbilisim.specialnote2kmm.domain.usecase.categories

import com.firsatbilisim.specialnote2kmm.domain.model.CategoryModel
import com.firsatbilisim.specialnote2kmm.domain.repository.CategoryDataSource

class SaveCategoryUseCase(
    private val sqlDelightCategoryDataSource: CategoryDataSource
) {
    suspend operator fun invoke(categoryModel: CategoryModel) {
        if (categoryModel.id == null) {
            sqlDelightCategoryDataSource.insertCategory(categoryModel)
        } else {
            sqlDelightCategoryDataSource.updateCategoryById(categoryModel)
        }
    }
}