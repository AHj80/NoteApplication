package com.ahj.noteapplication.core.tokenManager

import com.ahj.noteapplication.core.dataStore.authentication.AuthDataStore
import com.ahj.noteapplication.core.security.CryptoManager
import javax.inject.Inject
import javax.inject.Singleton

@Singleton
class TokenManagerImpl @Inject constructor(
    private val authDataStore: AuthDataStore,
    private val cryptoManager: CryptoManager
) : TokenManager {

    override suspend fun saveToken(access: String, refresh: String, expireIn: Long) {
        val access = cryptoManager.encrypt(access)
        val refresh = cryptoManager.encrypt(refresh)
        val timeExpire = System.currentTimeMillis() + (expireIn * 1000L)
        authDataStore.saveToken(access, refresh, timeExpire)
    }


    override suspend fun getAccessToken(): String? {

        val accessKey = authDataStore.getAccessToken() ?: return null
        val accessToken = cryptoManager.decrypt(accessKey)

        if (accessToken.isNullOrBlank()) {
            authDataStore.deleteTokens()
            return null
        }

        return accessToken
    }

    override suspend fun getRefreshToken(): String? {
        val refreshKey = authDataStore.getRefreshToken() ?: return null
        val refreshToken = cryptoManager.decrypt(refreshKey)

        if (refreshToken.isNullOrBlank()) {
            authDataStore.deleteTokens()
            return null
        }
        return refreshToken
    }

    override suspend fun getTimeExpire() = authDataStore.getTimeExpire()


    override suspend fun deleteTokens() = authDataStore.deleteTokens()

}