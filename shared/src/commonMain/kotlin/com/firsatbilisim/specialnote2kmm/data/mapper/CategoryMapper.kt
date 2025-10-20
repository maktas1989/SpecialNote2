package com.firsatbilisim.specialnote2kmm.data.mapper

import com.firsatbilisim.specialnote2kmm.domain.model.CategoryModel
import database.CategoryEntity
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

fun CategoryEntity.toCategory(): CategoryModel {
    return CategoryModel(
        id = id,
        title = title,
        colorHex = colorHex,
        createdAt = Json.decodeFromString(createdAt)
    )
}

fun CategoryModel.toCategoryEntity(): CategoryEntity {
    return CategoryEntity(
        id = id ?: 0,
        title = title,
        colorHex = colorHex,
        createdAt = Json.encodeToString(createdAt)
    )
}