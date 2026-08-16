package com.app.archeonotex.domain

import kotlinx.datetime.LocalDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class User (
    val id: Uuid,
    val email: String,
    val fullName: String,
    val provider: String,
    val providerId: String?,
    val subscription: String,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)