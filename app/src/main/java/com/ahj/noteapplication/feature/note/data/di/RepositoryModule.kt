package com.ahj.noteapplication.feature.note.data.di

import com.ahj.noteapplication.feature.note.data.repository.NoteImplRepository
import com.ahj.noteapplication.feature.note.domain.repository.NoteRepository
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import javax.inject.Singleton


@Module
@InstallIn(SingletonComponent::class)
abstract class RepositoryModule {



    @Binds
    @Singleton
    abstract fun provideRepositoryImpl(noteRepositoryImpl: NoteImplRepository): NoteRepository
}