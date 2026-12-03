package com.app.archeonotex.presentation.util

import kotlin.math.abs
import kotlin.math.pow
import kotlin.math.round
import kotlin.time.Instant
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime

fun formatCoordinates(latitude: Double, longitude: Double, decimals: Int = 5): String {
    val ns = if (latitude >= 0) "N" else "S"
    val ew = if (longitude >= 0) "E" else "W"
    return "${formatDegrees(latitude, decimals)}° $ns, ${formatDegrees(longitude, decimals)}° $ew"
}

private fun formatDegrees(value: Double, decimals: Int): String {
    val factor = 10.0.pow(decimals).toLong()
    val scaled = round(abs(value) * factor).toLong()
    val fraction = (scaled % factor).toString().padStart(decimals, '0')
    return "${scaled / factor}.$fraction"
}


fun Instant.toListDateText(tz: TimeZone = TimeZone.currentSystemDefault()): String {
    val parts = toLocalDateTime(tz).date.toString().split('-')
    return if (parts.size == 3) "${parts[2]}.${parts[1]}.${parts[0]}" else toString()
}