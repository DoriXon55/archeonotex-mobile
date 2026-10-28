package com.app.archeonotex.domain.report


interface ReportRenderer {

    suspend fun render(reportId: String, fileTitle: String, template: ByteArray, data: ReportTemplateData): String

    suspend fun deleteFile(path: String)
}

interface ReportFileOpener {
    fun open(path: String): FileOpenResult
    fun share(path: String, title: String): FileOpenResult
}

enum class FileOpenResult {
    OPENED,

    NO_APP,

    FILE_MISSING,
}