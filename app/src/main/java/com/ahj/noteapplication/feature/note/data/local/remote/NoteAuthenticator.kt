package com.ahj.noteapplication.feature.note.data.local.remote

import com.ahj.noteapplication.core.common.utils.RefreshClient
import com.ahj.noteapplication.core.dataStore.userSettings.UserSetting
import com.ahj.noteapplication.core.tokenManager.TokenManager
import com.ahj.noteapplication.feature.authentication.data.remote.dto.RefreshTokenDto
import kotlinx.coroutines.runBlocking
import okhttp3.Authenticator
import okhttp3.Request
import okhttp3.Response
import okhttp3.Route
import java.io.IOException
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class NoteAuthenticator @Inject constructor(
    private val tokenManager: TokenManager,
    private val userSetting: UserSetting,
    @RefreshClient private val noteApiService: NoteApiService
) : Authenticator {

    companion object {
        private const val HEADER = "Authorization"
        private const val TOKEN_TYPE = "Bearer"
        private const val MAX_ATTEMPTS = 2
    }


    override fun authenticate(route: Route?, response: Response): Request? {

        val failedToken = response.request.header(HEADER)?.removePrefix("$TOKEN_TYPE ")?.trim()

        if (failedToken.isNullOrBlank()) {
            return null
        }


        if (responseCount(response) >= MAX_ATTEMPTS) {
            return null
        }

        synchronized(this) {

            val currentAccessToken = runBlocking { tokenManager.getAccessToken() }
            val currentRefreshToken = runBlocking { tokenManager.getRefreshToken() }

            if (!currentAccessToken.isNullOrBlank() && currentAccessToken != failedToken) {
                return response.request.newBuilder()
                    .header(HEADER, "$TOKEN_TYPE $currentAccessToken")
                    .build()
            }


            if (currentRefreshToken.isNullOrBlank()) {
                return null
            }

            val newToken = try {
                runBlocking { noteApiService.refreshToken(dto = RefreshTokenDto(currentRefreshToken)) }
            } catch (_: IOException) {
                return null
            }

            if (!newToken.isSuccessful) {
                runBlocking {
                    if (newToken.code() in 400..403) {
                        tokenManager.deleteTokens()
                        userSetting.deleteUserSetting()
                    }
                }
                return null
            }

            val body = newToken.body() ?: return null
            runBlocking {
                tokenManager.saveToken(body.accessToken, body.refreshToken, body.expireIn)
                userSetting.saveUserData(body.user.email, body.user.id)
            }


            return response.request.newBuilder()
                .header(HEADER, "$TOKEN_TYPE ${body.accessToken}")
                .build()

        }


    }


    private fun responseCount(response: Response): Int {

        var count = 1
        var responseCount = response.priorResponse
        while (responseCount != null) {
            count++
            responseCount = responseCount.priorResponse
        }
        return count
    }
}