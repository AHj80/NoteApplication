package com.ahj.noteapplication.feature.authentication.data.remote.dto

import kotlinx.serialization.Serializable


@Serializable
data class AuthRequestDto(
    val email: String,
    val password: String
)
