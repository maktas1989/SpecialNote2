package com.firsatbilisim.specialnote2kmm.android.di

import android.app.Application
import android.content.Context
import app.cash.sqldelight.db.SqlDriver
import com.firsatbilisim.specialnote2kmm.android.notification.AndroidAlarmScheduler
import com.firsatbilisim.specialnote2kmm.data.local.DatabaseDriverFactory
import com.firsatbilisim.specialnote2kmm.data.repository.SqlDelightCategoryDataSource
import com.firsatbilisim.specialnote2kmm.data.repository.SqlDelightNoteDataSource
import com.firsatbilisim.specialnote2kmm.database.SpecialNoteDatabase
import com.firsatbilisim.specialnote2kmm.domain.notification.AlarmScheduler
import com.firsatbilisim.specialnote2kmm.domain.repository.CategoryDataSource
import com.firsatbilisim.specialnote2kmm.domain.repository.NoteDataSource
import com.firsatbilisim.specialnote2kmm.domain.usecase.categories.DeleteCategoryUseCase
import com.firsatbilisim.specialnote2kmm.domain.usecase.categories.GetAllCategoriesFlowUseCase
import com.firsatbilisim.specialnote2kmm.domain.usecase.categories.GetCategoryByIdUseCase
import com.firsatbilisim.specialnote2kmm.domain.usecase.categories.SaveCategoryUseCase
import com.firsatbilisim.specialnote2kmm.domain.usecase.notes.DeleteNoteUseCase
import com.firsatbilisim.specialnote2kmm.domain.usecase.notes.GetAllNotesFlowUseCase
import com.firsatbilisim.specialnote2kmm.domain.usecase.notes.SaveNoteUseCase
import com.firsatbilisim.specialnote2kmm.utils.MessageDisplay
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.android.qualifiers.ApplicationContext
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton
import com.firsatbilisim.specialnote2kmm.utils.MessageDisplay as AndroidMessageDisplay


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
    fun provideGetAllCategoriesFlowUseCase(
        categoryDataSource: CategoryDataSource
    ): GetAllCategoriesFlowUseCase {
        return GetAllCategoriesFlowUseCase(categoryDataSource)
    }

    @Provides
    @Singleton
    fun provideSaveCategoryUseCase(
        saveCategoryUseCase: CategoryDataSource
    ): SaveCategoryUseCase {
        return SaveCategoryUseCase(saveCategoryUseCase)
    }

    @Provides
    @Singleton
    fun provideGetCategoryByIdUseCase(
        getCategoryByIdUseCase: CategoryDataSource
    ): GetCategoryByIdUseCase {
        return GetCategoryByIdUseCase(getCategoryByIdUseCase)
    }

    @Provides
    @Singleton
    fun provideDeleteCategoryUseCase(
        deleteCategoryDataSource: CategoryDataSource
    ): DeleteCategoryUseCase {
        return DeleteCategoryUseCase(deleteCategoryDataSource)
    }

    @Provides
    @Singleton
    fun provideNoteDataSource(driver: SqlDriver): NoteDataSource {
        return SqlDelightNoteDataSource(SpecialNoteDatabase(driver))
    }

    @Provides
    @Singleton
    fun provideGetAllNotesFlowUseCase(
        noteDataSource: NoteDataSource
    ): GetAllNotesFlowUseCase {
        return GetAllNotesFlowUseCase(noteDataSource)
    }

    @Provides
    @Singleton
    fun provideSaveNoteUseCase(dataSource: NoteDataSource): SaveNoteUseCase {
        return SaveNoteUseCase(dataSource)
    }


    @Provides
    @Singleton
    fun provideDeleteNoteUseCase(dataSource: NoteDataSource): DeleteNoteUseCase {
        return DeleteNoteUseCase(dataSource)
    }


    @Provides
    @Singleton
    fun provideMessageDisplay(@ApplicationContext context: Context): MessageDisplay {
        return AndroidMessageDisplay(context)
    }

    @Provides
    @Singleton
    fun provideAlarmScheduler(application: Application): AlarmScheduler {
        return AndroidAlarmScheduler(application)
    }

}