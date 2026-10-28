package com.app.archeonotex.data.report

import android.content.ActivityNotFoundException
import android.content.ClipData
import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.app.archeonotex.domain.report.FileOpenResult
import com.app.archeonotex.domain.report.ReportFileOpener
import com.app.archeonotex.domain.report.ReportRenderer
import com.app.archeonotex.domain.report.ReportTemplateData
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import java.io.File
import java.io.IOException

internal const val REPORTS_DIR = "reports"

internal const val DOCX_MIME = "application/vnd.openxmlformats-officedocument.wordprocessingml.document"


class AndroidReportRenderer(
    private val context: Context,
    private val writer: DocxReportWriter = DocxReportWriter(AndroidPhotoEncoder(context)),
) : ReportRenderer {

    override suspend fun render(reportId: String, fileTitle: String, template: ByteArray, data: ReportTemplateData): String =
        withContext(Dispatchers.IO) {
            val dir = File(File(context.filesDir, REPORTS_DIR), reportId)
            if (!dir.isDirectory && !dir.mkdirs()) throw IOException("Nie da się utworzyć katalogu ${dir.path}")
            val target = File(dir, ReportFileNames.fileName(fileTitle))
            val temp = File(dir, target.name + ".part")
            try {
                temp.outputStream().buffered().use { writer.write(template, data, it) }
                if (target.exists()) target.delete()
                if (!temp.renameTo(target)) throw IOException("Nie da się zapisać ${target.path}")
            } catch (e: Exception) {
                temp.delete()
                throw e
            }
            target.absolutePath
        }

    override suspend fun deleteFile(path: String) {
        withContext(Dispatchers.IO) {
            val file = File(path)
            file.delete()
            val dir = file.parentFile
            val reportsRoot = File(context.filesDir, REPORTS_DIR).canonicalFile
            if (dir != null && dir.canonicalFile.parentFile == reportsRoot) dir.deleteRecursively()
        }
    }
}

class AndroidReportFileOpener(private val context: Context) : ReportFileOpener {

    override fun open(path: String): FileOpenResult {
        val file = File(path)
        if (!file.isFile) return FileOpenResult.FILE_MISSING
        val intent = Intent(Intent.ACTION_VIEW).apply {
            setDataAndType(uriFor(file), DOCX_MIME)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION or Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        return start(intent)
    }

    override fun share(path: String, title: String): FileOpenResult {
        val file = File(path)
        if (!file.isFile) return FileOpenResult.FILE_MISSING
        val uri = uriFor(file)
        val send = Intent(Intent.ACTION_SEND).apply {
            type = DOCX_MIME
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, title)
            clipData = ClipData.newRawUri(title, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(send, title).addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        return start(chooser)
    }

    private fun uriFor(file: File) = FileProvider.getUriForFile(context, context.packageName + AUTHORITY_SUFFIX, file)

    private fun start(intent: Intent): FileOpenResult =
        try {
            context.startActivity(intent)
            FileOpenResult.OPENED
        } catch (_: ActivityNotFoundException) {
            FileOpenResult.NO_APP
        }

    private companion object {
        const val AUTHORITY_SUFFIX = ".reports"
    }
}

object ReportFileNames {
    private val CONTROL = Regex("""[\u0000-\u001F]""")
    private val FORBIDDEN = Regex("""[\\/:*?"<>|]""")
    private val SPACES = Regex("""\s+""")
    private const val MAX_LENGTH = 80

    fun fileName(title: String): String {
        val cleaned = title.replace(CONTROL, " ").replace(FORBIDDEN, "_").replace(SPACES, " ").trim().trim('.')
        val base = cleaned.take(MAX_LENGTH).trim().ifEmpty { "sprawozdanie" }
        return "$base.docx"
    }
}