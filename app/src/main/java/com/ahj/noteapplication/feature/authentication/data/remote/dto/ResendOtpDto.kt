package com.ahj.noteapplication.feature.authentication.data.remote.dto

import kotlinx.serialization.SerialName
import kotlinx.serialization.Serializable


@Serializable
data class ResendOtpDto(
    val email: String,
    @SerialName("create_user")
    val createUser: Boolean = true
)
