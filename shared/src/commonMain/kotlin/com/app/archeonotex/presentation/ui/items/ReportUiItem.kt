package com.app.archeonotex.presentation.ui.items

import com.app.archeonotex.domain.model.Report
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.uuid.Uuid

data class ReportUiItem (
    val id: Uuid,
    val title: String,
    val formattedDate: String
)


fun Report.toUiItem(): ReportUiItem {
    return ReportUiItem(
        id = this.id,
        title = this.title,
        formattedDate = "${this.updatedAt.toLocalDateTime(TimeZone.currentSystemDefault()).date} ${this.updatedAt.toLocalDateTime(TimeZone.currentSystemDefault()).month} ${this.updatedAt.toLocalDateTime(TimeZone.currentSystemDefault()).year}"
    )
}