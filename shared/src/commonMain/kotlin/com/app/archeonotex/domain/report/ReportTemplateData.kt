package com.app.archeonotex.domain.report

import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import kotlin.math.abs
import kotlin.math.round
import kotlin.time.Instant


class TemplateItem(
    val values: Map<String, String>,
    val lists: Map<String, List<TemplateItem>> = emptyMap(),
)

class ReportTemplateData(
    val values: Map<String, String>,
    val lists: Map<String, List<TemplateItem>>,
)

fun ReportModel.toTemplateData(timeZone: TimeZone = TimeZone.currentSystemDefault()): ReportTemplateData {
    val author = authorName.orDash()

    val values = linkedMapOf(
        "report.title" to title.orDash(),
        "report.generatedAt" to generatedAt.toDateText(timeZone),
        "report.year" to generatedAt.toYearText(timeZone),
        "author.name" to author,

        "project.name" to project.name.orDash(),
        "project.description" to project.description.orDash(),
        "project.permitNumber" to project.permitNumber.orDash(),
        "project.permitIssuedAt" to project.permitIssuedAt.toDateText(),
        "project.permitExpiresAt" to project.permitExpiresAt.toDateText(),
        "project.reportDeadlineAt" to project.reportDeadlineAt.toDateText(),
        "project.locationName" to project.locationName.orDash(),
        "project.coordinates" to formatCoordinates(project.latitude, project.longitude),

        "fieldwork.from" to fieldworkFrom.toDateText(timeZone),
        "fieldwork.to" to fieldworkTo.toDateText(timeZone),
        "fieldwork.period" to formatPeriod(fieldworkFrom, fieldworkTo, timeZone),

        "summary.siteCount" to sites.size.toString(),
        "summary.noteCount" to notes.size.toString(),
        "summary.artifactCount" to artifacts.size.toString(),
        "summary.photoCount" to photos.size.toString(),
    )

    val noteItems = notes.map { n ->
        TemplateItem(mapOf(
            "note.no" to n.no.toString(),
            "note.site" to n.siteLabel.orDash(),
            "note.title" to n.title.orDash(),
            "note.recordedAt" to n.recordedAt.toDateTimeText(timeZone),
            "note.content" to n.content.orDash(),
            "note.position" to formatPosition(n.latitude, n.longitude, n.altitude),
            "note.photoRefs" to formatPhotoRefs(n.photoNos),
        ))
    }

    fun artifactItem(a: ReportArtifact) = TemplateItem(mapOf(
        "artifact.no" to a.no.toString(),
        "artifact.site" to a.siteLabel.orDash(),
        "artifact.number" to a.number.orDash(),
        "artifact.name" to a.name.orDash(),
        "artifact.material" to a.material.orDash(),
        "artifact.size" to formatSize(a.dimensions, a.weightGrams),
        "artifact.context" to a.context.orDash(),
        "artifact.coordinates" to formatCoordinates(a.latitude, a.longitude),
        "artifact.depth" to (a.depthCm?.let { "${formatDecimal(it, 2, trim = true)} cm" } ?: EMPTY),
        "artifact.condition" to a.condition.orDash(),
        "artifact.recordedAt" to a.recordedAt.toDateText(timeZone),
        "artifact.photoRefs" to formatPhotoRefs(a.photoNos),
        "artifact.author" to author,
    ))

    fun photoItem(p: ReportPhoto) = TemplateItem(mapOf(
        "photo.no" to p.no.toString(),
        "photo.subject" to p.subject.orDash(),
        "photo.kind" to if (p.kind == ReportPhotoKind.NOTE) "notatka" else "artefakt",
        "photo.fileName" to p.fileName.orDash(),
        "photo.date" to p.takenAt.toDateText(timeZone),
        "photo.author" to author,
        "photo.image" to p.localPath.orEmpty(),
    ))

    fun materialItems(list: List<MaterialCount>): List<TemplateItem> {
        val total = list.sumOf { it.count }
        return list.map { m ->
            TemplateItem(mapOf(
                "material.name" to m.name.orDash(),
                "material.count" to m.count.toString(),
                "material.share" to if (total == 0) EMPTY else formatPercent(m.count, total),
            ))
        }
    }

    val siteItems = sites.map { site ->
        TemplateItem(
            values = mapOf(
                "site.no" to site.no.toString(),
                "site.label" to site.label.orDash(),
                "site.fullNumbering" to site.fullLabel.orDash(),
                "site.locality" to site.locality.orDash(),
                "site.name" to site.name.orDash(),
                "site.localityNumber" to site.localityNumber.orDash(),
                "site.azp" to formatAzp(site.azpArea, site.azpNumber),
                "site.coordinates" to formatCoordinates(site.latitude, site.longitude),
                "site.description" to site.description.orDash(),
                "site.noteCount" to site.noteCount.toString(),
                "site.artifactCount" to site.artifacts.size.toString(),
                "site.photoCount" to site.photos.size.toString(),
            ),
            lists = mapOf(
                "site.artifacts" to site.artifacts.map(::artifactItem),
                "site.photos" to site.photos.map(::photoItem),
                "site.materials" to materialItems(site.materials),
            ),
        )
    }

    return ReportTemplateData(
        values = values,
        lists = mapOf(
            "sites" to siteItems,
            "notes" to noteItems,
            "artifacts" to artifacts.map(::artifactItem),
            "photos" to photos.map(::photoItem),
            "materials" to materialItems(materials),
        ),
    )
}

internal fun formatAzp(area: String?, number: String?): String {
    val a = area?.trim()?.takeIf { it.isNotEmpty() } ?: return EMPTY
    val n = number?.trim()?.takeIf { it.isNotEmpty() }
    return if (n != null) "$a/$n" else a
}


internal const val EMPTY = "—"

internal fun String?.orDash(): String = this?.trim()?.takeIf { it.isNotEmpty() } ?: EMPTY

internal fun isoDateToText(iso: String): String {
    val date = iso.substringBefore('T').split('-')
    return if (date.size == 3) "${date[2]}.${date[1]}.${date[0]}" else iso
}

internal fun isoDateTimeToText(iso: String): String {
    val time = iso.substringAfter('T', "").take(5)
    val timeOk = time.length == 5 && time[2] == ':'
    return if (timeOk) "${isoDateToText(iso)} $time" else isoDateToText(iso)
}

internal fun LocalDate?.toDateText(): String = this?.let { isoDateToText(it.toString()) } ?: EMPTY

internal fun Instant?.toDateText(tz: TimeZone): String =
    this?.let { isoDateToText(it.toLocalDateTime(tz).toString()) } ?: EMPTY

internal fun Instant.toDateTimeText(tz: TimeZone): String = isoDateTimeToText(toLocalDateTime(tz).toString())

internal fun Instant.toYearText(tz: TimeZone): String = toLocalDateTime(tz).toString().substringBefore('-')

internal fun formatPeriod(from: Instant?, to: Instant?, tz: TimeZone): String {
    if (from == null || to == null) return EMPTY
    val a = from.toDateText(tz)
    val b = to.toDateText(tz)
    return if (a == b) a else "$a – $b"
}


internal fun formatDecimal(value: Double, decimals: Int, trim: Boolean): String {
    if (value.isNaN() || value.isInfinite()) return EMPTY
    require(decimals in 0..9)
    var scale = 1L
    repeat(decimals) { scale *= 10 }
    val scaled = round(abs(value) * scale).toLong()
    val whole = scaled / scale
    var fraction = (scaled % scale).toString().padStart(decimals, '0')
    if (trim) fraction = fraction.trimEnd('0')
    val sign = if (value < 0 && scaled != 0L) "-" else ""
    return sign + whole + if (fraction.isEmpty()) "" else ",$fraction"
}

internal fun formatCoordinates(lat: Double?, lon: Double?): String {
    if (lat == null || lon == null) return EMPTY
    val ns = if (lat >= 0) "N" else "S"
    val ew = if (lon >= 0) "E" else "W"
    return "${formatDecimal(abs(lat), 5, trim = false)}° $ns, ${formatDecimal(abs(lon), 5, trim = false)}° $ew"
}

internal fun formatPosition(lat: Double?, lon: Double?, altitude: Double?): String {
    val parts = mutableListOf<String>()
    if (lat != null && lon != null) parts += formatCoordinates(lat, lon)
    if (altitude != null) parts += "${formatDecimal(altitude, 1, trim = true)} m n.p.m."
    return if (parts.isEmpty()) "brak pozycji GPS" else parts.joinToString(", ")
}

internal fun formatSize(dimensions: String?, weightGrams: Double?): String {
    val parts = mutableListOf<String>()
    dimensions?.trim()?.takeIf { it.isNotEmpty() }?.let { parts += it }
    weightGrams?.let { parts += "${formatDecimal(it, 2, trim = true)} g" }
    return if (parts.isEmpty()) EMPTY else parts.joinToString("; ")
}

internal fun formatPercent(part: Int, total: Int): String {
    val tenths = round(part * 1000.0 / total) / 10.0
    return "${formatDecimal(tenths, 1, trim = true)}%"
}

internal fun formatPhotoRefs(nos: List<Int>): String {
    if (nos.isEmpty()) return EMPTY
    val sorted = nos.sorted()
    val chunks = mutableListOf<String>()
    var start = sorted.first()
    var prev = start
    fun flush() {
        chunks += when {
            prev - start >= 2 -> "$start–$prev"
            prev != start -> "$start, $prev"
            else -> "$start"
        }
    }
    for (n in sorted.drop(1)) {
        if (n == prev + 1) {
            prev = n
        } else {
            flush()
            start = n
            prev = n
        }
    }
    flush()
    return "fot. " + chunks.joinToString(", ")
}