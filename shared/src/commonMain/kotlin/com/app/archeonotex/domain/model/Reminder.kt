package com.app.archeonotex.domain.model

import kotlinx.datetime.LocalDate
import kotlinx.datetime.LocalDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class Reminder (
    val id: Uuid,
    val projectId: Uuid,
    val userId: Uuid,
    val title: String,
    val description: String?,
    val type: String, // TODO: make enum with reports types
    val remindAt: LocalDate,
    val daysBefore: Int?,
    val isDismissed: Boolean,
    val syncStatus: SyncStatus,
    val deletedAt: LocalDateTime?,
    val createdAt: LocalDateTime,
    val updatedAt: LocalDateTime


)