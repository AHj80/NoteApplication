package com.ahj.noteapplication.feature.note.domain.usecase

import com.ahj.noteapplication.feature.note.domain.repository.NoteRepository
import javax.inject.Inject


class GetNoteByIdUseCase @Inject constructor(
     private val noteRepository: NoteRepository
) {

    suspend operator fun invoke(id: String) = noteRepository.getNoteById(id)

}