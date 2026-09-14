package com.app.archeonotex.domain.model

import kotlinx.datetime.LocalDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class Note (
    val id: Uuid,
    val projectId: Uuid,
    val userId: Uuid,
    val title: String,
    val content: String?,
    val latitude: Float?,
    val longitude: Float?,
    val altitude: Float?,
    val recordedAt: LocalDateTime?,
    val syncStatus: SyncStatus,
    val deletedAt: LocalDateTime,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)