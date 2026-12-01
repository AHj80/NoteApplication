package com.ahj.noteapplication.core.tokenManager


interface TokenManager {

    suspend fun getAccessToken(): String?

    suspend fun getRefreshToken(): String?

    suspend fun getTimeExpire(): Long?

    suspend fun saveToken(access: String , refresh : String , expireIn: Long)


    suspend fun deleteTokens()



}