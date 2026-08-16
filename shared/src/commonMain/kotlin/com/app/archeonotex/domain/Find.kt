package com.app.archeonotex.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class Find (
    val id: Uuid,
    val noteId: Uuid?,
    val projectId: Uuid,
    val userId: Uuid,
    val findNumber: String,
    val name: String,
    val material: String?,
    val dimensions: String?,
    val weight: Float?,
    val conditionState: String?,
    val context: String?,
    val depth: Float?,
    val latitude: Float?,
    val longitude: Float?,
    val recordedAt: LocalDateTime,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime,
    val syncStatus: SyncStatus,
    val deletedAt: LocalDateTime?
)