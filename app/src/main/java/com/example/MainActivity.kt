package com.example

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AdminPanelSettings
import androidx.compose.material.icons.rounded.Favorite
import androidx.compose.material.icons.rounded.Map
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.unit.dp
import androidx.credentials.CredentialManager
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.compose.rememberNavController
import com.example.data.auth.AuthSessionManager
import com.example.data.auth.signOutSession
import com.example.data.local.SosDatabase
import com.example.data.location.LocationTracker
import com.example.data.repository.SosRepository
import com.example.ui.components.CatalogDrawerContent
import com.example.ui.components.RateServiceDialog
import com.example.ui.screens.AdminServicesScreen
import com.example.ui.screens.AuthEntryScreen
import com.example.ui.screens.CouponsPromotionsSheet
import com.example.ui.screens.FavoritesScreen
import com.example.ui.screens.LegalPoliciesScreen
import com.example.ui.screens.MapHomeScreen
import com.example.ui.theme.SosMecanicoTheme
import com.example.viewmodel.SosViewModel
import kotlinx.coroutines.launch

private object SosRoutes {
    const val MAP = "map"
    const val FAVORITES = "favorites"
    const val ADMIN = "admin"
    const val POLICIES = "policies"
}

private data class TopDestination(
    val route: String,
    val label: String,
    val icon: ImageVector,
    val testTag: String
)

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        setContent {
            SosMecanicoTheme {
                SosMecanicoApp()
            }
        }
    }
}

@Composable
fun SosMecanicoApp() {
    val context = LocalContext.current
    val appContext = context.applicationContext
    val scope = rememberCoroutineScope()

    val sessionManager = remember { AuthSessionManager(appContext) }
    val repository = remember {
        val db = SosDatabase.getInstance(appContext)
        val tracker = LocationTracker(appContext)
        SosRepository(
            dao = db.sosDao(),
            locationTracker = tracker
        )
    }

    val viewModel: SosViewModel = viewModel(
        factory = SosViewModel.Factory(repository, sessionManager)
    )
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val feedbackBanner by viewModel.feedbackBanner.collectAsStateWithLifecycle()
    val snackbarHostState = remember { SnackbarHostState() }
    val credentialManager = remember(context) { CredentialManager.create(context) }

    LaunchedEffect(feedbackBanner) {
        val msg = feedbackBanner
        if (msg != null) {
            snackbarHostState.showSnackbar(msg)
            viewModel.clearFeedback()
        }
    }

    var showPoliciesBeforeAuth by rememberSaveable { mutableStateOf(false) }

    if (uiState.authSession == null) {
        if (showPoliciesBeforeAuth) {
            BackHandler { showPoliciesBeforeAuth = false }
            LegalPoliciesScreen(
                onBack = { showPoliciesBeforeAuth = false }
            )
        } else {
            AuthEntryScreen(
                hasAdminAccount = uiState.hasAdminAccount,
                onGoogleSession = viewModel::onSessionEstablished,
                onRegisteredLogin = viewModel::signInWithRegisteredAccount,
                onBootstrapAdmin = viewModel::bootstrapInitialAdminAccount,
                onOpenPolicies = { showPoliciesBeforeAuth = true }
            )
        }
        return
    }

    val navController = rememberNavController()
    val backStackEntry by navController.currentBackStackEntryAsState()
    val currentRoute = backStackEntry?.destination?.route ?: SosRoutes.MAP
    val drawerState = rememberDrawerState(initialValue = DrawerValue.Closed)

    var showAllCouponsSheet by remember { mutableStateOf(false) }
    var couponSheetTechId by remember { mutableStateOf<String?>(null) }

    // Role-separated bottom navigation: Standard user sees ONLY "Mapa Auto S.O.S" and "Favoritos".
    // Admin tab is added strictly when role == ADMIN.
    val topDestinations = remember(uiState.isAdmin) {
        buildList {
            add(
                TopDestination(
                    route = SosRoutes.MAP,
                    label = "Mapa Auto S.O.S",
                    icon = Icons.Rounded.Map,
                    testTag = "nav_tab_map"
                )
            )
            add(
                TopDestination(
                    route = SosRoutes.FAVORITES,
                    label = "Favoritos",
                    icon = Icons.Rounded.Favorite,
                    testTag = "nav_tab_favorites"
                )
            )
            if (uiState.isAdmin) {
                add(
                    TopDestination(
                        route = SosRoutes.ADMIN,
                        label = "Administrar",
                        icon = Icons.Rounded.AdminPanelSettings,
                        testTag = "nav_tab_admin"
                    )
                )
            }
        }
    }

    LaunchedEffect(uiState.isAdmin, currentRoute) {
        if (currentRoute == SosRoutes.ADMIN && !uiState.isAdmin) {
            navController.navigate(SosRoutes.MAP) {
                popUpTo(SosRoutes.MAP) { inclusive = true }
            }
        }
    }

    BackHandler(enabled = drawerState.isOpen) {
        scope.launch { drawerState.close() }
    }

    val showChrome = currentRoute in topDestinations.map { it.route }

    ModalNavigationDrawer(
        drawerState = drawerState,
        gesturesEnabled = drawerState.isOpen,
        drawerContent = {
            CatalogDrawerContent(
                authSession = uiState.authSession,
                selectedCategory = uiState.selectedCategory,
                activeCouponCount = uiState.activeCoupons.size,
                menuBanners = uiState.menuBanners,
                onSelectCategory = { cat ->
                    viewModel.selectCategory(cat)
                    if (currentRoute != SosRoutes.MAP) {
                        navController.navigate(SosRoutes.MAP) {
                            popUpTo(SosRoutes.MAP) { saveState = true }
                            launchSingleTop = true
                            restoreState = true
                        }
                    }
                },
                onOpenCoupons = {
                    couponSheetTechId = null
                    showAllCouponsSheet = true
                },
                onOpenPolicies = {
                    navController.navigate(SosRoutes.POLICIES) {
                        launchSingleTop = true
                    }
                },
                onSignOut = {
                    signOutSession(
                        credentialManager = credentialManager,
                        sessionManager = sessionManager,
                        scope = scope,
                        onSignOutComplete = {
                            viewModel.onSignedOutCompleted()
                        }
                    )
                },
                onClose = {
                    scope.launch { drawerState.close() }
                }
            )
        }
    ) {
        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useRail = maxWidth >= 720.dp

            Scaffold(
                contentWindowInsets = WindowInsets(0, 0, 0, 0),
                snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                bottomBar = {
                    if (showChrome && !useRail) {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 6.dp
                        ) {
                            topDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(dest.route) {
                                            popUpTo(SosRoutes.MAP) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = dest.icon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label) },
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                }
            ) { innerPadding ->
                Row(
                    modifier = Modifier
                        .fillMaxSize()
                        .padding(innerPadding)
                ) {
                    if (showChrome && useRail) {
                        NavigationRail(
                            modifier = Modifier.fillMaxHeight(),
                            containerColor = MaterialTheme.colorScheme.surface
                        ) {
                            topDestinations.forEach { dest ->
                                val selected = currentRoute == dest.route
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = {
                                        navController.navigate(dest.route) {
                                            popUpTo(SosRoutes.MAP) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    },
                                    icon = {
                                        Icon(
                                            imageVector = dest.icon,
                                            contentDescription = dest.label
                                        )
                                    },
                                    label = { Text(dest.label) },
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }

                    Box(
                        modifier = Modifier
                            .weight(1f)
                            .fillMaxSize()
                    ) {
                        NavHost(
                            navController = navController,
                            startDestination = SosRoutes.MAP
                        ) {
                            composable(SosRoutes.MAP) {
                                MapHomeScreen(
                                    uiState = uiState,
                                    onOpenDrawer = {
                                        scope.launch { drawerState.open() }
                                    },
                                    onToggleQuickCategory = viewModel::toggleQuickCategory,
                                    onSelectDistance = viewModel::selectDistance,
                                    onExpandDistance = viewModel::expandDistanceRadius,
                                    onResetDistanceToAll = viewModel::resetDistanceToAll,
                                    onClearFilters = viewModel::clearMapFilters,
                                    onSelectTechnician = { tech ->
                                        viewModel.selectTechnician(tech?.id)
                                    },
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onContactStarted = { tech ->
                                        viewModel.markExternalContactInitiated(tech.id)
                                    },
                                    onConfirmServiceUsed = viewModel::confirmPendingServiceUsed,
                                    onDismissServiceUsed = viewModel::dismissPendingServiceUsed,
                                    onOpenRating = viewModel::openRatingDialog,
                                    onOpenCouponsForTech = { tech ->
                                        couponSheetTechId = tech.id
                                        showAllCouponsSheet = true
                                    },
                                    onOpenAllCoupons = {
                                        couponSheetTechId = null
                                        showAllCouponsSheet = true
                                    },
                                    onSaveService = viewModel::saveServiceAsAdmin,
                                    onToggleAvailability = viewModel::toggleServiceAvailability,
                                    onToggleStar = viewModel::toggleServiceStar,
                                    onDeleteService = viewModel::deleteService,
                                    onSeedStarterCatalog = {
                                        viewModel.seedStarterCatalog(
                                            uiState.location.latitude,
                                            uiState.location.longitude
                                        )
                                    },
                                    onSaveCoupon = viewModel::saveCouponAsAdmin,
                                    onToggleCouponActive = viewModel::toggleCouponActive,
                                    onDeleteCoupon = viewModel::deleteCoupon,
                                    onSaveAccount = viewModel::saveAccountAsAdmin,
                                    onToggleAccountActive = viewModel::toggleAccountActive,
                                    onDeleteAccount = viewModel::deleteAccount,
                                    onSaveAdBanner = viewModel::saveAdBannerAsAdmin,
                                    onToggleAdBannerActive = viewModel::toggleAdBannerActive,
                                    onSetFeaturedAdBanner = viewModel::setFeaturedAdBanner,
                                    onUpdateAdBannerOrder = viewModel::updateAdBannerOrder,
                                    onDeleteAdBanner = viewModel::deleteAdBanner,
                                    onShowFeedback = viewModel::showFeedback,
                                    onLocationPermissionUpdated = viewModel::onLocationPermissionResult
                                )
                            }

                            composable(SosRoutes.FAVORITES) {
                                FavoritesScreen(
                                    uiState = uiState,
                                    onToggleFavorite = viewModel::toggleFavorite,
                                    onContactStarted = { tech ->
                                        viewModel.markExternalContactInitiated(tech.id)
                                    },
                                    onOpenCouponsForTech = { tech ->
                                        couponSheetTechId = tech.id
                                        showAllCouponsSheet = true
                                    },
                                    onOpenRating = viewModel::openRatingDialog,
                                    onSelectOnMap = { tech ->
                                        viewModel.selectCategory(null)
                                        viewModel.selectTechnician(tech.id)
                                        navController.navigate(SosRoutes.MAP) {
                                            popUpTo(SosRoutes.MAP) { saveState = true }
                                            launchSingleTop = true
                                            restoreState = true
                                        }
                                    }
                                )
                            }

                            composable(SosRoutes.ADMIN) {
                                AdminServicesScreen(
                                    uiState = uiState,
                                    onSaveService = viewModel::saveServiceAsAdmin,
                                    onToggleAvailability = viewModel::toggleServiceAvailability,
                                    onToggleStar = viewModel::toggleServiceStar,
                                    onDeleteService = viewModel::deleteService,
                                    onSeedStarterCatalog = {
                                        viewModel.seedStarterCatalog(
                                            uiState.location.latitude,
                                            uiState.location.longitude
                                        )
                                    },
                                    onSaveCoupon = viewModel::saveCouponAsAdmin,
                                    onToggleCouponActive = viewModel::toggleCouponActive,
                                    onDeleteCoupon = viewModel::deleteCoupon,
                                    onSaveAccount = viewModel::saveAccountAsAdmin,
                                    onToggleAccountActive = viewModel::toggleAccountActive,
                                    onDeleteAccount = viewModel::deleteAccount,
                                    onSaveAdBanner = viewModel::saveAdBannerAsAdmin,
                                    onToggleAdBannerActive = viewModel::toggleAdBannerActive,
                                    onSetFeaturedAdBanner = viewModel::setFeaturedAdBanner,
                                    onUpdateAdBannerOrder = viewModel::updateAdBannerOrder,
                                    onDeleteAdBanner = viewModel::deleteAdBanner,
                                    onShowFeedback = viewModel::showFeedback
                                )
                            }

                            composable(SosRoutes.POLICIES) {
                                BackHandler { navController.popBackStack() }
                                LegalPoliciesScreen(
                                    onBack = { navController.popBackStack() }
                                )
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAllCouponsSheet) {
        val techId = couponSheetTechId
        val targetTech = techId?.let { id -> uiState.allTechnicians.firstOrNull { it.id == id } }
        val displayedCoupons = if (techId != null) {
            uiState.activeCoupons.filter { it.serviceId == techId }
        } else {
            uiState.activeCoupons
        }
        val techMap = remember(uiState.allTechnicians) {
            uiState.allTechnicians.associateBy { it.id }
        }
        CouponsPromotionsSheet(
            title = if (targetTech != null) {
                "Cupones • ${targetTech.workshopName}"
            } else {
                "Cupones y Promociones"
            },
            coupons = displayedCoupons,
            techniciansById = techMap,
            adBanners = uiState.couponsBanners,
            driverLocation = uiState.location,
            onCopySuccess = viewModel::showFeedback,
            onExternalContactInitiated = viewModel::markExternalContactInitiated,
            onDismiss = {
                showAllCouponsSheet = false
                couponSheetTechId = null
            }
        )
    }

    uiState.ratingTargetTech?.let { tech ->
        RateServiceDialog(
            technician = tech,
            onDismiss = viewModel::closeRatingDialog,
            onSubmit = { stars, tags, comment, price ->
                viewModel.submitStarReview(tech, stars, tags, comment, price)
            }
        )
    }
}
