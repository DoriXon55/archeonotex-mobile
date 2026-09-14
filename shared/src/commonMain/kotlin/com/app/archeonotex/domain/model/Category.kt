package com.app.archeonotex.domain.model

import kotlinx.datetime.LocalDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class Category (
    val id: Uuid,
    val userId: Uuid,
    val projectId: Uuid,
    val name: String,
    val color: String?,
    val icon: String?,
    val syncStatus: SyncStatus,
    val deletedAt: LocalDateTime?,
    val createdAt: LocalDateTime
)