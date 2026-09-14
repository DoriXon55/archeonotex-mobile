package com.app.archeonotex.domain.model

import kotlinx.datetime.LocalDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class FindPhoto (
    val id: Uuid,
    val findId: Uuid,
    val localPath: String?,
    val driveFileId: String?,
    val fileName: String,
    val fileSize: Int,
    val mimeType: String,
    val sortOrder: Int,
    val syncStatus: SyncStatus,
    val deletedAt: LocalDateTime?,
    val createdAt: LocalDateTime
)