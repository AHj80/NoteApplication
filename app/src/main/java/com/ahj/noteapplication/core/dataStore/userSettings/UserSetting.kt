package com.ahj.noteapplication.core.dataStore.userSettings

import kotlinx.coroutines.flow.Flow

interface UserSetting {

    suspend fun saveUserData(email: String, id: String)

    suspend fun getUserEmail(): String?

    suspend fun getUserSession(): String?

    suspend fun changeBiometricEnabled(state: Boolean)

    fun biometricEnable(): Flow<Boolean>

    suspend fun deleteUserSetting()


}