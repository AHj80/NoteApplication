package com.ahj.noteapplication.feature.note.domain.usecase

import com.ahj.noteapplication.core.dataStore.userSettings.UserSetting
import com.ahj.noteapplication.feature.note.domain.model.NoteDataModel
import com.ahj.noteapplication.feature.note.domain.repository.NoteRepository
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import javax.inject.Inject


class GetNoteDataUseCase @Inject constructor(
    private val noteRepository: NoteRepository,
    private val userSettings: UserSetting
) {

    operator fun invoke(): Flow<NoteDataModel> {
        return combine(
            noteRepository.getNoteData(),
            noteRepository.getExistsUnsynced(),
            userSettings.biometricEnable(),
            userSettings.getUserEmail()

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