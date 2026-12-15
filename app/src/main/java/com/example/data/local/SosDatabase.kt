package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        ServiceProviderEntity::class,
        CouponEntity::class,
        AdBannerEntity::class,
        FavoriteWorkshopEntity::class,
        ServiceUsageEntity::class,
        RegisteredAccountEntity::class,
        ChatMessageEntity::class,
        AssistanceRequestEntity::class,
        ServiceReviewEntity::class
    ],
    version = 5,
    exportSchema = false
)
abstract class SosDatabase : RoomDatabase() {
    abstract fun sosDao(): SosDao

    companion object {
        @Volatile
        private var INSTANCE: SosDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE service_providers ADD COLUMN phoneNumber TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    "ALTER TABLE service_providers ADD COLUMN whatsappNumber TEXT NOT NULL DEFAULT ''"
                )
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE service_providers ADD COLUMN priceIncludesLabel TEXT NOT NULL DEFAULT 'Revisión básica'"
                )
                db.execSQL(
                    "ALTER TABLE service_providers ADD COLUMN isMobileService INTEGER NOT NULL DEFAULT 1"
                )
                db.execSQL(
                    "ALTER TABLE service_providers ADD COLUMN logoUri TEXT NOT NULL DEFAULT ''"
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `coupons` (
                        `id` TEXT NOT NULL,
                        `serviceId` TEXT NOT NULL,
                        `workshopName` TEXT NOT NULL,
                        `title` TEXT NOT NULL,
                        `discountLabel` TEXT NOT NULL,
                        `conditions` TEXT NOT NULL,
                        `validUntil` TEXT NOT NULL,
                        `promoCode` TEXT NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `favorite_workshops` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `serviceId` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `service_usages` (
                        `id` TEXT NOT NULL,
                        `userId` TEXT NOT NULL,
                        `serviceId` TEXT NOT NULL,
                        `confirmedAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `registered_accounts` (
                        `id` TEXT NOT NULL,
                        `identifier` TEXT NOT NULL,
                        `displayName` TEXT NOT NULL,
                        `passwordSalt` TEXT NOT NULL,
                        `passwordHash` TEXT NOT NULL,
                        `role` TEXT NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `ad_banners` (
                        `id` TEXT NOT NULL,
                        `clientName` TEXT NOT NULL,
                        `contactPhone` TEXT NOT NULL,
                        `contactWhatsApp` TEXT NOT NULL,
                        `contactEmail` TEXT NOT NULL,
                        `targetUrl` TEXT NOT NULL,
                        `primaryContactType` TEXT NOT NULL,
                        `imageUrisJson` TEXT NOT NULL,
                        `displayOrder` INTEGER NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `isFeatured` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL,
                        PRIMARY KEY(`id`)
                    )
                    """.trimIndent()
                )
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    "ALTER TABLE ad_banners ADD COLUMN placementsJson TEXT NOT NULL DEFAULT '[\"MAP_BOTTOM\"]'"
                )
            }
        }

        fun getInstance(context: Context): SosDatabase =
            INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    SosDatabase::class.java,
                    "sos_mecanico_local.db"
                )
                    .addMigrations(MIGRATION_1_2, MIGRATION_2_3, MIGRATION_3_4, MIGRATION_4_5)
                    .build()
                    .also { INSTANCE = it }
            }
    }
}
