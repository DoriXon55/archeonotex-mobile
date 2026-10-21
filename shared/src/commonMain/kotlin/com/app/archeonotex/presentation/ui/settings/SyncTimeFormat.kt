package com.app.archeonotex.presentation.ui.settings

import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.time.Instant

fun Instant.toSyncTimeText() : String = toLocalDateTime(TimeZone.currentSystemDefault()).toString().isoDateTimeToSyncText()

internal fun String.isoDateTimeToSyncText() : String {
    val date = substringBefore('T').split('-')
    val time = substringAfter('T', "").take(5)
    val timeOk = time.length == 5 && time[2] == ':'

    return if (date.size == 3 && timeOk) "${date[2]}.${date[1]}.${date[0]} $time" else this
}