package com.ahj.noteapplication.feature.note.worker

import android.content.Context
import androidx.hilt.work.HiltWorker
import androidx.work.CoroutineWorker
import androidx.work.WorkerParameters
import com.ahj.noteapplication.feature.note.domain.repository.NoteRepository
import dagger.assisted.Assisted
import dagger.assisted.AssistedInject


@HiltWorker
class SyncNoteWorker @AssistedInject constructor(
    @Assisted context: Context,
    @Assisted workerParams : WorkerParameters,
    private val repository: NoteRepository
): CoroutineWorker(context , workerParams){
    override suspend fun doWork(): Result {

        return try {
            repository.unsyncedData()
            Result.success()
        }catch (_: Exception){
            if (runAttemptCount<3)
                Result.retry()
            else {
                Result.failure()
            }
        }

    }
}