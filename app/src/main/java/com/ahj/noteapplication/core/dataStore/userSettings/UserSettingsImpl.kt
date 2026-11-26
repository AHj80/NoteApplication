package com.ahj.noteapplication.core.dataStore.userSettings

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.booleanPreferencesKey
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject


class UserSettingsImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : UserSetting {


    companion object {
        private val BIOMETRIC = booleanPreferencesKey("biometric")

        private val USER_SESSION = stringPreferencesKey("user_session")
        private val USER_EMAIL = stringPreferencesKey("user_email")
    }


    override fun getUserEmail(): Flow<String> =
        dataStore.data.map {
            it[USER_EMAIL] ?: ""
        }

    override suspend fun getUserSession() =
        dataStore.data.map {
            it[USER_SESSION]
        }.first()

    override suspend fun getUserId(): String =
        requireNotNull(
            dataStore.data.map {
                it[USER_SESSION]
            }.first()
        )


    override suspend fun saveUserData(email: String, id: String) {
        dataStore.edit {
            it[USER_EMAIL] = email
            it[USER_SESSION] = id
        }
    }


    override suspend fun changeBiometricEnabled(state: Boolean) {
        dataStore.edit {
            it[BIOMETRIC] = state
        }
    }

    override fun biometricEnable(): Flow<Boolean> = dataStore.data.map { it[BIOMETRIC] ?: false }


    override suspend fun deleteUserSetting() {
        dataStore.edit {
            it.clear()
        }
    }



}