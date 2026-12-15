package com.example.ui.components

import android.util.Log
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Explore
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.Remove
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.FilledIconButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButtonDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.BuildConfig
import com.example.model.LocationState
import com.example.model.ServiceCategory
import com.example.model.Technician
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.RadarCyanSecondary
import com.example.ui.theme.RoyalPurplePrimary
import com.example.ui.theme.StarGoldTertiary
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.Dash
import com.google.android.gms.maps.model.Gap
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.Circle
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapProperties
import com.google.maps.android.compose.MapType
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.Polyline
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import kotlinx.coroutines.launch

@Composable
fun LiveRadarMap(
    location: LocationState,
    technicians: List<Technician>,
    selectedTechnician: Technician?,
    selectedCategory: ServiceCategory?,
    isAdmin: Boolean,
    onSelectTechnician: (Technician) -> Unit,
    onClearSelection: () -> Unit,
    onRequestLocation: () -> Unit,
    onMapLongClick: ((LatLng) -> Unit)? = null,
    modifier: Modifier = Modifier
) {
    val coroutineScope = rememberCoroutineScope()
    val userLatLng = remember(location.latitude, location.longitude) {
        LatLng(location.latitude, location.longitude)
    }

    val hasValidMapsKey = remember {
        val key = BuildConfig.API
        val valid = key.isNotBlank() && key != "MY_API_KEY"
        if (!valid) {
            Log.w("LiveRadarMap", "API secret is missing or still using placeholder.")
        }
        valid
    }

    val cameraPositionState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(userLatLng, 14.5f)
    }

    // Center ONLY once when opening the map if GPS becomes live; never snap back on pin selection or browsing
    var hasAutoCenteredOnOpen by rememberSaveable { mutableStateOf(false) }

    LaunchedEffect(location.isGpsLive) {
        if (location.isGpsLive && !hasAutoCenteredOnOpen && selectedTechnician == null) {
            hasAutoCenteredOnOpen = true
            cameraPositionState.animate(
                CameraUpdateFactory.newLatLngZoom(userLatLng, 14.5f),
                durationMs = 650
            )
        }
    }

    val mapProperties = remember(location.hasPermission) {
        MapProperties(
            isMyLocationEnabled = location.hasPermission,
            mapType = MapType.NORMAL
        )
    }

    val uiSettings = remember {
        MapUiSettings(
            myLocationButtonEnabled = false,
            zoomControlsEnabled = false,
            compassEnabled = true,
            mapToolbarEnabled = false,
            tiltGesturesEnabled = true,
            rotationGesturesEnabled = true
        )
    }

    val radarAccent = selectedCategory?.accentColor ?: RoyalPurplePrimary

    Box(modifier = modifier.fillMaxSize()) {
        GoogleMap(
            modifier = Modifier.fillMaxSize(),
            cameraPositionState = cameraPositionState,
            properties = mapProperties,
            uiSettings = uiSettings,
            contentPadding = PaddingValues(top = 176.dp, bottom = 100.dp),
            onMapClick = {
                onClearSelection()
            },
            onMapLongClick = { latLng ->
                if (isAdmin) {
                    onMapLongClick?.invoke(latLng)
                }
            }
        ) {
            // Subtle assistance radius around user position
            Circle(
                center = userLatLng,
                radius = 900.0,
                fillColor = radarAccent.copy(alpha = 0.08f),
                strokeColor = RoyalPurplePrimary.copy(alpha = 0.55f),
                strokeWidth = 3f
            )

            // Referential user pin when GPS permission is not granted yet
            if (!location.hasPermission) {
                val userMarkerState = rememberUpdatedMarkerState(position = userLatLng)
                MarkerComposable(
                    keys = arrayOf<Any>("user_ref_pin", location.latitude, location.longitude),
                    state = userMarkerState,
                    title = "Tu ubicación referencial"
                ) {
                    Box(
                        modifier = Modifier.size(34.dp),
                        contentAlignment = Alignment.Center
                    ) {
                        Box(
                            modifier = Modifier
                                .size(30.dp)
                                .clip(CircleShape)
                                .background(RadarCyanSecondary.copy(alpha = 0.25f))
                        )
                        Box(
                            modifier = Modifier
                                .size(16.dp)
                                .clip(CircleShape)
                                .background(RadarCyanSecondary)
                                .border(2.5.dp, Color.White, CircleShape)
                        )
                    }
                }
            }

            // Route connection line to selected technician
            selectedTechnician?.let { tech ->
                Polyline(
                    points = listOf(
                        userLatLng,
                        LatLng(tech.currentLat, tech.currentLng)
                    ),
                    color = tech.category.accentColor,
                    width = 8f,
                    pattern = listOf(Dash(24f), Gap(14f))
                )
            }

            // Active filtered service markers
            technicians.forEach { tech ->
                val isSelected = selectedTechnician?.id == tech.id
                val markerState = rememberUpdatedMarkerState(
                    position = LatLng(tech.currentLat, tech.currentLng)
                )
                MarkerComposable(
                    keys = arrayOf<Any>(
                        tech.id,
                        isSelected,
                        tech.etaMinutes,
                        tech.isStarService,
                        tech.category.name
                    ),
                    state = markerState,
                    title = tech.workshopName,
                    snippet = "${tech.category.shortName} • ${tech.etaMinutes} min • $${tech.baseCalloutPriceMxn} MXN",
                    onClick = {
                        onSelectTechnician(tech)
                        true
                    }
                ) {
                    TechnicianMapMarker(
                        technician = tech,
                        isSelected = isSelected
                    )
                }
            }
        }

        if (!hasValidMapsKey) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                border = BorderStroke(1.dp, StarGoldTertiary.copy(alpha = 0.7f)),
                shadowElevation = 4.dp,
                modifier = Modifier
                    .align(Alignment.TopCenter)
                    .padding(top = 152.dp, start = 14.dp, end = 14.dp)
            ) {
                Row(
                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.WarningAmber,
                        contentDescription = null,
                        tint = StarGoldTertiary,
                        modifier = Modifier.size(16.dp)
                    )
                    Text(
                        text = "Configura el secreto API con una clave válida de Google Maps en Secrets para cargar el mapa real.",
                        style = MaterialTheme.typography.labelSmall
                    )
                }
            }
        }

        // Right-side circular Zoom (+ / -) and clean Location / Compass icon button (no "GPS" text)
        Column(
            modifier = Modifier
                .align(Alignment.CenterEnd)
                .padding(end = 12.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            FilledIconButton(
                onClick = {
                    coroutineScope.launch {
                        cameraPositionState.animate(CameraUpdateFactory.zoomIn(), 260)
                    }
                },
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier
                    .size(48.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("map_zoom_in")
            ) {
                Icon(Icons.Rounded.Add, contentDescription = "Acercar mapa")
            }

            FilledIconButton(
                onClick = {
                    coroutineScope.launch {
                        cameraPositionState.animate(CameraUpdateFactory.zoomOut(), 260)
                    }
                },
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    contentColor = MaterialTheme.colorScheme.onSurface
                ),
                modifier = Modifier
                    .size(48.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("map_zoom_out")
            ) {
                Icon(Icons.Rounded.Remove, contentDescription = "Alejar mapa")
            }

            FilledIconButton(
                onClick = {
                    if (!location.hasPermission) {
                        onRequestLocation()
                    }
                    coroutineScope.launch {
                        cameraPositionState.animate(
                            CameraUpdateFactory.newLatLngZoom(userLatLng, 14.5f),
                            500
                        )
                    }
                },
                shape = CircleShape,
                colors = IconButtonDefaults.filledIconButtonColors(
                    containerColor = if (location.isGpsLive) {
                        MaterialTheme.colorScheme.primary
                    } else {
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.94f)
                    },
                    contentColor = if (location.isGpsLive) {
                        Color.White
                    } else {
                        StarGoldTertiary
                    }
                ),
                modifier = Modifier
                    .size(48.dp)
                    .minimumInteractiveComponentSize()
                    .testTag("map_recenter")
            ) {
                Icon(
                    imageVector = if (location.isGpsLive) Icons.Rounded.MyLocation else Icons.Rounded.Explore,
                    contentDescription = "Centrar en mi ubicación"
                )
            }
        }
    }
}

@Composable
private fun TechnicianMapMarker(
    technician: Technician,
    isSelected: Boolean
) {
    val accent = technician.category.accentColor
    val bg = if (isSelected) accent else MaterialTheme.colorScheme.surface
    val fg = if (isSelected) Color.White else MaterialTheme.colorScheme.onSurface

    Column(
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = bg,
            shadowElevation = if (isSelected) 10.dp else 4.dp,
            border = BorderStroke(
                width = if (isSelected) 2.dp else 1.2.dp,
                color = if (isSelected) Color.White else accent.copy(alpha = 0.85f)
            )
        ) {
            Row(
                modifier = Modifier.padding(horizontal = 8.dp, vertical = 5.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(4.dp)
            ) {
                Icon(
                    imageVector = technician.category.icon(),
                    contentDescription = technician.category.displayName,
                    tint = if (isSelected) Color.White else accent,
                    modifier = Modifier.size(16.dp)
                )
                Text(
                    text = "${technician.etaMinutes}m",
                    fontSize = 12.sp,
                    fontWeight = FontWeight.Bold,
                    color = fg
                )
                if (technician.isStarService) {
                    Icon(
                        imageVector = Icons.Rounded.Star,
                        contentDescription = "Servicio Estrella",
                        tint = if (isSelected) Color(0xFFFFF176) else StarGoldTertiary,
                        modifier = Modifier.size(13.dp)
                    )
                }
            }
        }
        Spacer(modifier = Modifier.size(3.dp))
        Box(
            modifier = Modifier
                .size(if (isSelected) 12.dp else 9.dp)
                .clip(CircleShape)
                .background(EmeraldOnline)
                .border(2.dp, Color.White, CircleShape)
        )
    }
}
