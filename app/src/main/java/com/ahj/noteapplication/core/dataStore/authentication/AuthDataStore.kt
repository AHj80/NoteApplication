package com.ahj.noteapplication.core.dataStore.authentication

interface AuthDataStore {

    suspend fun saveToken(access: String, refresh: String)

    suspend fun getAccessToken(): String?

    suspend fun getRefreshToken(): String?

    suspend fun deleteTokens()
}