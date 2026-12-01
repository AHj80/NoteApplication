package com.ahj.noteapplication.core.network

import android.util.Log
import com.ahj.noteapplication.BuildConfig
import com.ahj.noteapplication.core.common.utils.AuthClient
import com.ahj.noteapplication.feature.authentication.data.remote.AuthApiService
import com.ahj.noteapplication.feature.authentication.data.remote.interceptor.ApiKeyInterceptor
import com.jakewharton.retrofit2.converter.kotlinx.serialization.asConverterFactory
import dagger.Module
import dagger.Provides
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.serialization.json.Json
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.logging.HttpLoggingInterceptor

import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthenticationModule {


    private const val BASE_URL = BuildConfig.SUPABASE_URL

    private val logging = HttpLoggingInterceptor{
        Log.d("httpLog" , it)
    }.apply {
        level = HttpLoggingInterceptor.Level.BODY
        }



    @[Provides Singleton AuthClient]
    fun provideAuthClient(
        apiKey: ApiKeyInterceptor
    ): OkHttpClient =
        OkHttpClient.Builder()
            .readTimeout(35, TimeUnit.SECONDS)
            .writeTimeout(35, TimeUnit.SECONDS)
            .connectTimeout(35, TimeUnit.SECONDS)
            .addInterceptor(apiKey)
            .addInterceptor(logging)
            .build()


    @[Provides Singleton AuthClient]
    fun provideAuthRetrofit(
        @AuthClient client: OkHttpClient,
        json: Json
    ): Retrofit =
        Retrofit.Builder()
            .client(client)
            .baseUrl(BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @[Provides Singleton]
    fun provideAuthApi(@AuthClient retrofit: Retrofit): AuthApiService =
        retrofit.create(AuthApiService::class.java)
}