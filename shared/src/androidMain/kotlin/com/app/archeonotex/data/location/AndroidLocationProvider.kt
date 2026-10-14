package com.app.archeonotex.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.location.Location
import android.location.LocationManager
import android.os.CancellationSignal
import androidx.core.content.ContextCompat
import androidx.core.location.LocationManagerCompat
import com.app.archeonotex.domain.error.DataError
import com.app.archeonotex.domain.error.Result
import com.app.archeonotex.domain.location.LocationProvider
import com.app.archeonotex.domain.model.GeoPoint
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.suspendCancellableCoroutine
import kotlinx.coroutines.withTimeoutOrNull
import kotlin.coroutines.resume
import kotlin.time.Duration.Companion.milliseconds


class AndroidLocationProvider(
    private val context: Context,
    private val timeoutMillis: Long = 30_000L,
) : LocationProvider {

    override suspend fun getCurrentLocation(): Result<GeoPoint, DataError.Location> {
        if (!hasFineLocationPermission()) {
            return Result.Error(DataError.Location.PERMISSION_DENIED)
        }

        val manager = context.getSystemService(Context.LOCATION_SERVICE) as? LocationManager
            ?: return Result.Error(DataError.Location.UNKNOWN)

        if (!manager.isProviderEnabled(LocationManager.GPS_PROVIDER)) {
            return Result.Error(DataError.Location.GPS_DISABLED)
        }

        return try {
            val location = withTimeoutOrNull(timeoutMillis.milliseconds) { manager.awaitCurrentLocation() }
            if (location != null) {
                Result.Success(location.toGeoPoint())
            } else {
                Result.Error(DataError.Location.TIMEOUT)
            }
        } catch (e: CancellationException) {
            throw e
        } catch (_: SecurityException) {
            Result.Error(DataError.Location.PERMISSION_DENIED)
        } catch (_: Exception) {
            Result.Error(DataError.Location.UNKNOWN)
        }
    }

    private fun hasFineLocationPermission(): Boolean =
        ContextCompat.checkSelfPermission(context, Manifest.permission.ACCESS_FINE_LOCATION) ==
                PackageManager.PERMISSION_GRANTED

    @SuppressLint("MissingPermission")
    private suspend fun LocationManager.awaitCurrentLocation(): Location? =
        suspendCancellableCoroutine { continuation ->
            val signal = CancellationSignal()
            continuation.invokeOnCancellation { signal.cancel() }

            LocationManagerCompat.getCurrentLocation(
                this,
                LocationManager.GPS_PROVIDER,
                signal,
                ContextCompat.getMainExecutor(context),
            ) { location ->
                continuation.resume(location)
            }
        }

    private fun Location.toGeoPoint() = GeoPoint(
        latitude = latitude,
        longitude = longitude,
        altitude = if (hasAltitude()) altitude else null,
    )
}