package com.ahj.noteapplication.core.security

import android.content.Context
import com.google.crypto.tink.Aead
import com.google.crypto.tink.aead.AeadConfig
import com.google.crypto.tink.integration.android.AndroidKeysetManager
import com.google.crypto.tink.subtle.Base64
import dagger.hilt.android.qualifiers.ApplicationContext
import javax.inject.Inject
import javax.inject.Singleton


@Singleton
class CryptoManager @Inject constructor(
    @ApplicationContext private val context: Context
) {

    private val aead: Aead by lazy {
        AeadConfig.register()

        AndroidKeysetManager.Builder()
            .withSharedPref(
                context,
                KEYSET_NAME,
                PREF_FILE_NAME
            )
            .withMasterKeyUri(MASTER_KEY_URI)
            .withKeyTemplate(com.google.crypto.tink.aead.AeadKeyTemplates.AES256_GCM)
            .build()
            .keysetHandle
            .getPrimitive(Aead::class.java)
    }

    fun encrypt(token: String): String {
        val encryptedBytes = aead.encrypt(
            token.toByteArray(Charsets.UTF_8),
            null
        )

        return Base64.encodeToString(encryptedBytes , Base64.NO_WRAP)
    }

    fun decrypt(encryptedToken: String): String {
        val decodedBytes = Base64
            .decode(encryptedToken)

        val decryptedBytes = aead.decrypt(
            decodedBytes,
            null
        )

        return String(
            decryptedBytes,
            Charsets.UTF_8
        )
    }

    companion object {
        private const val KEYSET_NAME = "master_keyset_tokens"
        private const val PREF_FILE_NAME = "tink_keyset_prefs"
        private const val MASTER_KEY_URI =
            "android-keystore://master_key_auth"
    }
}