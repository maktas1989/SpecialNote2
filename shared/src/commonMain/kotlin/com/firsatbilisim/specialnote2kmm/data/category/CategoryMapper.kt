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
        createdAt = Json.decodeFromString(createdAt) // ✨ JSON String'den LocalDateTime'a çevir
    )
}

fun Category.toCategoryEntity(): CategoryEntity {
    return CategoryEntity(
        id = id ?: 0, // id null ise varsayılan değer ver (veya id'nin primary key olduğunu varsayarak)
        title = title,
        colorHex = colorHex,
        // 🔥 BURAYI DİKKATLİ KONTROL ET! ARTIK LONG'A ÇEVİRMİYORUZ, JSON STRING'E ÇEVİRİYORUZ!
        createdAt = Json.encodeToString(createdAt) // ✨ LocalDateTime'ı JSON String'e çevir
    )
}