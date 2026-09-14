package com.app.archeonotex.domain.model

import kotlinx.datetime.LocalDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class NotePhoto (
    val id: Uuid,
    val noteId: Uuid,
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