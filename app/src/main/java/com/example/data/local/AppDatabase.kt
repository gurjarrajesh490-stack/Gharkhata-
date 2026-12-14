package com.example.data.local

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.migration.Migration
import androidx.sqlite.db.SupportSQLiteDatabase

@Database(
    entities = [
        TransactionEntity::class,
        CategoryBudgetEntity::class,
        UdharEntryEntity::class,
        NextDayPlanEntity::class,
        MilkCustomerEntity::class,
        MilkSaleEntryEntity::class,
        ShopUdharEntryEntity::class,
        MilkPurchasePlanEntity::class,
        MilkPurchaseEntryEntity::class,
        MilkPaymentEntity::class
    ],
    version = 8,
    exportSchema = false
)
abstract class AppDatabase : RoomDatabase() {
    abstract fun transactionDao(): TransactionDao
    abstract fun budgetDao(): BudgetDao
    abstract fun udharDao(): UdharDao
    abstract fun nextDayPlanDao(): NextDayPlanDao
    abstract fun milkSalesDao(): MilkSalesDao
    abstract fun shopUdharDao(): ShopUdharDao
    abstract fun milkPurchaseDao(): MilkPurchaseDao
    abstract fun milkPaymentDao(): MilkPaymentDao

    companion object {
        @Volatile
        private var INSTANCE: AppDatabase? = null

        private val MIGRATION_1_2 = object : Migration(1, 2) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE transactions ADD COLUMN customerName TEXT NOT NULL DEFAULT ''")
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `udhar_entries` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `customerName` TEXT NOT NULL,
                        `customerPhone` TEXT NOT NULL,
                        `type` TEXT NOT NULL,
                        `amountPaise` INTEGER NOT NULL,
                        `year` INTEGER NOT NULL,
                        `month` INTEGER NOT NULL,
                        `day` INTEGER NOT NULL,
                        `dateMillis` INTEGER NOT NULL,
                        `note` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_udhar_entries_customerName` ON `udhar_entries` (`customerName`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_udhar_entries_dateMillis` ON `udhar_entries` (`dateMillis`)")
            }
        }

        private val MIGRATION_2_3 = object : Migration(2, 3) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `next_day_plans` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `title` TEXT NOT NULL,
                        `categoryId` TEXT NOT NULL,
                        `paymentModeId` TEXT NOT NULL,
                        `planYear` INTEGER NOT NULL,
                        `planMonth` INTEGER NOT NULL,
                        `planDay` INTEGER NOT NULL,
                        `planDateMillis` INTEGER NOT NULL,
                        `estimatedAmountPaise` INTEGER NOT NULL,
                        `actualAmountPaise` INTEGER NOT NULL,
                        `isPurchased` INTEGER NOT NULL,
                        `needsPaymentUpdate` INTEGER NOT NULL,
                        `linkedTransactionId` INTEGER,
                        `note` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_next_day_plans_planDateMillis` ON `next_day_plans` (`planDateMillis`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_next_day_plans_linkedTransactionId` ON `next_day_plans` (`linkedTransactionId`)")
            }
        }

        private val MIGRATION_3_4 = object : Migration(3, 4) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `milk_customers` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `customerName` TEXT NOT NULL,
                        `customerPhone` TEXT NOT NULL,
                        `itemName` TEXT NOT NULL,
                        `unitLabel` TEXT NOT NULL,
                        `defaultQuantity` REAL NOT NULL,
                        `defaultRatePaise` INTEGER NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_milk_customers_customerName` ON `milk_customers` (`customerName`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `milk_sale_entries` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `customerId` INTEGER NOT NULL,
                        `customerName` TEXT NOT NULL,
                        `itemName` TEXT NOT NULL,
                        `unitLabel` TEXT NOT NULL,
                        `year` INTEGER NOT NULL,
                        `month` INTEGER NOT NULL,
                        `day` INTEGER NOT NULL,
                        `dateMillis` INTEGER NOT NULL,
                        `status` TEXT NOT NULL,
                        `quantity` REAL NOT NULL,
                        `ratePaise` INTEGER NOT NULL,
                        `totalAmountPaise` INTEGER NOT NULL,
                        `note` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_milk_sale_entries_customerId_year_month_day` ON `milk_sale_entries` (`customerId`, `year`, `month`, `day`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_milk_sale_entries_dateMillis` ON `milk_sale_entries` (`dateMillis`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_milk_sale_entries_year_month` ON `milk_sale_entries` (`year`, `month`)")
            }
        }

        private val MIGRATION_4_5 = object : Migration(4, 5) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `shop_udhar_entries` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `shopName` TEXT NOT NULL,
                        `shopPhone` TEXT NOT NULL,
                        `type` TEXT NOT NULL,
                        `itemName` TEXT NOT NULL,
                        `amountPaise` INTEGER NOT NULL,
                        `year` INTEGER NOT NULL,
                        `month` INTEGER NOT NULL,
                        `day` INTEGER NOT NULL,
                        `dateMillis` INTEGER NOT NULL,
                        `note` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_shop_udhar_entries_shopName` ON `shop_udhar_entries` (`shopName`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_shop_udhar_entries_dateMillis` ON `shop_udhar_entries` (`dateMillis`)")
            }
        }

        private val MIGRATION_5_6 = object : Migration(5, 6) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `milk_purchase_plans` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `vendorName` TEXT NOT NULL,
                        `itemName` TEXT NOT NULL,
                        `unitLabel` TEXT NOT NULL,
                        `defaultQuantity` REAL NOT NULL,
                        `defaultRatePaise` INTEGER NOT NULL,
                        `paymentModeId` TEXT NOT NULL,
                        `autoAddToExpense` INTEGER NOT NULL,
                        `startYear` INTEGER NOT NULL,
                        `startMonth` INTEGER NOT NULL,
                        `startDay` INTEGER NOT NULL,
                        `startDateMillis` INTEGER NOT NULL,
                        `isActive` INTEGER NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_milk_purchase_plans_vendorName` ON `milk_purchase_plans` (`vendorName`)")

                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `milk_purchase_entries` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `planId` INTEGER NOT NULL,
                        `vendorName` TEXT NOT NULL,
                        `itemName` TEXT NOT NULL,
                        `unitLabel` TEXT NOT NULL,
                        `year` INTEGER NOT NULL,
                        `month` INTEGER NOT NULL,
                        `day` INTEGER NOT NULL,
                        `dateMillis` INTEGER NOT NULL,
                        `status` TEXT NOT NULL,
                        `quantity` REAL NOT NULL,
                        `ratePaise` INTEGER NOT NULL,
                        `totalAmountPaise` INTEGER NOT NULL,
                        `paymentModeId` TEXT NOT NULL,
                        `linkedTransactionId` INTEGER,
                        `isAutoAdded` INTEGER NOT NULL,
                        `note` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE UNIQUE INDEX IF NOT EXISTS `index_milk_purchase_entries_planId_year_month_day` ON `milk_purchase_entries` (`planId`, `year`, `month`, `day`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_milk_purchase_entries_dateMillis` ON `milk_purchase_entries` (`dateMillis`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_milk_purchase_entries_linkedTransactionId` ON `milk_purchase_entries` (`linkedTransactionId`)")
            }
        }

        private val MIGRATION_6_7 = object : Migration(6, 7) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL("ALTER TABLE `milk_customers` ADD COLUMN `pricingMode` TEXT NOT NULL DEFAULT 'FIXED'")
                db.execSQL("ALTER TABLE `milk_customers` ADD COLUMN `defaultFat` REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE `milk_customers` ADD COLUMN `ratePerFatPaise` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `milk_customers` ADD COLUMN `autoAddDaily` INTEGER NOT NULL DEFAULT 1")
                db.execSQL("ALTER TABLE `milk_customers` ADD COLUMN `autoStartDateMillis` INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE `milk_sale_entries` ADD COLUMN `pricingMode` TEXT NOT NULL DEFAULT 'FIXED'")
                db.execSQL("ALTER TABLE `milk_sale_entries` ADD COLUMN `fatValue` REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE `milk_sale_entries` ADD COLUMN `ratePerFatPaise` INTEGER NOT NULL DEFAULT 0")
                db.execSQL("ALTER TABLE `milk_sale_entries` ADD COLUMN `isAutoAdded` INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE `milk_purchase_plans` ADD COLUMN `pricingMode` TEXT NOT NULL DEFAULT 'FIXED'")
                db.execSQL("ALTER TABLE `milk_purchase_plans` ADD COLUMN `defaultFat` REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE `milk_purchase_plans` ADD COLUMN `ratePerFatPaise` INTEGER NOT NULL DEFAULT 0")

                db.execSQL("ALTER TABLE `milk_purchase_entries` ADD COLUMN `pricingMode` TEXT NOT NULL DEFAULT 'FIXED'")
                db.execSQL("ALTER TABLE `milk_purchase_entries` ADD COLUMN `fatValue` REAL NOT NULL DEFAULT 0.0")
                db.execSQL("ALTER TABLE `milk_purchase_entries` ADD COLUMN `ratePerFatPaise` INTEGER NOT NULL DEFAULT 0")
            }
        }

        private val MIGRATION_7_8 = object : Migration(7, 8) {
            override fun migrate(db: SupportSQLiteDatabase) {
                db.execSQL(
                    """
                    CREATE TABLE IF NOT EXISTS `milk_payments` (
                        `id` INTEGER PRIMARY KEY AUTOINCREMENT NOT NULL,
                        `direction` TEXT NOT NULL,
                        `partyId` INTEGER NOT NULL,
                        `partyName` TEXT NOT NULL,
                        `amountPaise` INTEGER NOT NULL,
                        `paymentModeId` TEXT NOT NULL,
                        `year` INTEGER NOT NULL,
                        `month` INTEGER NOT NULL,
                        `day` INTEGER NOT NULL,
                        `dateMillis` INTEGER NOT NULL,
                        `linkedTransactionId` INTEGER,
                        `note` TEXT NOT NULL,
                        `createdAtMillis` INTEGER NOT NULL
                    )
                    """.trimIndent()
                )
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_milk_payments_direction_partyId` ON `milk_payments` (`direction`, `partyId`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_milk_payments_dateMillis` ON `milk_payments` (`dateMillis`)")
                db.execSQL("CREATE INDEX IF NOT EXISTS `index_milk_payments_linkedTransactionId` ON `milk_payments` (`linkedTransactionId`)")
            }
        }

        fun getInstance(context: Context): AppDatabase {
            return INSTANCE ?: synchronized(this) {
                INSTANCE ?: Room.databaseBuilder(
                    context.applicationContext,
                    AppDatabase::class.java,
                    "gharkhata_local.db"
                )
                    .addMigrations(
                        MIGRATION_1_2,
                        MIGRATION_2_3,
                        MIGRATION_3_4,
                        MIGRATION_4_5,
                        MIGRATION_5_6,
                        MIGRATION_6_7,
                        MIGRATION_7_8
                    )
                    .build()
                    .also { INSTANCE = it }
            }
        }
    }
}
