package com.ahj.noteapplication.feature.note.data.repository

import android.util.Log
import com.ahj.noteapplication.core.common.utils.PublicClient
import com.ahj.noteapplication.core.common.utils.SafeHelper
import com.ahj.noteapplication.core.dataStore.userSettings.UserSetting
import com.ahj.noteapplication.core.database.MyDatabase
import com.ahj.noteapplication.core.tokenManager.TokenManager
import com.ahj.noteapplication.feature.authentication.data.remote.dto.RefreshTokenDto
import com.ahj.noteapplication.feature.note.data.local.db.DAO.NoteDAO
import com.ahj.noteapplication.feature.note.data.local.remote.NoteApiService
import com.ahj.noteapplication.feature.note.data.local.remote.dto.AIRequestDto
import com.ahj.noteapplication.feature.note.data.local.remote.dto.ChangePassDto
import com.ahj.noteapplication.feature.note.data.mapper.toDomain
import com.ahj.noteapplication.feature.note.data.mapper.toDto
import com.ahj.noteapplication.feature.note.data.mapper.toEntity
import com.ahj.noteapplication.feature.note.domain.model.Note
import com.ahj.noteapplication.feature.note.domain.repository.NoteRepository
import com.ahj.noteapplication.feature.note.worker.NoteWorkerScheduler
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.onStart
import javax.inject.Inject


class NoteImplRepository @Inject constructor(
    private val noteDAO: NoteDAO,
    @PublicClient private val api: NoteApiService,
    private val safeHelper: SafeHelper,
    private val worker: NoteWorkerScheduler,
    private val userSettings: UserSetting,
    private val database: MyDatabase,
    private val tokenManager: TokenManager

) : NoteRepository {


    override suspend fun addNote(note: Note): Result<Unit> {

        val insertRoom = safeHelper.safeDatabase {
            noteDAO.upsertNote(
                note.toEntity(false, userSettings.getUserId())
            )
        }

        if (insertRoom.isFailure) {
            return insertRoom
        }

        val networkSync = safeHelper.safeNetwork {
            api.insertNote(note.toDto(userSettings.getUserId()))
        }

        if (networkSync.isSuccess) {
            safeHelper.safeDatabase {
                noteDAO.updateSyncData(true, note.id)
            }
        } else {
            worker.schedulerSync()
        }


        return Result.success(Unit)

    }

    override suspend fun syncNoteData(note: List<Note>): Result<Unit> {
        val network = safeHelper.safeNetwork {
            api.getAllNote()
        }.map {
            it.map { note ->
                note.toEntity()
            }
        }
        if (network.isSuccess) {
            noteDAO.syncNote(network.getOrThrow())
        }

        return Result.success(Unit)
    }

    override fun getNoteData(): Flow<List<Note>> =

        noteDAO.getNoteData()
            .onStart {
                if (noteDAO.getCountNote() == 0) {
                    safeHelper.safeNetwork {
                        api.getAllNote()
                    }.onSuccess { list ->
                        val entityList = list.map { it.toEntity() }
                        noteDAO.syncNote(entityList)
                    }
                }
            }.map { listEntity ->
                listEntity.map { it.toDomain() }
            }
            .catch {
                Log.e("get_note_error", it.toString())
            }

    override suspend fun getNoteById(id: String): Note? {
        return noteDAO.getNoteDataById(id)?.toDomain()
    }

    override suspend fun updateData(note: Note): Result<Unit> {

        val roomUpdate = safeHelper.safeDatabase {
            noteDAO.upsertNote(
                note.toEntity(
                    false,
                    userSettings.getUserId()
                )
            )
        }

        if (roomUpdate.isFailure) {
            return roomUpdate
        }

        val networkSync =
            safeHelper.safeNetwork {
                api.insertNote(
                    note.toDto(userSettings.getUserId())
                )
            }


        if (networkSync.isSuccess) {
            noteDAO.updateSyncData(true, note.id)
        } else {
            worker.schedulerSync()
        }
        return Result.success(Unit)
    }


    override suspend fun deleteNote(note: Note): Boolean {
        val roomDelete = safeHelper.safeDatabase {
            noteDAO.softDeleteNote(
                note.id
            )
        }

        if (roomDelete.isFailure) {
            return false
        }

        val networkSync = safeHelper.safeNetwork { api.deleteNote("eq.${note.id}") }

        if (networkSync.isSuccess) {
            noteDAO.hardDeleteNote(note.id)
        } else {
            worker.schedulerSync()
        }
        return true
    }

    override suspend fun unsyncedData() {

        val roomData = safeHelper.safeDatabase { noteDAO.getNoteUnsynced() }

        if (roomData.isFailure || roomData.getOrThrow().isEmpty()) return

        val noteList = roomData.getOrNull() ?: return


        val syncingData = safeHelper.safeNetwork {
            api.unsyncedData(
                noteList.map { note ->
                    note.toDto()
                }
            )
        }

        if (syncingData.isFailure) return

        safeHelper.safeDatabase {
            noteList.forEach { note ->
                noteDAO.updateSyncData(true, note.id)
            }
        }

    }

    override suspend fun textPrompt(prompt: String): Result<String> =
        safeHelper.safeAIResponse {
            api.aiRequest(AIRequestDto(prompt))
        }.map { it.result }

    override fun getExistsUnsynced(): Flow<Boolean> {
        return noteDAO.getExistsUnsynced()
    }


    override suspend fun logout() {
        try {
            userSettings.deleteUserSetting()
            database.clearAllTables()
        } catch (e: Exception) {
            Log.e("ERROR_LOGOUT", e.message.toString())
        }
    }

    override suspend fun changePassword(pass: String): Result<Unit> {
        val dto = ChangePassDto(password = pass)
        if (needRefresh()){
            val request = sessionRequest()
            if (request.isFailure){
                return request
            }
        }

        return safeHelper.safeNetwork {
            api.changePassword(dto)
        }
    }

    private suspend fun needRefresh(): Boolean {
        val expireIn = tokenManager.getTimeExpire()
        val currentTime = System.currentTimeMillis()
        val needRefresh = (expireIn != null && expireIn > 0L && currentTime >= (expireIn - 60_000L))
        return needRefresh
    }

    private suspend fun sessionRequest(): Result<Unit> {
        val refresh = tokenManager.getRefreshToken()
        if (refresh.isNullOrBlank()) return Result.failure(Exception("expired session"))
       return safeHelper.safeNetwork {
            api.refreshToken(dto = RefreshTokenDto(refresh))
        }.fold(
            onSuccess = { response ->
                tokenManager.saveToken(
                    response.accessToken,
                    response.refreshToken,
                    response.expireIn
                )
                Result.success(Unit)
            },
            onFailure = {
                tokenManager.deleteTokens()
                Result.failure(it)
            }
        )
    }
}
