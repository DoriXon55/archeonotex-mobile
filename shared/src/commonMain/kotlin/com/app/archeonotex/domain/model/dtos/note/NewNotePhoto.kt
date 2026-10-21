package com.app.archeonotex.domain.model.dtos.note

data class NewNotePhoto(
    val noteId: String,
    val localPath: String,
    val fileName: String,
    val fileSize: Long,
    val mimeType: String,
)
