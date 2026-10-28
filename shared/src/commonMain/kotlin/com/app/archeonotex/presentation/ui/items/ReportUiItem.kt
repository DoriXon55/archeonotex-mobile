package com.app.archeonotex.presentation.ui.items

import com.app.archeonotex.domain.model.Report
import com.app.archeonotex.domain.model.ReportStatus
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant
import kotlin.uuid.Uuid

data class ReportUiItem(
    val id: Uuid,
    val title: String,
    val status: ReportStatus,
    val formattedDate: String,
)

fun Report.toUiItem(timeZone: TimeZone = TimeZone.currentSystemDefault()): ReportUiItem =
    ReportUiItem(
        id = id,
        title = title,
        status = status,
        formattedDate = (generatedAt ?: createdAt).toReportDateText(timeZone),
    )

internal fun Instant.toReportDateText(timeZone: TimeZone = TimeZone.currentSystemDefault()): String {
    val iso = toLocalDateTime(timeZone).toString() // np. 2026-10-27T21:40 albo 2026-10-27T21:40:05.123
    val date = iso.substringBefore('T').split('-')
    val time = iso.substringAfter('T', "").take(5)
    return if (date.size == 3 && time.length == 5) "${date[2]}.${date[1]}.${date[0]}, $time" else iso
}