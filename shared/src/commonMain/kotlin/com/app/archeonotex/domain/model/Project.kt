package com.app.archeonotex.domain.model

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class Project (
    val id: Uuid,
    val userId: Uuid,
    val name: String,
    val description: String?,
    val azpNumber: String?,
    val permitNumber: String?,
    val permitIssuedAt: LocalDate?,
    val permitExpiresAt: LocalDate?,
    val reportDeadlineAt: LocalDate?,
    val latitude: Double?,
    val longitude: Double?,
    val locationName: String?,
    val isArchived: Boolean,
    val syncStatus: SyncStatus,
    val deletedAt: LocalDateTime?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

enum class SyncStatus { SYNCED, PENDING, CONFLICT }