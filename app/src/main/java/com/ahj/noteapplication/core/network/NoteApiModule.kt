package com.ahj.noteapplication.core.network

import com.ahj.noteapplication.BuildConfig
import com.ahj.noteapplication.core.common.utils.PublicClient
import com.ahj.noteapplication.feature.note.data.local.remote.AccessTokenInterceptor
import com.ahj.noteapplication.feature.note.data.local.remote.NoteApiService
import com.ahj.noteapplication.feature.note.data.local.remote.NoteAuthenticator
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
object NoteApiModule {

    private const val BASE_URL = BuildConfig.SUPABASE_URL


    @PublicClient
    @Provides
    @Singleton
    fun client(
        accessTokenInterceptor: AccessTokenInterceptor,
        authenticator: NoteAuthenticator
    ): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(accessTokenInterceptor)
            .authenticator(authenticator)
            .readTimeout(35, TimeUnit.SECONDS)
            .writeTimeout(35, TimeUnit.SECONDS)
            .connectTimeout(35, TimeUnit.SECONDS)
            .build()

    @PublicClient
    @Provides
    @Singleton
    fun provideRetrofit(@PublicClient client: OkHttpClient, json: Json): Retrofit =
        Retrofit.Builder()
            .baseUrl(BASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .client(client)
            .build()

    @PublicClient
    @Provides
    @Singleton
    fun provideApiService(@PublicClient retrofit: Retrofit): NoteApiService =
        retrofit.create(NoteApiService::class.java)

}