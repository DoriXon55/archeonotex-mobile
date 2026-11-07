package com.app.archeonotex.presentation.ui.site.create

import com.app.archeonotex.domain.model.GeoPoint
import com.app.archeonotex.domain.model.Site
import com.app.archeonotex.domain.model.dtos.project.trimmedOrNull
import com.app.archeonotex.domain.model.dtos.site.NewSite

internal fun CreateSiteState.toNewSite(projectId: String): NewSite = NewSite(
    projectId = projectId,
    locality = locality.trim(),
    name = name.trimmedOrNull(),
    localityNumber = localityNumber.trimmedOrNull(),
    azpArea = azpArea.trimmedOrNull(),
    azpNumber = azpNumber.trimmedOrNull(),
    description = description.trimmedOrNull(),
    latitude = location?.latitude,
    longitude = location?.longitude,
)

internal fun CreateSiteState.applyTo(site: Site): Site = site.copy(
    locality = locality.trim(),
    name = name.trimmedOrNull(),
    localityNumber = localityNumber.trimmedOrNull(),
    azpArea = azpArea.trimmedOrNull(),
    azpNumber = azpNumber.trimmedOrNull(),
    description = description.trimmedOrNull(),
    latitude = location?.latitude,
    longitude = location?.longitude,
)

internal fun Site.toFormState(current: CreateSiteState): CreateSiteState {
    val lat = latitude
    val lon = longitude
    return current.copy(
        locality = locality,
        name = name.orEmpty(),
        localityNumber = localityNumber.orEmpty(),
        azpArea = azpArea.orEmpty(),
        azpNumber = azpNumber.orEmpty(),
        description = description.orEmpty(),
        location = if (lat != null && lon != null) GeoPoint(lat, lon) else null,
        isLoading = false,
    )
}