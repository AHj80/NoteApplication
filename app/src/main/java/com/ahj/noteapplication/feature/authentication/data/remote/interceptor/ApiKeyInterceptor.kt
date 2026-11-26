package com.ahj.noteapplication.feature.authentication.data.remote.interceptor

import com.ahj.noteapplication.BuildConfig
import okhttp3.Interceptor
import okhttp3.Response
import javax.inject.Inject


class ApiKeyInterceptor @Inject constructor() : Interceptor {

    override fun intercept(chain: Interceptor.Chain): Response {
        val request = chain.request()

        val newRequest = request.newBuilder()
            .header(
                "apikey", BuildConfig.SUPABASE_APIKEY
            )
            .build()
        return chain.proceed(newRequest)

    }
}