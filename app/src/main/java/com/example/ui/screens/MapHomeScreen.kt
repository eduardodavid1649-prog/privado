package com.example.ui.screens

import android.Manifest
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.core.tween
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.slideInVertically
import androidx.compose.animation.slideOutVertically
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBars
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Campaign
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.FavoriteBorder
import androidx.compose.material.icons.rounded.FilterListOff
import androidx.compose.material.icons.rounded.Forum
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.LocationSearching
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.NearMe
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import com.example.data.repository.AdminAccountDraft
import com.example.data.repository.AdminAdBannerDraft
import com.example.data.repository.AdminCouponDraft
import com.example.data.repository.AdminServiceDraft
import com.example.model.AdBanner
import com.example.model.DistanceRadiusOption
import com.example.model.GeoUtils
import com.example.model.LocationState
import com.example.model.ServiceCategory
import com.example.model.Technician
import com.example.ui.components.AdBannerCarousel
import com.example.ui.components.LiveRadarMap
import com.example.ui.components.StarServiceBadge
import com.example.ui.components.WorkshopLogoAvatar
import com.example.ui.components.dialWorkshopPhone
import com.example.ui.components.icon
import com.example.ui.components.openAdBannerWebUrl
import com.example.ui.components.openWorkshopWhatsApp
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.RadarCyanSecondary
import com.example.ui.theme.RoyalPurplePrimary
import com.example.ui.theme.StarGoldTertiary
import com.example.viewmodel.SosMainUiState

@Composable
fun MapHomeScreen(
    uiState: SosMainUiState,
    onOpenDrawer: () -> Unit,
    onToggleQuickCategory: (ServiceCategory) -> Unit,
    onSelectDistance: (DistanceRadiusOption) -> Unit,
    onExpandDistance: () -> Unit,
    onResetDistanceToAll: () -> Unit,
    onClearFilters: () -> Unit,
    onSelectTechnician: (Technician?) -> Unit,
    onToggleFavorite: (Technician) -> Unit,
    onContactStarted: (Technician) -> Unit,
    onConfirmServiceUsed: () -> Unit,
    onDismissServiceUsed: () -> Unit,
    onOpenRating: (Technician) -> Unit,
    onOpenCouponsForTech: (Technician) -> Unit,
    onOpenAllCoupons: () -> Unit,
    onSaveService: (AdminServiceDraft, () -> Unit) -> Unit,
    onToggleAvailability: (String, Boolean) -> Unit,
    onToggleStar: (String, Boolean) -> Unit,
    onDeleteService: (String) -> Unit,
    onSeedStarterCatalog: () -> Unit,
    onSaveCoupon: (AdminCouponDraft, () -> Unit) -> Unit = { _, _ -> },
    onToggleCouponActive: (String, Boolean) -> Unit = { _, _ -> },
    onDeleteCoupon: (String) -> Unit = {},
    onSaveAccount: (AdminAccountDraft, () -> Unit) -> Unit = { _, _ -> },
    onToggleAccountActive: (String, Boolean) -> Unit = { _, _ -> },
    onDeleteAccount: (String) -> Unit = {},
    onSaveAdBanner: (AdminAdBannerDraft, () -> Unit) -> Unit = { _, _ -> },
    onToggleAdBannerActive: (String, Boolean) -> Unit = { _, _ -> },
    onSetFeaturedAdBanner: (String, Boolean) -> Unit = { _, _ -> },
    onUpdateAdBannerOrder: (String, Int) -> Unit = { _, _ -> },
    onDeleteAdBanner: (String) -> Unit = {},
    onShowFeedback: (String) -> Unit = {},
    onLocationPermissionUpdated: () -> Unit,
    modifier: Modifier = Modifier
) {
    val context = LocalContext.current
    var showAdminSheet by remember { mutableStateOf(false) }
    var sheetInitialCoords by remember { mutableStateOf<Pair<Double, Double>?>(null) }
    var leftForExternalContact by remember { mutableStateOf(false) }
    var showUsageConfirmPrompt by remember { mutableStateOf(false) }

    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner, uiState.pendingUsageConfirmTech) {
        val observer = LifecycleEventObserver { _, event ->
            if (event == Lifecycle.Event.ON_STOP && uiState.pendingUsageConfirmTech != null) {
                leftForExternalContact = true
            } else if (event == Lifecycle.Event.ON_RESUME && leftForExternalContact && uiState.pendingUsageConfirmTech != null) {
                leftForExternalContact = false
                showUsageConfirmPrompt = true
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    val permissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestMultiplePermissions()
    ) {
        onLocationPermissionUpdated()
    }

    val requestLocation: () -> Unit = {
        permissionLauncher.launch(
            arrayOf(
                Manifest.permission.ACCESS_COARSE_LOCATION,
                Manifest.permission.ACCESS_FINE_LOCATION
            )
        )
    }

    BoxWithConstraints(modifier = modifier.fillMaxSize()) {
        val isWideLayout = maxWidth >= 720.dp

        if (isWideLayout) {
            Row(modifier = Modifier.fillMaxSize()) {
                Box(
                    modifier = Modifier
                        .weight(1.35f)
                        .fillMaxHeight()
                ) {
                    LiveRadarMap(
                        location = uiState.location,
                        technicians = uiState.mapTechnicians,
                        selectedTechnician = uiState.selectedTechnician,
                        selectedCategory = uiState.selectedCategory,
                        isAdmin = uiState.isAdmin,
                        onSelectTechnician = { tech -> onSelectTechnician(tech) },
                        onClearSelection = { onSelectTechnician(null) },
                        onRequestLocation = requestLocation,
                        onMapLongClick = { latLng ->
                            if (uiState.isAdmin) {
                                sheetInitialCoords = latLng.latitude to latLng.longitude
                                showAdminSheet = true
                            }
                        }
                    )
                    TopMapControlsOverlay(
                        uiState = uiState,
                        onOpenDrawer = onOpenDrawer,
                        onToggleQuickCategory = onToggleQuickCategory,
                        onSelectDistance = onSelectDistance,
                        onClearFilters = onClearFilters,
                        onOpenAdminSheet = {
                            if (uiState.isAdmin) {
                                sheetInitialCoords = null
                                showAdminSheet = true
                            }
                        }
                    )
                }

                Surface(
                    modifier = Modifier
                        .weight(0.95f)
                        .fillMaxHeight(),
                    color = MaterialTheme.colorScheme.surface,
                    tonalElevation = 2.dp
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .windowInsetsPadding(WindowInsets.statusBars)
                    ) {
                        LazyColumn(
                            modifier = Modifier.weight(1f),
                            contentPadding = PaddingValues(16.dp),
                            verticalArrangement = Arrangement.spacedBy(12.dp)
                        ) {
                            item {
                                Text(
                                    text = uiState.selectedCategory?.displayName ?: "Todos los Servicios Cercanos",
                                    style = MaterialTheme.typography.titleLarge
                                )
                                Text(
                                    text = "${uiState.mapTechnicians.size} unidades disponibles • ${uiState.selectedDistance.label}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            if (uiState.mapTechnicians.isEmpty()) {
                                item {
                                    EmptyRadiusStateCard(
                                        selectedDistance = uiState.selectedDistance,
                                        hasCategoryFilter = uiState.selectedCategory != null,
                                        onExpandDistance = onExpandDistance,
                                        onResetToAll = {
                                            if (uiState.selectedDistance != DistanceRadiusOption.ALL) {
                                                onResetDistanceToAll()
                                            } else {
                                                onClearFilters()
                                            }
                                        }
                                    )
                                }
                            } else {
                                items(uiState.mapTechnicians, key = { it.id }) { tech ->
                                    TechnicianDetailCard(
                                        technician = tech,
                                        driverLocation = uiState.location,
                                        isSelected = uiState.selectedTechnician?.id == tech.id,
                                        showCloseButton = uiState.selectedTechnician?.id == tech.id,
                                        onSelect = { onSelectTechnician(tech) },
                                        onClose = { onSelectTechnician(null) },
                                        onToggleFavorite = { onToggleFavorite(tech) },
                                        onContactStarted = { onContactStarted(tech) },
                                        onOpenCoupons = { onOpenCouponsForTech(tech) },
                                        onOpenRating = { onOpenRating(tech) }
                                    )
                                }
                            }
                        }
                        MapBottomCarouselSlot(
                            banners = uiState.mapBottomBanners,
                            activeCouponsCount = uiState.activeCoupons.size,
                            onOpenBannerUrl = { banner -> openAdBannerWebUrl(context, banner) },
                            onOpenCouponsFallback = onOpenAllCoupons,
                            modifier = Modifier.padding(12.dp)
                        )
                    }
                }
            }
        } else {
            Box(modifier = Modifier.fillMaxSize()) {
                LiveRadarMap(
                    location = uiState.location,
                    technicians = uiState.mapTechnicians,
                    selectedTechnician = uiState.selectedTechnician,
                    selectedCategory = uiState.selectedCategory,
                    isAdmin = uiState.isAdmin,
                    onSelectTechnician = { tech -> onSelectTechnician(tech) },
                    onClearSelection = { onSelectTechnician(null) },
                    onRequestLocation = requestLocation,
                    onMapLongClick = { latLng ->
                        if (uiState.isAdmin) {
                            sheetInitialCoords = latLng.latitude to latLng.longitude
                            showAdminSheet = true
                        }
                    }
                )

                TopMapControlsOverlay(
                    uiState = uiState,
                    onOpenDrawer = onOpenDrawer,
                    onToggleQuickCategory = onToggleQuickCategory,
                    onSelectDistance = onSelectDistance,
                    onClearFilters = onClearFilters,
                    onOpenAdminSheet = {
                        if (uiState.isAdmin) {
                            sheetInitialCoords = null
                            showAdminSheet = true
                        }
                    },
                    modifier = Modifier.align(Alignment.TopCenter)
                )

                if (uiState.mapTechnicians.isEmpty() && uiState.selectedTechnician == null) {
                    EmptyRadiusStateCard(
                        selectedDistance = uiState.selectedDistance,
                        hasCategoryFilter = uiState.selectedCategory != null,
                        onExpandDistance = onExpandDistance,
                        onResetToAll = {
                            if (uiState.selectedDistance != DistanceRadiusOption.ALL) {
                                onResetDistanceToAll()
                            } else {
                                onClearFilters()
                            }
                        },
                        modifier = Modifier
                            .align(Alignment.Center)
                            .padding(horizontal = 24.dp)
                            .widthIn(max = 420.dp)
                    )
                }

                // Bottom Slot: Auto-rotating Ad Carousel at rest (66dp fixed height), smoothly swapped for Provider Card on pin tap
                Box(
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .widthIn(max = 600.dp)
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 10.dp)
                ) {
                    AnimatedContent(
                        targetState = uiState.selectedTechnician,
                        transitionSpec = {
                            (fadeIn(tween(220)) + slideInVertically(tween(240)) { it / 4 })
                                .togetherWith(fadeOut(tween(180)) + slideOutVertically(tween(180)) { it / 4 })
                        },
                        label = "bottom_banner_or_provider_card"
                    ) { selectedTech ->
                        if (selectedTech == null) {
                            MapBottomCarouselSlot(
                                banners = uiState.mapBottomBanners,
                                activeCouponsCount = uiState.activeCoupons.size,
                                onOpenBannerUrl = { banner -> openAdBannerWebUrl(context, banner) },
                                onOpenCouponsFallback = onOpenAllCoupons
                            )
                        } else {
                            TechnicianDetailCard(
                                technician = selectedTech,
                                driverLocation = uiState.location,
                                isSelected = true,
                                showCloseButton = true,
                                onSelect = {},
                                onClose = { onSelectTechnician(null) },
                                onToggleFavorite = { onToggleFavorite(selectedTech) },
                                onContactStarted = { onContactStarted(selectedTech) },
                                onOpenCoupons = { onOpenCouponsForTech(selectedTech) },
                                onOpenRating = { onOpenRating(selectedTech) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showUsageConfirmPrompt && uiState.pendingUsageConfirmTech != null) {
        val tech = uiState.pendingUsageConfirmTech
        AlertDialog(
            onDismissRequest = {
                showUsageConfirmPrompt = false
                onDismissServiceUsed()
            },
            title = {
                Text(
                    text = "¿Recibiste el servicio?",
                    style = MaterialTheme.typography.titleLarge
                )
            },
            text = {
                Text(
                    text = "Confirma si utilizaste el servicio de ${tech.workshopName} para habilitar la calificación con estrellas.",
                    style = MaterialTheme.typography.bodyMedium
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        showUsageConfirmPrompt = false
                        onConfirmServiceUsed()
                    },
                    modifier = Modifier.testTag("confirm_used_service_yes")
                ) {
                    Text("Sí, recibí el servicio")
                }
            },
            dismissButton = {
                TextButton(
                    onClick = {
                        showUsageConfirmPrompt = false
                        onDismissServiceUsed()
                    },
                    modifier = Modifier.testTag("confirm_used_service_no")
                ) {
                    Text("Aún no / Solo consulté")
                }
            }
        )
    }

    if (showAdminSheet && uiState.isAdmin) {
        AdminServicesBottomSheet(
            uiState = uiState,
            initialCoordinates = sheetInitialCoords,
            onDismiss = {
                showAdminSheet = false
                sheetInitialCoords = null
            },
            onSaveService = onSaveService,
            onToggleAvailability = onToggleAvailability,
            onToggleStar = onToggleStar,
            onDeleteService = onDeleteService,
            onSeedStarterCatalog = onSeedStarterCatalog,
            onSaveCoupon = onSaveCoupon,
            onToggleCouponActive = onToggleCouponActive,
            onDeleteCoupon = onDeleteCoupon,
            onSaveAccount = onSaveAccount,
            onToggleAccountActive = onToggleAccountActive,
            onDeleteAccount = onDeleteAccount,
            onSaveAdBanner = onSaveAdBanner,
            onToggleAdBannerActive = onToggleAdBannerActive,
            onSetFeaturedAdBanner = onSetFeaturedAdBanner,
            onUpdateAdBannerOrder = onUpdateAdBannerOrder,
            onDeleteAdBanner = onDeleteAdBanner,
            onShowFeedback = onShowFeedback
        )
    }
}

@Composable
private fun TopMapControlsOverlay(
    uiState: SosMainUiState,
    onOpenDrawer: () -> Unit,
    onToggleQuickCategory: (ServiceCategory) -> Unit,
    onSelectDistance: (DistanceRadiusOption) -> Unit,
    onClearFilters: () -> Unit,
    onOpenAdminSheet: () -> Unit,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .fillMaxWidth()
            .windowInsetsPadding(WindowInsets.statusBars)
            .padding(top = 8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        // Header Row: 3-line Menu Button + Auto S.O.S Brand Pill + Role-gated Admin Pill
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp),
            horizontalArrangement = Arrangement.SpaceBetween,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.weight(1f)
            ) {
                Surface(
                    onClick = onOpenDrawer,
                    shape = CircleShape,
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.55f)),
                    modifier = Modifier
                        .size(48.dp)
                        .minimumInteractiveComponentSize()
                        .testTag("open_catalog_drawer_button")
                ) {
                    Box(contentAlignment = Alignment.Center) {
                        Icon(
                            imageVector = Icons.Rounded.Menu,
                            contentDescription = "Abrir menú de categorías y opciones",
                            tint = StarGoldTertiary
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    tonalElevation = 4.dp,
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(9.dp)
                                .clip(CircleShape)
                                .background(StarGoldTertiary)
                        )
                        Column {
                            Text(
                                text = "Auto S.O.S",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold
                            )
                            Text(
                                text = "${uiState.mapTechnicians.size} servicios disponibles",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }

            if (uiState.isAdmin) {
                Surface(
                    onClick = onOpenAdminSheet,
                    shape = RoundedCornerShape(999.dp),
                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    shadowElevation = 4.dp,
                    border = BorderStroke(1.dp, StarGoldTertiary.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("open_admin_sheet_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Tune,
                            contentDescription = "Administrar servicios",
                            tint = StarGoldTertiary,
                            modifier = Modifier.size(16.dp)
                        )
                        Text(
                            text = "Admin",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = StarGoldTertiary
                        )
                    }
                }
            }
        }

        // Top 3 Main Emergency Chips (compact horizontal pills so "Vulcanizadora" never truncates)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(ServiceCategory.primaryEmergencyChips, key = { it.name }) { category ->
                val selected = uiState.selectedCategory == category
                Surface(
                    onClick = { onToggleQuickCategory(category) },
                    shape = RoundedCornerShape(14.dp),
                    color = if (selected) category.accentColor else MaterialTheme.colorScheme.surface.copy(alpha = 0.94f),
                    shadowElevation = 3.dp,
                    border = BorderStroke(
                        1.dp,
                        if (selected) Color.White.copy(alpha = 0.5f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)
                    ),
                    modifier = Modifier
                        .minimumInteractiveComponentSize()
                        .testTag("filter_category_${category.name.lowercase()}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(5.dp)
                    ) {
                        Icon(
                            imageVector = category.icon(),
                            contentDescription = null,
                            tint = if (selected) Color.White else category.accentColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Text(
                            text = category.shortName,
                            fontSize = 12.sp,
                            fontWeight = FontWeight.SemiBold,
                            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            softWrap = false
                        )
                    }
                }
            }
        }

        // Distance Radius Filter Row ("5 km", "10 km", "25 km", "Todos" active by default)
        LazyRow(
            modifier = Modifier.fillMaxWidth(),
            contentPadding = PaddingValues(horizontal = 12.dp),
            horizontalArrangement = Arrangement.spacedBy(6.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            items(DistanceRadiusOption.entries, key = { it.name }) { option ->
                val selected = uiState.selectedDistance == option
                Surface(
                    onClick = { onSelectDistance(option) },
                    shape = RoundedCornerShape(999.dp),
                    color = if (selected) {
                        RoyalPurplePrimary
                    } else {
                        MaterialTheme.colorScheme.surface.copy(alpha = 0.92f)
                    },
                    shadowElevation = 2.dp,
                    border = BorderStroke(
                        1.dp,
                        if (selected) StarGoldTertiary.copy(alpha = 0.85f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
                    ),
                    modifier = Modifier.testTag("filter_distance_${option.name.lowercase()}")
                ) {
                    Text(
                        text = option.label,
                        fontSize = 11.sp,
                        fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                        color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        softWrap = false,
                        modifier = Modifier.padding(horizontal = 11.dp, vertical = 5.dp)
                    )
                }
            }

            if (uiState.hasActiveMapFilter) {
                item(key = "clear_filter") {
                    Surface(
                        onClick = onClearFilters,
                        shape = RoundedCornerShape(999.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.96f),
                        border = BorderStroke(1.dp, StarGoldTertiary.copy(alpha = 0.65f)),
                        shadowElevation = 3.dp,
                        modifier = Modifier.testTag("clear_map_filter_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.FilterListOff,
                                contentDescription = null,
                                tint = StarGoldTertiary,
                                modifier = Modifier.size(14.dp)
                            )
                            Text(
                                text = "Limpiar filtro",
                                fontSize = 11.sp,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer,
                                maxLines = 1,
                                softWrap = false
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyRadiusStateCard(
    selectedDistance: DistanceRadiusOption,
    hasCategoryFilter: Boolean,
    onExpandDistance: () -> Unit,
    onResetToAll: () -> Unit,
    modifier: Modifier = Modifier
) {
    Card(
        shape = RoundedCornerShape(20.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.96f)
        ),
        border = BorderStroke(1.dp, StarGoldTertiary.copy(alpha = 0.65f)),
        elevation = CardDefaults.cardElevation(defaultElevation = 8.dp),
        modifier = modifier
            .fillMaxWidth()
            .testTag("empty_radius_state_card")
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = Icons.Rounded.LocationSearching,
                contentDescription = null,
                tint = StarGoldTertiary,
                modifier = Modifier.size(28.dp)
            )
            Text(
                text = if (selectedDistance != DistanceRadiusOption.ALL) {
                    "Sin servicios dentro de ${selectedDistance.label}"
                } else {
                    "Sin servicios disponibles"
                },
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = if (selectedDistance != DistanceRadiusOption.ALL) {
                    "No hay talleres registrados en este radio${if (hasCategoryFilter) " para la categoría elegida" else ""}. Amplía la distancia o visualiza todos."
                } else {
                    "No hay talleres activos con el filtro seleccionado."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (selectedDistance != DistanceRadiusOption.ALL) {
                    OutlinedButton(
                        onClick = onExpandDistance,
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, RoyalPurplePrimary.copy(alpha = 0.7f)),
                        modifier = Modifier
                            .weight(1f)
                            .height(44.dp)
                            .testTag("expand_distance_button")
                    ) {
                        Text(
                            text = "Ampliar distancia",
                            style = MaterialTheme.typography.labelMedium,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Button(
                    onClick = onResetToAll,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(44.dp)
                        .testTag("show_all_services_button")
                ) {
                    Text(
                        text = "Ver todos",
                        style = MaterialTheme.typography.labelMedium,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }
        }
    }
}

@Composable
private fun MapBottomCarouselSlot(
    banners: List<AdBanner>,
    activeCouponsCount: Int,
    onOpenBannerUrl: (AdBanner) -> Unit,
    onOpenCouponsFallback: () -> Unit,
    modifier: Modifier = Modifier
) {
    AdBannerCarousel(
        banners = banners,
        height = 66.dp,
        onOpenBannerUrl = onOpenBannerUrl,
        cornerRadius = 16.dp,
        testTag = "bottom_ad_banner",
        modifier = modifier,
        emptyFallback = {
            Surface(
                onClick = onOpenCouponsFallback,
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.surface.copy(alpha = 0.97f),
                shadowElevation = 6.dp,
                border = BorderStroke(
                    1.dp,
                    Brush.horizontalGradient(
                        colors = listOf(
                            RoyalPurplePrimary.copy(alpha = 0.75f),
                            StarGoldTertiary.copy(alpha = 0.85f)
                        )
                    )
                ),
                modifier = Modifier.fillMaxSize()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .background(
                            Brush.horizontalGradient(
                                colors = listOf(
                                    Color(0xFF1A102B),
                                    Color(0xFF141B24)
                                )
                            )
                        )
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(10.dp),
                        modifier = Modifier.weight(1f)
                    ) {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(StarGoldTertiary.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Campaign,
                                contentDescription = "Promociones Auto S.O.S",
                                tint = StarGoldTertiary,
                                modifier = Modifier.size(20.dp)
                            )
                        }
                        Column(verticalArrangement = Arrangement.spacedBy(2.dp)) {
                            Text(
                                text = "AUTO S.O.S • PROTECCIÓN VIAL 24/7",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = StarGoldTertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Text(
                                text = if (activeCouponsCount > 0) {
                                    "Descubre $activeCouponsCount cupones activos de talleres aliados"
                                } else {
                                    "Espacio publicitario disponible • Toca un pin para ver detalles"
                                },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    )
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun TechnicianDetailCard(
    technician: Technician,
    driverLocation: LocationState,
    isSelected: Boolean,
    showCloseButton: Boolean,
    onSelect: () -> Unit,
    onClose: () -> Unit,
    onToggleFavorite: () -> Unit,
    onContactStarted: () -> Unit,
    onOpenCoupons: () -> Unit,
    onOpenRating: () -> Unit,
    modifier: Modifier = Modifier
) {
    val accent = technician.category.accentColor
    val context = LocalContext.current

    Card(
        modifier = modifier
            .fillMaxWidth()
            .clickable(onClick = onSelect),
        shape = RoundedCornerShape(22.dp),
        colors = CardDefaults.cardColors(
            containerColor = MaterialTheme.colorScheme.surface.copy(alpha = 0.98f)
        ),
        elevation = CardDefaults.cardElevation(defaultElevation = if (isSelected) 12.dp else 4.dp),
        border = BorderStroke(
            width = if (isSelected) 1.5.dp else 1.dp,
            color = if (isSelected) accent.copy(alpha = 0.85f) else MaterialTheme.colorScheme.outline.copy(alpha = 0.45f)
        )
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(9.dp)
        ) {
            // Top Row: 48x48 Workshop Logo + Title/Rating/Category + Favorite + Close "X"
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WorkshopLogoAvatar(
                        technician = technician,
                        size = 48.dp
                    )

                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = technician.workshopName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            maxLines = 2,
                            overflow = TextOverflow.Ellipsis
                        )

                        FlowRow(
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(4.dp)
                        ) {
                            StarServiceBadge(
                                rating = technician.effectiveRating,
                                reviewCount = technician.effectiveReviewCount,
                                isStarService = technician.isStarService,
                                modifier = Modifier.align(Alignment.CenterVertically)
                            )
                            Surface(
                                modifier = Modifier.align(Alignment.CenterVertically),
                                shape = RoundedCornerShape(999.dp),
                                color = accent.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, accent.copy(alpha = 0.4f))
                            ) {
                                Text(
                                    text = technician.category.shortName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = accent,
                                    fontWeight = FontWeight.SemiBold,
                                    maxLines = 1,
                                    softWrap = false,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(
                        onClick = onToggleFavorite,
                        modifier = Modifier
                            .minimumInteractiveComponentSize()
                            .testTag("favorite_toggle_button_${technician.id}")
                    ) {
                        Icon(
                            imageVector = if (technician.isFavorite) {
                                Icons.Rounded.Favorite
                            } else {
                                Icons.Rounded.FavoriteBorder
                            },
                            contentDescription = if (technician.isFavorite) "Quitar de favoritos" else "Guardar en favoritos",
                            tint = if (technician.isFavorite) StarGoldTertiary else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }

                    if (showCloseButton) {
                        IconButton(
                            onClick = onClose,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .testTag("close_provider_card_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Cerrar ficha del taller"
                            )
                        }
                    }
                }
            }

            // Full-width Status Badges FlowRow ("Disponible ahora" + "A domicilio" never wrap letter-by-letter)
            if (technician.isAvailable || technician.isMobileService) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (technician.isAvailable) {
                        StatusPill(text = "Disponible ahora", color = EmeraldOnline)
                    }
                    if (technician.isMobileService) {
                        StatusPill(text = "A domicilio", color = RoyalPurplePrimary)
                    }
                }
            }

            // Distance, ETA & Clean Full-Width Base Price with Scope
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                FlowRow(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(12.dp),
                    verticalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    TelemetryChip(
                        icon = Icons.Rounded.NearMe,
                        text = GeoUtils.formatDistance(technician.distanceKm),
                        tint = RadarCyanSecondary
                    )
                    TelemetryChip(
                        icon = Icons.Rounded.AccessTime,
                        text = "${technician.etaMinutes} min ETA",
                        tint = EmeraldOnline
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Desde $${technician.baseCalloutPriceMxn} MXN • ${technician.priceIncludesLabel}",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 2,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            // Direct WhatsApp + Call Action Row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = {
                        onContactStarted()
                        val targetWa = technician.whatsappNumber.ifBlank { technician.phoneNumber }
                        openWorkshopWhatsApp(
                            context = context,
                            rawWhatsApp = targetWa,
                            workshopName = technician.workshopName,
                            serviceName = technician.category.displayName,
                            driverLat = driverLocation.latitude,
                            driverLng = driverLocation.longitude
                        )
                    },
                    enabled = technician.whatsappNumber.isNotBlank() || technician.phoneNumber.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = EmeraldOnline,
                        contentColor = Color.White
                    ),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("whatsapp_tech_button_${technician.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Forum,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp", style = MaterialTheme.typography.labelLarge)
                }

                OutlinedButton(
                    onClick = {
                        onContactStarted()
                        val targetPhone = technician.phoneNumber.ifBlank { technician.whatsappNumber }
                        dialWorkshopPhone(context, targetPhone)
                    },
                    enabled = technician.phoneNumber.isNotBlank() || technician.whatsappNumber.isNotBlank(),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, RadarCyanSecondary.copy(alpha = 0.7f)),
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp)
                        .testTag("call_tech_button_${technician.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = null,
                        tint = RadarCyanSecondary,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Llamar", style = MaterialTheme.typography.labelLarge)
                }
            }

            // Active Coupons & Usage-Gated Rating Row
            if (technician.activeCoupons.isNotEmpty() || technician.hasUsedService) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    if (technician.activeCoupons.isNotEmpty()) {
                        OutlinedButton(
                            onClick = onOpenCoupons,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, StarGoldTertiary.copy(alpha = 0.75f)),
                            modifier = Modifier
                                .weight(1f)
                                .height(46.dp)
                                .testTag("provider_coupons_button_${technician.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.LocalOffer,
                                contentDescription = null,
                                tint = StarGoldTertiary,
                                modifier = Modifier.size(17.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Cupones y Promociones (${technician.activeCoupons.size})",
                                style = MaterialTheme.typography.labelMedium,
                                color = StarGoldTertiary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    // Rating is ONLY visible/enabled once hasUsedService == true
                    if (technician.hasUsedService) {
                        OutlinedButton(
                            onClick = onOpenRating,
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, StarGoldTertiary.copy(alpha = 0.7f)),
                            modifier = Modifier
                                .height(46.dp)
                                .testTag("rate_tech_button_${technician.id}")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Star,
                                contentDescription = "Calificar servicio",
                                tint = StarGoldTertiary,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Calificar",
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun StatusPill(
    text: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = color.copy(alpha = 0.16f),
        border = BorderStroke(1.dp, color.copy(alpha = 0.45f))
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = color,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun TelemetryChip(
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    text: String,
    tint: Color
) {
    Row(
        verticalAlignment = Alignment.CenterVertically,
        horizontalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        Icon(
            imageVector = icon,
            contentDescription = null,
            tint = tint,
            modifier = Modifier.size(15.dp)
        )
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold
        )
    }
}
