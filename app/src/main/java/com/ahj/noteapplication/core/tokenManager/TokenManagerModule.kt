package com.ahj.noteapplication.core.tokenManager

import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent


@Module
@InstallIn(SingletonComponent::class)
abstract class TokenManagerModule {

    @Binds
    abstract fun bindTokenManager(
        token: TokenManagerImpl
    ): TokenManager

}