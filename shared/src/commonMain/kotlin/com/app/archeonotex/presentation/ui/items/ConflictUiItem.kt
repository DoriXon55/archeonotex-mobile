package com.app.archeonotex.presentation.ui.items

import archeonotex.shared.generated.resources.Res
import archeonotex.shared.generated.resources.conflict_field_days_before
import archeonotex.shared.generated.resources.conflict_field_dismissed
import archeonotex.shared.generated.resources.conflict_field_location_name
import archeonotex.shared.generated.resources.conflict_field_photo
import archeonotex.shared.generated.resources.conflict_field_photo_order
import archeonotex.shared.generated.resources.conflict_reason_edited
import archeonotex.shared.generated.resources.conflict_reason_local_deleted
import archeonotex.shared.generated.resources.conflict_reason_server_deleted
import archeonotex.shared.generated.resources.conflict_type_artifact
import archeonotex.shared.generated.resources.conflict_type_note
import archeonotex.shared.generated.resources.conflict_type_other
import archeonotex.shared.generated.resources.conflict_type_photo
import archeonotex.shared.generated.resources.conflict_type_project
import archeonotex.shared.generated.resources.conflict_type_site
import archeonotex.shared.generated.resources.site_field_azp_area
import archeonotex.shared.generated.resources.site_field_azp_number
import archeonotex.shared.generated.resources.site_field_description
import archeonotex.shared.generated.resources.site_field_locality
import archeonotex.shared.generated.resources.site_field_locality_number
import archeonotex.shared.generated.resources.site_field_name
import archeonotex.shared.generated.resources.conflict_type_reminder
import archeonotex.shared.generated.resources.create_artifact_field_condition
import archeonotex.shared.generated.resources.create_artifact_field_context
import archeonotex.shared.generated.resources.create_artifact_field_depth
import archeonotex.shared.generated.resources.create_artifact_field_dimensions
import archeonotex.shared.generated.resources.create_artifact_field_material
import archeonotex.shared.generated.resources.create_artifact_field_name
import archeonotex.shared.generated.resources.create_artifact_field_number
import archeonotex.shared.generated.resources.create_artifact_field_weight
import archeonotex.shared.generated.resources.create_artifact_recorded_at
import archeonotex.shared.generated.resources.create_note_field_content
import archeonotex.shared.generated.resources.create_note_field_title
import archeonotex.shared.generated.resources.create_note_recorded_at
import archeonotex.shared.generated.resources.create_project_description
import archeonotex.shared.generated.resources.create_project_name
import archeonotex.shared.generated.resources.create_project_permit
import archeonotex.shared.generated.resources.create_project_permit_expires
import archeonotex.shared.generated.resources.create_project_permit_issued
import archeonotex.shared.generated.resources.create_project_report_deadline
import archeonotex.shared.generated.resources.create_reminder_date
import archeonotex.shared.generated.resources.create_reminder_description
import archeonotex.shared.generated.resources.create_reminder_field_title
import archeonotex.shared.generated.resources.note_details_location
import archeonotex.shared.generated.resources.project_filter_archived
import com.app.archeonotex.domain.model.ConflictEntity
import com.app.archeonotex.domain.model.SyncConflict
import kotlinx.datetime.LocalDate
import kotlinx.datetime.TimeZone
import kotlinx.datetime.toLocalDateTime
import org.jetbrains.compose.resources.StringResource
import kotlin.math.abs
import kotlin.math.roundToLong
import kotlin.time.Instant

data class ConflictFieldUi(
    val label: StringResource,
    val mine: String?,
    val server: String?,
)

data class ConflictUiItem(
    val id: Long,
    val type: StringResource,
    val title: String,
    val reason: StringResource,
    val createdAt: String,
    val fields: List<ConflictFieldUi>,
    val canRestore: Boolean,
    val restoreDeletes: Boolean,
    val onlyMine: Boolean = false,
)

const val CONFLICT_TRUE = "true"
const val CONFLICT_FALSE = "false"

fun SyncConflict.toUiItem(timeZone: TimeZone = TimeZone.currentSystemDefault()): ConflictUiItem = ConflictUiItem(
    id = id,
    type = when (entity) {
        ConflictEntity.PROJECT -> Res.string.conflict_type_project
        ConflictEntity.SITE -> Res.string.conflict_type_site
        ConflictEntity.NOTE -> Res.string.conflict_type_note
        ConflictEntity.ARTIFACT -> Res.string.conflict_type_artifact
        ConflictEntity.REMINDER -> Res.string.conflict_type_reminder
        ConflictEntity.NOTE_PHOTO, ConflictEntity.ARTIFACT_PHOTO -> Res.string.conflict_type_photo
        ConflictEntity.OTHER -> Res.string.conflict_type_other
    },
    title = listOf("title", "name", "locality", "fileName").firstNotNullOfOrNull { key -> local[key] ?: server[key] }
        ?.takeIf { it.isNotBlank() } ?: entityId.take(8),
    reason = when {
        serverDeleted -> Res.string.conflict_reason_server_deleted
        localDeleted -> Res.string.conflict_reason_local_deleted
        else -> Res.string.conflict_reason_edited
    },
    createdAt = createdAt.toDisplayDateTime(timeZone),
    // Przy usunięciu po którejś stronie różnice pól nie mają znaczenia: pokazujemy całą wersję z telefonu.
    fields = if (serverDeleted || localDeleted) allFields(entity, local, timeZone).map { it.copy(server = null) }
    else differences(entity, local, server, timeZone),
    canRestore = canRestore,
    restoreDeletes = localDeleted,
    onlyMine = serverDeleted || localDeleted,
)

private fun differences(entity: ConflictEntity, local: Map<String, String?>, server: Map<String, String?>, tz: TimeZone): List<ConflictFieldUi> {
    val mine = allFields(entity, local, tz)
    val theirs = allFields(entity, server, tz).associateBy { it.label }
    return mine.mapNotNull { field ->
        val serverValue = theirs[field.label]?.mine
        if (field.mine == serverValue) null else field.copy(server = serverValue)
    }
}

private fun allFields(entity: ConflictEntity, p: Map<String, String?>, tz: TimeZone): List<ConflictFieldUi> {
    fun f(label: StringResource, value: String?) = ConflictFieldUi(label, value?.takeIf { it.isNotBlank() }, null)
    val location = locationText(p["latitude"], p["longitude"])
    return when (entity) {
        ConflictEntity.NOTE -> listOf(
            f(Res.string.create_note_field_title, p["title"]),
            f(Res.string.create_note_field_content, p["content"]),
            f(Res.string.create_note_recorded_at, p["recordedAt"]?.let { formatValue(it, tz) }),
            f(Res.string.note_details_location, location),
        )
        ConflictEntity.ARTIFACT -> listOf(
            f(Res.string.create_artifact_field_number, p["artifactNumber"]),
            f(Res.string.create_artifact_field_name, p["name"]),
            f(Res.string.create_artifact_field_material, p["material"]),
            f(Res.string.create_artifact_field_dimensions, p["dimensions"]),
            f(Res.string.create_artifact_field_weight, p["weight"]?.let(::formatNumber)),
            f(Res.string.create_artifact_field_depth, p["depth"]?.let(::formatNumber)),
            f(Res.string.create_artifact_field_condition, p["conditionState"]),
            f(Res.string.create_artifact_field_context, p["context"]),
            f(Res.string.create_artifact_recorded_at, p["recordedAt"]?.let { formatValue(it, tz) }),
            f(Res.string.note_details_location, location),
        )
        ConflictEntity.PROJECT -> listOf(
            f(Res.string.create_project_name, p["name"]),
            f(Res.string.create_project_description, p["description"]),
            f(Res.string.create_project_permit, p["permitNumber"]),
            f(Res.string.create_project_permit_issued, p["permitIssuedAt"]?.let { formatValue(it, tz) }),
            f(Res.string.create_project_permit_expires, p["permitExpiresAt"]?.let { formatValue(it, tz) }),
            f(Res.string.create_project_report_deadline, p["reportDeadlineAt"]?.let { formatValue(it, tz) }),
            f(Res.string.conflict_field_location_name, p["locationName"]),
            f(Res.string.note_details_location, location),
            f(Res.string.project_filter_archived, p["isArchived"]),
        )
        ConflictEntity.SITE -> listOf(
            f(Res.string.site_field_locality, p["locality"]),
            f(Res.string.site_field_name, p["name"]),
            f(Res.string.site_field_locality_number, p["localityNumber"]),
            f(Res.string.site_field_azp_area, p["azpArea"]),
            f(Res.string.site_field_azp_number, p["azpNumber"]),
            f(Res.string.site_field_description, p["description"]),
            f(Res.string.note_details_location, location),
        )
        ConflictEntity.REMINDER -> listOf(
            f(Res.string.create_reminder_field_title, p["title"]),
            f(Res.string.create_reminder_description, p["description"]),
            f(Res.string.create_reminder_date, p["remindAt"]?.let { formatValue(it, tz) }),
            f(Res.string.conflict_field_days_before, p["daysBefore"]),
            f(Res.string.conflict_field_dismissed, p["isDismissed"]),
        )
        ConflictEntity.NOTE_PHOTO, ConflictEntity.ARTIFACT_PHOTO -> listOf(
            f(Res.string.conflict_field_photo, p["fileName"]),
            f(Res.string.conflict_field_photo_order, p["sortOrder"]?.toLongOrNull()?.plus(1)?.toString()),
        )
        ConflictEntity.OTHER -> emptyList()
    }
}

private fun formatValue(value: String, tz: TimeZone): String =
    runCatching { Instant.parse(value).toDisplayDateTime(tz) }.getOrNull()
        ?: runCatching { LocalDate.parse(value).toDisplayDate() }.getOrNull()
        ?: value

private fun LocalDate.toDisplayDate(): String {
    val parts = toString().split('-')
    return if (parts.size == 3) "${parts[2]}.${parts[1]}.${parts[0]}" else toString()
}

private fun Instant.toDisplayDateTime(tz: TimeZone): String {
    val local = toLocalDateTime(tz)
    val time = "${local.hour.toString().padStart(2, '0')}:${local.minute.toString().padStart(2, '0')}"
    return "${local.date.toDisplayDate()}, $time"
}

private fun formatNumber(value: String): String {
    val d = value.toDoubleOrNull() ?: return value
    return if (d % 1.0 == 0.0 && abs(d) < 1e15) d.toLong().toString() else d.toString()
}

private fun locationText(lat: String?, lon: String?): String? {
    val la = lat?.toDoubleOrNull() ?: return null
    val lo = lon?.toDoubleOrNull() ?: return null
    return "${la.toCoordinate('N', 'S')}, ${lo.toCoordinate('E', 'W')}"
}

private fun Double.toCoordinate(positive: Char, negative: Char): String {
    val scaled = (abs(this) * 100_000).roundToLong()
    val fraction = (scaled % 100_000).toString().padStart(5, '0')
    return "${scaled / 100_000}.$fraction° ${if (this >= 0) positive else negative}"
}