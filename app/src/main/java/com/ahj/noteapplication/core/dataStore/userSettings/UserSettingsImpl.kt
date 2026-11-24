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


    override suspend fun getUserEmail() =
        dataStore.data.map {
            it[USER_EMAIL]
        }.first()

    override suspend fun getUserSession() =
        dataStore.data.map {
            it[USER_SESSION]
        }.first()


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

    //----------------------------------------------------------------------------------------------


    /*suspend fun getSessionResult(): Boolean {
        return try {
            auth.awaitInitialization()
            val session = auth.currentSessionOrNull()
            session != null
        } catch (e: IOException) {

            true
        } catch (e: Exception) {
            false
        }
    }

    fun accessToken(): String? = auth.currentAccessTokenOrNull()

    fun userEmail(): Flow<String> {

        return flow {
            val email = auth.currentUserOrNull()?.email
            emit(email ?: "Guest")
        }
    }


    suspend fun getUserId(): String {
        auth.awaitInitialization()

        return requireNotNull(
            auth.currentUserOrNull()?.id
        ) {
            "user authentication failed"
        }
    }

    fun validateToken(): SharedFlow<SessionStatus> = auth.sessionStatus

    suspend fun deleteSession() = auth.sessionManager.deleteSession()
*/


}