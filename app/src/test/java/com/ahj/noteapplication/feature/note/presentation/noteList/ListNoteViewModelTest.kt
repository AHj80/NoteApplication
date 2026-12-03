package com.ahj.noteapplication.feature.note.presentation.noteList

import app.cash.turbine.test
import com.ahj.noteapplication.core.dataStore.userSettings.UserSetting
import com.ahj.noteapplication.feature.note.domain.model.Note
import com.ahj.noteapplication.feature.note.domain.model.NoteDataModel
import com.ahj.noteapplication.feature.note.domain.repository.NoteRepository
import com.ahj.noteapplication.feature.note.domain.usecase.GetNoteDataUseCase
import com.ahj.noteapplication.feature.note.presentation.noteList.utils.MainDispatcherRule
import com.google.common.truth.Truth
import io.mockk.every
import io.mockk.mockk
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.test.runTest
import org.junit.Before
import org.junit.Rule
import org.junit.Test

class ListNoteViewModelTest {

    @get:Rule
    val mainDispatcherRule = MainDispatcherRule()

    lateinit var repository: NoteRepository
    lateinit var useCase: GetNoteDataUseCase
    lateinit var userSetting: UserSetting

    @Before
    fun setup() {

        repository = mockk()
        userSetting = mockk()
        useCase = GetNoteDataUseCase(repository, userSetting)

    }

    @Test
    fun `get note data test`() = runTest {

        val fakeNote = listOf<Note>()
        val fakeExist =true
        val fakeBiometric = true
        val fakeEmail = "amirhosseinjalili80@gmail.com"

        every { repository.getNoteData() } returns flowOf(fakeNote)
        every { repository.getExistsUnsynced() } returns flowOf(fakeExist)
        every { userSetting.biometricEnable() } returns flowOf(fakeBiometric)
        every { userSetting.getUserEmail() } returns flowOf(fakeEmail)

        val noteModelFake = NoteDataModel(fakeNote , fakeExist , fakeBiometric , fakeEmail)
        useCase().test {
            val data = awaitItem()
            Truth.assertThat(data).isEqualTo(noteModelFake)
            awaitComplete()
        }


    }
}
