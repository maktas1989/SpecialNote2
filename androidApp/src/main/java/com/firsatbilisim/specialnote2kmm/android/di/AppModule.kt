package com.firsatbilisim.specialnote2kmm.android.di

import android.app.Application
import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import com.firsatbilisim.specialnote2kmm.android.notification.AndroidAlarmScheduler
import com.firsatbilisim.specialnote2kmm.data.category.SqlDelightCategoryDataSource
import com.firsatbilisim.specialnote2kmm.data.local.DatabaseDriverFactory
import com.firsatbilisim.specialnote2kmm.data.note.SqlDelightNoteDataSource
import com.firsatbilisim.specialnote2kmm.database.SpecialNoteDatabase
import com.firsatbilisim.specialnote2kmm.domain.category.CategoryDataSource
import com.firsatbilisim.specialnote2kmm.domain.note.NoteDataSource
import com.firsatbilisim.specialnote2kmm.domain.notification.AlarmScheduler
import com.firsatbilisim.specialnote2kmm.utils.MessageDisplay
import com.firsatbilisim.specialnote2kmm.utils.MessageDisplay as AndroidMessageDisplay
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton



@Module
@InstallIn(SingletonComponent::class)
object AppModule {

    @Provides
    @Singleton
    fun provideSqlDriver(app: Application): SqlDriver {
        return DatabaseDriverFactory(app).createDriver()
    }

    @Provides
    @Singleton
    fun provideCategoryDataSource(driver: SqlDriver): CategoryDataSource {
        return SqlDelightCategoryDataSource(SpecialNoteDatabase(driver))
    }

    @Provides
    @Singleton
    fun provideNoteDataSource(driver: SqlDriver): NoteDataSource {
        return SqlDelightNoteDataSource(SpecialNoteDatabase(driver))
    }

    @Provides
    @Singleton
    fun provideMessageDisplay(@ApplicationContext context: Context): MessageDisplay {
        return AndroidMessageDisplay(context)
    }

    // YENİ EKLENECEK KOD: AlarmScheduler sağlayıcısı
    @Provides
    @Singleton
    fun provideAlarmScheduler(application: Application): AlarmScheduler {
        return AndroidAlarmScheduler(application)
    }
}