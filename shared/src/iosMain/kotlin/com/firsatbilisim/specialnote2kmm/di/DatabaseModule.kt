package com.firsatbilisim.specialnote2kmm.di

import com.firsatbilisim.specialnote2kmm.data.repository.SqlDelightCategoryDataSource
import com.firsatbilisim.specialnote2kmm.data.local.DatabaseDriverFactory // Bu importun olduğundan emin ol
import com.firsatbilisim.specialnote2kmm.data.repository.SqlDelightNoteDataSource // <<< YENİ IMPORT
import com.firsatbilisim.specialnote2kmm.database.SpecialNoteDatabase
import com.firsatbilisim.specialnote2kmm.domain.repository.CategoryDataSource
import com.firsatbilisim.specialnote2kmm.domain.repository.NoteDataSource // <<< YENİ IMPORT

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