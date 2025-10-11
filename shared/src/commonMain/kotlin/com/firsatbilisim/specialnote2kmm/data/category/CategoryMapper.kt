package com.firsatbilisim.specialnote2kmm.data.category

import com.firsatbilisim.specialnote2kmm.domain.category.Category
import database.CategoryEntity
import kotlinx.serialization.encodeToString
import kotlinx.serialization.json.Json

fun CategoryEntity.toCategory(): Category {
    return Category(
        id = id,
        title = title,
        colorHex = colorHex,
        createdAt = Json.decodeFromString(createdAt)
    )
}

fun Category.toCategoryEntity(): CategoryEntity {
    return CategoryEntity(
        id = id ?: 0,
        title = title,
        colorHex = colorHex,
        createdAt = Json.encodeToString(createdAt)
    )
}