package com.app.archeonotex.domain

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime

data class Project (
    val id: String,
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
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime
)

enum class SyncStatus { SYNCED, PENDING, CONFLICT }