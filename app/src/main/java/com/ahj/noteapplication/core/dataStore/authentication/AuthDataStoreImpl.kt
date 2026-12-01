package com.ahj.noteapplication.core.dataStore.authentication

import androidx.datastore.core.DataStore
import androidx.datastore.preferences.core.Preferences
import androidx.datastore.preferences.core.edit
import androidx.datastore.preferences.core.longPreferencesKey
import androidx.datastore.preferences.core.stringPreferencesKey
import kotlinx.coroutines.flow.first
import kotlinx.coroutines.flow.map
import javax.inject.Inject


class AuthDataStoreImpl @Inject constructor(
    private val dataStore: DataStore<Preferences>
) : AuthDataStore {


    companion object {
        private val ACCESS_TOKEN = stringPreferencesKey("access_token")
        private val REFRESH_TOKEN = stringPreferencesKey("refresh_token")
        private val TIME_EXPIRE = longPreferencesKey("time_expire")

    }

    override suspend fun getAccessToken() =
        dataStore.data.map {
            it[ACCESS_TOKEN]
        }.first()

    override suspend fun getRefreshToken() =
        dataStore.data.map {
            it[REFRESH_TOKEN]
        }.first()

    override suspend fun getTimeExpire() =
        dataStore.data.map {
            it[TIME_EXPIRE]
        }.first()



    override suspend fun saveToken(access: String, refresh: String , time: Long) {
        dataStore.edit {
            it[ACCESS_TOKEN] = access
            it[REFRESH_TOKEN] = refresh
            it[TIME_EXPIRE] = time

        }
    }

    override suspend fun deleteTokens() {
        dataStore.edit { it.clear() }
    }
}