package com.example.data.repository

import com.example.data.auth.PasswordHasher
import com.example.data.local.AdBannerEntity
import com.example.data.local.AssistanceRequestEntity
import com.example.data.local.ChatMessageEntity
import com.example.data.local.CouponEntity
import com.example.data.local.FavoriteWorkshopEntity
import com.example.data.local.RegisteredAccountEntity
import com.example.data.local.ServiceProviderEntity
import com.example.data.local.ServiceReviewEntity
import com.example.data.local.ServiceUsageEntity
import com.example.data.local.SosDao
import com.example.data.location.LocationTracker
import com.example.model.AdBanner
import com.example.model.AuthSession
import com.example.model.BannerContactType
import com.example.model.BannerPlacement
import com.example.model.Coupon
import com.example.model.GeoUtils
import com.example.model.LocationState
import com.example.model.ServiceCategory
import com.example.model.Technician
import com.example.model.UserRole
import kotlinx.coroutines.CancellationException
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flowOf
import kotlinx.coroutines.flow.map
import org.json.JSONArray
import java.util.UUID
import kotlin.math.round

data class AdminServiceDraft(
    val id: String? = null,
    val name: String,
    val workshopName: String,
    val category: ServiceCategory,
    val starService: Boolean,
    val available: Boolean,
    val latitude: Double,
    val longitude: Double,
    val baseCalloutPriceMxn: Int,
    val priceIncludesLabel: String = "Revisión básica",
    val priceRangeLabel: String,
    val specialties: List<String>,
    val vehicleUnit: String,
    val isMobileService: Boolean = true,
    val bio: String,
    val phoneNumber: String = "",
    val whatsappNumber: String = "",
    val logoUri: String = ""
)

data class AdminCouponDraft(
    val id: String? = null,
    val serviceId: String,
    val workshopName: String,
    val title: String,
    val discountLabel: String,
    val conditions: String,
    val validUntil: String,
    val promoCode: String,
    val isActive: Boolean = true
)

data class AdminAccountDraft(
    val id: String? = null,
    val identifier: String,
    val displayName: String,
    val password: String,
    val role: UserRole,
    val isActive: Boolean = true
)

data class AdminAdBannerDraft(
    val id: String? = null,
    val clientName: String,
    val contactPhone: String = "",
    val contactWhatsApp: String = "",
    val contactEmail: String = "",
    val targetUrl: String = "",
    val primaryContactType: BannerContactType = BannerContactType.WEB,
    val placements: List<BannerPlacement> = listOf(BannerPlacement.MAP_BOTTOM),
    val imageUris: List<String>,
    val displayOrder: Int = 1,
    val isActive: Boolean = true,
    val isFeatured: Boolean = false
)

class SosRepository(
    private val dao: SosDao,
    private val locationTracker: LocationTracker
) {
    val locationState: Flow<LocationState> = locationTracker.observeLocation()

    fun observeAllServices(): Flow<List<ServiceProviderEntity>> = dao.observeAllServices()

    fun observeAllCoupons(): Flow<List<Coupon>> = dao.observeAllCoupons().map { list ->
        list.map { it.toDomain() }
    }

    fun observeAllAdBanners(): Flow<List<AdBanner>> = dao.observeAllAdBanners().map { list ->
        list.map { it.toDomain() }
    }

    fun observeAllAccounts(): Flow<List<RegisteredAccountEntity>> = dao.observeAllAccounts()

    fun observeAdminCount(): Flow<Int> = dao.observeAdminCount()

    fun observeAllReviews(): Flow<List<ServiceReviewEntity>> = dao.observeAllReviews()

    fun observeAllMessages(): Flow<List<ChatMessageEntity>> = dao.observeAllMessages()

    fun observeActiveRequests(): Flow<List<AssistanceRequestEntity>> = dao.observeAllRequests()

    fun observeTechnicians(userId: String): Flow<List<Technician>> {
        val favoritesFlow = if (userId.isBlank()) flowOf(emptyList()) else dao.observeUserFavorites(userId)
        val usagesFlow = if (userId.isBlank()) flowOf(emptyList()) else dao.observeUserUsages(userId)

        val userStateFlow = combine(favoritesFlow, usagesFlow, dao.observeAllCoupons()) { favs, usages, coupons ->
            Triple(
                favs.map { it.serviceId }.toSet(),
                usages.map { it.serviceId }.toSet(),
                coupons.filter { it.isActive }.map { it.toDomain() }.groupBy { it.serviceId }
            )
        }

        return combine(
            locationState,
            dao.observeAllServices(),
            dao.observeAllReviews(),
            userStateFlow
        ) { loc, entities, reviews, (favoriteIds, usedIds, couponsByService) ->
            val reviewsByService = reviews.groupBy { it.serviceId }
            entities.map { entity ->
                val category = ServiceCategory.fromRaw(entity.category)
                val distKm = GeoUtils.calculateDistanceKm(
                    loc.latitude,
                    loc.longitude,
                    entity.latitude,
                    entity.longitude
                )
                val eta = GeoUtils.estimateEtaMinutes(distKm)
                val extraReviews = reviewsByService[entity.id].orEmpty()
                val baseCount = entity.baseReviewCount.coerceAtLeast(0)
                val totalReviews = baseCount + extraReviews.size
                val weighted = if (extraReviews.isEmpty()) {
                    entity.baseRating
                } else {
                    val baseSum = entity.baseRating * baseCount
                    val extraSum = extraReviews.sumOf { it.stars.toDouble() }
                    ((baseSum + extraSum) / totalReviews.coerceAtLeast(1)).coerceIn(1.0, 5.0)
                }
                val roundedRating = round(weighted * 10.0) / 10.0

                Technician(
                    id = entity.id,
                    adminId = "local_admin",
                    name = entity.name,
                    workshopName = entity.workshopName,
                    category = category,
                    baseRating = entity.baseRating,
                    baseReviewCount = baseCount,
                    isStarService = entity.starService || roundedRating >= 4.8,
                    currentLat = entity.latitude,
                    currentLng = entity.longitude,
                    distanceKm = distKm,
                    etaMinutes = eta,
                    isAvailable = entity.available,
                    baseCalloutPriceMxn = entity.baseCalloutPriceMxn,
                    priceIncludesLabel = entity.priceIncludesLabel.ifBlank { category.defaultIncludesLabel },
                    priceRangeLabel = entity.priceRangeLabel,
                    specialties = entity.specialtiesCsv
                        .split(",")
                        .map { it.trim() }
                        .filter { it.isNotEmpty() },
                    vehicleUnit = entity.vehicleUnit,
                    isMobileService = entity.isMobileService,
                    completedServices = entity.completedServices,
                    bio = entity.bio,
                    phoneNumber = entity.phoneNumber,
                    whatsappNumber = entity.whatsappNumber,
                    logoUri = entity.logoUri,
                    effectiveRating = roundedRating,
                    effectiveReviewCount = totalReviews,
                    isFavorite = favoriteIds.contains(entity.id),
                    hasUsedService = usedIds.contains(entity.id),
                    activeCoupons = couponsByService[entity.id].orEmpty()
                )
            }.sortedBy { it.distanceKm }
        }
    }

    suspend fun ensureStarterCatalogIfEmpty(
        centerLat: Double = LocationState.DEFAULT_LAT,
        centerLng: Double = LocationState.DEFAULT_LNG
    ) {
        if (dao.getServiceCount() == 0) {
            seedStarterCatalogAsAdmin(centerLat, centerLng)
        } else if (dao.getCouponCount() == 0) {
            seedStarterCoupons()
        }
    }

    // --- REGISTERED ACCOUNTS & AUTHENTICATION ---

    suspend fun authenticateRegisteredAccount(
        identifier: String,
        password: String
    ): Result<AuthSession> {
        return try {
            val cleanIdentifier = identifier.trim().lowercase()
            require(cleanIdentifier.isNotBlank()) { "Ingresa tu correo o usuario." }
            require(password.isNotBlank()) { "Ingresa tu contraseña." }

            val account = dao.findAccountByIdentifier(cleanIdentifier)
                ?: return Result.failure(IllegalArgumentException("Cuenta no encontrada o contraseña incorrecta."))

            if (!account.isActive) {
                return Result.failure(IllegalStateException("Esta cuenta fue desactivada por un administrador."))
            }

            val valid = PasswordHasher.verifyPassword(password, account.passwordSalt, account.passwordHash)
            if (!valid) {
                return Result.failure(IllegalArgumentException("Cuenta no encontrada o contraseña incorrecta."))
            }

            Result.success(
                AuthSession(
                    userId = account.id,
                    displayName = account.displayName,
                    identifier = account.identifier,
                    role = UserRole.fromWire(account.role),
                    authProvider = "registered"
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun bootstrapInitialAdmin(
        identifier: String,
        displayName: String,
        password: String
    ): Result<AuthSession> {
        return try {
            if (dao.getAdminCount() > 0) {
                return Result.failure(IllegalStateException("Ya existe una cuenta de administrador configurada."))
            }
            val cleanIdentifier = identifier.trim().lowercase()
            val cleanName = displayName.trim().ifBlank { cleanIdentifier.substringBefore("@") }
            require(cleanIdentifier.length in 3..80) { "El usuario o correo debe tener entre 3 y 80 caracteres." }
            require(password.length >= 6) { "La contraseña debe tener al menos 6 caracteres." }

            val salt = PasswordHasher.generateSaltHex()
            val hash = PasswordHasher.hashPassword(password, salt)
            val id = "acct_${UUID.randomUUID().toString().take(8)}"

            dao.upsertAccount(
                RegisteredAccountEntity(
                    id = id,
                    identifier = cleanIdentifier,
                    displayName = cleanName,
                    passwordSalt = salt,
                    passwordHash = hash,
                    role = UserRole.ADMIN.wireValue,
                    isActive = true,
                    createdAtMillis = System.currentTimeMillis()
                )
            )

            Result.success(
                AuthSession(
                    userId = id,
                    displayName = cleanName,
                    identifier = cleanIdentifier,
                    role = UserRole.ADMIN,
                    authProvider = "registered"
                )
            )
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveAccountAsAdmin(draft: AdminAccountDraft): Result<Unit> {
        return try {
            val cleanIdentifier = draft.identifier.trim().lowercase()
            val cleanName = draft.displayName.trim()
            require(cleanIdentifier.length in 3..80) { "El usuario o correo debe tener entre 3 y 80 caracteres." }
            require(cleanName.length in 2..60) { "El nombre debe tener entre 2 y 60 caracteres." }

            val existing = dao.findAccountByIdentifier(cleanIdentifier)
            if (existing != null && existing.id != draft.id) {
                return Result.failure(IllegalArgumentException("Ya existe una cuenta registrada con ese correo o usuario."))
            }

            val targetExisting = if (draft.id != null) {
                dao.findAccountByIdentifier(cleanIdentifier)
            } else null

            val salt: String
            val hash: String
            if (draft.password.isNotBlank()) {
                require(draft.password.length >= 6) { "La contraseña debe tener al menos 6 caracteres." }
                salt = PasswordHasher.generateSaltHex()
                hash = PasswordHasher.hashPassword(draft.password, salt)
            } else if (draft.id != null && targetExisting != null) {
                salt = targetExisting.passwordSalt
                hash = targetExisting.passwordHash
            } else {
                return Result.failure(IllegalArgumentException("Ingresa una contraseña de al menos 6 caracteres."))
            }

            val id = draft.id?.takeIf { it.isNotBlank() } ?: "acct_${UUID.randomUUID().toString().take(8)}"
            dao.upsertAccount(
                RegisteredAccountEntity(
                    id = id,
                    identifier = cleanIdentifier,
                    displayName = cleanName,
                    passwordSalt = salt,
                    passwordHash = hash,
                    role = draft.role.wireValue,
                    isActive = draft.isActive,
                    createdAtMillis = targetExisting?.createdAtMillis ?: System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleAccountActiveAsAdmin(accountId: String, active: Boolean): Result<Unit> {
        return try {
            dao.updateAccountActive(accountId, active)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAccountAsAdmin(accountId: String): Result<Unit> {
        return try {
            dao.deleteAccount(accountId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- FAVORITES & SERVICE USAGE (RATING GATE) ---

    suspend fun toggleFavorite(userId: String, serviceId: String, currentlyFavorite: Boolean): Result<Unit> {
        return try {
            require(userId.isNotBlank()) { "Debes iniciar sesión para guardar favoritos." }
            if (currentlyFavorite) {
                dao.deleteFavorite(userId, serviceId)
            } else {
                dao.insertFavorite(
                    FavoriteWorkshopEntity(
                        id = "${userId}__${serviceId}",
                        userId = userId,
                        serviceId = serviceId,
                        createdAtMillis = System.currentTimeMillis()
                    )
                )
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun confirmServiceUsed(userId: String, serviceId: String): Result<Unit> {
        return try {
            require(userId.isNotBlank()) { "Sesión no válida." }
            dao.insertUsage(
                ServiceUsageEntity(
                    id = "${userId}__${serviceId}",
                    userId = userId,
                    serviceId = serviceId,
                    confirmedAtMillis = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- ADMIN LOCAL SERVICE MANAGEMENT ---

    suspend fun saveServiceAsAdmin(draft: AdminServiceDraft): Result<Unit> {
        return try {
            val cleanName = draft.name.trim()
            val cleanWorkshop = draft.workshopName.trim()
            val cleanUnit = draft.vehicleUnit.trim()
            val cleanBio = draft.bio.trim()
            val cleanPriceIncludes = draft.priceIncludesLabel.trim().ifBlank { draft.category.defaultIncludesLabel }
            val cleanPriceLabel = draft.priceRangeLabel.trim()
            val cleanSpecs = draft.specialties.map { it.trim() }.filter { it.isNotEmpty() }.take(10)
            val cleanPhone = draft.phoneNumber.trim().take(24)
            val cleanWhatsapp = draft.whatsappNumber.trim().take(24)
            val cleanLogo = draft.logoUri.trim().take(600)

            require(cleanName.length in 2..80) { "El nombre debe tener entre 2 y 80 caracteres." }
            require(cleanWorkshop.length in 2..100) { "El nombre del taller debe tener entre 2 y 100 caracteres." }
            require(cleanUnit.length in 1..100) { "Describe la unidad móvil o sucursal (1 a 100 caracteres)." }
            require(cleanBio.length in 1..400) { "La descripción debe tener entre 1 y 400 caracteres." }
            require(cleanPriceLabel.length in 1..60) { "El rango de precios debe tener entre 1 y 60 caracteres." }
            require(draft.baseCalloutPriceMxn in 0..100000) { "El costo base debe estar entre 0 y 100,000 MXN." }
            require(!draft.latitude.isNaN() && !draft.longitude.isNaN()) { "Coordenadas inválidas." }
            require(draft.latitude in -90.0..90.0 && draft.longitude in -180.0..180.0) {
                "Latitud (-90 a 90) o longitud (-180 a 180) fuera de rango."
            }

            val id = draft.id?.takeIf { it.isNotBlank() } ?: "svc_${UUID.randomUUID().toString().take(8)}"
            dao.upsertService(
                ServiceProviderEntity(
                    id = id,
                    name = cleanName,
                    workshopName = cleanWorkshop,
                    category = draft.category.name,
                    starService = draft.starService,
                    available = draft.available,
                    latitude = draft.latitude,
                    longitude = draft.longitude,
                    baseCalloutPriceMxn = draft.baseCalloutPriceMxn,
                    priceIncludesLabel = cleanPriceIncludes.take(60),
                    priceRangeLabel = cleanPriceLabel,
                    specialtiesCsv = cleanSpecs.joinToString(", "),
                    vehicleUnit = cleanUnit,
                    isMobileService = draft.isMobileService,
                    bio = cleanBio,
                    phoneNumber = cleanPhone,
                    whatsappNumber = cleanWhatsapp,
                    logoUri = cleanLogo,
                    baseRating = if (draft.starService) 4.9 else 4.6,
                    baseReviewCount = 18,
                    completedServices = 42,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleServiceAvailabilityAsAdmin(serviceId: String, available: Boolean): Result<Unit> {
        return try {
            dao.updateServiceAvailability(serviceId, available)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleServiceStarAsAdmin(serviceId: String, starService: Boolean): Result<Unit> {
        return try {
            dao.updateServiceStarStatus(serviceId, starService)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteServiceAsAdmin(serviceId: String): Result<Unit> {
        return try {
            dao.deleteService(serviceId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- COUPONS & PROMOTIONS ---

    suspend fun saveCouponAsAdmin(draft: AdminCouponDraft): Result<Unit> {
        return try {
            val cleanTitle = draft.title.trim()
            val cleanDiscount = draft.discountLabel.trim()
            val cleanConditions = draft.conditions.trim()
            val cleanValidUntil = draft.validUntil.trim()
            val cleanCode = draft.promoCode.trim().uppercase()

            require(draft.serviceId.isNotBlank()) { "Selecciona el taller vinculado al cupón." }
            require(cleanTitle.length in 3..80) { "El título debe tener entre 3 y 80 caracteres." }
            require(cleanDiscount.length in 2..30) { "Indica el descuento o beneficio (ej. 20% DTO)." }
            require(cleanConditions.length in 3..200) { "Indica las condiciones de aplicación." }
            require(cleanValidUntil.length in 3..40) { "Indica la vigencia de la promoción." }
            require(cleanCode.length in 2..24) { "Indica un código promocional (2 a 24 caracteres)." }

            val id = draft.id?.takeIf { it.isNotBlank() } ?: "cpn_${UUID.randomUUID().toString().take(8)}"
            dao.upsertCoupon(
                CouponEntity(
                    id = id,
                    serviceId = draft.serviceId,
                    workshopName = draft.workshopName.trim(),
                    title = cleanTitle,
                    discountLabel = cleanDiscount,
                    conditions = cleanConditions,
                    validUntil = cleanValidUntil,
                    promoCode = cleanCode,
                    isActive = draft.isActive,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleCouponActiveAsAdmin(couponId: String, active: Boolean): Result<Unit> {
        return try {
            dao.updateCouponActive(couponId, active)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteCouponAsAdmin(couponId: String): Result<Unit> {
        return try {
            dao.deleteCoupon(couponId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    // --- AD BANNERS & ADVERTISING ---

    suspend fun saveAdBannerAsAdmin(draft: AdminAdBannerDraft): Result<Unit> {
        return try {
            val cleanClient = draft.clientName.trim()
            val cleanPhone = draft.contactPhone.trim()
            val cleanWhatsApp = draft.contactWhatsApp.trim()
            val cleanEmail = draft.contactEmail.trim()
            val cleanUrl = sanitizeBannerUrl(draft.targetUrl.trim())
            val cleanImages = draft.imageUris
                .map { it.trim() }
                .filter { it.isNotEmpty() }
                .distinct()

            val cleanPlacements = draft.placements.distinct()

            require(cleanClient.length in 2..80) {
                "El nombre del cliente / anunciante es obligatorio (mín. 2 caracteres)."
            }
            require(cleanUrl.isNotBlank()) {
                "Ingresa la URL del sitio web del anunciante para abrirla al tocar el banner."
            }
            require(cleanPlacements.isNotEmpty()) {
                "Selecciona al menos una ubicación para mostrar el banner."
            }
            require(cleanImages.size in 1..3) {
                "Debes cargar entre 1 y 3 imágenes para el banner publicitario."
            }

            if (draft.isFeatured) {
                dao.clearFeaturedAdBanners()
            }

            val id = draft.id?.takeIf { it.isNotBlank() } ?: "ad_${UUID.randomUUID().toString().take(8)}"
            val imagesJson = JSONArray().apply {
                cleanImages.forEach { put(it) }
            }.toString()
            val placementsJson = JSONArray().apply {
                cleanPlacements.forEach { put(it.name) }
            }.toString()

            dao.upsertAdBanner(
                AdBannerEntity(
                    id = id,
                    clientName = cleanClient,
                    contactPhone = cleanPhone,
                    contactWhatsApp = cleanWhatsApp,
                    contactEmail = cleanEmail,
                    targetUrl = cleanUrl,
                    primaryContactType = BannerContactType.WEB.name,
                    placementsJson = placementsJson,
                    imageUrisJson = imagesJson,
                    displayOrder = draft.displayOrder.coerceIn(1, 999),
                    isActive = draft.isActive,
                    isFeatured = draft.isFeatured,
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun toggleAdBannerActiveAsAdmin(bannerId: String, active: Boolean): Result<Unit> {
        return try {
            dao.updateAdBannerActive(bannerId, active)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun setFeaturedAdBannerAsAdmin(bannerId: String, featured: Boolean): Result<Unit> {
        return try {
            dao.clearFeaturedAdBanners()
            if (featured) {
                dao.updateAdBannerFeatured(bannerId, true)
            }
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun updateAdBannerOrderAsAdmin(bannerId: String, displayOrder: Int): Result<Unit> {
        return try {
            dao.updateAdBannerOrder(bannerId, displayOrder.coerceIn(1, 999))
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun deleteAdBannerAsAdmin(bannerId: String): Result<Unit> {
        return try {
            dao.deleteAdBanner(bannerId)
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun seedStarterCatalogAsAdmin(centerLat: Double, centerLng: Double): Result<Unit> {
        return try {
            val now = System.currentTimeMillis()
            val starterList = listOf(
                ServiceProviderEntity(
                    id = "svc_mech_carlos",
                    name = "Carlos Mendoza",
                    workshopName = "Rescate Motor Express",
                    category = ServiceCategory.MECANICO.name,
                    starService = true,
                    available = true,
                    latitude = centerLat + 0.0042,
                    longitude = centerLng + 0.0036,
                    baseCalloutPriceMxn = 450,
                    priceIncludesLabel = "Revisión básica",
                    priceRangeLabel = "$450 - $1,350 MXN",
                    specialtiesCsv = "Motor y bandas, Enfriamiento, Frenos en ruta",
                    vehicleUnit = "Unidad Auto S.O.S #12 • Toyota Hilux",
                    isMobileService = true,
                    bio = "Auxilio mecánico urgente con herramienta neumática y diagnóstico multipunto.",
                    phoneNumber = "5512345601",
                    whatsappNumber = "525512345601",
                    baseRating = 4.9,
                    baseReviewCount = 64,
                    completedServices = 185,
                    createdAtMillis = now
                ),
                ServiceProviderEntity(
                    id = "svc_elec_valeria",
                    name = "Valeria Ríos",
                    workshopName = "VoltAuto Diagnóstico",
                    category = ServiceCategory.ELECTRICO.name,
                    starService = true,
                    available = true,
                    latitude = centerLat - 0.0031,
                    longitude = centerLng - 0.0044,
                    baseCalloutPriceMxn = 380,
                    priceIncludesLabel = "Escaneo OBD-II básico",
                    priceRangeLabel = "$380 - $1,100 MXN",
                    specialtiesCsv = "Escáner OBD-II, Baterías AGM, Alternadores",
                    vehicleUnit = "Unidad Eléctrica #02 • Kangoo Lab",
                    isMobileService = true,
                    bio = "Ingeniera autoeléctrica certificada. Diagnóstico seguro para computadoras automotrices.",
                    phoneNumber = "5512345603",
                    whatsappNumber = "525512345603",
                    baseRating = 4.9,
                    baseReviewCount = 52,
                    completedServices = 148,
                    createdAtMillis = now - 1000
                ),
                ServiceProviderEntity(
                    id = "svc_vulc_miguel",
                    name = "Miguel Ángel Cruz",
                    workshopName = "Vulca Móvil El Rayo",
                    category = ServiceCategory.VULCANIZADORA.name,
                    starService = true,
                    available = true,
                    latitude = centerLat + 0.0028,
                    longitude = centerLng - 0.0052,
                    baseCalloutPriceMxn = 280,
                    priceIncludesLabel = "Parcheo básico en sitio",
                    priceRangeLabel = "$280 - $750 MXN",
                    specialtiesCsv = "Parche térmico, Birlos barridos, Nitrógeno",
                    vehicleUnit = "Camioneta Vulca #01 • Compresor",
                    isMobileService = true,
                    bio = "Desmontadora portátil a bordo para rines deportivos y SUV.",
                    phoneNumber = "5512345604",
                    whatsappNumber = "525512345604",
                    baseRating = 4.8,
                    baseReviewCount = 47,
                    completedServices = 210,
                    createdAtMillis = now - 2000
                ),
                ServiceProviderEntity(
                    id = "svc_grua_hector",
                    name = "Héctor Salgado",
                    workshopName = "Grúas Plataforma Centenario",
                    category = ServiceCategory.GRUAS.name,
                    starService = true,
                    available = true,
                    latitude = centerLat + 0.0056,
                    longitude = centerLng - 0.0021,
                    baseCalloutPriceMxn = 850,
                    priceIncludesLabel = "Banderazo y enganche",
                    priceRangeLabel = "$850 - $2,200 MXN",
                    specialtiesCsv = "Plataforma hidráulica, Rescate 4x4, Arrastre urbano",
                    vehicleUnit = "Grúa Plataforma #05",
                    isMobileService = true,
                    bio = "Servicio de grúa con plataforma baja segura para autos deportivos y SUV.",
                    phoneNumber = "5512345607",
                    whatsappNumber = "525512345607",
                    baseRating = 4.8,
                    baseReviewCount = 39,
                    completedServices = 120,
                    createdAtMillis = now - 3000
                ),
                ServiceProviderEntity(
                    id = "svc_part_sofia",
                    name = "Sofía Domínguez",
                    workshopName = "RefacExpress Directo",
                    category = ServiceCategory.REFACCIONES.name,
                    starService = true,
                    available = true,
                    latitude = centerLat - 0.0041,
                    longitude = centerLng + 0.0031,
                    baseCalloutPriceMxn = 320,
                    priceIncludesLabel = "Revisión y envío exprés",
                    priceRangeLabel = "$320 envío + pieza",
                    specialtiesCsv = "Baterías a domicilio, Bandas, Aceite sintético",
                    vehicleUnit = "Moto Entrega #04 • Caja Térmica",
                    isMobileService = true,
                    bio = "Entrega exprés de refacciones OEM y originales directo a tu ubicación.",
                    phoneNumber = "5512345605",
                    whatsappNumber = "525512345605",
                    baseRating = 4.9,
                    baseReviewCount = 41,
                    completedServices = 132,
                    createdAtMillis = now - 4000
                ),
                ServiceProviderEntity(
                    id = "svc_det_camila",
                    name = "Camila Herrera",
                    workshopName = "Studio Shine Móvil",
                    category = ServiceCategory.DETALLADO.name,
                    starService = true,
                    available = true,
                    latitude = centerLat + 0.0036,
                    longitude = centerLng + 0.0067,
                    baseCalloutPriceMxn = 550,
                    priceIncludesLabel = "Lavado exterior e interior",
                    priceRangeLabel = "$550 - $2,400 MXN",
                    specialtiesCsv = "Sellador cerámico, Vestiduras, Pulido de faros",
                    vehicleUnit = "Van Detailing #01 • Autónoma",
                    isMobileService = true,
                    bio = "Detallado automotriz premium a domicilio con agua purificada y vapor.",
                    phoneNumber = "5512345606",
                    whatsappNumber = "525512345606",
                    baseRating = 5.0,
                    baseReviewCount = 58,
                    completedServices = 164,
                    createdAtMillis = now - 5000
                ),
                ServiceProviderEntity(
                    id = "svc_lock_raul",
                    name = "Raúl Jiménez",
                    workshopName = "Llave Segura 24h",
                    category = ServiceCategory.CERRAJERIA.name,
                    starService = false,
                    available = true,
                    latitude = centerLat - 0.0024,
                    longitude = centerLng + 0.0045,
                    baseCalloutPriceMxn = 420,
                    priceIncludesLabel = "Apertura básica sin daño",
                    priceRangeLabel = "$420 - $1,500 MXN",
                    specialtiesCsv = "Apertura automotriz, Llave con chip, Duplicado control",
                    vehicleUnit = "Unidad Cerrajería #03",
                    isMobileService = true,
                    bio = "Cerrajería especializada en apertura sin maltrato y programación de llaves.",
                    phoneNumber = "5512345608",
                    whatsappNumber = "525512345608",
                    baseRating = 4.7,
                    baseReviewCount = 29,
                    completedServices = 94,
                    createdAtMillis = now - 6000
                )
            )
            dao.upsertServices(starterList)
            seedStarterCoupons()
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    private suspend fun seedStarterCoupons() {
        val now = System.currentTimeMillis()
        dao.upsertCoupons(
            listOf(
                CouponEntity(
                    id = "cpn_sos_motor",
                    serviceId = "svc_mech_carlos",
                    workshopName = "Rescate Motor Express",
                    title = "Diagnóstico con escáner incluido",
                    discountLabel = "20% DTO",
                    conditions = "Aplica en servicio de afinación o reparación mayor en sitio. Mencionar código antes de cotizar.",
                    validUntil = "Vigente hasta 31 Dic 2026",
                    promoCode = "SOSMOTOR20",
                    isActive = true,
                    createdAtMillis = now
                ),
                CouponEntity(
                    id = "cpn_sos_volt",
                    serviceId = "svc_elec_valeria",
                    workshopName = "VoltAuto Diagnóstico",
                    title = "Prueba de alternador y batería gratis",
                    discountLabel = "$150 OFF",
                    conditions = "Bonificación de $150 MXN al contratar revisión eléctrica completa o cambio de acumulador.",
                    validUntil = "Vigente hasta 31 Dic 2026",
                    promoCode = "VOLT150",
                    isActive = true,
                    createdAtMillis = now - 500
                ),
                CouponEntity(
                    id = "cpn_sos_vulca",
                    serviceId = "svc_vulc_miguel",
                    workshopName = "Vulca Móvil El Rayo",
                    title = "Calibración con nitrógeno sin costo",
                    discountLabel = "2x1 PARCHE",
                    conditions = "En reparación de 1 llanta en sitio, segundo parche o inflado con nitrógeno sin costo adicional.",
                    validUntil = "Vigente hasta 31 Dic 2026",
                    promoCode = "RAYO2X1",
                    isActive = true,
                    createdAtMillis = now - 1000
                )
            )
        )
    }

    // --- STAR RATINGS & REVIEWS (ONLY WHEN SERVICE WAS USED) ---

    suspend fun submitStarReview(
        userId: String,
        technician: Technician,
        stars: Int,
        tags: List<String>,
        comment: String,
        finalPriceMxn: Int?
    ): Result<Unit> {
        return try {
            require(userId.isNotBlank()) { "Debes iniciar sesión para calificar." }
            val usedCount = dao.getUsageCount(userId, technician.id)
            require(usedCount > 0) {
                "Solo puedes calificar después de confirmar que utilizaste este servicio."
            }
            dao.insertReview(
                ServiceReviewEntity(
                    id = UUID.randomUUID().toString(),
                    serviceId = technician.id,
                    technicianName = technician.workshopName.ifBlank { technician.name }.take(80),
                    categoryName = technician.category.displayName.take(60),
                    stars = stars.coerceIn(1, 5),
                    tags = tags.joinToString(",").take(200),
                    comment = comment.trim().ifEmpty { "Excelente servicio en ruta." }.take(400),
                    finalPriceMxn = finalPriceMxn?.coerceIn(0, 200000),
                    createdAtMillis = System.currentTimeMillis()
                )
            )
            Result.success(Unit)
        } catch (e: CancellationException) {
            throw e
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    fun onLocationPermissionChanged() {
        locationTracker.onPermissionChanged()
    }

    private fun sanitizeBannerUrl(raw: String): String {
        if (raw.isEmpty()) return ""
        val lower = raw.lowercase()
        if (lower.startsWith("https://") || lower.startsWith("http://")) {
            return raw
        }
        if (raw.contains("://") || lower.startsWith("javascript:") || lower.startsWith("file:")) {
            throw IllegalArgumentException("El enlace del anuncio debe iniciar con https:// o http://.")
        }
        return "https://$raw"
    }

    private fun CouponEntity.toDomain(): Coupon = Coupon(
        id = id,
        serviceId = serviceId,
        workshopName = workshopName,
        title = title,
        discountLabel = discountLabel,
        conditions = conditions,
        validUntil = validUntil,
        promoCode = promoCode,
        isActive = isActive
    )

    private fun AdBannerEntity.toDomain(): AdBanner {
        val parsedImages = try {
            val arr = JSONArray(imageUrisJson)
            buildList {
                for (i in 0 until arr.length()) {
                    val item = arr.optString(i).trim()
                    if (item.isNotEmpty()) add(item)
                }
            }
        } catch (_: Exception) {
            emptyList()
        }
        val parsedPlacements = try {
            val arr = JSONArray(placementsJson)
            buildList {
                for (i in 0 until arr.length()) {
                    BannerPlacement.fromRaw(arr.optString(i))?.let { add(it) }
                }
            }.distinct()
        } catch (_: Exception) {
            emptyList()
        }.ifEmpty { listOf(BannerPlacement.MAP_BOTTOM) }

        return AdBanner(
            id = id,
            clientName = clientName,
            contactPhone = contactPhone,
            contactWhatsApp = contactWhatsApp,
            contactEmail = contactEmail,
            targetUrl = targetUrl,
            primaryContactType = BannerContactType.fromRaw(primaryContactType),
            placements = parsedPlacements,
            imageUris = parsedImages.take(3),
            displayOrder = displayOrder,
            isActive = isActive,
            isFeatured = isFeatured
        )
    }
}
