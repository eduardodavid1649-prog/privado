package com.example.model

import androidx.compose.ui.graphics.Color

enum class UserRole(val wireValue: String, val displayLabel: String) {
    USER("user", "Usuario"),
    ADMIN("admin", "Administrador");

    companion object {
        fun fromWire(raw: String?): UserRole =
            if (raw.equals("admin", ignoreCase = true) || raw.equals("administrador", ignoreCase = true)) {
                ADMIN
            } else {
                USER
            }
    }
}

data class AuthSession(
    val userId: String,
    val displayName: String,
    val identifier: String,
    val role: UserRole,
    val authProvider: String
) {
    val isAdmin: Boolean
        get() = role == UserRole.ADMIN
}

enum class ServiceSection(val title: String) {
    EMERGENCIA_RESCATE("EMERGENCIA Y RESCATE"),
    TALLERES_REPARACION("TALLERES Y REPARACIÓN"),
    REFACCIONES_ESTETICA_OTROS("REFACCIONES, ESTÉTICA Y OTROS")
}

enum class ServiceCategory(
    val displayName: String,
    val shortName: String,
    val description: String,
    val section: ServiceSection,
    val accentColor: Color,
    val baseEmergencyFeeMxn: Int,
    val defaultIncludesLabel: String
) {
    // --- EMERGENCIA Y RESCATE ---
    AUXILIO_VIAL(
        displayName = "Auxilio Vial en Sitio",
        shortName = "Auxilio Vial",
        description = "Paso de corriente, cambio de llanta, falta de combustible, mecánica rápida en el lugar",
        section = ServiceSection.EMERGENCIA_RESCATE,
        accentColor = Color(0xFFFF6B1A),
        baseEmergencyFeeMxn = 350,
        defaultIncludesLabel = "Revisión básica en sitio"
    ),
    GRUAS(
        displayName = "Grúas y Arrastre",
        shortName = "Grúas",
        description = "Plataforma, rescate fuera de camino o en vialidad",
        section = ServiceSection.EMERGENCIA_RESCATE,
        accentColor = Color(0xFFF97316),
        baseEmergencyFeeMxn = 850,
        defaultIncludesLabel = "Banderazo y enganche inicial"
    ),
    VULCANIZADORA(
        displayName = "Llantera y Vulcanizadora",
        shortName = "Vulcanizadora",
        description = "Llantas nuevas/usadas, parches, balanceo, alineación",
        section = ServiceSection.EMERGENCIA_RESCATE,
        accentColor = Color(0xFF22C55E),
        baseEmergencyFeeMxn = 280,
        defaultIncludesLabel = "Revisión y parcheo básico"
    ),
    BATERIAS(
        displayName = "Baterías y Acumuladores",
        shortName = "Baterías",
        description = "Venta, revisión y cambio de batería",
        section = ServiceSection.EMERGENCIA_RESCATE,
        accentColor = Color(0xFF10B981),
        baseEmergencyFeeMxn = 300,
        defaultIncludesLabel = "Prueba de carga e instalación"
    ),
    CERRAJERIA(
        displayName = "Cerrajería Automotriz",
        shortName = "Cerrajería",
        description = "Apertura de autos, llaves con chip, controles",
        section = ServiceSection.EMERGENCIA_RESCATE,
        accentColor = Color(0xFF14B8A6),
        baseEmergencyFeeMxn = 420,
        defaultIncludesLabel = "Apertura sin daño en puerta"
    ),
    GASOLINERAS(
        displayName = "Gasolineras y Carga Eléctrica",
        shortName = "Combustible",
        description = "Combustibles y electrolineras",
        section = ServiceSection.EMERGENCIA_RESCATE,
        accentColor = Color(0xFF06B6D4),
        baseEmergencyFeeMxn = 150,
        defaultIncludesLabel = "Suministro o carga inicial"
    ),

    // --- TALLERES Y REPARACIÓN ---
    MECANICO(
        displayName = "Mecánica General",
        shortName = "Mecánico",
        description = "Afinaciones, frenos, suspensión, motor, dirección",
        section = ServiceSection.TALLERES_REPARACION,
        accentColor = Color(0xFF9D4EDD),
        baseEmergencyFeeMxn = 450,
        defaultIncludesLabel = "Revisión básica"
    ),
    ELECTRICO(
        displayName = "Eléctrico Automotriz",
        shortName = "Eléctrico",
        description = "Luces, cableado, marchas, alternadores, sensores",
        section = ServiceSection.TALLERES_REPARACION,
        accentColor = Color(0xFF38BDF8),
        baseEmergencyFeeMxn = 380,
        defaultIncludesLabel = "Escaneo y diagnóstico eléctrico"
    ),
    RADIADORES(
        displayName = "Radiadores y Enfriamiento",
        shortName = "Radiadores",
        description = "Fugas, anticongelante, termostatos, bombas de agua",
        section = ServiceSection.TALLERES_REPARACION,
        accentColor = Color(0xFF0EA5E9),
        baseEmergencyFeeMxn = 400,
        defaultIncludesLabel = "Prueba de presión y fugas"
    ),
    TRANSMISIONES(
        displayName = "Transmisiones y Clutches",
        shortName = "Transmisión",
        description = "Cajas automáticas y estándar, embragues",
        section = ServiceSection.TALLERES_REPARACION,
        accentColor = Color(0xFF6366F1),
        baseEmergencyFeeMxn = 550,
        defaultIncludesLabel = "Inspección de caja y nivel"
    ),
    ESCAPES(
        displayName = "Escapes y Mofles",
        shortName = "Escapes",
        description = "Silenciadores, catalizadores, tubería",
        section = ServiceSection.TALLERES_REPARACION,
        accentColor = Color(0xFF8B5CF6),
        baseEmergencyFeeMxn = 320,
        defaultIncludesLabel = "Revisión de línea de escape"
    ),
    AIRE_ACONDICIONADO(
        displayName = "Aire Acondicionado y Clima",
        shortName = "Clima A/C",
        description = "Recarga de gas, compresores, fugas",
        section = ServiceSection.TALLERES_REPARACION,
        accentColor = Color(0xFF2DD4BF),
        baseEmergencyFeeMxn = 480,
        defaultIncludesLabel = "Revisión de presión y fugas"
    ),
    HOJALATERIA(
        displayName = "Hojalatería, Pintura y Cristales",
        shortName = "Hojalatería",
        description = "Reparación de carrocería, pintura, parabrisas y vidrios",
        section = ServiceSection.TALLERES_REPARACION,
        accentColor = Color(0xFFEC4899),
        baseEmergencyFeeMxn = 500,
        defaultIncludesLabel = "Valuación y presupuesto"
    ),

    // --- REFACCIONES, ESTÉTICA Y OTROS ---
    REFACCIONES(
        displayName = "Refacciones, Autopartes y Tuning",
        shortName = "Refacciones",
        description = "Piezas, filtros, aceites, rendimiento, accesorios, audio y personalización",
        section = ServiceSection.REFACCIONES_ESTETICA_OTROS,
        accentColor = Color(0xFFA855F7),
        baseEmergencyFeeMxn = 320,
        defaultIncludesLabel = "Cotización y envío local"
    ),
    DETALLADO(
        displayName = "Autolavado y Estética / Detallado Automotriz",
        shortName = "Detallado",
        description = "Lavado, aspirado, pulido, encerado, ceramic coating, tapicería",
        section = ServiceSection.REFACCIONES_ESTETICA_OTROS,
        accentColor = Color(0xFFF59E0B),
        baseEmergencyFeeMxn = 250,
        defaultIncludesLabel = "Lavado exterior e interior"
    ),
    SEGURIDAD_GPS(
        displayName = "Seguridad y GPS",
        shortName = "Seguridad GPS",
        description = "Alarmas, rastreo satelital, cortacorrientes",
        section = ServiceSection.REFACCIONES_ESTETICA_OTROS,
        accentColor = Color(0xFFEAB308),
        baseEmergencyFeeMxn = 450,
        defaultIncludesLabel = "Revisión e instalación base"
    ),
    SEGUROS(
        displayName = "Seguros Automotrices",
        shortName = "Seguros",
        description = "Pólizas, ajustadores, cobertura amplia o daños a terceros",
        section = ServiceSection.REFACCIONES_ESTETICA_OTROS,
        accentColor = Color(0xFF84CC16),
        baseEmergencyFeeMxn = 0,
        defaultIncludesLabel = "Asesoría y cotización"
    ),
    TRAMITES(
        displayName = "Trámites y Verificación",
        shortName = "Trámites",
        description = "Verificación vehicular, placas, tarjeta de circulación, licencias",
        section = ServiceSection.REFACCIONES_ESTETICA_OTROS,
        accentColor = Color(0xFF64748B),
        baseEmergencyFeeMxn = 300,
        defaultIncludesLabel = "Gestión y revisión previa"
    ),
    ESTACIONAMIENTOS(
        displayName = "Estacionamientos y Pensiones",
        shortName = "Pensión",
        description = "Resguardo por hora, día o mes",
        section = ServiceSection.REFACCIONES_ESTETICA_OTROS,
        accentColor = Color(0xFF78716C),
        baseEmergencyFeeMxn = 45,
        defaultIncludesLabel = "Tarifa primera hora"
    );

    companion object {
        val primaryEmergencyChips: List<ServiceCategory> = listOf(
            MECANICO,
            ELECTRICO,
            VULCANIZADORA
        )

        fun bySection(section: ServiceSection): List<ServiceCategory> =
            entries.filter { it.section == section }

        fun fromRaw(raw: String): ServiceCategory =
            entries.firstOrNull { it.name == raw } ?: MECANICO
    }
}

enum class StarTier(
    val label: String,
    val minRating: Double
) {
    GOLD("Estrella Oro", 4.8),
    SILVER("Estrella Plata", 4.5),
    VERIFIED("Técnico Verificado", 0.0);

    companion object {
        fun fromRating(rating: Double): StarTier = when {
            rating >= GOLD.minRating -> GOLD
            rating >= SILVER.minRating -> SILVER
            else -> VERIFIED
        }
    }
}

data class Coupon(
    val id: String,
    val serviceId: String,
    val workshopName: String,
    val title: String,
    val discountLabel: String,
    val conditions: String,
    val validUntil: String,
    val promoCode: String,
    val isActive: Boolean
)

enum class BannerContactType(val label: String) {
    WHATSAPP("WhatsApp"),
    PHONE("Teléfono"),
    EMAIL("Correo"),
    WEB("Enlace web");

    companion object {
        fun fromRaw(raw: String?): BannerContactType =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) } ?: WHATSAPP
    }
}

enum class BannerPlacement(val label: String) {
    MAP_BOTTOM("Mapa inferior"),
    MENU("Menú"),
    FAVORITES("Favoritos"),
    COUPONS("Cupones");

    companion object {
        fun fromRaw(raw: String?): BannerPlacement? =
            entries.firstOrNull { it.name.equals(raw, ignoreCase = true) }
    }
}

enum class DistanceRadiusOption(val label: String, val maxKm: Double?) {
    KM_5("5 km", 5.0),
    KM_10("10 km", 10.0),
    KM_25("25 km", 25.0),
    ALL("Todos", null);

    fun nextWider(): DistanceRadiusOption = when (this) {
        KM_5 -> KM_10
        KM_10 -> KM_25
        KM_25 -> ALL
        ALL -> ALL
    }
}

data class AdBanner(
    val id: String,
    val clientName: String,
    val contactPhone: String = "",
    val contactWhatsApp: String = "",
    val contactEmail: String = "",
    val targetUrl: String = "",
    val primaryContactType: BannerContactType = BannerContactType.WEB,
    val placements: List<BannerPlacement> = listOf(BannerPlacement.MAP_BOTTOM),
    val imageUris: List<String> = emptyList(),
    val displayOrder: Int = 1,
    val isActive: Boolean = true,
    val isFeatured: Boolean = false
)

data class Technician(
    val id: String,
    val adminId: String = "",
    val name: String,
    val workshopName: String,
    val category: ServiceCategory,
    val baseRating: Double,
    val baseReviewCount: Int,
    val isStarService: Boolean,
    val currentLat: Double,
    val currentLng: Double,
    val distanceKm: Double,
    val etaMinutes: Int,
    val isAvailable: Boolean,
    val baseCalloutPriceMxn: Int,
    val priceIncludesLabel: String = "Revisión básica",
    val priceRangeLabel: String,
    val specialties: List<String>,
    val vehicleUnit: String,
    val isMobileService: Boolean = true,
    val completedServices: Int,
    val bio: String,
    val phoneNumber: String = "",
    val whatsappNumber: String = "",
    val logoUri: String = "",
    val effectiveRating: Double = baseRating,
    val effectiveReviewCount: Int = baseReviewCount,
    val isFavorite: Boolean = false,
    val hasUsedService: Boolean = false,
    val activeCoupons: List<Coupon> = emptyList()
) {
    val starTier: StarTier
        get() = StarTier.fromRating(effectiveRating)

    val initials: String
        get() = workshopName
            .split(" ")
            .filter { it.isNotBlank() }
            .take(2)
            .joinToString("") { it.first().uppercaseChar().toString() }
            .ifEmpty { "AS" }
}

data class LocationState(
    val latitude: Double = DEFAULT_LAT,
    val longitude: Double = DEFAULT_LNG,
    val accuracyMeters: Float = 25f,
    val isGpsLive: Boolean = false,
    val hasPermission: Boolean = false,
    val areaLabel: String = "Ubicación referencial • Activa GPS"
) {
    companion object {
        const val DEFAULT_LAT = 19.432608
        const val DEFAULT_LNG = -99.133209
    }
}
