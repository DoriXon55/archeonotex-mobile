package com.app.archeonotex.domain.model

import com.app.archeonotex.db.SiteEntity
import kotlin.time.Instant
import kotlin.uuid.Uuid


data class Site(
    val id: Uuid,
    val projectId: Uuid,
    val userId: Uuid,
    val locality: String,
    val name: String?,
    val localityNumber: String?,
    val azpArea: String?,
    val azpNumber: String?,
    val description: String?,
    val latitude: Double?,
    val longitude: Double?,
    val version: Long,
    val syncStatus: SyncStatus,
    val deletedAt: Instant?,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    val label: String get() = siteLabel(locality, name, localityNumber)

    val azpLabel: String? get() = azpLabel(azpArea, azpNumber)

    val fullLabel: String get() = azpLabel?.let { "$label ($it)" } ?: label
}

fun siteLabel(locality: String, name: String?, localityNumber: String?): String = buildString {
    append(locality.trim())
    name?.trim()?.takeIf { it.isNotEmpty() }?.let { append(" – ").append(it) }
    localityNumber?.trim()?.takeIf { it.isNotEmpty() }?.let { append(' ').append(it) }
}

fun azpLabel(azpArea: String?, azpNumber: String?): String? {
    val area = azpArea?.trim()?.takeIf { it.isNotEmpty() } ?: return null
    val number = azpNumber?.trim()?.takeIf { it.isNotEmpty() }
    return if (number != null) "AZP $area/$number" else "AZP $area"
}

fun SiteEntity.toDomain(): Site = Site(
    id = Uuid.parse(id),
    projectId = Uuid.parse(project_id),
    userId = Uuid.parse(user_id),
    locality = locality,
    name = name,
    localityNumber = locality_number,
    azpArea = azp_area,
    azpNumber = azp_number,
    description = description,
    latitude = latitude,
    longitude = longitude,
    version = version,
    syncStatus = SyncStatus.valueOf(sync_status),
    deletedAt = deleted_at,
    createdAt = created_at,
    updatedAt = updated_at,
)