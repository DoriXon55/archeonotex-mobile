package com.app.archeonotex.domain.repository.site

import app.cash.sqldelight.coroutines.asFlow
import app.cash.sqldelight.coroutines.mapToList
import app.cash.sqldelight.coroutines.mapToOneOrNull
import com.app.archeonotex.data.AppPreferences
import com.app.archeonotex.data.sync.OutboxRecorder
import com.app.archeonotex.data.sync.SyncEntityType
import com.app.archeonotex.data.sync.SyncOperation
import com.app.archeonotex.data.util.newEntityId
import com.app.archeonotex.data.util.notFound
import com.app.archeonotex.data.util.softDeleteSiteWithChildren
import com.app.archeonotex.data.util.withUserFlow
import com.app.archeonotex.data.util.withUserFlowList
import com.app.archeonotex.data.util.writeAsUser
import com.app.archeonotex.db.ArcheoNoteX
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.error.map
import com.app.archeonotex.domain.model.Site
import com.app.archeonotex.domain.model.dtos.site.NewSite
import com.app.archeonotex.domain.model.toDomain
import kotlinx.coroutines.CoroutineDispatcher
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.IO
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlin.time.Clock

class SiteRepositoryImpl(
    private val db: ArcheoNoteX,
    private val preferences: AppPreferences,
    private val ioDispatcher: CoroutineDispatcher = Dispatchers.IO,
    private val clock: Clock = Clock.System,
    private val outbox: OutboxRecorder = OutboxRecorder(db.sync_outboxQueries),
) : SiteRepository {

    private val queries = db.sitesQueries

    override fun getSitesForProject(projectId: String): Flow<List<Site>> =
        preferences.withUserFlowList { userId ->
            queries
                .getSitesForProject(projectId = projectId, userId = userId)
                .asFlow()
                .mapToList(ioDispatcher)
                .map { entities -> entities.map { it.toDomain() } }
        }

    override fun getSiteById(id: String): Flow<Site?> =
        preferences.withUserFlow { userId ->
            queries
                .getSiteById(id = id, userId = userId)
                .asFlow()
                .mapToOneOrNull(ioDispatcher)
                .map { entity -> entity?.toDomain() }
        }

    override suspend fun createSite(newSite: NewSite): Result<String, DataError.Local> {
        val id = newEntityId()
        return db.writeAsUser(preferences, ioDispatcher) { userId ->
            db.projectQueries.getProjectById(userId = userId, id = newSite.projectId).executeAsOneOrNull() ?: notFound()
            queries.insertSite(
                id = id,
                projectId = newSite.projectId,
                userId = userId,
                locality = newSite.locality,
                name = newSite.name,
                localityNumber = newSite.localityNumber,
                azpArea = newSite.azpArea,
                azpNumber = newSite.azpNumber,
                description = newSite.description,
                latitude = newSite.latitude,
                longitude = newSite.longitude,
                now = clock.now(),
            )
            outbox.record(SyncEntityType.SITE, id, SyncOperation.CREATE)
        }.map { id }
    }

    override suspend fun updateSite(site: Site): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            val id = site.id.toString()
            queries.getSiteById(id = id, userId = userId).executeAsOneOrNull() ?: notFound()
            queries.updateSite(
                locality = site.locality,
                name = site.name,
                localityNumber = site.localityNumber,
                azpArea = site.azpArea,
                azpNumber = site.azpNumber,
                description = site.description,
                latitude = site.latitude,
                longitude = site.longitude,
                updatedAt = clock.now(),
                id = id,
                userId = userId,
            )
            outbox.record(SyncEntityType.SITE, id, SyncOperation.UPDATE)
        }

    override suspend fun deleteSite(id: String): EmptyResult<DataError.Local> =
        db.writeAsUser(preferences, ioDispatcher) { userId ->
            queries.getSiteById(id = id, userId = userId).executeAsOneOrNull() ?: notFound()
            db.softDeleteSiteWithChildren(userId = userId, siteId = id, now = clock.now(), outbox = outbox)
        }
}