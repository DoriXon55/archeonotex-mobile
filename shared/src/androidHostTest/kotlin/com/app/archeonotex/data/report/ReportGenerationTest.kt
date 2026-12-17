@file:OptIn(ExperimentalTime::class)

package com.app.archeonotex.data.report

import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.dtos.note.NewNote
import com.app.archeonotex.domain.report.ReportRenderer
import com.app.archeonotex.domain.report.ReportTemplateData
import com.app.archeonotex.domain.repository.note.NoteRepositoryImpl
import com.app.archeonotex.domain.repository.report.REPORT_TEMPLATE_PATH
import com.app.archeonotex.domain.repository.report.ReportRepositoryImpl
import com.app.archeonotex.testutil.PROJECT_ID
import com.app.archeonotex.testutil.SITE2_ID
import com.app.archeonotex.testutil.SITE_ID
import com.app.archeonotex.testutil.T0
import com.app.archeonotex.testutil.TestEnv
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.runBlocking
import kotlinx.datetime.TimeZone
import java.io.File
import java.io.OutputStream
import java.nio.file.Files
import java.util.zip.ZipFile
import kotlin.test.AfterTest
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertIs
import kotlin.test.assertNotNull
import kotlin.test.assertTrue
import kotlin.time.ExperimentalTime


class ReportGenerationTest {

    private val env = TestEnv()
    private val outDir: File = Files.createTempDirectory("reports").toFile()

    @AfterTest
    fun tearDown() {
        env.close()
        outDir.deleteRecursively()
    }

    private val noPhotos = object : PhotoEncoder {
        override fun measure(path: String, maxPx: Int): PhotoSize? = null
        override fun encodeJpeg(path: String, maxPx: Int, out: OutputStream) = Unit
    }

    private val renderer = object : ReportRenderer {
        override suspend fun render(reportId: String, fileTitle: String, template: ByteArray, data: ReportTemplateData): String {
            val file = File(outDir, "$reportId.docx")
            file.outputStream().use { DocxReportWriter(noPhotos).write(template, data, it) }
            return file.absolutePath
        }

        override suspend fun deleteFile(path: String) {
            File(path).delete()
        }
    }

    @Test
    fun `report is generated from the template with a section for every site`() = runBlocking<Unit> {
        env.addSite(SITE2_ID, locality = "Kraków", localityNumber = null, azpArea = null, azpNumber = null, name = "Wawel")
        val notes = NoteRepositoryImpl(db = env.db, ioDispatcher = Dispatchers.Unconfined, preferences = env.preferences, clock = env.clock)
        notes.createNote(NewNote(siteId = SITE_ID, title = "Warstwa I – humus", content = "Ułamki ceramiki", location = null, recordedAt = T0))
        notes.createNote(NewNote(siteId = SITE2_ID, title = "Wykop na Wawelu", content = null, location = null, recordedAt = T0))

        val repository = ReportRepositoryImpl(
            db = env.db,
            preferences = env.preferences,
            renderer = renderer,
            loadTemplate = { templateFile().readBytes() },
            ioDispatcher = Dispatchers.Unconfined,
            clock = env.clock,
            timeZone = { TimeZone.UTC },
        )

        val result = repository.generateReport(PROJECT_ID)

        assertIs<Result.Success<*>>(result)
        val report = (result as Result.Success).data
        assertEquals("GENERATED", report.status.name)
        assertEquals(2, report.siteCount)
        assertEquals(2, report.noteCount)
        assertEquals(0, report.artifactCount)
        val xml = documentXml(assertNotNull(report.localPath))
        assertTrue("Kraków, ul. Długa 5" in xml)
        assertTrue("WKZ.5161.123.2026" in xml)
        assertTrue("Kraków 45" in xml, "brak pierwszego stanowiska")
        assertTrue("102-56/45" in xml, "brak numeru AZP pierwszego stanowiska")
        assertTrue("Kraków – Wawel" in xml, "brak drugiego stanowiska")
        assertTrue("Warstwa I – humus" in xml)
        assertTrue("Wykop na Wawelu" in xml)
        assertFalse("{{" in xml, "w dokumencie został niewypełniony znacznik szablonu")
    }

    private fun templateFile(): File {
        val file = File("src/commonMain/composeResources/$REPORT_TEMPLATE_PATH")
        check(file.isFile) { "Nie ma szablonu ${file.absolutePath} – popraw ścieżkę w teście" }
        return file
    }

    private fun documentXml(path: String): String = ZipFile(path).use { zip ->
        zip.getInputStream(zip.getEntry("word/document.xml")).readBytes().toString(Charsets.UTF_8)
    }
}