package com.app.archeonotex.domain.repository.site

import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.EmptyResult
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.Site
import com.app.archeonotex.domain.model.dtos.site.NewSite
import kotlinx.coroutines.flow.Flow

interface SiteRepository {
    fun getSitesForProject(projectId: String): Flow<List<Site>>
    fun getSiteById(id: String): Flow<Site?>

    suspend fun createSite(newSite: NewSite): Result<String, DataError.Local>
    suspend fun updateSite(site: Site): EmptyResult<DataError.Local>

    suspend fun deleteSite(id: String): EmptyResult<DataError.Local>
}