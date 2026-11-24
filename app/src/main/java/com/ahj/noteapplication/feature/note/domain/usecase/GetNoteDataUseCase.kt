package com.ahj.noteapplication.feature.note.domain.usecase

import com.ahj.noteapplication.core.dataStore.userSettings.UserSettingsImpl
import com.ahj.noteapplication.feature.note.domain.model.NoteDataModel
import com.ahj.noteapplication.feature.note.domain.repository.RepositoryNote
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject


class GetNoteDataUseCase @Inject constructor(
    private val repositoryNote: RepositoryNote,
    private val userSettingsImpl: UserSettingsImpl
) {

    operator fun invoke(): Flow<NoteDataModel> {
        return combine(
            repositoryNote.getNoteData(),
            repositoryNote.getExistsUnsynced(),
            userSettingsImpl.biometricEnable,
            userSettingsImpl.userEmail()

        ) { notes, exists, biometric, email ->

            NoteDataModel(
                notes,
                exists,
                biometric,
                email
            )
        }

    }
}