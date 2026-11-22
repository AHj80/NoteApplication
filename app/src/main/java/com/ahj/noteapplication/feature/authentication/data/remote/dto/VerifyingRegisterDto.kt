package com.ahj.noteapplication.feature.authentication.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class VerifyingRegisterDto(
    val email: String,
    @SerialName("token")
    val otpCode: String,
    val type: String = "signup"
)
