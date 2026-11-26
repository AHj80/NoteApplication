package com.ahj.noteapplication.feature.authentication.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class RefreshTokenDto(
    @SerialName("refresh_token")
    val refreshToken: String
)
