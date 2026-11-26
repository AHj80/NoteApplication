package com.ahj.noteapplication.feature.authentication.data.remote.dto

import kotlinx.serialization.Serializable


@Serializable
data class ResendOtpDto(
    val type: String = "signup",
    val email: String
)
