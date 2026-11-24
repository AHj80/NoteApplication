package com.ahj.noteapplication.core.network

import com.ahj.noteapplication.BuildConfig
import com.ahj.noteapplication.core.common.utils.AuthModule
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
import retrofit2.Retrofit
import java.util.concurrent.TimeUnit
import javax.inject.Singleton

@Module
@InstallIn(SingletonComponent::class)
object AuthRetModule {


    private val base_Url = BuildConfig.SUPABASE_URL

    @[Provides Singleton AuthModule]
    fun provideJson() = Json {
        ignoreUnknownKeys = true
    }


    @[Provides Singleton AuthModule]
    fun provideAuthClient(
        apiKey: ApiKeyInterceptor
    ): OkHttpClient =
        OkHttpClient.Builder()
            .readTimeout(35, TimeUnit.SECONDS)
            .writeTimeout(35, TimeUnit.SECONDS)
            .connectTimeout(35, TimeUnit.SECONDS)
            .addInterceptor(apiKey)
            .build()


    @[Provides Singleton AuthModule]
    fun provideAuthRetrofit(
        @AuthModule client: OkHttpClient,
        json: Json
    ): Retrofit =
        Retrofit.Builder()
            .client(client)
            .baseUrl(base_Url)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @[Provides Singleton AuthModule]
    fun provideAuthApi(@AuthModule retrofit: Retrofit): AuthApiService =
        retrofit.create(AuthApiService::class.java)
}