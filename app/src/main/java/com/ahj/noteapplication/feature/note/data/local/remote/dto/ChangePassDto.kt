package com.ahj.noteapplication.feature.note.data.local.remote.dto

import kotlinx.serialization.Serializable

@Serializable
data class ChangePassDto(
    val password: String
)
