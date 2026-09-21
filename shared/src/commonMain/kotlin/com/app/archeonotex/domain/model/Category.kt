package com.app.archeonotex.domain.model

import kotlinx.datetime.LocalDateTime
import kotlin.uuid.Uuid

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