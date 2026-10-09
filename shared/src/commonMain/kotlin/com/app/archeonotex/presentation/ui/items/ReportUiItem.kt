package com.app.archeonotex.presentation.ui.items

import com.app.archeonotex.domain.model.Project
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

data class ReportUiItem {
    val id: String
    val title: String
    val formattedDate: String
}


fun Report.toUiItem(): ReportUiItem {
    return ReportUiItem(
        id = this.id,
        title = this.name,
        formattedDate = "${this.updatedAt.toLocalDateTime(TimeZone.currentSystemDefault()).date} ${this.updatedAt.toLocalDateTime(TimeZone.currentSystemDefault()).month} ${this.updatedAt.toLocalDateTime(TimeZone.currentSystemDefault()).year}"
    )
}