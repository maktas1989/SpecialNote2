package com.firsatbilisim.specialnote2kmm.data.local

import app.cash.sqldelight.db.SqlDriver
import app.cash.sqldelight.driver.native.NativeSqliteDriver
import com.firsatbilisim.specialnote2kmm.database.SpecialNoteDatabase

@Suppress("EXPECT_ACTUAL_CLASSIFIERS_ARE_IN_BETA_WARNING")
actual class DatabaseDriverFactory {
    actual fun createDriver(): SqlDriver {
        return NativeSqliteDriver(SpecialNoteDatabase.Schema, "SpecialNoteDatabase.db")
    }
}