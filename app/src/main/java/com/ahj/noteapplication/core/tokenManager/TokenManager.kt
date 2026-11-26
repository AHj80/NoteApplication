package com.ahj.noteapplication.core.tokenManager


interface TokenManager {

    suspend fun getAccessToken(): String?

    suspend fun getRefreshToken(): String?

    suspend fun saveToken(access: String , refresh : String)

    suspend fun deleteTokens()



}