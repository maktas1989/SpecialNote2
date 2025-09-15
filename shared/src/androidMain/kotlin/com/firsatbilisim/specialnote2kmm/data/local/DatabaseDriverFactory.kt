package com.firsatbilisim.specialnote2kmm.data.local

import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.android.AndroidSqliteDriver
import com.firsatbilisim.specialnote2kmm.database.SpecialNoteDatabase

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual class DatabaseDriverFactory(private val context: Context) {
    actual fun createDriver(): SqlDriver {
        return AndroidSqliteDriver(SpecialNoteDatabase.Schema, context, "SpecialNoteDatabase.db")
    }
}