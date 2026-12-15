package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

@Entity(tableName = "service_providers")
data class ServiceProviderEntity(
    @PrimaryKey val id: String,
    val name: String,
    val workshopName: String,
    val category: String,
    val starService: Boolean,
    val available: Boolean,
    val latitude: Double,
    val longitude: Double,
    val baseCalloutPriceMxn: Int,
    val priceIncludesLabel: String = "Revisión básica",
    val priceRangeLabel: String,
    val specialtiesCsv: String,
    val vehicleUnit: String,
    val isMobileService: Boolean = true,
    val bio: String,
    val phoneNumber: String = "",
    val whatsappNumber: String = "",
    val logoUri: String = "",
    val baseRating: Double,
    val baseReviewCount: Int,
    val completedServices: Int,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "coupons")
data class CouponEntity(
    @PrimaryKey val id: String,
    val serviceId: String,
    val workshopName: String,
    val title: String,
    val discountLabel: String,
    val conditions: String,
    val validUntil: String,
    val promoCode: String,
    val isActive: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "ad_banners")
data class AdBannerEntity(
    @PrimaryKey val id: String,
    val clientName: String,
    val contactPhone: String = "",
    val contactWhatsApp: String = "",
    val contactEmail: String = "",
    val targetUrl: String = "",
    val primaryContactType: String = "WEB",
    val placementsJson: String = "[\"MAP_BOTTOM\"]",
    val imageUrisJson: String,
    val displayOrder: Int = 1,
    val isActive: Boolean = true,
    val isFeatured: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "favorite_workshops")
data class FavoriteWorkshopEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val serviceId: String,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "service_usages")
data class ServiceUsageEntity(
    @PrimaryKey val id: String,
    val userId: String,
    val serviceId: String,
    val confirmedAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "registered_accounts")
data class RegisteredAccountEntity(
    @PrimaryKey val id: String,
    val identifier: String,
    val displayName: String,
    val passwordSalt: String,
    val passwordHash: String,
    val role: String,
    val isActive: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "chat_messages")
data class ChatMessageEntity(
    @PrimaryKey val id: String,
    val serviceId: String,
    val senderIsUser: Boolean,
    val text: String,
    val imageUri: String? = null,
    val quoteAmountMxn: Int? = null,
    val quoteDetails: String? = null,
    val quoteAccepted: Boolean = false,
    val timestampMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "assistance_requests")
data class AssistanceRequestEntity(
    @PrimaryKey val id: String,
    val serviceId: String,
    val technicianName: String,
    val categoryName: String,
    val status: String,
    val agreedPriceMxn: Int,
    val notes: String,
    val etaMinutes: Int,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "service_reviews")
data class ServiceReviewEntity(
    @PrimaryKey val id: String,
    val serviceId: String,
    val technicianName: String,
    val categoryName: String,
    val stars: Int,
    val tags: String,
    val comment: String,
    val finalPriceMxn: Int? = null,
    val createdAtMillis: Long = System.currentTimeMillis()
)
