package com.ahj.noteapplication.core.dataStore.authentication

interface AuthDataStore {

    suspend fun saveToken(access: String, refresh: String, time: Long)


    suspend fun getAccessToken(): String?

    suspend fun getRefreshToken(): String?

    suspend fun getTimeExpire(): Long?

    suspend fun deleteTokens()
}