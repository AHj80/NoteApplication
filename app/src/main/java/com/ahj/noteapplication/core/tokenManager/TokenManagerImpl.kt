package com.ahj.noteapplication.core.tokenManager

import com.ahj.noteapplication.core.dataStore.authentication.AuthDataStore
import com.ahj.noteapplication.core.security.CryptoManager
import javax.inject.Inject


class TokenManagerImpl @Inject constructor(
    private val authDataStore: AuthDataStore,
    private val cryptoManager: CryptoManager
) : TokenManager {

    override suspend fun saveToken(access: String, refresh: String) {
        val access = cryptoManager.encrypt(access)
        val refresh = cryptoManager.encrypt(refresh)
        authDataStore.saveToken(access, refresh)
    }

    override suspend fun getAccessToken(): String {
        val access = cryptoManager.decrypt(authDataStore.getAccessToken() ?: "")
        return access
    }

    override suspend fun getRefreshToken(): String {
        val refresh = cryptoManager.decrypt(authDataStore.getRefreshToken() ?: "")
        return refresh
    }

    override suspend fun deleteTokens() = authDataStore.deleteTokens()

}