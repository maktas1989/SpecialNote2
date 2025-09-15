package com.firsatbilisim.specialnote2kmm.di

import com.firsatbilisim.specialnote2kmm.data.category.SqlDelightCategoryDataSource
import com.firsatbilisim.specialnote2kmm.data.local.DatabaseDriverFactory // Bu importun olduğundan emin ol
import com.firsatbilisim.specialnote2kmm.data.note.SqlDelightNoteDataSource // <<< YENİ IMPORT
import com.firsatbilisim.specialnote2kmm.database.SpecialNoteDatabase
import com.firsatbilisim.specialnote2kmm.domain.category.CategoryDataSource
import com.firsatbilisim.specialnote2kmm.domain.note.NoteDataSource // <<< YENİ IMPORT

object DatabaseModule {
    private val factory by lazy { DatabaseDriverFactory() }

    val database: SpecialNoteDatabase by lazy {
        SpecialNoteDatabase(factory.createDriver())
    }

    val categoryDataSource: CategoryDataSource by lazy {
        SqlDelightCategoryDataSource(database)
    }

    val noteDataSource: NoteDataSource by lazy {
        SqlDelightNoteDataSource(database)
    }
}