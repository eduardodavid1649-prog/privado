package com.example.data.location

import android.Manifest
import android.annotation.SuppressLint
import android.content.Context
import android.content.pm.PackageManager
import android.os.Looper
import androidx.core.content.ContextCompat
import com.example.model.LocationState
import com.google.android.gms.location.LocationCallback
import com.google.android.gms.location.LocationRequest
import com.google.android.gms.location.LocationResult
import com.google.android.gms.location.LocationServices
import com.google.android.gms.location.Priority
import kotlinx.coroutines.channels.awaitClose
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.callbackFlow
import kotlinx.coroutines.flow.flatMapLatest

class LocationTracker(private val context: Context) {

    private val fusedClient = LocationServices.getFusedLocationProviderClient(context)
    private val permissionTrigger = MutableStateFlow(hasLocationPermission())

    fun hasLocationPermission(): Boolean {
        val coarse = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_COARSE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        val fine = ContextCompat.checkSelfPermission(
            context,
            Manifest.permission.ACCESS_FINE_LOCATION
        ) == PackageManager.PERMISSION_GRANTED
        return coarse || fine
    }

    fun onPermissionChanged() {
        permissionTrigger.value = hasLocationPermission()
    }

    @OptIn(kotlinx.coroutines.ExperimentalCoroutinesApi::class)
    fun observeLocation(): Flow<LocationState> = permissionTrigger.flatMapLatest { granted ->
        if (!granted) {
            kotlinx.coroutines.flow.flowOf(
                LocationState(
                    hasPermission = false,
                    isGpsLive = false,
                    areaLabel = "Ubicación referencial • Activa GPS"
                )
            )
        } else {
            observeFusedLocation()
        }
    }

    @SuppressLint("MissingPermission")
    private fun observeFusedLocation(): Flow<LocationState> = callbackFlow {
        // Emit immediate fallback with permission granted while GPS acquires fix
        trySend(
            LocationState(
                hasPermission = true,
                isGpsLive = false,
                areaLabel = "Buscando señal GPS…"
            )
        )

        fusedClient.lastLocation
            .addOnSuccessListener { location ->
                if (location != null) {
                    trySend(
                        LocationState(
                            latitude = location.latitude,
                            longitude = location.longitude,
                            accuracyMeters = location.accuracy,
                            isGpsLive = true,
                            hasPermission = true,
                            areaLabel = "GPS en tiempo real"
                        )
                    )
                }
            }

        val request = LocationRequest.Builder(Priority.PRIORITY_BALANCED_POWER_ACCURACY, 4_000L)
            .setMinUpdateIntervalMillis(2_500L)
            .setMaxUpdates(200)
            .build()

        val callback = object : LocationCallback() {
            override fun onLocationResult(result: LocationResult) {
                val loc = result.lastLocation ?: return
                trySend(
                    LocationState(
                        latitude = loc.latitude,
                        longitude = loc.longitude,
                        accuracyMeters = loc.accuracy,
                        isGpsLive = true,
                        hasPermission = true,
                        areaLabel = "GPS en tiempo real"
                    )
                )
            }
        }

        try {
            fusedClient.requestLocationUpdates(request, callback, Looper.getMainLooper())
        } catch (_: SecurityException) {
            trySend(
                LocationState(
                    hasPermission = false,
                    isGpsLive = false,
                    areaLabel = "Permiso de ubicación requerido"
                )
            )
        } catch (_: Exception) {
            // Keep last emitted state if Play Services location is unavailable
        }

        awaitClose {
            fusedClient.removeLocationUpdates(callback)
        }
    }
}
