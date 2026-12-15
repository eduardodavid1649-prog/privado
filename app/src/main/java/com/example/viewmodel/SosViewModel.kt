package com.example.viewmodel

import android.util.Log
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.example.data.auth.AuthSessionManager
import com.example.data.local.RegisteredAccountEntity
import com.example.data.local.ServiceReviewEntity
import com.example.data.repository.AdminAccountDraft
import com.example.data.repository.AdminAdBannerDraft
import com.example.data.repository.AdminCouponDraft
import com.example.data.repository.AdminServiceDraft
import com.example.data.repository.SosRepository
import com.example.model.AdBanner
import com.example.model.AuthSession
import com.example.model.BannerPlacement
import com.example.model.Coupon
import com.example.model.DistanceRadiusOption
import com.example.model.LocationState
import com.example.model.ServiceCategory
import com.example.model.Technician
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.catch
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch

sealed interface DataStatus {
    data object Loading : DataStatus
    data object Ready : DataStatus
    data class Error(val message: String) : DataStatus
}

data class SosMainUiState(
    val authSession: AuthSession? = null,
    val hasAdminAccount: Boolean = false,
    val dataStatus: DataStatus = DataStatus.Loading,
    val location: LocationState = LocationState(),
    val selectedCategory: ServiceCategory? = null,
    val onlyStarService: Boolean = false,
    val selectedDistance: DistanceRadiusOption = DistanceRadiusOption.ALL,
    val allTechnicians: List<Technician> = emptyList(),
    val mapTechnicians: List<Technician> = emptyList(),
    val favoriteTechnicians: List<Technician> = emptyList(),
    val starTechnicians: List<Technician> = emptyList(),
    val selectedTechnician: Technician? = null,
    val allCoupons: List<Coupon> = emptyList(),
    val activeCoupons: List<Coupon> = emptyList(),
    val allAdBanners: List<AdBanner> = emptyList(),
    val activeAdBanners: List<AdBanner> = emptyList(),
    val reviews: List<ServiceReviewEntity> = emptyList(),
    val registeredAccounts: List<RegisteredAccountEntity> = emptyList(),
    val ratingTargetTech: Technician? = null,
    val pendingUsageConfirmTech: Technician? = null
) {
    val isAdmin: Boolean
        get() = authSession?.isAdmin == true

    val hasActiveMapFilter: Boolean
        get() = selectedCategory != null || onlyStarService || selectedDistance != DistanceRadiusOption.ALL

    val mapBottomBanners: List<AdBanner>
        get() = activeAdBanners.filter { BannerPlacement.MAP_BOTTOM in it.placements }

    val menuBanners: List<AdBanner>
        get() = activeAdBanners.filter { BannerPlacement.MENU in it.placements }

    val favoritesBanners: List<AdBanner>
        get() = activeAdBanners.filter { BannerPlacement.FAVORITES in it.placements }

    val couponsBanners: List<AdBanner>
        get() = activeAdBanners.filter { BannerPlacement.COUPONS in it.placements }
}

@OptIn(ExperimentalCoroutinesApi::class)
class SosViewModel(
    private val repository: SosRepository,
    private val sessionManager: AuthSessionManager
) : ViewModel() {

    private val _authSession = MutableStateFlow(sessionManager.restoreSession())
    val authSession: StateFlow<AuthSession?> = _authSession.asStateFlow()

    private val selectedCategory = MutableStateFlow<ServiceCategory?>(null)
    private val onlyStarService = MutableStateFlow(false)
    private val selectedDistance = MutableStateFlow(DistanceRadiusOption.ALL)
    private val selectedTechId = MutableStateFlow<String?>(null)
    private val ratingTargetTechId = MutableStateFlow<String?>(null)
    private val pendingUsageTechId = MutableStateFlow<String?>(null)

    private val _feedbackBanner = MutableStateFlow<String?>(null)
    val feedbackBanner: StateFlow<String?> = _feedbackBanner.asStateFlow()

    init {
        viewModelScope.launch {
            repository.ensureStarterCatalogIfEmpty()
        }
    }

    private val techniciansFlow: StateFlow<Pair<DataStatus, List<Technician>>> =
        _authSession
            .flatMapLatest { session ->
                repository.observeTechnicians(session?.userId.orEmpty())
                    .map<List<Technician>, Pair<DataStatus, List<Technician>>> { techs ->
                        DataStatus.Ready to techs
                    }
                    .catch { error ->
                        if (error is CancellationException) throw error
                        Log.w(TAG, "Error observing technicians", error)
                        emit(DataStatus.Error(error.localizedMessage ?: "Error al cargar servicios") to emptyList())
                    }
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = DataStatus.Loading to emptyList()
            )

    private val couponsFlow: StateFlow<List<Coupon>> =
        repository.observeAllCoupons()
            .catch { error ->
                if (error is CancellationException) throw error
                emit(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptyList()
            )

    private val adBannersFlow: StateFlow<List<AdBanner>> =
        repository.observeAllAdBanners()
            .catch { error ->
                if (error is CancellationException) throw error
                emit(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptyList()
            )

    private val reviewsFlow: StateFlow<List<ServiceReviewEntity>> =
        repository.observeAllReviews()
            .catch { error ->
                if (error is CancellationException) throw error
                emit(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptyList()
            )

    private val accountsFlow: StateFlow<List<RegisteredAccountEntity>> =
        repository.observeAllAccounts()
            .catch { error ->
                if (error is CancellationException) throw error
                emit(emptyList())
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = emptyList()
            )

    private val adminCountFlow: StateFlow<Int> =
        repository.observeAdminCount()
            .catch { error ->
                if (error is CancellationException) throw error
                emit(0)
            }
            .stateIn(
                scope = viewModelScope,
                started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
                initialValue = 0
            )

    private data class FilterState(
        val category: ServiceCategory?,
        val onlyStars: Boolean,
        val distance: DistanceRadiusOption,
        val selectedId: String?,
        val ratingTechId: String?,
        val pendingUsageId: String?
    )

    private val filterFlow = combine<Any?, FilterState>(
        selectedCategory,
        onlyStarService,
        selectedDistance,
        selectedTechId,
        ratingTargetTechId,
        pendingUsageTechId
    ) { values ->
        FilterState(
            category = values[0] as ServiceCategory?,
            onlyStars = values[1] as Boolean,
            distance = values[2] as DistanceRadiusOption,
            selectedId = values[3] as String?,
            ratingTechId = values[4] as String?,
            pendingUsageId = values[5] as String?
        )
    }

    private val metaFlow = combine(
        _authSession,
        adminCountFlow,
        couponsFlow,
        adBannersFlow,
        reviewsFlow,
        accountsFlow
    ) { values ->
        @Suppress("UNCHECKED_CAST")
        MetaBundle(
            session = values[0] as AuthSession?,
            hasAdminAccount = (values[1] as Int) > 0,
            coupons = values[2] as List<Coupon>,
            adBanners = values[3] as List<AdBanner>,
            reviews = values[4] as List<ServiceReviewEntity>,
            accounts = values[5] as List<RegisteredAccountEntity>
        )
    }

    private data class MetaBundle(
        val session: AuthSession?,
        val hasAdminAccount: Boolean,
        val coupons: List<Coupon>,
        val adBanners: List<AdBanner>,
        val reviews: List<ServiceReviewEntity>,
        val accounts: List<RegisteredAccountEntity>
    )

    val uiState: StateFlow<SosMainUiState> = combine(
        repository.locationState,
        techniciansFlow,
        filterFlow,
        metaFlow
    ) { location, (dataStatus, techs), filters, meta ->
        val maxKm = filters.distance.maxKm
        val filteredMapTechs = techs
            .filter { tech ->
                tech.isAvailable &&
                    (filters.category == null || tech.category == filters.category) &&
                    (!filters.onlyStars || tech.isStarService) &&
                    (maxKm == null || tech.distanceKm <= maxKm)
            }
            .sortedBy { it.distanceKm }

        val starTechs = techs
            .filter { it.isAvailable && it.isStarService }
            .sortedBy { it.distanceKm }

        val favoriteTechs = techs
            .filter { it.isFavorite }
            .sortedBy { it.distanceKm }

        val resolvedSelectedTech = filters.selectedId?.let { id ->
            filteredMapTechs.firstOrNull { it.id == id }
        }

        val ratingTech = filters.ratingTechId?.let { id -> techs.firstOrNull { it.id == id } }
        val pendingUsageTech = filters.pendingUsageId?.let { id -> techs.firstOrNull { it.id == id } }

        SosMainUiState(
            authSession = meta.session,
            hasAdminAccount = meta.hasAdminAccount,
            dataStatus = dataStatus,
            location = location,
            selectedCategory = filters.category,
            onlyStarService = filters.onlyStars,
            selectedDistance = filters.distance,
            allTechnicians = techs,
            mapTechnicians = filteredMapTechs,
            favoriteTechnicians = favoriteTechs,
            starTechnicians = starTechs,
            selectedTechnician = resolvedSelectedTech,
            allCoupons = meta.coupons,
            activeCoupons = meta.coupons.filter { it.isActive },
            allAdBanners = meta.adBanners,
            activeAdBanners = meta.adBanners.filter { it.isActive && it.imageUris.isNotEmpty() },
            reviews = meta.reviews,
            registeredAccounts = if (meta.session?.isAdmin == true) meta.accounts else emptyList(),
            ratingTargetTech = ratingTech,
            pendingUsageConfirmTech = pendingUsageTech
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(STOP_TIMEOUT_MILLIS),
        initialValue = SosMainUiState(authSession = sessionManager.restoreSession())
    )

    // --- AUTHENTICATION ---

    fun onSessionEstablished(session: AuthSession) {
        sessionManager.persistSession(session)
        _authSession.value = session
        selectedTechId.value = null
    }

    fun signInWithRegisteredAccount(
        identifier: String,
        password: String,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            repository.authenticateRegisteredAccount(identifier, password)
                .onSuccess { session ->
                    onSessionEstablished(session)
                }
                .onFailure { error ->
                    onError(error.localizedMessage ?: "No se pudo iniciar sesión.")
                }
        }
    }

    fun bootstrapInitialAdminAccount(
        identifier: String,
        displayName: String,
        password: String,
        onError: (String) -> Unit
    ) {
        viewModelScope.launch {
            repository.bootstrapInitialAdmin(identifier, displayName, password)
                .onSuccess { session ->
                    onSessionEstablished(session)
                    _feedbackBanner.value = "Cuenta de administrador creada correctamente"
                }
                .onFailure { error ->
                    onError(error.localizedMessage ?: "No se pudo crear la cuenta.")
                }
        }
    }

    fun onSignedOutCompleted() {
        sessionManager.clearPersistedSession()
        _authSession.value = null
        selectedTechId.value = null
        selectedCategory.value = null
        onlyStarService.value = false
        selectedDistance.value = DistanceRadiusOption.ALL
        ratingTargetTechId.value = null
        pendingUsageTechId.value = null
    }

    // --- MAP FILTERS & SELECTION ---

    fun selectCategory(category: ServiceCategory?) {
        selectedCategory.value = category
        selectedTechId.value = null
    }

    fun toggleQuickCategory(category: ServiceCategory) {
        selectedCategory.value = if (selectedCategory.value == category) null else category
        selectedTechId.value = null
    }

    fun toggleOnlyStarService() {
        onlyStarService.value = !onlyStarService.value
        selectedTechId.value = null
    }

    fun selectDistance(option: DistanceRadiusOption) {
        selectedDistance.value = option
        selectedTechId.value = null
    }

    fun expandDistanceRadius() {
        selectedDistance.value = selectedDistance.value.nextWider()
        selectedTechId.value = null
    }

    fun resetDistanceToAll() {
        selectedDistance.value = DistanceRadiusOption.ALL
        selectedTechId.value = null
    }

    fun clearMapFilters() {
        selectedCategory.value = null
        onlyStarService.value = false
        selectedDistance.value = DistanceRadiusOption.ALL
        selectedTechId.value = null
    }

    fun selectTechnician(techId: String?) {
        selectedTechId.value = techId
    }

    fun clearFeedback() {
        _feedbackBanner.value = null
    }

    fun showFeedback(message: String) {
        _feedbackBanner.value = message
    }

    fun onLocationPermissionResult() {
        repository.onLocationPermissionChanged()
    }

    // --- FAVORITES & SERVICE USAGE CONFIRMATION ---

    fun toggleFavorite(technician: Technician) {
        val uid = _authSession.value?.userId ?: return
        viewModelScope.launch {
            repository.toggleFavorite(uid, technician.id, technician.isFavorite)
                .onSuccess {
                    _feedbackBanner.value = if (technician.isFavorite) {
                        "Eliminado de Favoritos"
                    } else {
                        "Guardado en Favoritos"
                    }
                }
                .onFailure {
                    _feedbackBanner.value = it.localizedMessage ?: "No se pudo actualizar Favoritos"
                }
        }
    }

    fun markExternalContactInitiated(technicianId: String) {
        pendingUsageTechId.value = technicianId
    }

    fun confirmPendingServiceUsed() {
        val uid = _authSession.value?.userId ?: return
        val techId = pendingUsageTechId.value ?: return
        pendingUsageTechId.value = null
        viewModelScope.launch {
            repository.confirmServiceUsed(uid, techId)
                .onSuccess {
                    _feedbackBanner.value = "Servicio confirmado. Ya puedes calificar con estrellas."
                }
                .onFailure {
                    _feedbackBanner.value = it.localizedMessage ?: "No se pudo registrar confirmación"
                }
        }
    }

    fun dismissPendingServiceUsed() {
        pendingUsageTechId.value = null
    }

    fun openRatingDialog(technician: Technician) {
        if (!technician.hasUsedService) {
            _feedbackBanner.value = "Solo puedes calificar después de confirmar que utilizaste este servicio."
            return
        }
        ratingTargetTechId.value = technician.id
    }

    fun closeRatingDialog() {
        ratingTargetTechId.value = null
    }

    fun submitStarReview(
        technician: Technician,
        stars: Int,
        tags: List<String>,
        comment: String,
        finalPriceMxn: Int? = null
    ) {
        val uid = _authSession.value?.userId ?: return
        viewModelScope.launch {
            repository.submitStarReview(uid, technician, stars, tags, comment, finalPriceMxn)
                .onSuccess {
                    ratingTargetTechId.value = null
                    _feedbackBanner.value = "Calificación de $stars ★ guardada"
                }
                .onFailure {
                    _feedbackBanner.value = it.localizedMessage ?: "No se pudo guardar la calificación"
                }
        }
    }

    // --- ADMIN ACTIONS (ROLE-GATED) ---

    private fun requireAdminSession(): Boolean {
        if (_authSession.value?.isAdmin != true) {
            _feedbackBanner.value = "Acción permitida únicamente para administradores."
            return false
        }
        return true
    }

    fun saveServiceAsAdmin(draft: AdminServiceDraft, onSuccess: () -> Unit = {}) {
        if (!requireAdminSession()) return
        viewModelScope.launch {
            repository.saveServiceAsAdmin(draft)
                .onSuccess {
                    _feedbackBanner.value = if (draft.id == null) {
                        "Servicio agregado al mapa"
                    } else {
                        "Servicio actualizado correctamente"
                    }
                    onSuccess()
                }
                .onFailure {
                    _feedbackBanner.value = it.localizedMessage ?: "Error al guardar el servicio"
                }
        }
    }

    fun toggleServiceAvailability(serviceId: String, available: Boolean) {
        if (!requireAdminSession()) return
        viewModelScope.launch {
            repository.toggleServiceAvailabilityAsAdmin(serviceId, available)
                .onFailure { _feedbackBanner.value = it.localizedMessage ?: "Error al actualizar disponibilidad" }
        }
    }

    fun toggleServiceStar(serviceId: String, starService: Boolean) {
        if (!requireAdminSession()) return
        viewModelScope.launch {
            repository.toggleServiceStarAsAdmin(serviceId, starService)
                .onFailure { _feedbackBanner.value = it.localizedMessage ?: "Error al actualizar Servicio Estrella" }
        }
    }

    fun deleteService(serviceId: String) {
        if (!requireAdminSession()) return
        viewModelScope.launch {
            repository.deleteServiceAsAdmin(serviceId)
                .onSuccess { _feedbackBanner.value = "Servicio eliminado" }
                .onFailure { _feedbackBanner.value = it.localizedMessage ?: "Error al eliminar servicio" }
        }
    }

    fun seedStarterCatalog(centerLat: Double, centerLng: Double) {
        if (!requireAdminSession()) return
        viewModelScope.launch {
            repository.seedStarterCatalogAsAdmin(centerLat, centerLng)
                .onSuccess { _feedbackBanner.value = "Catálogo inicial cargado" }
                .onFailure { _feedbackBanner.value = it.localizedMessage ?: "Error al cargar catálogo" }
        }
    }

    fun saveCouponAsAdmin(draft: AdminCouponDraft, onSuccess: () -> Unit = {}) {
        if (!requireAdminSession()) return
        viewModelScope.launch {
            repository.saveCouponAsAdmin(draft)
                .onSuccess {
                    _feedbackBanner.value = if (draft.id == null) "Cupón publicado" else "Cupón actualizado"
                    onSuccess()
                }
                .onFailure {
                    _feedbackBanner.value = it.localizedMessage ?: "Error al guardar cupón"
                }
        }
    }

    fun toggleCouponActive(couponId: String, active: Boolean) {
        if (!requireAdminSession()) return
        viewModelScope.launch {
            repository.toggleCouponActiveAsAdmin(couponId, active)
                .onFailure { _feedbackBanner.value = it.localizedMessage ?: "Error al actualizar cupón" }
        }
    }

    fun deleteCoupon(couponId: String) {
        if (!requireAdminSession()) return
        viewModelScope.launch {
            repository.deleteCouponAsAdmin(couponId)
                .onSuccess { _feedbackBanner.value = "Cupón eliminado" }
                .onFailure { _feedbackBanner.value = it.localizedMessage ?: "Error al eliminar cupón" }
        }
    }

    fun saveAccountAsAdmin(draft: AdminAccountDraft, onSuccess: () -> Unit = {}) {
        if (!requireAdminSession()) return
        viewModelScope.launch {
            repository.saveAccountAsAdmin(draft)
                .onSuccess {
                    _feedbackBanner.value = if (draft.id == null) "Cuenta registrada" else "Cuenta actualizada"
                    onSuccess()
                }
                .onFailure {
                    _feedbackBanner.value = it.localizedMessage ?: "Error al guardar cuenta"
                }
        }
    }

    fun toggleAccountActive(accountId: String, active: Boolean) {
        if (!requireAdminSession()) return
        viewModelScope.launch {
            repository.toggleAccountActiveAsAdmin(accountId, active)
                .onFailure { _feedbackBanner.value = it.localizedMessage ?: "Error al actualizar cuenta" }
        }
    }

    fun deleteAccount(accountId: String) {
        if (!requireAdminSession()) return
        if (_authSession.value?.userId == accountId) {
            _feedbackBanner.value = "No puedes eliminar tu propia sesión activa."
            return
        }
        viewModelScope.launch {
            repository.deleteAccountAsAdmin(accountId)
                .onSuccess { _feedbackBanner.value = "Cuenta eliminada" }
                .onFailure { _feedbackBanner.value = it.localizedMessage ?: "Error al eliminar cuenta" }
        }
    }

    fun saveAdBannerAsAdmin(draft: AdminAdBannerDraft, onSuccess: () -> Unit = {}) {
        if (!requireAdminSession()) return
        viewModelScope.launch {
            repository.saveAdBannerAsAdmin(draft)
                .onSuccess {
                    _feedbackBanner.value = if (draft.id == null) {
                        "Banner publicitario publicado"
                    } else {
                        "Banner publicitario actualizado"
                    }
                    onSuccess()
                }
                .onFailure {
                    _feedbackBanner.value = it.localizedMessage ?: "Error al guardar banner"
                }
        }
    }

    fun toggleAdBannerActive(bannerId: String, active: Boolean) {
        if (!requireAdminSession()) return
        viewModelScope.launch {
            repository.toggleAdBannerActiveAsAdmin(bannerId, active)
                .onFailure { _feedbackBanner.value = it.localizedMessage ?: "Error al actualizar estado del banner" }
        }
    }

    fun setFeaturedAdBanner(bannerId: String, featured: Boolean) {
        if (!requireAdminSession()) return
        viewModelScope.launch {
            repository.setFeaturedAdBannerAsAdmin(bannerId, featured)
                .onSuccess {
                    if (featured) {
                        _feedbackBanner.value = "Banner seleccionado como principal en el mapa"
                    }
                }
                .onFailure { _feedbackBanner.value = it.localizedMessage ?: "Error al destacar banner" }
        }
    }

    fun updateAdBannerOrder(bannerId: String, displayOrder: Int) {
        if (!requireAdminSession()) return
        viewModelScope.launch {
            repository.updateAdBannerOrderAsAdmin(bannerId, displayOrder)
                .onFailure { _feedbackBanner.value = it.localizedMessage ?: "Error al reordenar banner" }
        }
    }

    fun deleteAdBanner(bannerId: String) {
        if (!requireAdminSession()) return
        viewModelScope.launch {
            repository.deleteAdBannerAsAdmin(bannerId)
                .onSuccess { _feedbackBanner.value = "Banner eliminado" }
                .onFailure { _feedbackBanner.value = it.localizedMessage ?: "Error al eliminar banner" }
        }
    }

    class Factory(
        private val repository: SosRepository,
        private val sessionManager: AuthSessionManager
    ) : ViewModelProvider.Factory {
        @Suppress("UNCHECKED_CAST")
        override fun <T : ViewModel> create(modelClass: Class<T>): T {
            return SosViewModel(repository, sessionManager) as T
        }
    }

    private companion object {
        const val TAG = "SosViewModel"
        const val STOP_TIMEOUT_MILLIS = 5_000L
    }
}
