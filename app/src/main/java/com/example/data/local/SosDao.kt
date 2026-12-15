package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import kotlinx.coroutines.flow.Flow

@Dao
interface SosDao {

    // --- Services / Technicians ---

    @Query("SELECT * FROM service_providers ORDER BY createdAtMillis DESC")
    fun observeAllServices(): Flow<List<ServiceProviderEntity>>

    @Query("SELECT COUNT(*) FROM service_providers")
    suspend fun getServiceCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertService(service: ServiceProviderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertServices(services: List<ServiceProviderEntity>)

    @Query("UPDATE service_providers SET available = :available WHERE id = :serviceId")
    suspend fun updateServiceAvailability(serviceId: String, available: Boolean)

    @Query("UPDATE service_providers SET starService = :starService WHERE id = :serviceId")
    suspend fun updateServiceStarStatus(serviceId: String, starService: Boolean)

    @Query("DELETE FROM service_providers WHERE id = :serviceId")
    suspend fun deleteService(serviceId: String)

    // --- Coupons & Promotions ---

    @Query("SELECT * FROM coupons ORDER BY createdAtMillis DESC")
    fun observeAllCoupons(): Flow<List<CouponEntity>>

    @Query("SELECT COUNT(*) FROM coupons")
    suspend fun getCouponCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCoupon(coupon: CouponEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertCoupons(coupons: List<CouponEntity>)

    @Query("UPDATE coupons SET isActive = :isActive WHERE id = :couponId")
    suspend fun updateCouponActive(couponId: String, isActive: Boolean)

    @Query("DELETE FROM coupons WHERE id = :couponId")
    suspend fun deleteCoupon(couponId: String)

    // --- Ad Banners & Advertising ---

    @Query("SELECT * FROM ad_banners ORDER BY isFeatured DESC, displayOrder ASC, createdAtMillis DESC")
    fun observeAllAdBanners(): Flow<List<AdBannerEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAdBanner(banner: AdBannerEntity)

    @Query("UPDATE ad_banners SET isActive = :isActive WHERE id = :bannerId")
    suspend fun updateAdBannerActive(bannerId: String, isActive: Boolean)

    @Query("UPDATE ad_banners SET displayOrder = :displayOrder WHERE id = :bannerId")
    suspend fun updateAdBannerOrder(bannerId: String, displayOrder: Int)

    @Query("UPDATE ad_banners SET isFeatured = 0")
    suspend fun clearFeaturedAdBanners()

    @Query("UPDATE ad_banners SET isFeatured = :featured WHERE id = :bannerId")
    suspend fun updateAdBannerFeatured(bannerId: String, featured: Boolean)

    @Query("DELETE FROM ad_banners WHERE id = :bannerId")
    suspend fun deleteAdBanner(bannerId: String)

    // --- Favorites ---

    @Query("SELECT * FROM favorite_workshops WHERE userId = :userId ORDER BY createdAtMillis DESC")
    fun observeUserFavorites(userId: String): Flow<List<FavoriteWorkshopEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertFavorite(favorite: FavoriteWorkshopEntity)

    @Query("DELETE FROM favorite_workshops WHERE userId = :userId AND serviceId = :serviceId")
    suspend fun deleteFavorite(userId: String, serviceId: String)

    // --- Service Usages (Unlock Star Ratings) ---

    @Query("SELECT * FROM service_usages WHERE userId = :userId")
    fun observeUserUsages(userId: String): Flow<List<ServiceUsageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUsage(usage: ServiceUsageEntity)

    @Query("SELECT COUNT(*) FROM service_usages WHERE userId = :userId AND serviceId = :serviceId")
    suspend fun getUsageCount(userId: String, serviceId: String): Int

    // --- Registered Accounts ---

    @Query("SELECT * FROM registered_accounts ORDER BY createdAtMillis DESC")
    fun observeAllAccounts(): Flow<List<RegisteredAccountEntity>>

    @Query("SELECT * FROM registered_accounts WHERE LOWER(identifier) = LOWER(:identifier) LIMIT 1")
    suspend fun findAccountByIdentifier(identifier: String): RegisteredAccountEntity?

    @Query("SELECT COUNT(*) FROM registered_accounts WHERE LOWER(role) = 'admin' AND isActive = 1")
    fun observeAdminCount(): Flow<Int>

    @Query("SELECT COUNT(*) FROM registered_accounts WHERE LOWER(role) = 'admin' AND isActive = 1")
    suspend fun getAdminCount(): Int

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAccount(account: RegisteredAccountEntity)

    @Query("UPDATE registered_accounts SET role = :role WHERE id = :accountId")
    suspend fun updateAccountRole(accountId: String, role: String)

    @Query("UPDATE registered_accounts SET isActive = :isActive WHERE id = :accountId")
    suspend fun updateAccountActive(accountId: String, isActive: Boolean)

    @Query("DELETE FROM registered_accounts WHERE id = :accountId")
    suspend fun deleteAccount(accountId: String)

    // --- Direct Chat Messages (kept for compatibility if needed) ---

    @Query("SELECT * FROM chat_messages ORDER BY timestampMillis ASC")
    fun observeAllMessages(): Flow<List<ChatMessageEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertMessage(message: ChatMessageEntity)

    @Query("UPDATE chat_messages SET quoteAccepted = 1 WHERE id = :messageId")
    suspend fun markQuoteAccepted(messageId: String)

    // --- Assistance Requests ---

    @Query("SELECT * FROM assistance_requests ORDER BY createdAtMillis DESC")
    fun observeAllRequests(): Flow<List<AssistanceRequestEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRequest(request: AssistanceRequestEntity)

    @Query("UPDATE assistance_requests SET status = :status WHERE id = :requestId")
    suspend fun updateRequestStatus(requestId: String, status: String)

    // --- Star Ratings & Reviews ---

    @Query("SELECT * FROM service_reviews ORDER BY createdAtMillis DESC")
    fun observeAllReviews(): Flow<List<ServiceReviewEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReview(review: ServiceReviewEntity)
}
