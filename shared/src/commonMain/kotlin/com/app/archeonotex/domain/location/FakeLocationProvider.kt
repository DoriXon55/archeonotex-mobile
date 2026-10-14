package com.app.archeonotex.domain.location

import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.model.GeoPoint

class FakeLocationProvider : LocationProvider {
    override suspend fun getCurrentLocation(): Result<GeoPoint, DataError.Location> =
        Result.Success(GeoPoint(latitude = 52.787, longitude = 17.738, altitude = 95.0))
}