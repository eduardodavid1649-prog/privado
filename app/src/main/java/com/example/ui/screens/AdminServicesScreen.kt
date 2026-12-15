package com.example.ui.screens

import android.content.Intent
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.PickVisualMediaRequest
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.Call
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ContentPaste
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.Image
import androidx.compose.material.icons.rounded.LocalOffer
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.MyLocation
import androidx.compose.material.icons.rounded.PersonAdd
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.Visibility
import androidx.compose.material.icons.rounded.VisibilityOff
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.ScrollableTabRow
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.Tab
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.LocalClipboardManager
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.input.VisualTransformation
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import coil.compose.AsyncImage
import com.example.data.local.RegisteredAccountEntity
import com.example.data.repository.AdminAccountDraft
import com.example.data.repository.AdminAdBannerDraft
import com.example.data.repository.AdminCouponDraft
import com.example.data.repository.AdminServiceDraft
import com.example.model.AdBanner
import com.example.model.Coupon
import com.example.model.GeoUtils
import com.example.model.LocationState
import com.example.model.ServiceCategory
import com.example.model.ServiceSection
import com.example.model.Technician
import com.example.model.UserRole
import com.example.ui.components.StarServiceBadge
import com.example.ui.components.WorkshopLogoAvatar
import com.example.ui.components.icon
import com.example.ui.theme.EmeraldOnline
import com.example.ui.theme.RadarCyanSecondary
import com.example.ui.theme.RoyalPurplePrimary
import com.example.ui.theme.StarGoldTertiary
import com.example.ui.theme.WorkshopLogoNeutralBg
import com.example.viewmodel.SosMainUiState
import com.google.android.gms.maps.CameraUpdateFactory
import com.google.android.gms.maps.model.CameraPosition
import com.google.android.gms.maps.model.LatLng
import com.google.maps.android.compose.GoogleMap
import com.google.maps.android.compose.MapUiSettings
import com.google.maps.android.compose.MarkerComposable
import com.google.maps.android.compose.rememberCameraPositionState
import com.google.maps.android.compose.rememberUpdatedMarkerState
import java.util.Locale

private val COORD_PAIR_REGEX = Regex("""(-?\d{1,3}(?:\.\d+)?)\s*[,;\s]\s*(-?\d{1,3}(?:\.\d+)?)""")

internal fun parseCoordinatePair(raw: String): Pair<Double, Double>? {
    val match = COORD_PAIR_REGEX.find(raw) ?: return null
    val lat = match.groupValues[1].toDoubleOrNull() ?: return null
    val lng = match.groupValues[2].toDoubleOrNull() ?: return null
    return if (lat in -90.0..90.0 && lng in -180.0..180.0) lat to lng else null
}

internal fun isValidLatitude(value: Double?): Boolean = value != null && value in -90.0..90.0
internal fun isValidLongitude(value: Double?): Boolean = value != null && value in -180.0..180.0

@Composable
fun AdminServicesScreen(
    uiState: SosMainUiState,
    onSaveService: (AdminServiceDraft, () -> Unit) -> Unit,
    onToggleAvailability: (String, Boolean) -> Unit,
    onToggleStar: (String, Boolean) -> Unit,
    onDeleteService: (String) -> Unit,
    onSeedStarterCatalog: () -> Unit,
    onSaveCoupon: (AdminCouponDraft, () -> Unit) -> Unit,
    onToggleCouponActive: (String, Boolean) -> Unit,
    onDeleteCoupon: (String) -> Unit,
    onSaveAccount: (AdminAccountDraft, () -> Unit) -> Unit,
    onToggleAccountActive: (String, Boolean) -> Unit,
    onDeleteAccount: (String) -> Unit,
    onSaveAdBanner: (AdminAdBannerDraft, () -> Unit) -> Unit = { _, _ -> },
    onToggleAdBannerActive: (String, Boolean) -> Unit = { _, _ -> },
    onSetFeaturedAdBanner: (String, Boolean) -> Unit = { _, _ -> },
    onUpdateAdBannerOrder: (String, Int) -> Unit = { _, _ -> },
    onDeleteAdBanner: (String) -> Unit = {},
    onShowFeedback: (String) -> Unit,
    modifier: Modifier = Modifier
) {
    if (!uiState.isAdmin) {
        RestrictedAdminPlaceholder(modifier = modifier)
        return
    }

    Column(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .windowInsetsPadding(WindowInsets.statusBars),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        AdminServicesContent(
            uiState = uiState,
            initialCoordinates = null,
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
            onShowFeedback = onShowFeedback,
            onCloseSheet = null,
            modifier = Modifier
                .fillMaxSize()
                .widthIn(max = 760.dp)
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AdminServicesBottomSheet(
    uiState: SosMainUiState,
    initialCoordinates: Pair<Double, Double>?,
    onDismiss: () -> Unit,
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
    onShowFeedback: (String) -> Unit = {}
) {
    if (!uiState.isAdmin) return

    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.background
    ) {
        AdminServicesContent(
            uiState = uiState,
            initialCoordinates = initialCoordinates,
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
            onShowFeedback = onShowFeedback,
            onCloseSheet = onDismiss,
            modifier = Modifier
                .fillMaxWidth()
                .fillMaxHeight(0.90f)
        )
    }
}

@Composable
private fun RestrictedAdminPlaceholder(modifier: Modifier = Modifier) {
    Box(
        modifier = modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .padding(24.dp),
        contentAlignment = Alignment.Center
    ) {
        Surface(
            shape = RoundedCornerShape(20.dp),
            color = MaterialTheme.colorScheme.surface,
            border = BorderStroke(1.dp, MaterialTheme.colorScheme.error.copy(alpha = 0.55f))
        ) {
            Column(
                modifier = Modifier.padding(24.dp),
                horizontalAlignment = Alignment.CenterHorizontally,
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Icon(
                    imageVector = Icons.Rounded.Lock,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.error,
                    modifier = Modifier.size(36.dp)
                )
                Text(
                    text = "Acceso restringido",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Esta sección es exclusiva para cuentas con rol de administrador.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}

@Composable
private fun AdminServicesContent(
    uiState: SosMainUiState,
    initialCoordinates: Pair<Double, Double>?,
    onSaveService: (AdminServiceDraft, () -> Unit) -> Unit,
    onToggleAvailability: (String, Boolean) -> Unit,
    onToggleStar: (String, Boolean) -> Unit,
    onDeleteService: (String) -> Unit,
    onSeedStarterCatalog: () -> Unit,
    onSaveCoupon: (AdminCouponDraft, () -> Unit) -> Unit,
    onToggleCouponActive: (String, Boolean) -> Unit,
    onDeleteCoupon: (String) -> Unit,
    onSaveAccount: (AdminAccountDraft, () -> Unit) -> Unit,
    onToggleAccountActive: (String, Boolean) -> Unit,
    onDeleteAccount: (String) -> Unit,
    onSaveAdBanner: (AdminAdBannerDraft, () -> Unit) -> Unit,
    onToggleAdBannerActive: (String, Boolean) -> Unit,
    onSetFeaturedAdBanner: (String, Boolean) -> Unit,
    onUpdateAdBannerOrder: (String, Int) -> Unit,
    onDeleteAdBanner: (String) -> Unit,
    onShowFeedback: (String) -> Unit,
    onCloseSheet: (() -> Unit)?,
    modifier: Modifier = Modifier
) {
    var selectedTab by remember { mutableIntStateOf(0) }

    var editingTech by remember { mutableStateOf<Technician?>(null) }
    var showServiceEditor by remember(initialCoordinates) { mutableStateOf(initialCoordinates != null) }

    var editingCoupon by remember { mutableStateOf<Coupon?>(null) }
    var preselectedCouponTech by remember { mutableStateOf<Technician?>(null) }
    var showCouponEditor by remember { mutableStateOf(false) }

    var editingAccount by remember { mutableStateOf<RegisteredAccountEntity?>(null) }
    var showAccountEditor by remember { mutableStateOf(false) }

    var editingBanner by remember { mutableStateOf<AdBanner?>(null) }
    var showBannerEditor by remember { mutableStateOf(false) }

    var selectedCategoryFilter by remember { mutableStateOf<ServiceCategory?>(null) }
    var searchQuery by remember { mutableStateOf("") }

    val filteredServices = remember(uiState.allTechnicians, selectedCategoryFilter, searchQuery) {
        val query = searchQuery.trim().lowercase()
        uiState.allTechnicians.filter { tech ->
            val matchesCategory = selectedCategoryFilter == null || tech.category == selectedCategoryFilter
            val matchesQuery = query.isEmpty() ||
                tech.name.lowercase().contains(query) ||
                tech.workshopName.lowercase().contains(query) ||
                tech.category.displayName.lowercase().contains(query)
            matchesCategory && matchesQuery
        }
    }

    val activeServicesCount = uiState.allTechnicians.count { it.isAvailable }
    val activeCouponsCount = uiState.allCoupons.count { it.isActive }

    Column(modifier = modifier) {
        // Header Card & Tab Selector
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Card(
                shape = RoundedCornerShape(20.dp),
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.5f))
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(8.dp),
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AdminPanelSettings,
                                contentDescription = "Panel de Administración",
                                tint = StarGoldTertiary,
                                modifier = Modifier.size(26.dp)
                            )
                            Column {
                                Text(
                                    text = "Panel de Administrador",
                                    style = MaterialTheme.typography.titleLarge,
                                    fontWeight = FontWeight.Bold
                                )
                                Text(
                                    text = "Servicios, coordenadas GPS, cupones y cuentas",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                        }

                        if (onCloseSheet != null) {
                            IconButton(
                                onClick = onCloseSheet,
                                modifier = Modifier
                                    .minimumInteractiveComponentSize()
                                    .testTag("close_admin_sheet_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Close,
                                    contentDescription = "Cerrar panel"
                                )
                            }
                        }
                    }

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        StatBadge(
                            label = "En mapa",
                            value = "$activeServicesCount/${uiState.allTechnicians.size}",
                            accent = EmeraldOnline,
                            modifier = Modifier.weight(1f)
                        )
                        StatBadge(
                            label = "Cupones",
                            value = activeCouponsCount.toString(),
                            accent = StarGoldTertiary,
                            modifier = Modifier.weight(1f)
                        )
                        StatBadge(
                            label = "Banners",
                            value = uiState.activeAdBanners.size.toString(),
                            accent = RoyalPurplePrimary,
                            modifier = Modifier.weight(1f)
                        )
                        StatBadge(
                            label = "Cuentas",
                            value = uiState.registeredAccounts.size.toString(),
                            accent = RadarCyanSecondary,
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }

            ScrollableTabRow(
                selectedTabIndex = selectedTab,
                edgePadding = 8.dp,
                containerColor = MaterialTheme.colorScheme.surface,
                contentColor = StarGoldTertiary,
                modifier = Modifier.clip(RoundedCornerShape(14.dp))
            ) {
                Tab(
                    selected = selectedTab == 0,
                    onClick = { selectedTab = 0 },
                    text = { Text("Servicios", fontWeight = FontWeight.SemiBold, maxLines = 1) },
                    modifier = Modifier.testTag("admin_tab_services")
                )
                Tab(
                    selected = selectedTab == 1,
                    onClick = { selectedTab = 1 },
                    text = { Text("Cupones", fontWeight = FontWeight.SemiBold, maxLines = 1) },
                    modifier = Modifier.testTag("admin_tab_coupons")
                )
                Tab(
                    selected = selectedTab == 2,
                    onClick = { selectedTab = 2 },
                    text = { Text("Banners / Publicidad", fontWeight = FontWeight.SemiBold, maxLines = 1) },
                    modifier = Modifier.testTag("admin_tab_banners")
                )
                Tab(
                    selected = selectedTab == 3,
                    onClick = { selectedTab = 3 },
                    text = { Text("Cuentas", fontWeight = FontWeight.SemiBold, maxLines = 1) },
                    modifier = Modifier.testTag("admin_tab_accounts")
                )
            }
        }

        when (selectedTab) {
            0 -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            Button(
                                onClick = {
                                    editingTech = null
                                    showServiceEditor = true
                                },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .height(48.dp)
                                    .testTag("admin_add_service_button")
                            ) {
                                Icon(Icons.Rounded.Add, contentDescription = null)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text("Nuevo Servicio")
                            }

                            if (uiState.allTechnicians.isEmpty()) {
                                OutlinedButton(
                                    onClick = onSeedStarterCatalog,
                                    shape = RoundedCornerShape(14.dp),
                                    modifier = Modifier
                                        .height(48.dp)
                                        .testTag("admin_seed_catalog_button")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.AutoAwesome,
                                        contentDescription = null,
                                        modifier = Modifier.size(18.dp)
                                    )
                                    Spacer(modifier = Modifier.width(6.dp))
                                    Text("Cargar base")
                                }
                            }
                        }
                    }

                    item {
                        OutlinedTextField(
                            value = searchQuery,
                            onValueChange = { searchQuery = it },
                            placeholder = { Text("Buscar taller, técnico o rubro…") },
                            leadingIcon = {
                                Icon(
                                    imageVector = Icons.Rounded.Search,
                                    contentDescription = "Buscar servicio"
                                )
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("admin_search_input")
                        )
                    }

                    item {
                        LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                            item {
                                FilterChip(
                                    selected = selectedCategoryFilter == null,
                                    onClick = { selectedCategoryFilter = null },
                                    label = { Text("Todas (${uiState.allTechnicians.size})") }
                                )
                            }
                            items(ServiceCategory.entries) { cat ->
                                val count = uiState.allTechnicians.count { it.category == cat }
                                if (count > 0 || selectedCategoryFilter == cat) {
                                    FilterChip(
                                        selected = selectedCategoryFilter == cat,
                                        onClick = {
                                            selectedCategoryFilter = if (selectedCategoryFilter == cat) null else cat
                                        },
                                        label = { Text("${cat.shortName} ($count)") },
                                        leadingIcon = {
                                            Icon(
                                                imageVector = cat.icon(),
                                                contentDescription = null,
                                                tint = if (selectedCategoryFilter == cat) Color.White else cat.accentColor,
                                                modifier = Modifier.size(16.dp)
                                            )
                                        },
                                        colors = FilterChipDefaults.filterChipColors(
                                            selectedContainerColor = cat.accentColor,
                                            selectedLabelColor = Color.White
                                        )
                                    )
                                }
                            }
                        }
                    }

                    if (filteredServices.isEmpty()) {
                        item {
                            EmptyAdminCard("No hay servicios que coincidan con el filtro actual.")
                        }
                    } else {
                        items(filteredServices, key = { "adm_${it.id}" }) { tech ->
                            val techCouponsCount = uiState.allCoupons.count { it.serviceId == tech.id }
                            AdminServiceRowCard(
                                technician = tech,
                                couponsCount = techCouponsCount,
                                onEdit = {
                                    editingTech = tech
                                    showServiceEditor = true
                                },
                                onManageCoupons = {
                                    editingCoupon = null
                                    preselectedCouponTech = tech
                                    showCouponEditor = true
                                },
                                onToggleAvailability = { active -> onToggleAvailability(tech.id, active) },
                                onToggleStar = { star -> onToggleStar(tech.id, star) },
                                onDelete = { onDeleteService(tech.id) }
                            )
                        }
                    }
                }
            }

            1 -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Button(
                            onClick = {
                                if (uiState.allTechnicians.isEmpty()) {
                                    onShowFeedback("Primero registra al menos un taller para vincular el cupón.")
                                } else {
                                    editingCoupon = null
                                    preselectedCouponTech = uiState.allTechnicians.firstOrNull()
                                    showCouponEditor = true
                                }
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("admin_add_coupon_button")
                        ) {
                            Icon(Icons.Rounded.LocalOffer, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Nuevo Cupón / Promoción")
                        }
                    }

                    if (uiState.allCoupons.isEmpty()) {
                        item {
                            EmptyAdminCard("No hay cupones registrados todavía. Crea uno vinculado a un taller.")
                        }
                    } else {
                        items(uiState.allCoupons, key = { "adm_cpn_${it.id}" }) { coupon ->
                            AdminCouponRowCard(
                                coupon = coupon,
                                onToggleActive = { active -> onToggleCouponActive(coupon.id, active) },
                                onEdit = {
                                    editingCoupon = coupon
                                    preselectedCouponTech = uiState.allTechnicians.firstOrNull { it.id == coupon.serviceId }
                                    showCouponEditor = true
                                },
                                onDelete = { onDeleteCoupon(coupon.id) }
                            )
                        }
                    }
                }
            }

            2 -> {
                AdminAdBannersTabContent(
                    banners = uiState.allAdBanners,
                    onAddBanner = {
                        editingBanner = null
                        showBannerEditor = true
                    },
                    onEditBanner = { banner ->
                        editingBanner = banner
                        showBannerEditor = true
                    },
                    onToggleActive = onToggleAdBannerActive,
                    onSetFeatured = onSetFeaturedAdBanner,
                    onUpdateOrder = onUpdateAdBannerOrder,
                    onDeleteBanner = onDeleteAdBanner,
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f)
                )
            }

            else -> {
                LazyColumn(
                    modifier = Modifier
                        .fillMaxWidth()
                        .weight(1f),
                    contentPadding = PaddingValues(horizontal = 16.dp, vertical = 6.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    item {
                        Button(
                            onClick = {
                                editingAccount = null
                                showAccountEditor = true
                            },
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(48.dp)
                                .testTag("admin_add_account_button")
                        ) {
                            Icon(Icons.Rounded.PersonAdd, contentDescription = null)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Registrar Cuenta")
                        }
                    }

                    if (uiState.registeredAccounts.isEmpty()) {
                        item {
                            EmptyAdminCard("No hay cuentas registradas en la base local.")
                        }
                    } else {
                        items(uiState.registeredAccounts, key = { "adm_acc_${it.id}" }) { account ->
                            AdminAccountRowCard(
                                account = account,
                                isSelf = uiState.authSession?.userId == account.id,
                                onToggleActive = { active -> onToggleAccountActive(account.id, active) },
                                onEdit = {
                                    editingAccount = account
                                    showAccountEditor = true
                                },
                                onDelete = { onDeleteAccount(account.id) }
                            )
                        }
                    }
                }
            }
        }
    }

    if (showServiceEditor) {
        AdminServiceEditorDialog(
            initialTech = editingTech,
            initialCoordinates = initialCoordinates,
            currentLocation = uiState.location,
            onShowFeedback = onShowFeedback,
            onDismiss = { showServiceEditor = false },
            onSave = { draft ->
                onSaveService(draft) {
                    showServiceEditor = false
                }
            }
        )
    }

    if (showCouponEditor) {
        AdminCouponEditorDialog(
            initialCoupon = editingCoupon,
            preselectedTech = preselectedCouponTech,
            technicians = uiState.allTechnicians,
            onDismiss = { showCouponEditor = false },
            onSave = { draft ->
                onSaveCoupon(draft) {
                    showCouponEditor = false
                }
            }
        )
    }

    if (showAccountEditor) {
        AdminAccountEditorDialog(
            initialAccount = editingAccount,
            onDismiss = { showAccountEditor = false },
            onSave = { draft ->
                onSaveAccount(draft) {
                    showAccountEditor = false
                }
            }
        )
    }

    if (showBannerEditor) {
        AdminAdBannerEditorDialog(
            initialBanner = editingBanner,
            defaultOrder = uiState.allAdBanners.size + 1,
            onDismiss = { showBannerEditor = false },
            onSave = { draft ->
                onSaveAdBanner(draft) {
                    showBannerEditor = false
                }
            }
        )
    }
}

@Composable
private fun EmptyAdminCard(message: String) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
        modifier = Modifier.fillMaxWidth()
    ) {
        Text(
            text = message,
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(16.dp)
        )
    }
}

@Composable
private fun StatBadge(
    label: String,
    value: String,
    accent: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(12.dp),
        color = accent.copy(alpha = 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = 0.35f))
    ) {
        Column(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = accent
            )
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun AdminServiceRowCard(
    technician: Technician,
    couponsCount: Int,
    onEdit: () -> Unit,
    onManageCoupons: () -> Unit,
    onToggleAvailability: (Boolean) -> Unit,
    onToggleStar: (Boolean) -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    modifier = Modifier.weight(1f),
                    horizontalArrangement = Arrangement.spacedBy(10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    WorkshopLogoAvatar(technician = technician, size = 44.dp)
                    Column {
                        Text(
                            text = technician.workshopName,
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = "${technician.name} • ${technician.category.displayName}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                StarServiceBadge(
                    rating = technician.effectiveRating,
                    reviewCount = technician.effectiveReviewCount,
                    isStarService = technician.isStarService
                )
            }

            Text(
                text = "Desde $${technician.baseCalloutPriceMxn} MXN • ${technician.priceIncludesLabel} • ${GeoUtils.formatDistance(technician.distanceKm)}",
                style = MaterialTheme.typography.bodySmall
            )

            Text(
                text = String.format(Locale.US, "GPS: %.5f, %.5f", technician.currentLat, technician.currentLng),
                style = MaterialTheme.typography.labelSmall,
                color = RadarCyanSecondary
            )

            val contactSummary = buildList {
                if (technician.phoneNumber.isNotBlank()) add("Tel: ${technician.phoneNumber}")
                if (technician.whatsappNumber.isNotBlank()) add("WA: ${technician.whatsappNumber}")
            }.joinToString(" • ")

            if (contactSummary.isNotEmpty()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Call,
                        contentDescription = null,
                        tint = EmeraldOnline,
                        modifier = Modifier.size(14.dp)
                    )
                    Text(
                        text = contactSummary,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (technician.isAvailable) "En mapa" else "Pausado",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (technician.isAvailable) EmeraldOnline else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                    Switch(
                        checked = technician.isAvailable,
                        onCheckedChange = onToggleAvailability
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    TextButton(
                        onClick = onManageCoupons,
                        contentPadding = PaddingValues(horizontal = 6.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.LocalOffer,
                            contentDescription = "Agregar cupón",
                            tint = StarGoldTertiary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(3.dp))
                        Text(
                            text = if (couponsCount > 0) "$couponsCount" else "+Cupón",
                            style = MaterialTheme.typography.labelSmall,
                            color = StarGoldTertiary
                        )
                    }
                    IconButton(
                        onClick = { onToggleStar(!technician.isStarService) },
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Star,
                            contentDescription = "Alternar Servicio Estrella",
                            tint = if (technician.isStarService) StarGoldTertiary else MaterialTheme.colorScheme.outline
                        )
                    }
                    IconButton(
                        onClick = onEdit,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = "Editar servicio"
                        )
                    }
                    IconButton(
                        onClick = onDelete,
                        modifier = Modifier.minimumInteractiveComponentSize()
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Delete,
                            contentDescription = "Eliminar servicio",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminCouponRowCard(
    coupon: Coupon,
    onToggleActive: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, StarGoldTertiary.copy(alpha = if (coupon.isActive) 0.55f else 0.25f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = StarGoldTertiary
                ) {
                    Text(
                        text = coupon.discountLabel,
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = Color(0xFF2B1E00),
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
                Text(
                    text = coupon.promoCode,
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = RadarCyanSecondary
                )
            }

            Text(
                text = coupon.title,
                style = MaterialTheme.typography.titleSmall,
                fontWeight = FontWeight.Bold
            )
            Text(
                text = "${coupon.workshopName} • ${coupon.validUntil}",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (coupon.isActive) "Activo" else "Inactivo",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (coupon.isActive) EmeraldOnline else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Switch(
                        checked = coupon.isActive,
                        onCheckedChange = onToggleActive
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEdit, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Editar cupón")
                    }
                    IconButton(onClick = onDelete, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(
                            Icons.Rounded.Delete,
                            contentDescription = "Eliminar cupón",
                            tint = MaterialTheme.colorScheme.error
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminAccountRowCard(
    account: RegisteredAccountEntity,
    isSelf: Boolean,
    onToggleActive: (Boolean) -> Unit,
    onEdit: () -> Unit,
    onDelete: () -> Unit
) {
    val role = UserRole.fromWire(account.role)
    Card(
        shape = RoundedCornerShape(18.dp),
        colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.surface),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.45f))
    ) {
        Column(
            modifier = Modifier.padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = account.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = account.identifier,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = if (role == UserRole.ADMIN) {
                        MaterialTheme.colorScheme.tertiaryContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer
                    }
                ) {
                    Text(
                        text = role.displayLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (role == UserRole.ADMIN) StarGoldTertiary else MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = if (account.isActive) "Activa" else "Suspendida",
                        style = MaterialTheme.typography.labelMedium,
                        color = if (account.isActive) EmeraldOnline else MaterialTheme.colorScheme.error
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Switch(
                        checked = account.isActive,
                        enabled = !isSelf,
                        onCheckedChange = onToggleActive
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconButton(onClick = onEdit, modifier = Modifier.minimumInteractiveComponentSize()) {
                        Icon(Icons.Rounded.Edit, contentDescription = "Editar cuenta")
                    }
                    if (!isSelf) {
                        IconButton(onClick = onDelete, modifier = Modifier.minimumInteractiveComponentSize()) {
                            Icon(
                                Icons.Rounded.Delete,
                                contentDescription = "Eliminar cuenta",
                                tint = MaterialTheme.colorScheme.error
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun AdminServiceEditorDialog(
    initialTech: Technician?,
    initialCoordinates: Pair<Double, Double>?,
    currentLocation: LocationState,
    onShowFeedback: (String) -> Unit,
    onDismiss: () -> Unit,
    onSave: (AdminServiceDraft) -> Unit
) {
    val context = LocalContext.current
    val clipboard = LocalClipboardManager.current

    var name by remember { mutableStateOf(initialTech?.name.orEmpty()) }
    var workshop by remember { mutableStateOf(initialTech?.workshopName.orEmpty()) }
    var category by remember { mutableStateOf(initialTech?.category ?: ServiceCategory.MECANICO) }
    var selectedSection by remember { mutableStateOf(category.section) }
    var starService by remember { mutableStateOf(initialTech?.isStarService ?: true) }
    var available by remember { mutableStateOf(initialTech?.isAvailable ?: true) }
    var isMobileService by remember { mutableStateOf(initialTech?.isMobileService ?: true) }
    var basePrice by remember {
        mutableStateOf((initialTech?.baseCalloutPriceMxn ?: category.baseEmergencyFeeMxn).toString())
    }
    var priceIncludesLabel by remember {
        mutableStateOf(initialTech?.priceIncludesLabel ?: category.defaultIncludesLabel)
    }
    var priceRange by remember { mutableStateOf(initialTech?.priceRangeLabel ?: "$450 - $1,300 MXN") }
    var specialties by remember {
        mutableStateOf(initialTech?.specialties?.joinToString(", ") ?: "Diagnóstico, Atención en sitio")
    }
    var vehicleUnit by remember {
        mutableStateOf(initialTech?.vehicleUnit ?: "Unidad S.O.S Equipada")
    }
    var bio by remember {
        mutableStateOf(initialTech?.bio ?: "Atención automotriz profesional con respaldo y diagnóstico claro.")
    }
    var phoneNumber by remember { mutableStateOf(initialTech?.phoneNumber.orEmpty()) }
    var whatsappNumber by remember { mutableStateOf(initialTech?.whatsappNumber.orEmpty()) }
    var logoUri by remember { mutableStateOf(initialTech?.logoUri.orEmpty()) }

    // Mandatory numeric Latitude & Longitude: empty on brand-new creation so admin explicitly enters/pastes/picks
    var latText by remember {
        mutableStateOf(
            when {
                initialTech != null -> String.format(Locale.US, "%.6f", initialTech.currentLat)
                initialCoordinates != null -> String.format(Locale.US, "%.6f", initialCoordinates.first)
                else -> ""
            }
        )
    }
    var lngText by remember {
        mutableStateOf(
            when {
                initialTech != null -> String.format(Locale.US, "%.6f", initialTech.currentLng)
                initialCoordinates != null -> String.format(Locale.US, "%.6f", initialCoordinates.second)
                else -> ""
            }
        )
    }
    var validationError by remember { mutableStateOf<String?>(null) }

    val parsedLat = latText.trim().replace(',', '.').toDoubleOrNull()
    val parsedLng = lngText.trim().replace(',', '.').toDoubleOrNull()
    val hasValidCoordinates = isValidLatitude(parsedLat) && isValidLongitude(parsedLng)

    val photoPickerLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.PickVisualMedia()
    ) { uri ->
        if (uri != null) {
            try {
                context.contentResolver.takePersistableUriPermission(
                    uri,
                    Intent.FLAG_GRANT_READ_URI_PERMISSION
                )
            } catch (_: SecurityException) {
                // Photo Picker grants temporary read access when persistable permission is unavailable
            }
            logoUri = uri.toString()
        }
    }

    val previewTarget = remember(parsedLat, parsedLng, currentLocation.latitude, currentLocation.longitude) {
        if (isValidLatitude(parsedLat) && isValidLongitude(parsedLng)) {
            LatLng(parsedLat!!, parsedLng!!)
        } else {
            LatLng(currentLocation.latitude, currentLocation.longitude)
        }
    }
    val previewCameraState = rememberCameraPositionState {
        position = CameraPosition.fromLatLngZoom(previewTarget, 15f)
    }

    LaunchedEffect(parsedLat, parsedLng) {
        if (isValidLatitude(parsedLat) && isValidLongitude(parsedLng)) {
            previewCameraState.animate(
                CameraUpdateFactory.newLatLngZoom(LatLng(parsedLat!!, parsedLng!!), 15.5f),
                durationMs = 420
            )
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialTech == null) "Registrar Nuevo Servicio" else "Editar Servicio",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                // Logo Picker + Live 48x48 Preview
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Surface(
                        modifier = Modifier.size(48.dp),
                        shape = RoundedCornerShape(12.dp),
                        color = WorkshopLogoNeutralBg,
                        border = BorderStroke(1.dp, category.accentColor.copy(alpha = 0.6f))
                    ) {
                        if (logoUri.isNotBlank()) {
                            AsyncImage(
                                model = logoUri,
                                contentDescription = "Vista previa del logotipo",
                                contentScale = ContentScale.Crop,
                                modifier = Modifier
                                    .fillMaxSize()
                                    .clip(RoundedCornerShape(12.dp))
                            )
                        } else {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = category.icon(),
                                    contentDescription = null,
                                    tint = category.accentColor,
                                    modifier = Modifier.size(24.dp)
                                )
                            }
                        }
                    }

                    OutlinedButton(
                        onClick = {
                            photoPickerLauncher.launch(
                                PickVisualMediaRequest(ActivityResultContracts.PickVisualMedia.ImageOnly)
                            )
                        },
                        shape = RoundedCornerShape(12.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("admin_pick_logo_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Image,
                            contentDescription = null,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(if (logoUri.isBlank()) "Elegir logo" else "Cambiar logo")
                    }

                    if (logoUri.isNotBlank()) {
                        TextButton(onClick = { logoUri = "" }) {
                            Text("Quitar")
                        }
                    }
                }

                // Section + 19 Categories Selector
                Text(
                    text = "Sección y categoría del servicio",
                    style = MaterialTheme.typography.labelLarge
                )
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ServiceSection.entries) { section ->
                        FilterChip(
                            selected = selectedSection == section,
                            onClick = { selectedSection = section },
                            label = {
                                Text(
                                    text = when (section) {
                                        ServiceSection.EMERGENCIA_RESCATE -> "Emergencia"
                                        ServiceSection.TALLERES_REPARACION -> "Talleres"
                                        ServiceSection.REFACCIONES_ESTETICA_OTROS -> "Refacc. y Otros"
                                    },
                                    maxLines = 1
                                )
                            }
                        )
                    }
                }

                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(ServiceCategory.bySection(selectedSection)) { cat ->
                        FilterChip(
                            selected = category == cat,
                            onClick = {
                                val previousDefaultPrice = category.baseEmergencyFeeMxn.toString()
                                val previousDefaultIncludes = category.defaultIncludesLabel
                                category = cat
                                if (initialTech == null && basePrice == previousDefaultPrice) {
                                    basePrice = cat.baseEmergencyFeeMxn.toString()
                                }
                                if (initialTech == null && priceIncludesLabel == previousDefaultIncludes) {
                                    priceIncludesLabel = cat.defaultIncludesLabel
                                }
                            },
                            label = { Text(cat.displayName, maxLines = 1) },
                            leadingIcon = {
                                Icon(
                                    imageVector = cat.icon(),
                                    contentDescription = null,
                                    tint = if (category == cat) Color.White else cat.accentColor,
                                    modifier = Modifier.size(16.dp)
                                )
                            },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = cat.accentColor,
                                selectedLabelColor = Color.White
                            )
                        )
                    }
                }

                OutlinedTextField(
                    value = workshop,
                    onValueChange = { workshop = it },
                    label = { Text("Nombre del taller o negocio *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_form_workshop")
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text("Nombre del técnico o encargado *") },
                    singleLine = true,
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_form_name")
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = basePrice,
                        onValueChange = { if (it.all(Char::isDigit)) basePrice = it },
                        label = { Text("Precio desde MXN *") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = priceRange,
                        onValueChange = { priceRange = it },
                        label = { Text("Rango tarifas") },
                        singleLine = true,
                        modifier = Modifier.weight(1.2f)
                    )
                }

                OutlinedTextField(
                    value = priceIncludesLabel,
                    onValueChange = { priceIncludesLabel = it },
                    label = { Text("¿Qué incluye el precio base?") },
                    placeholder = { Text("Ej. Revisión básica") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = vehicleUnit,
                    onValueChange = { vehicleUnit = it },
                    label = { Text("Unidad / Sucursal") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = specialties,
                    onValueChange = { specialties = it },
                    label = { Text("Especialidades (separadas por coma)") },
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = bio,
                    onValueChange = { bio = it },
                    label = { Text("Descripción del servicio") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = phoneNumber,
                    onValueChange = { phoneNumber = it },
                    label = { Text("Teléfono de contacto") },
                    placeholder = { Text("Ej. 55 1234 5678") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("admin_form_phone")
                )

                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    OutlinedTextField(
                        value = whatsappNumber,
                        onValueChange = { whatsappNumber = it },
                        label = { Text("Número de WhatsApp") },
                        placeholder = { Text("Ej. 52 55 1234 5678") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("admin_form_whatsapp")
                    )
                    if (phoneNumber.isNotBlank() && whatsappNumber != phoneNumber) {
                        TextButton(
                            onClick = { whatsappNumber = phoneNumber },
                            contentPadding = PaddingValues(horizontal = 6.dp, vertical = 2.dp),
                            modifier = Modifier.testTag("admin_copy_phone_to_whatsapp")
                        ) {
                            Text(
                                text = "Usar mismo número para WhatsApp",
                                style = MaterialTheme.typography.labelMedium
                            )
                        }
                    }
                }

                // Mandatory Numeric Coordinates + Paste + Live Map Pin Preview
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
                    border = BorderStroke(
                        1.dp,
                        if (hasValidCoordinates) EmeraldOnline.copy(alpha = 0.5f) else StarGoldTertiary.copy(alpha = 0.55f)
                    )
                ) {
                    Column(
                        modifier = Modifier.padding(10.dp),
                        verticalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Text(
                            text = "Ubicación exacta obligatoria (Latitud y Longitud)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = StarGoldTertiary
                        )

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedTextField(
                                value = latText,
                                onValueChange = { latText = it },
                                label = { Text("Latitud *") },
                                placeholder = { Text("19.4326") },
                                singleLine = true,
                                isError = latText.isNotBlank() && !isValidLatitude(parsedLat),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_form_lat")
                            )
                            OutlinedTextField(
                                value = lngText,
                                onValueChange = { lngText = it },
                                label = { Text("Longitud *") },
                                placeholder = { Text("-99.1332") },
                                singleLine = true,
                                isError = lngText.isNotBlank() && !isValidLongitude(parsedLng),
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_form_lng")
                            )
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = {
                                    val clipText = clipboard.getText()?.text.orEmpty()
                                    val coords = parseCoordinatePair(clipText)
                                    if (coords != null) {
                                        latText = String.format(Locale.US, "%.6f", coords.first)
                                        lngText = String.format(Locale.US, "%.6f", coords.second)
                                        validationError = null
                                    } else {
                                        validationError = "No se detectaron coordenadas válidas en el portapapeles (ej. 19.4326, -99.1332)."
                                        onShowFeedback("Copia un par latitud, longitud antes de pegar.")
                                    }
                                },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_paste_coords_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ContentPaste,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Pegar coord.", style = MaterialTheme.typography.labelMedium)
                            }

                            OutlinedButton(
                                onClick = {
                                    latText = String.format(Locale.US, "%.6f", currentLocation.latitude)
                                    lngText = String.format(Locale.US, "%.6f", currentLocation.longitude)
                                    validationError = null
                                },
                                shape = RoundedCornerShape(10.dp),
                                contentPadding = PaddingValues(horizontal = 10.dp, vertical = 6.dp),
                                modifier = Modifier
                                    .weight(1f)
                                    .testTag("admin_use_my_location_button")
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.MyLocation,
                                    contentDescription = null,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(5.dp))
                                Text("Mi ubicación", style = MaterialTheme.typography.labelMedium)
                            }
                        }

                        // Live Interactive Map Preview showing exactly where the pin drops
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            border = BorderStroke(1.dp, MaterialTheme.colorScheme.outline.copy(alpha = 0.55f)),
                            modifier = Modifier
                                .fillMaxWidth()
                                .height(176.dp)
                        ) {
                            Box(modifier = Modifier.fillMaxSize()) {
                                GoogleMap(
                                    modifier = Modifier.fillMaxSize(),
                                    cameraPositionState = previewCameraState,
                                    uiSettings = MapUiSettings(
                                        zoomControlsEnabled = true,
                                        myLocationButtonEnabled = false,
                                        mapToolbarEnabled = false
                                    ),
                                    onMapClick = { tapped ->
                                        latText = String.format(Locale.US, "%.6f", tapped.latitude)
                                        lngText = String.format(Locale.US, "%.6f", tapped.longitude)
                                        validationError = null
                                    }
                                ) {
                                    if (hasValidCoordinates) {
                                        val pinPos = LatLng(parsedLat!!, parsedLng!!)
                                        val markerState = rememberUpdatedMarkerState(position = pinPos)
                                        MarkerComposable(
                                            keys = arrayOf<Any>(
                                                parsedLat,
                                                parsedLng,
                                                category.name,
                                                workshop
                                            ),
                                            state = markerState,
                                            title = workshop.ifBlank { "Vista previa" }
                                        ) {
                                            Box(
                                                modifier = Modifier
                                                    .size(34.dp)
                                                    .clip(CircleShape)
                                                    .background(category.accentColor),
                                                contentAlignment = Alignment.Center
                                            ) {
                                                Icon(
                                                    imageVector = category.icon(),
                                                    contentDescription = "Pin de vista previa",
                                                    tint = Color.White,
                                                    modifier = Modifier.size(18.dp)
                                                )
                                            }
                                        }
                                    }
                                }

                                Surface(
                                    shape = RoundedCornerShape(999.dp),
                                    color = MaterialTheme.colorScheme.surface.copy(alpha = 0.90f),
                                    modifier = Modifier
                                        .align(Alignment.TopStart)
                                        .padding(6.dp)
                                ) {
                                    Text(
                                        text = if (hasValidCoordinates) {
                                            "Vista previa • Toca el mapa para mover el pin"
                                        } else {
                                            "Toca el mapa o ingresa latitud y longitud"
                                        },
                                        style = MaterialTheme.typography.labelSmall,
                                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                    )
                                }
                            }
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Servicio a domicilio", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isMobileService, onCheckedChange = { isMobileService = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Servicio Estrella ★", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = starService, onCheckedChange = { starService = it })
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Disponible en mapa", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = available, onCheckedChange = { available = it })
                }

                if (validationError != null) {
                    Text(
                        text = validationError.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val lat = parsedLat
                    val lng = parsedLng
                    val fee = basePrice.toIntOrNull()
                    when {
                        workshop.trim().length < 2 -> validationError = "Ingresa el nombre del taller o negocio."
                        name.trim().length < 2 -> validationError = "Ingresa el nombre del técnico (mín. 2 letras)."
                        fee == null -> validationError = "Costo base inválido."
                        !isValidLatitude(lat) || !isValidLongitude(lng) -> {
                            validationError = "Debes ingresar una Latitud (-90 a 90) y Longitud (-180 a 180) numéricas válidas."
                        }
                        else -> {
                            validationError = null
                            onSave(
                                AdminServiceDraft(
                                    id = initialTech?.id,
                                    name = name,
                                    workshopName = workshop,
                                    category = category,
                                    starService = starService,
                                    available = available,
                                    latitude = lat!!,
                                    longitude = lng!!,
                                    baseCalloutPriceMxn = fee,
                                    priceIncludesLabel = priceIncludesLabel.ifBlank { category.defaultIncludesLabel },
                                    priceRangeLabel = priceRange,
                                    specialties = specialties.split(",").map { it.trim() }.filter { it.isNotEmpty() },
                                    vehicleUnit = vehicleUnit,
                                    isMobileService = isMobileService,
                                    bio = bio,
                                    phoneNumber = phoneNumber.trim(),
                                    whatsappNumber = whatsappNumber.trim(),
                                    logoUri = logoUri.trim()
                                )
                            )
                        }
                    }
                },
                enabled = hasValidCoordinates,
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("admin_save_service_button")
            ) {
                Text(if (initialTech == null) "Guardar Servicio" else "Guardar cambios")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar")
            }
        }
    )
}

@Composable
private fun AdminCouponEditorDialog(
    initialCoupon: Coupon?,
    preselectedTech: Technician?,
    technicians: List<Technician>,
    onDismiss: () -> Unit,
    onSave: (AdminCouponDraft) -> Unit
) {
    var selectedTech by remember {
        mutableStateOf(
            preselectedTech
                ?: technicians.firstOrNull { it.id == initialCoupon?.serviceId }
                ?: technicians.firstOrNull()
        )
    }
    var title by remember { mutableStateOf(initialCoupon?.title.orEmpty()) }
    var discountLabel by remember { mutableStateOf(initialCoupon?.discountLabel ?: "20% OFF") }
    var promoCode by remember { mutableStateOf(initialCoupon?.promoCode ?: "SOS20") }
    var conditions by remember { mutableStateOf(initialCoupon?.conditions ?: "Menciona este código al contactar por WhatsApp o llamada.") }
    var validUntil by remember { mutableStateOf(initialCoupon?.validUntil ?: "Vigente este mes") }
    var isActive by remember { mutableStateOf(initialCoupon?.isActive ?: true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialCoupon == null) "Nuevo Cupón" else "Editar Cupón",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("Taller vinculado", style = MaterialTheme.typography.labelLarge)
                LazyRow(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    items(technicians, key = { it.id }) { tech ->
                        FilterChip(
                            selected = selectedTech?.id == tech.id,
                            onClick = { selectedTech = tech },
                            label = { Text(tech.workshopName, maxLines = 1) }
                        )
                    }
                }

                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("Título de la promoción *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedTextField(
                        value = discountLabel,
                        onValueChange = { discountLabel = it },
                        label = { Text("Descuento *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                    OutlinedTextField(
                        value = promoCode,
                        onValueChange = { promoCode = it.uppercase() },
                        label = { Text("Código *") },
                        singleLine = true,
                        modifier = Modifier.weight(1f)
                    )
                }

                OutlinedTextField(
                    value = conditions,
                    onValueChange = { conditions = it },
                    label = { Text("Condiciones") },
                    minLines = 2,
                    maxLines = 3,
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = validUntil,
                    onValueChange = { validUntil = it },
                    label = { Text("Vigencia") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Cupón activo", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isActive, onCheckedChange = { isActive = it })
                }

                if (errorMsg != null) {
                    Text(
                        text = errorMsg.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val tech = selectedTech
                    when {
                        tech == null -> errorMsg = "Selecciona un taller para el cupón."
                        title.trim().length < 3 -> errorMsg = "Ingresa un título para la promoción."
                        discountLabel.isBlank() || promoCode.isBlank() -> errorMsg = "Completa descuento y código."
                        else -> onSave(
                            AdminCouponDraft(
                                id = initialCoupon?.id,
                                serviceId = tech.id,
                                workshopName = tech.workshopName,
                                title = title.trim(),
                                discountLabel = discountLabel.trim(),
                                conditions = conditions.trim(),
                                validUntil = validUntil.trim(),
                                promoCode = promoCode.trim().uppercase(),
                                isActive = isActive
                            )
                        )
                    }
                },
                modifier = Modifier.testTag("admin_save_coupon_button")
            ) {
                Text("Guardar Cupón")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}

@Composable
private fun AdminAccountEditorDialog(
    initialAccount: RegisteredAccountEntity?,
    onDismiss: () -> Unit,
    onSave: (AdminAccountDraft) -> Unit
) {
    var identifier by remember { mutableStateOf(initialAccount?.identifier.orEmpty()) }
    var displayName by remember { mutableStateOf(initialAccount?.displayName.orEmpty()) }
    var password by remember { mutableStateOf("") }
    var passwordVisible by remember { mutableStateOf(false) }
    var role by remember { mutableStateOf(UserRole.fromWire(initialAccount?.role)) }
    var isActive by remember { mutableStateOf(initialAccount?.isActive ?: true) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                text = if (initialAccount == null) "Nueva Cuenta Registrada" else "Editar Cuenta",
                style = MaterialTheme.typography.titleLarge
            )
        },
        text = {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                OutlinedTextField(
                    value = identifier,
                    onValueChange = { identifier = it },
                    label = { Text("Correo o usuario *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = displayName,
                    onValueChange = { displayName = it },
                    label = { Text("Nombre visible *") },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = password,
                    onValueChange = { password = it },
                    label = {
                        Text(
                            if (initialAccount == null) "Contraseña (mín. 4 caracteres) *"
                            else "Nueva contraseña (opcional)"
                        )
                    },
                    singleLine = true,
                    visualTransformation = if (passwordVisible) VisualTransformation.None else PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Password),
                    trailingIcon = {
                        IconButton(onClick = { passwordVisible = !passwordVisible }) {
                            Icon(
                                imageVector = if (passwordVisible) Icons.Rounded.VisibilityOff else Icons.Rounded.Visibility,
                                contentDescription = "Mostrar contraseña"
                            )
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                Text("Rol de la cuenta", style = MaterialTheme.typography.labelLarge)
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    UserRole.entries.forEach { candidateRole ->
                        FilterChip(
                            selected = role == candidateRole,
                            onClick = { role = candidateRole },
                            label = { Text(candidateRole.displayLabel) },
                            colors = FilterChipDefaults.filterChipColors(
                                selectedContainerColor = if (candidateRole == UserRole.ADMIN) {
                                    StarGoldTertiary
                                } else {
                                    RoyalPurplePrimary
                                },
                                selectedLabelColor = if (candidateRole == UserRole.ADMIN) Color(0xFF2B1E00) else Color.White
                            )
                        )
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text("Cuenta activa", style = MaterialTheme.typography.bodyMedium)
                    Switch(checked = isActive, onCheckedChange = { isActive = it })
                }

                if (errorMsg != null) {
                    Text(
                        text = errorMsg.orEmpty(),
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.error
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        identifier.trim().length < 3 -> errorMsg = "Ingresa un correo o usuario válido."
                        displayName.trim().length < 2 -> errorMsg = "Ingresa el nombre visible."
                        initialAccount == null && password.length < 4 -> {
                            errorMsg = "La contraseña debe tener al menos 4 caracteres."
                        }
                        initialAccount != null && password.isNotEmpty() && password.length < 4 -> {
                            errorMsg = "Si cambias la contraseña, usa al menos 4 caracteres."
                        }
                        else -> onSave(
                            AdminAccountDraft(
                                id = initialAccount?.id,
                                identifier = identifier.trim(),
                                displayName = displayName.trim(),
                                password = password,
                                role = role,
                                isActive = isActive
                            )
                        )
                    }
                },
                modifier = Modifier.testTag("admin_save_account_button")
            ) {
                Text("Guardar Cuenta")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancelar") }
        }
    )
}
