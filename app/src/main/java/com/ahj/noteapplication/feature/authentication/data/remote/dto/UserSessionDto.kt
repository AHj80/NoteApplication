package com.ahj.noteapplication.feature.authentication.data.remote.dto

import kotlinx.serialization.Serializable


@Serializable
data class UserSessionDto(
    val id: String,
    val email: String
)
