package com.app.archeonotex.domain.model.dtos

data class NewArtifactPhoto(
    val artifactId: String,
    val localPath: String,
    val fileName: String,
    val fileSize: Long,
    val mimeType: String,
)
