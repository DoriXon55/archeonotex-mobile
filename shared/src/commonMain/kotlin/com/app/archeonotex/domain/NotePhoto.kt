package com.app.archeonotex.domain

import kotlinx.datetime.LocalDateTime
import kotlin.uuid.ExperimentalUuidApi
import kotlin.uuid.Uuid

@OptIn(ExperimentalUuidApi::class)
data class NotePhoto (
    val id: Uuid,
    val noteId: Note,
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