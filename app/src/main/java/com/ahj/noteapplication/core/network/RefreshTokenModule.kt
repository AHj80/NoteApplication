package com.ahj.noteapplication.core.network

import com.ahj.noteapplication.BuildConfig
import com.ahj.noteapplication.core.common.utils.RefreshClient
import com.ahj.noteapplication.feature.note.data.local.remote.NoteApiService
import com.ahj.noteapplication.feature.note.data.local.remote.RefreshTokenInterceptor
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
object RefreshTokenModule {


    @Singleton
    @Provides
    @RefreshClient
    fun provideRefreshClient(
        interceptor: RefreshTokenInterceptor
    ): OkHttpClient =
        OkHttpClient.Builder()
            .addInterceptor(interceptor)
            .readTimeout(35, TimeUnit.SECONDS)
            .writeTimeout(35, TimeUnit.SECONDS)
            .connectTimeout(35, TimeUnit.SECONDS)
            .build()


    @Singleton
    @Provides
    @RefreshClient
    fun provideRefreshRetrofit(
        @RefreshClient client: OkHttpClient,
        json: Json
    ): Retrofit =
        Retrofit.Builder()
            .client(client)
            .baseUrl(BuildConfig.SUPABASE_URL)
            .addConverterFactory(json.asConverterFactory("application/json".toMediaType()))
            .build()

    @RefreshClient
    @Provides
    @Singleton
    fun provideApiService(@RefreshClient retrofit: Retrofit): NoteApiService =
        retrofit.create(NoteApiService::class.java)
}