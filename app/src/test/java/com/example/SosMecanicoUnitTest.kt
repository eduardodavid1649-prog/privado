package com.example

import com.example.data.auth.PasswordHasher
import com.example.model.BannerContactType
import com.example.model.BannerPlacement
import com.example.model.DistanceRadiusOption
import com.example.model.GeoUtils
import com.example.model.ServiceCategory
import com.example.model.ServiceSection
import com.example.model.StarTier
import com.example.model.UserRole
import com.example.ui.components.buildWorkshopWhatsAppMessage
import com.example.ui.screens.isValidLatitude
import com.example.ui.screens.isValidLongitude
import com.example.ui.screens.parseCoordinatePair
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
import org.junit.Assert.assertNotNull
import org.junit.Assert.assertNull
import org.junit.Assert.assertTrue
import org.junit.Test

class SosMecanicoUnitTest {

    @Test
    fun geoUtils_calculatesRealisticDistanceAndEta() {
        val distanceKm = GeoUtils.calculateDistanceKm(
            lat1 = 19.4326,
            lon1 = -99.1332,
            lat2 = 19.4426,
            lon2 = -99.1332
        )
        assertTrue("Expected ~1.11 km, got $distanceKm", distanceKm in 1.0..1.25)

        val eta = GeoUtils.estimateEtaMinutes(distanceKm)
        assertTrue("Expected ETA between 6 and 10 min, got $eta", eta in 6..10)

        assertEquals("500 m", GeoUtils.formatDistance(0.5))
        assertEquals("1.1 km", GeoUtils.formatDistance(1.11))
    }

    @Test
    fun starTier_classifiesRatingsProperly() {
        assertEquals(StarTier.GOLD, StarTier.fromRating(4.9))
        assertEquals(StarTier.SILVER, StarTier.fromRating(4.6))
        assertEquals(StarTier.VERIFIED, StarTier.fromRating(4.2))
    }

    @Test
    fun serviceCategories_coverAll19CategoriesAndThreePrimaryChips() {
        assertEquals(19, ServiceCategory.entries.size)
        assertEquals(6, ServiceCategory.bySection(ServiceSection.EMERGENCIA_RESCATE).size)
        assertEquals(7, ServiceCategory.bySection(ServiceSection.TALLERES_REPARACION).size)
        assertEquals(6, ServiceCategory.bySection(ServiceSection.REFACCIONES_ESTETICA_OTROS).size)
        assertEquals(
            listOf("Mecánico", "Eléctrico", "Vulcanizadora"),
            ServiceCategory.primaryEmergencyChips.map { it.shortName }
        )
    }

    @Test
    fun passwordHasher_verifiesCorrectAndRejectsWrongPassword() {
        val salt = PasswordHasher.generateSaltHex()
        val hash = PasswordHasher.hashPassword("MiClaveSegura2026", salt)
        assertTrue(PasswordHasher.verifyPassword("MiClaveSegura2026", salt, hash))
        assertFalse(PasswordHasher.verifyPassword("ClaveIncorrecta", salt, hash))
    }

    @Test
    fun userRole_mapsAdminAndDefaultsStandardUser() {
        assertEquals(UserRole.ADMIN, UserRole.fromWire("admin"))
        assertEquals(UserRole.ADMIN, UserRole.fromWire("administrador"))
        assertEquals(UserRole.USER, UserRole.fromWire("user"))
        assertEquals(UserRole.USER, UserRole.fromWire(null))
    }

    @Test
    fun coordinateParser_validatesAndParsesFormats() {
        val parsed = parseCoordinatePair("19.432608, -99.133209")
        assertNotNull(parsed)
        assertEquals(19.432608, parsed!!.first, 0.0001)
        assertEquals(-99.133209, parsed.second, 0.0001)

        assertNull(parseCoordinatePair("120.5, -99.13"))
        assertTrue(isValidLatitude(19.4))
        assertFalse(isValidLatitude(91.0))
        assertTrue(isValidLongitude(-99.1))
        assertFalse(isValidLongitude(-181.0))
    }

    @Test
    fun bannerContactType_mapsSupportedActions() {
        assertEquals(BannerContactType.WHATSAPP, BannerContactType.fromRaw("WHATSAPP"))
        assertEquals(BannerContactType.PHONE, BannerContactType.fromRaw("phone"))
        assertEquals(BannerContactType.EMAIL, BannerContactType.fromRaw("EMAIL"))
        assertEquals(BannerContactType.WEB, BannerContactType.fromRaw("web"))
        assertEquals(BannerContactType.WHATSAPP, BannerContactType.fromRaw(null))
    }

    @Test
    fun bannerPlacement_mapsAllLocationsCorrectly() {
        assertEquals(BannerPlacement.MAP_BOTTOM, BannerPlacement.fromRaw("MAP_BOTTOM"))
        assertEquals(BannerPlacement.MENU, BannerPlacement.fromRaw("menu"))
        assertEquals(BannerPlacement.FAVORITES, BannerPlacement.fromRaw("FAVORITES"))
        assertEquals(BannerPlacement.COUPONS, BannerPlacement.fromRaw("coupons"))
        assertNull(BannerPlacement.fromRaw("unknown"))
        assertEquals(4, BannerPlacement.entries.size)
    }

    @Test
    fun distanceRadiusOption_providesLabelsBoundsAndExpandProgression() {
        assertEquals(
            listOf("5 km", "10 km", "25 km", "Todos"),
            DistanceRadiusOption.entries.map { it.label }
        )
        assertEquals(5.0, DistanceRadiusOption.KM_5.maxKm)
        assertEquals(10.0, DistanceRadiusOption.KM_10.maxKm)
        assertEquals(25.0, DistanceRadiusOption.KM_25.maxKm)
        assertNull(DistanceRadiusOption.ALL.maxKm)

        assertEquals(DistanceRadiusOption.KM_10, DistanceRadiusOption.KM_5.nextWider())
        assertEquals(DistanceRadiusOption.KM_25, DistanceRadiusOption.KM_10.nextWider())
        assertEquals(DistanceRadiusOption.ALL, DistanceRadiusOption.KM_25.nextWider())
        assertEquals(DistanceRadiusOption.ALL, DistanceRadiusOption.ALL.nextWider())
    }

    @Test
    fun whatsappMessage_includesAutoSosBrandServiceAndGoogleMapsCoordinates() {
        val message = buildWorkshopWhatsAppMessage(
            workshopName = "Rescate Motor Express",
            serviceName = "Mecánica General",
            driverLat = 19.432608,
            driverLng = -99.133209
        )
        assertTrue(message.contains("Auto S.O.S"))
        assertTrue(message.contains("Rescate Motor Express"))
        assertTrue(message.contains("Mecánica General"))
        assertTrue(message.contains("https://maps.google.com/?q=19.432608,-99.133209"))
    }
}
