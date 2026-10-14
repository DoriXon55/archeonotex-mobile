package com.app.archeonotex.domain.location

import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.GeoPoint

interface LocationProvider {
    suspend fun getCurrentLocation(): Result<GeoPoint, DataError.Location>
}