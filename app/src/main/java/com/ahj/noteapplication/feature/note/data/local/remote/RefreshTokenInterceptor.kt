package com.ahj.noteapplication.feature.note.data.local.remote

import com.ahj.noteapplication.BuildConfig
import com.ahj.noteapplication.core.tokenManager.TokenManager
import kotlinx.coroutines.runBlocking
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject


class RefreshTokenInterceptor @Inject constructor(
    private val tokenManager: TokenManager
) : Interceptor {

    companion object {
        private const val HEADER = "Authorization"
        private const val TOKEN_TYPE = "Bearer"
    }

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()
        val refreshToken = runBlocking { tokenManager.getRefreshToken() }

        val newRequest = request.newBuilder()
            .apply {
                if (!refreshToken.isNullOrBlank())
                    addHeader(HEADER, "$TOKEN_TYPE $refreshToken")

                addHeader("apikey", BuildConfig.SUPABASE_APIKEY)
            }.build()

        return chain.proceed(newRequest)
    }
}