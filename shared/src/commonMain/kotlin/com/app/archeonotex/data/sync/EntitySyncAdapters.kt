package com.app.archeonotex.data.sync

import com.app.archeonotex.db.ArcheoNoteX
import kotlinx.serialization.json.JsonObject
import kotlinx.serialization.json.buildJsonObject
import kotlinx.serialization.json.put


internal class EntitySnapshot(val version: Long, val payload: JsonObject)


internal interface EntitySyncAdapter {
    val type: SyncEntityType

    fun snapshot(id: String, userId: String): EntitySnapshot?

    fun markSynced(id: String, userId: String, version: Long)

    fun setServerVersion(id: String, userId: String, version: Long)


    fun applyRemote(record: SyncRecord, userId: String)
}

internal fun allSyncAdapters(db: ArcheoNoteX): List<EntitySyncAdapter> = listOf(
    ProjectSyncAdapter(db),
    SiteSyncAdapter(db),
    NoteSyncAdapter(db),
    ArtifactSyncAdapter(db),
    ReminderSyncAdapter(db),
    ArtifactPhotoSyncAdapter(db),
    NotePhotoSyncAdapter(db),
)


internal class ProjectSyncAdapter(db: ArcheoNoteX) : EntitySyncAdapter {
    private val q = db.projectQueries
    override val type = SyncEntityType.PROJECT

    override fun snapshot(id: String, userId: String): EntitySnapshot? {
        val e = q.getProjectForSync(id = id, userId = userId).executeAsOneOrNull() ?: return null
        return EntitySnapshot(e.version, buildJsonObject {
            put("name", e.name)
            put("description", e.description)
            put("permitNumber", e.permit_number)
            put("permitIssuedAt", e.permit_issued_at)
            put("permitExpiresAt", e.permit_expires_at)
            put("reportDeadlineAt", e.report_deadline_at)
            put("latitude", e.latitude)
            put("longitude", e.longitude)
            put("locationName", e.location_name)
            put("isArchived", e.is_archived)
            put("deletedAt", e.deleted_at)
            put("createdAt", e.created_at)
            put("updatedAt", e.updated_at)
        })
    }

    override fun markSynced(id: String, userId: String, version: Long) {
        q.markProjectSynced(version = version, id = id, userId = userId)
    }

    override fun setServerVersion(id: String, userId: String, version: Long) {
        q.setProjectServerVersion(version = version, id = id, userId = userId)
    }

    override fun applyRemote(record: SyncRecord, userId: String) {
        val r = PayloadReader(record)
        val name = r.string("name")
        val description = r.stringOrNull("description")
        val permitNumber = r.stringOrNull("permitNumber")
        val permitIssuedAt = r.dateOrNull("permitIssuedAt")
        val permitExpiresAt = r.dateOrNull("permitExpiresAt")
        val reportDeadlineAt = r.dateOrNull("reportDeadlineAt")
        val latitude = r.doubleOrNull("latitude")
        val longitude = r.doubleOrNull("longitude")
        val locationName = r.stringOrNull("locationName")
        val isArchived = r.bool("isArchived")
        val deletedAt = r.deletedAt()
        val createdAt = r.instant("createdAt")
        val updatedAt = r.instant("updatedAt")
        q.applyRemoteProject(
            name = name, description = description, permitNumber = permitNumber,
            permitIssuedAt = permitIssuedAt, permitExpiresAt = permitExpiresAt, reportDeadlineAt = reportDeadlineAt,
            latitude = latitude, longitude = longitude, locationName = locationName, isArchived = isArchived,
            deletedAt = deletedAt, createdAt = createdAt, updatedAt = updatedAt,
            version = record.version, id = record.entityId, userId = userId,
        )
        q.insertRemoteProject(
            id = record.entityId, userId = userId, name = name, description = description,
            permitNumber = permitNumber, permitIssuedAt = permitIssuedAt, permitExpiresAt = permitExpiresAt,
            reportDeadlineAt = reportDeadlineAt, latitude = latitude, longitude = longitude, locationName = locationName,
            isArchived = isArchived, version = record.version, deletedAt = deletedAt, createdAt = createdAt, updatedAt = updatedAt,
        )
    }
}

internal class SiteSyncAdapter(db: ArcheoNoteX) : EntitySyncAdapter {
    private val q = db.sitesQueries
    override val type = SyncEntityType.SITE

    override fun snapshot(id: String, userId: String): EntitySnapshot? {
        val e = q.getSiteForSync(id = id, userId = userId).executeAsOneOrNull() ?: return null
        return EntitySnapshot(e.version, buildJsonObject {
            put("projectId", e.project_id)
            put("locality", e.locality)
            put("name", e.name)
            put("localityNumber", e.locality_number)
            put("azpArea", e.azp_area)
            put("azpNumber", e.azp_number)
            put("description", e.description)
            put("latitude", e.latitude)
            put("longitude", e.longitude)
            put("deletedAt", e.deleted_at)
            put("createdAt", e.created_at)
            put("updatedAt", e.updated_at)
        })
    }

    override fun markSynced(id: String, userId: String, version: Long) {
        q.markSiteSynced(version = version, id = id, userId = userId)
    }

    override fun setServerVersion(id: String, userId: String, version: Long) {
        q.setSiteServerVersion(version = version, id = id, userId = userId)
    }

    override fun applyRemote(record: SyncRecord, userId: String) {
        val r = PayloadReader(record)
        val projectId = r.string("projectId")
        val locality = r.string("locality")
        val name = r.stringOrNull("name")
        val localityNumber = r.stringOrNull("localityNumber")
        val azpArea = r.stringOrNull("azpArea")
        val azpNumber = r.stringOrNull("azpNumber")
        val description = r.stringOrNull("description")
        val latitude = r.doubleOrNull("latitude")
        val longitude = r.doubleOrNull("longitude")
        val deletedAt = r.deletedAt()
        val createdAt = r.instant("createdAt")
        val updatedAt = r.instant("updatedAt")
        q.applyRemoteSite(
            projectId = projectId, locality = locality, name = name, localityNumber = localityNumber,
            azpArea = azpArea, azpNumber = azpNumber, description = description, latitude = latitude,
            longitude = longitude, deletedAt = deletedAt, createdAt = createdAt, updatedAt = updatedAt,
            version = record.version, id = record.entityId, userId = userId,
        )
        q.insertRemoteSite(
            id = record.entityId, projectId = projectId, userId = userId, locality = locality, name = name,
            localityNumber = localityNumber, azpArea = azpArea, azpNumber = azpNumber, description = description,
            latitude = latitude, longitude = longitude, version = record.version, deletedAt = deletedAt,
            createdAt = createdAt, updatedAt = updatedAt,
        )
    }
}

internal class NoteSyncAdapter(db: ArcheoNoteX) : EntitySyncAdapter {
    private val q = db.notesQueries
    override val type = SyncEntityType.NOTE

    override fun snapshot(id: String, userId: String): EntitySnapshot? {
        val e = q.getNoteForSync(id = id, userId = userId).executeAsOneOrNull() ?: return null
        return EntitySnapshot(e.version, buildJsonObject {
            put("siteId", e.site_id)
            put("title", e.title)
            put("content", e.content)
            put("latitude", e.latitude)
            put("longitude", e.longitude)
            put("altitude", e.altitude)
            put("recordedAt", e.recorded_at)
            put("deletedAt", e.deleted_at)
            put("createdAt", e.created_at)
            put("updatedAt", e.updated_at)
        })
    }

    override fun markSynced(id: String, userId: String, version: Long) {
        q.markNoteSynced(version = version, id = id, userId = userId)
    }

    override fun setServerVersion(id: String, userId: String, version: Long) {
        q.setNoteServerVersion(version = version, id = id, userId = userId)
    }

    override fun applyRemote(record: SyncRecord, userId: String) {
        val r = PayloadReader(record)
        val siteId = r.string("siteId")
        val title = r.string("title")
        val content = r.stringOrNull("content")
        val latitude = r.doubleOrNull("latitude")
        val longitude = r.doubleOrNull("longitude")
        val altitude = r.doubleOrNull("altitude")
        val recordedAt = r.instant("recordedAt")
        val deletedAt = r.deletedAt()
        val createdAt = r.instant("createdAt")
        val updatedAt = r.instant("updatedAt")
        q.applyRemoteNote(
            siteId = siteId, title = title, content = content, latitude = latitude, longitude = longitude,
            altitude = altitude, recordedAt = recordedAt, deletedAt = deletedAt, createdAt = createdAt, updatedAt = updatedAt,
            version = record.version, id = record.entityId, userId = userId,
        )
        q.insertRemoteNote(
            id = record.entityId, siteId = siteId, userId = userId, title = title, content = content,
            latitude = latitude, longitude = longitude, altitude = altitude, recordedAt = recordedAt,
            version = record.version, deletedAt = deletedAt, createdAt = createdAt, updatedAt = updatedAt,
        )
    }
}

internal class ArtifactSyncAdapter(db: ArcheoNoteX) : EntitySyncAdapter {
    private val q = db.artifactsQueries
    override val type = SyncEntityType.ARTIFACT

    override fun snapshot(id: String, userId: String): EntitySnapshot? {
        val e = q.getArtifactForSync(id = id, userId = userId).executeAsOneOrNull() ?: return null
        return EntitySnapshot(e.version, buildJsonObject {
            put("siteId", e.site_id)
            put("artifactNumber", e.artifact_number)
            put("name", e.name)
            put("material", e.material)
            put("dimensions", e.dimensions)
            put("weight", e.weight)
            put("conditionState", e.condition_state)
            put("context", e.context)
            put("depth", e.depth)
            put("latitude", e.latitude)
            put("longitude", e.longitude)
            put("recordedAt", e.recorded_at)
            put("deletedAt", e.deleted_at)
            put("createdAt", e.created_at)
            put("updatedAt", e.updated_at)
        })
    }

    override fun markSynced(id: String, userId: String, version: Long) {
        q.markArtifactSynced(version = version, id = id, userId = userId)
    }

    override fun setServerVersion(id: String, userId: String, version: Long) {
        q.setArtifactServerVersion(version = version, id = id, userId = userId)
    }

    override fun applyRemote(record: SyncRecord, userId: String) {
        val r = PayloadReader(record)
        val siteId = r.string("siteId")
        val artifactNumber = r.string("artifactNumber")
        val name = r.string("name")
        val material = r.stringOrNull("material")
        val dimensions = r.stringOrNull("dimensions")
        val weight = r.doubleOrNull("weight")
        val conditionState = r.stringOrNull("conditionState")
        val context = r.stringOrNull("context")
        val depth = r.doubleOrNull("depth")
        val latitude = r.doubleOrNull("latitude")
        val longitude = r.doubleOrNull("longitude")
        val recordedAt = r.instant("recordedAt")
        val deletedAt = r.deletedAt()
        val createdAt = r.instant("createdAt")
        val updatedAt = r.instant("updatedAt")
        q.applyRemoteArtifact(
            siteId = siteId, artifactNumber = artifactNumber, name = name, material = material,
            dimensions = dimensions, weight = weight, conditionState = conditionState, context = context, depth = depth,
            latitude = latitude, longitude = longitude, recordedAt = recordedAt, deletedAt = deletedAt,
            createdAt = createdAt, updatedAt = updatedAt, version = record.version, id = record.entityId, userId = userId,
        )
        q.insertRemoteArtifact(
            id = record.entityId, siteId = siteId, userId = userId, artifactNumber = artifactNumber, name = name,
            material = material, dimensions = dimensions, weight = weight, conditionState = conditionState,
            context = context, depth = depth, latitude = latitude, longitude = longitude, version = record.version,
            recordedAt = recordedAt, createdAt = createdAt, updatedAt = updatedAt, deletedAt = deletedAt,
        )
    }
}

internal class ReminderSyncAdapter(db: ArcheoNoteX) : EntitySyncAdapter {
    private val q = db.remindersQueries
    override val type = SyncEntityType.REMINDER

    override fun snapshot(id: String, userId: String): EntitySnapshot? {
        val e = q.getReminderForSync(id = id, userId = userId).executeAsOneOrNull() ?: return null
        return EntitySnapshot(e.version, buildJsonObject {
            put("projectId", e.project_id)
            put("title", e.title)
            put("description", e.description)
            put("type", e.type)
            put("remindAt", e.remind_at)
            put("daysBefore", e.days_before)
            put("isDismissed", e.is_dismissed)
            put("deletedAt", e.deleted_at)
            put("createdAt", e.created_at)
            put("updatedAt", e.updated_at)
        })
    }

    override fun markSynced(id: String, userId: String, version: Long) {
        q.markReminderSynced(version = version, id = id, userId = userId)
    }

    override fun setServerVersion(id: String, userId: String, version: Long) {
        q.setReminderServerVersion(version = version, id = id, userId = userId)
    }

    override fun applyRemote(record: SyncRecord, userId: String) {
        val r = PayloadReader(record)
        val projectId = r.string("projectId")
        val title = r.string("title")
        val description = r.stringOrNull("description")
        val type = r.string("type")
        val remindAt = r.date("remindAt")
        val daysBefore = r.longOrNull("daysBefore")
        val isDismissed = r.bool("isDismissed")
        val deletedAt = r.deletedAt()
        val createdAt = r.instant("createdAt")
        val updatedAt = r.instant("updatedAt")
        q.applyRemoteReminder(
            projectId = projectId, title = title, description = description, type = type, remindAt = remindAt,
            daysBefore = daysBefore, isDismissed = isDismissed, deletedAt = deletedAt, createdAt = createdAt,
            updatedAt = updatedAt, version = record.version, id = record.entityId, userId = userId,
        )
        q.insertRemoteReminder(
            id = record.entityId, projectId = projectId, userId = userId, title = title, description = description,
            type = type, remindAt = remindAt, daysBefore = daysBefore, isDismissed = isDismissed,
            version = record.version, deletedAt = deletedAt, createdAt = createdAt, updatedAt = updatedAt,
        )
    }
}

internal class ArtifactPhotoSyncAdapter(db: ArcheoNoteX) : EntitySyncAdapter {
    private val q = db.artifact_photosQueries
    override val type = SyncEntityType.ARTIFACT_PHOTO

    override fun snapshot(id: String, userId: String): EntitySnapshot? {
        val e = q.getArtifactPhotoForSync(id = id, userId = userId).executeAsOneOrNull() ?: return null
        return EntitySnapshot(e.version, buildJsonObject {
            put("artifactId", e.artifact_id)
            put("driveFileId", e.drive_file_id)
            put("fileName", e.file_name)
            put("fileSize", e.file_size)
            put("mimeType", e.mime_type)
            put("sortOrder", e.sort_order)
            put("deletedAt", e.deleted_at)
            put("createdAt", e.created_at)
            put("updatedAt", e.updated_at)
        })
    }

    override fun markSynced(id: String, userId: String, version: Long) {
        q.markArtifactPhotoSynced(version = version, id = id, userId = userId)
    }

    override fun setServerVersion(id: String, userId: String, version: Long) {
        q.setArtifactPhotoServerVersion(version = version, id = id, userId = userId)
    }

    override fun applyRemote(record: SyncRecord, userId: String) {
        val r = PayloadReader(record)
        val artifactId = r.string("artifactId")
        val driveFileId = r.stringOrNull("driveFileId")
        val fileName = r.string("fileName")
        val fileSize = r.long("fileSize")
        val mimeType = r.string("mimeType")
        val sortOrder = r.long("sortOrder")
        val deletedAt = r.deletedAt()
        val createdAt = r.instant("createdAt")
        val updatedAt = r.instant("updatedAt")
        q.applyRemoteArtifactPhoto(
            artifactId = artifactId, driveFileId = driveFileId, fileName = fileName, fileSize = fileSize,
            mimeType = mimeType, sortOrder = sortOrder, deletedAt = deletedAt, createdAt = createdAt,
            updatedAt = updatedAt, version = record.version, id = record.entityId, userId = userId,
        )
        q.insertRemoteArtifactPhoto(
            id = record.entityId, artifactId = artifactId, userId = userId, driveFileId = driveFileId,
            fileName = fileName, fileSize = fileSize, mimeType = mimeType, sortOrder = sortOrder,
            version = record.version, deletedAt = deletedAt, createdAt = createdAt, updatedAt = updatedAt,
        )
    }
}

internal class NotePhotoSyncAdapter(db: ArcheoNoteX) : EntitySyncAdapter {
    private val q = db.note_photosQueries
    override val type = SyncEntityType.NOTE_PHOTO

    override fun snapshot(id: String, userId: String): EntitySnapshot? {
        val e = q.getNotePhotoForSync(id = id, userId = userId).executeAsOneOrNull() ?: return null
        return EntitySnapshot(e.version, buildJsonObject {
            put("noteId", e.note_id)
            put("driveFileId", e.drive_file_id)
            put("fileName", e.file_name)
            put("fileSize", e.file_size)
            put("mimeType", e.mime_type)
            put("sortOrder", e.sort_order)
            put("deletedAt", e.deleted_at)
            put("createdAt", e.created_at)
            put("updatedAt", e.updated_at)
        })
    }

    override fun markSynced(id: String, userId: String, version: Long) {
        q.markNotePhotoSynced(version = version, id = id, userId = userId)
    }

    override fun setServerVersion(id: String, userId: String, version: Long) {
        q.setNotePhotoServerVersion(version = version, id = id, userId = userId)
    }

    override fun applyRemote(record: SyncRecord, userId: String) {
        val r = PayloadReader(record)
        val noteId = r.string("noteId")
        val driveFileId = r.stringOrNull("driveFileId")
        val fileName = r.string("fileName")
        val fileSize = r.long("fileSize")
        val mimeType = r.string("mimeType")
        val sortOrder = r.long("sortOrder")
        val deletedAt = r.deletedAt()
        val createdAt = r.instant("createdAt")
        val updatedAt = r.instant("updatedAt")
        q.applyRemoteNotePhoto(
            noteId = noteId, driveFileId = driveFileId, fileName = fileName, fileSize = fileSize,
            mimeType = mimeType, sortOrder = sortOrder, deletedAt = deletedAt, createdAt = createdAt,
            updatedAt = updatedAt, version = record.version, id = record.entityId, userId = userId,
        )
        q.insertRemoteNotePhoto(
            id = record.entityId, noteId = noteId, userId = userId, driveFileId = driveFileId,
            fileName = fileName, fileSize = fileSize, mimeType = mimeType, sortOrder = sortOrder,
            version = record.version, deletedAt = deletedAt, createdAt = createdAt, updatedAt = updatedAt,
        )
    }
}