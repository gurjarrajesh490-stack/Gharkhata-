package com.example.data.export

import com.example.model.CategoryBudget
import com.example.model.FamilyTransaction
import com.example.model.HouseholdCategory
import com.example.model.MilkCustomer
import com.example.model.MilkPayment
import com.example.model.MilkPaymentDirection
import com.example.model.MilkPricingMode
import com.example.model.MilkPurchaseEntry
import com.example.model.MilkPurchasePlan
import com.example.model.MilkSaleEntry
import com.example.model.MilkSaleStatus
import com.example.model.NextDayPlanItem
import com.example.model.PaymentMode
import com.example.model.ShopUdharEntry
import com.example.model.ShopUdharType
import com.example.model.TransactionType
import com.example.model.UdharEntry
import com.example.model.UdharType
import com.example.util.IndianFormatUtils
import com.squareup.moshi.JsonClass
import com.squareup.moshi.Moshi
import java.util.Locale
import kotlin.math.roundToLong

@JsonClass(generateAdapter = true)
data class BackupTransactionDto(
    val type: String,
    val amountInr: Double,
    val categoryId: String,
    val paymentModeId: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val note: String = "",
    val customerName: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class BackupBudgetDto(
    val categoryId: String,
    val monthlyLimitInr: Double
)

@JsonClass(generateAdapter = true)
data class BackupUdharDto(
    val customerName: String,
    val customerPhone: String = "",
    val type: String,
    val amountInr: Double,
    val year: Int,
    val month: Int,
    val day: Int,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class BackupNextDayPlanDto(
    val title: String,
    val categoryId: String,
    val paymentModeId: String = "UPI",
    val planYear: Int,
    val planMonth: Int,
    val planDay: Int,
    val estimatedAmountInr: Double = 0.0,
    val actualAmountInr: Double = 0.0,
    val isPurchased: Boolean = false,
    val needsPaymentUpdate: Boolean = false,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class BackupMilkCustomerDto(
    val legacyId: Long = 0L,
    val customerName: String,
    val customerPhone: String = "",
    val itemName: String = "Buffalo Milk",
    val unitLabel: String = "kg",
    val defaultQuantity: Double = 1.0,
    val defaultRateInr: Double = 70.0,
    val pricingMode: String = MilkPricingMode.FIXED.id,
    val defaultFat: Double = 0.0,
    val ratePerFatInr: Double = 0.0,
    val autoAddDaily: Boolean = true,
    val autoStartDateMillis: Long = 0L,
    val isActive: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class BackupMilkSaleEntryDto(
    val customerLegacyId: Long = 0L,
    val customerName: String,
    val itemName: String = "Buffalo Milk",
    val unitLabel: String = "kg",
    val year: Int,
    val month: Int,
    val day: Int,
    val status: String = MilkSaleStatus.DELIVERED.id,
    val quantity: Double = 0.0,
    val rateInr: Double = 0.0,
    val totalAmountInr: Double = 0.0,
    val pricingMode: String = MilkPricingMode.FIXED.id,
    val fatValue: Double = 0.0,
    val ratePerFatInr: Double = 0.0,
    val isAutoAdded: Boolean = false,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class BackupShopUdharDto(
    val shopName: String,
    val shopPhone: String = "",
    val type: String = ShopUdharType.BOUGHT.id,
    val itemName: String = "",
    val amountInr: Double,
    val year: Int,
    val month: Int,
    val day: Int,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class BackupMilkPurchasePlanDto(
    val legacyId: Long = 0L,
    val vendorName: String,
    val itemName: String = "Buffalo Milk",
    val unitLabel: String = "kg",
    val defaultQuantity: Double = 1.0,
    val defaultRateInr: Double = 70.0,
    val pricingMode: String = MilkPricingMode.FIXED.id,
    val defaultFat: Double = 0.0,
    val ratePerFatInr: Double = 0.0,
    val paymentModeId: String = PaymentMode.CASH.id,
    val autoAddToExpense: Boolean = true,
    val startYear: Int = 2026,
    val startMonth: Int = 1,
    val startDay: Int = 1,
    val isActive: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class BackupMilkPurchaseEntryDto(
    val planLegacyId: Long = 0L,
    val vendorName: String,
    val itemName: String = "Buffalo Milk",
    val unitLabel: String = "kg",
    val year: Int,
    val month: Int,
    val day: Int,
    val status: String = MilkSaleStatus.DELIVERED.id,
    val quantity: Double = 0.0,
    val rateInr: Double = 0.0,
    val totalAmountInr: Double = 0.0,
    val pricingMode: String = MilkPricingMode.FIXED.id,
    val fatValue: Double = 0.0,
    val ratePerFatInr: Double = 0.0,
    val paymentModeId: String = PaymentMode.CASH.id,
    val isAutoAdded: Boolean = false,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class BackupMilkPaymentDto(
    val direction: String = MilkPaymentDirection.SALE_RECEIVED.id,
    val partyLegacyId: Long = 0L,
    val partyName: String,
    val amountInr: Double,
    val paymentModeId: String = PaymentMode.CASH.id,
    val year: Int,
    val month: Int,
    val day: Int,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class GharKhataBackupPayload(
    val app: String = "GharKhata",
    val schemaVersion: Int = 8,
    val currency: String = "INR",
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val transactions: List<BackupTransactionDto> = emptyList(),
    val budgets: List<BackupBudgetDto> = emptyList(),
    val udharEntries: List<BackupUdharDto> = emptyList(),
    val nextDayPlans: List<BackupNextDayPlanDto> = emptyList(),
    val milkCustomers: List<BackupMilkCustomerDto> = emptyList(),
    val milkSaleEntries: List<BackupMilkSaleEntryDto> = emptyList(),
    val shopUdharEntries: List<BackupShopUdharDto> = emptyList(),
    val milkPurchasePlans: List<BackupMilkPurchasePlanDto> = emptyList(),
    val milkPurchaseEntries: List<BackupMilkPurchaseEntryDto> = emptyList(),
    val milkPayments: List<BackupMilkPaymentDto> = emptyList()
)

data class ParsedBackupData(
    val transactions: List<FamilyTransaction>,
    val budgets: List<CategoryBudget>,
    val udharEntries: List<UdharEntry> = emptyList(),
    val nextDayPlans: List<NextDayPlanItem> = emptyList(),
    val milkCustomers: List<MilkCustomer> = emptyList(),
    val milkSaleEntries: List<MilkSaleEntry> = emptyList(),
    val shopUdharEntries: List<ShopUdharEntry> = emptyList(),
    val milkPurchasePlans: List<MilkPurchasePlan> = emptyList(),
    val milkPurchaseEntries: List<MilkPurchaseEntry> = emptyList(),
    val milkPayments: List<MilkPayment> = emptyList()
)

class BackupExportManager {
    private val moshi: Moshi = Moshi.Builder().build()
    private val backupAdapter = moshi.adapter(GharKhataBackupPayload::class.java).indent("  ")

    fun exportToJson(
        transactions: List<FamilyTransaction>,
        budgets: List<CategoryBudget>,
        udharEntries: List<UdharEntry> = emptyList(),
        nextDayPlans: List<NextDayPlanItem> = emptyList(),
        milkCustomers: List<MilkCustomer> = emptyList(),
        milkSaleEntries: List<MilkSaleEntry> = emptyList(),
        shopUdharEntries: List<ShopUdharEntry> = emptyList(),
        milkPurchasePlans: List<MilkPurchasePlan> = emptyList(),
        milkPurchaseEntries: List<MilkPurchaseEntry> = emptyList(),
        milkPayments: List<MilkPayment> = emptyList()
    ): String {
        val payload = GharKhataBackupPayload(
            exportedAtMillis = System.currentTimeMillis(),
            transactions = transactions.map { tx ->
                BackupTransactionDto(
                    type = tx.type.id,
                    amountInr = tx.amountPaise / 100.0,
                    categoryId = tx.category.id,
                    paymentModeId = tx.paymentMode.id,
                    year = tx.year,
                    month = tx.month,
                    day = tx.day,
                    note = tx.note,
                    customerName = tx.customerName,
                    createdAtMillis = tx.createdAtMillis
                )
            },
            budgets = budgets.map { budget ->
                BackupBudgetDto(
                    categoryId = budget.category.id,
                    monthlyLimitInr = budget.monthlyLimitPaise / 100.0
                )
            },
            udharEntries = udharEntries.map { udhar ->
                BackupUdharDto(
                    customerName = udhar.customerName,
                    customerPhone = udhar.customerPhone,
                    type = udhar.type.id,
                    amountInr = udhar.amountPaise / 100.0,
                    year = udhar.year,
                    month = udhar.month,
                    day = udhar.day,
                    note = udhar.note,
                    createdAtMillis = udhar.createdAtMillis
                )
            },
            nextDayPlans = nextDayPlans.map { plan ->
                BackupNextDayPlanDto(
                    title = plan.title,
                    categoryId = plan.category.id,
                    paymentModeId = plan.paymentMode.id,
                    planYear = plan.planYear,
                    planMonth = plan.planMonth,
                    planDay = plan.planDay,
                    estimatedAmountInr = plan.estimatedAmountPaise / 100.0,
                    actualAmountInr = plan.actualAmountPaise / 100.0,
                    isPurchased = plan.isPurchased,
                    needsPaymentUpdate = plan.needsPaymentUpdate,
                    note = plan.note,
                    createdAtMillis = plan.createdAtMillis
                )
            },
            milkCustomers = milkCustomers.map { customer ->
                BackupMilkCustomerDto(
                    legacyId = customer.id,
                    customerName = customer.customerName,
                    customerPhone = customer.customerPhone,
                    itemName = customer.itemName,
                    unitLabel = customer.unitLabel,
                    defaultQuantity = customer.defaultQuantity,
                    defaultRateInr = customer.defaultRatePaise / 100.0,
                    pricingMode = customer.pricingMode.id,
                    defaultFat = customer.defaultFat,
                    ratePerFatInr = customer.ratePerFatPaise / 100.0,
                    autoAddDaily = customer.autoAddDaily,
                    autoStartDateMillis = customer.autoStartDateMillis,
                    isActive = customer.isActive,
                    createdAtMillis = customer.createdAtMillis
                )
            },
            milkSaleEntries = milkSaleEntries.map { entry ->
                BackupMilkSaleEntryDto(
                    customerLegacyId = entry.customerId,
                    customerName = entry.customerName,
                    itemName = entry.itemName,
                    unitLabel = entry.unitLabel,
                    year = entry.year,
                    month = entry.month,
                    day = entry.day,
                    status = entry.status.id,
                    quantity = entry.quantity,
                    rateInr = entry.ratePaise / 100.0,
                    totalAmountInr = entry.totalAmountPaise / 100.0,
                    pricingMode = entry.pricingMode.id,
                    fatValue = entry.fatValue,
                    ratePerFatInr = entry.ratePerFatPaise / 100.0,
                    isAutoAdded = entry.isAutoAdded,
                    note = entry.note,
                    createdAtMillis = entry.createdAtMillis
                )
            },
            shopUdharEntries = shopUdharEntries.map { entry ->
                BackupShopUdharDto(
                    shopName = entry.shopName,
                    shopPhone = entry.shopPhone,
                    type = entry.type.id,
                    itemName = entry.itemName,
                    amountInr = entry.amountPaise / 100.0,
                    year = entry.year,
                    month = entry.month,
                    day = entry.day,
                    note = entry.note,
                    createdAtMillis = entry.createdAtMillis
                )
            },
            milkPurchasePlans = milkPurchasePlans.map { plan ->
                BackupMilkPurchasePlanDto(
                    legacyId = plan.id,
                    vendorName = plan.vendorName,
                    itemName = plan.itemName,
                    unitLabel = plan.unitLabel,
                    defaultQuantity = plan.defaultQuantity,
                    defaultRateInr = plan.defaultRatePaise / 100.0,
                    pricingMode = plan.pricingMode.id,
                    defaultFat = plan.defaultFat,
                    ratePerFatInr = plan.ratePerFatPaise / 100.0,
                    paymentModeId = plan.paymentMode.id,
                    autoAddToExpense = plan.autoAddToExpense,
                    startYear = plan.startYear,
                    startMonth = plan.startMonth,
                    startDay = plan.startDay,
                    isActive = plan.isActive,
                    createdAtMillis = plan.createdAtMillis
                )
            },
            milkPurchaseEntries = milkPurchaseEntries.map { entry ->
                BackupMilkPurchaseEntryDto(
                    planLegacyId = entry.planId,
                    vendorName = entry.vendorName,
                    itemName = entry.itemName,
                    unitLabel = entry.unitLabel,
                    year = entry.year,
                    month = entry.month,
                    day = entry.day,
                    status = entry.status.id,
                    quantity = entry.quantity,
                    rateInr = entry.ratePaise / 100.0,
                    totalAmountInr = entry.totalAmountPaise / 100.0,
                    pricingMode = entry.pricingMode.id,
                    fatValue = entry.fatValue,
                    ratePerFatInr = entry.ratePerFatPaise / 100.0,
                    paymentModeId = entry.paymentMode.id,
                    isAutoAdded = entry.isAutoAdded,
                    note = entry.note,
                    createdAtMillis = entry.createdAtMillis
                )
            },
            milkPayments = milkPayments.map { payment ->
                BackupMilkPaymentDto(
                    direction = payment.direction.id,
                    partyLegacyId = payment.partyId,
                    partyName = payment.partyName,
                    amountInr = payment.amountPaise / 100.0,
                    paymentModeId = payment.paymentMode.id,
                    year = payment.year,
                    month = payment.month,
                    day = payment.day,
                    note = payment.note,
                    createdAtMillis = payment.createdAtMillis
                )
            }
        )
        return backupAdapter.toJson(payload)
    }

    fun parseFromJson(rawJson: String): Result<ParsedBackupData> {
        return runCatching {
            val trimmed = rawJson.trim()
            require(trimmed.isNotEmpty()) { "Backup file is empty." }

            val payload = backupAdapter.fromJson(trimmed)
                ?: throw IllegalArgumentException("Invalid GharKhata JSON backup format.")

            val parsedTransactions = payload.transactions.mapNotNull { dto ->
                if (!dto.amountInr.isFinite() || dto.amountInr < 0.0) return@mapNotNull null
                val safeYear = dto.year.coerceIn(1990, 2100)
                val safeMonth = dto.month.coerceIn(1, 12)
                val maxDay = IndianFormatUtils.daysInMonth(safeYear, safeMonth)
                val safeDay = dto.day.coerceIn(1, maxDay)
                val txType = TransactionType.fromId(dto.type)
                val category = HouseholdCategory.fromId(dto.categoryId, fallbackType = txType)
                val normalizedType = category.type
                FamilyTransaction(
                    id = 0L,
                    type = normalizedType,
                    amountPaise = (dto.amountInr * 100.0).roundToLong().coerceAtLeast(0L),
                    category = category,
                    paymentMode = PaymentMode.fromId(dto.paymentModeId),
                    year = safeYear,
                    month = safeMonth,
                    day = safeDay,
                    dateMillis = IndianFormatUtils.ymdToUtcMillis(safeYear, safeMonth, safeDay),
                    note = dto.note.trim().take(160),
                    customerName = dto.customerName.trim().take(80),
                    createdAtMillis = if (dto.createdAtMillis > 0L) dto.createdAtMillis else System.currentTimeMillis()
                )
            }

            val parsedBudgets = payload.budgets.mapNotNull { dto ->
                if (!dto.monthlyLimitInr.isFinite() || dto.monthlyLimitInr <= 0.0) return@mapNotNull null
                val category = HouseholdCategory.fromId(dto.categoryId, fallbackType = TransactionType.EXPENSE)
                if (category.type != TransactionType.EXPENSE) return@mapNotNull null
                CategoryBudget(
                    category = category,
                    monthlyLimitPaise = (dto.monthlyLimitInr * 100.0).roundToLong().coerceAtLeast(100L)
                )
            }

            val parsedUdhar = payload.udharEntries.mapNotNull { dto ->
                val cleanCustomer = dto.customerName.trim().take(80)
                if (cleanCustomer.isEmpty() || !dto.amountInr.isFinite() || dto.amountInr <= 0.0) return@mapNotNull null
                val safeYear = dto.year.coerceIn(1990, 2100)
                val safeMonth = dto.month.coerceIn(1, 12)
                val maxDay = IndianFormatUtils.daysInMonth(safeYear, safeMonth)
                val safeDay = dto.day.coerceIn(1, maxDay)
                UdharEntry(
                    id = 0L,
                    customerName = cleanCustomer,
                    customerPhone = dto.customerPhone.trim().take(24),
                    type = UdharType.fromId(dto.type),
                    amountPaise = (dto.amountInr * 100.0).roundToLong().coerceAtLeast(1L),
                    year = safeYear,
                    month = safeMonth,
                    day = safeDay,
                    dateMillis = IndianFormatUtils.ymdToUtcMillis(safeYear, safeMonth, safeDay),
                    note = dto.note.trim().take(160),
                    createdAtMillis = if (dto.createdAtMillis > 0L) dto.createdAtMillis else System.currentTimeMillis()
                )
            }

            val parsedPlans = payload.nextDayPlans.mapNotNull { dto ->
                val cleanTitle = dto.title.trim().take(100)
                if (cleanTitle.isEmpty()) return@mapNotNull null
                val safeYear = dto.planYear.coerceIn(1990, 2100)
                val safeMonth = dto.planMonth.coerceIn(1, 12)
                val maxDay = IndianFormatUtils.daysInMonth(safeYear, safeMonth)
                val safeDay = dto.planDay.coerceIn(1, maxDay)
                val category = HouseholdCategory.fromId(dto.categoryId, fallbackType = TransactionType.EXPENSE)
                NextDayPlanItem(
                    id = 0L,
                    title = cleanTitle,
                    category = if (category.type == TransactionType.EXPENSE) category else HouseholdCategory.GROCERIES,
                    paymentMode = PaymentMode.fromId(dto.paymentModeId),
                    planYear = safeYear,
                    planMonth = safeMonth,
                    planDay = safeDay,
                    planDateMillis = IndianFormatUtils.ymdToUtcMillis(safeYear, safeMonth, safeDay),
                    estimatedAmountPaise = if (dto.estimatedAmountInr.isFinite() && dto.estimatedAmountInr > 0.0) {
                        (dto.estimatedAmountInr * 100.0).roundToLong()
                    } else 0L,
                    actualAmountPaise = if (dto.actualAmountInr.isFinite() && dto.actualAmountInr > 0.0) {
                        (dto.actualAmountInr * 100.0).roundToLong()
                    } else 0L,
                    isPurchased = dto.isPurchased,
                    needsPaymentUpdate = dto.needsPaymentUpdate,
                    linkedTransactionId = null,
                    note = dto.note.trim().take(160),
                    createdAtMillis = if (dto.createdAtMillis > 0L) dto.createdAtMillis else System.currentTimeMillis()
                )
            }

            val parsedMilkCustomers = payload.milkCustomers.mapNotNull { dto ->
                val cleanName = dto.customerName.trim().take(80)
                if (cleanName.isEmpty()) return@mapNotNull null
                val safeQty = if (dto.defaultQuantity.isFinite() && dto.defaultQuantity > 0.0) {
                    (dto.defaultQuantity * 100.0).roundToLong() / 100.0
                } else 1.0
                val safeRatePaise = if (dto.defaultRateInr.isFinite() && dto.defaultRateInr >= 0.0) {
                    (dto.defaultRateInr * 100.0).roundToLong()
                } else 0L
                val pricingMode = MilkPricingMode.fromId(dto.pricingMode)
                val safeFat = if (dto.defaultFat.isFinite() && dto.defaultFat > 0.0) {
                    (dto.defaultFat * 100.0).roundToLong() / 100.0
                } else 0.0
                val safeRatePerFatPaise = if (dto.ratePerFatInr.isFinite() && dto.ratePerFatInr >= 0.0) {
                    (dto.ratePerFatInr * 100.0).roundToLong()
                } else 0L
                MilkCustomer(
                    id = dto.legacyId,
                    customerName = cleanName,
                    customerPhone = dto.customerPhone.trim().take(24),
                    itemName = dto.itemName.trim().ifBlank { "Buffalo Milk" }.take(60),
                    unitLabel = dto.unitLabel.trim().ifBlank { "kg" }.take(16),
                    defaultQuantity = safeQty,
                    defaultRatePaise = safeRatePaise,
                    pricingMode = pricingMode,
                    defaultFat = safeFat,
                    ratePerFatPaise = safeRatePerFatPaise,
                    autoAddDaily = dto.autoAddDaily,
                    autoStartDateMillis = dto.autoStartDateMillis.coerceAtLeast(0L),
                    isActive = dto.isActive,
                    createdAtMillis = if (dto.createdAtMillis > 0L) dto.createdAtMillis else System.currentTimeMillis()
                )
            }

            val parsedMilkSales = payload.milkSaleEntries.mapNotNull { dto ->
                val cleanName = dto.customerName.trim().take(80)
                if (cleanName.isEmpty()) return@mapNotNull null
                val safeYear = dto.year.coerceIn(1990, 2100)
                val safeMonth = dto.month.coerceIn(1, 12)
                val maxDay = IndianFormatUtils.daysInMonth(safeYear, safeMonth)
                val safeDay = dto.day.coerceIn(1, maxDay)
                val status = MilkSaleStatus.fromId(dto.status)
                val safeQty = if (status == MilkSaleStatus.ABSENT) {
                    0.0
                } else if (dto.quantity.isFinite() && dto.quantity > 0.0) {
                    (dto.quantity * 100.0).roundToLong() / 100.0
                } else 0.0
                val safeRatePaise = if (dto.rateInr.isFinite() && dto.rateInr >= 0.0) {
                    (dto.rateInr * 100.0).roundToLong()
                } else 0L
                val safeTotalPaise = if (status == MilkSaleStatus.ABSENT) {
                    0L
                } else if (dto.totalAmountInr.isFinite() && dto.totalAmountInr >= 0.0) {
                    (dto.totalAmountInr * 100.0).roundToLong()
                } else {
                    IndianFormatUtils.computeSaleAmountPaise(safeQty, safeRatePaise)
                }
                val pricingMode = MilkPricingMode.fromId(dto.pricingMode)
                val safeFat = if (dto.fatValue.isFinite() && dto.fatValue > 0.0) {
                    (dto.fatValue * 100.0).roundToLong() / 100.0
                } else 0.0
                val safeRatePerFatPaise = if (dto.ratePerFatInr.isFinite() && dto.ratePerFatInr >= 0.0) {
                    (dto.ratePerFatInr * 100.0).roundToLong()
                } else 0L
                MilkSaleEntry(
                    id = 0L,
                    customerId = dto.customerLegacyId,
                    customerName = cleanName,
                    itemName = dto.itemName.trim().ifBlank { "Buffalo Milk" }.take(60),
                    unitLabel = dto.unitLabel.trim().ifBlank { "kg" }.take(16),
                    year = safeYear,
                    month = safeMonth,
                    day = safeDay,
                    dateMillis = IndianFormatUtils.ymdToUtcMillis(safeYear, safeMonth, safeDay),
                    status = status,
                    quantity = safeQty,
                    ratePaise = safeRatePaise,
                    totalAmountPaise = safeTotalPaise,
                    pricingMode = pricingMode,
                    fatValue = safeFat,
                    ratePerFatPaise = safeRatePerFatPaise,
                    isAutoAdded = dto.isAutoAdded,
                    note = dto.note.trim().take(160),
                    createdAtMillis = if (dto.createdAtMillis > 0L) dto.createdAtMillis else System.currentTimeMillis()
                )
            }

            val parsedShopUdhar = payload.shopUdharEntries.mapNotNull { dto ->
                val cleanShop = dto.shopName.trim().take(80)
                if (cleanShop.isEmpty() || !dto.amountInr.isFinite() || dto.amountInr <= 0.0) return@mapNotNull null
                val safeYear = dto.year.coerceIn(1990, 2100)
                val safeMonth = dto.month.coerceIn(1, 12)
                val maxDay = IndianFormatUtils.daysInMonth(safeYear, safeMonth)
                val safeDay = dto.day.coerceIn(1, maxDay)
                ShopUdharEntry(
                    id = 0L,
                    shopName = cleanShop,
                    shopPhone = dto.shopPhone.trim().take(24),
                    type = ShopUdharType.fromId(dto.type),
                    itemName = dto.itemName.trim().take(160),
                    amountPaise = (dto.amountInr * 100.0).roundToLong().coerceAtLeast(1L),
                    year = safeYear,
                    month = safeMonth,
                    day = safeDay,
                    dateMillis = IndianFormatUtils.ymdToUtcMillis(safeYear, safeMonth, safeDay),
                    note = dto.note.trim().take(160),
                    createdAtMillis = if (dto.createdAtMillis > 0L) dto.createdAtMillis else System.currentTimeMillis()
                )
            }

            val parsedMilkPurchasePlans = payload.milkPurchasePlans.mapNotNull { dto ->
                val cleanVendor = dto.vendorName.trim().take(80)
                if (cleanVendor.isEmpty()) return@mapNotNull null
                val safeQty = if (dto.defaultQuantity.isFinite() && dto.defaultQuantity > 0.0) {
                    (dto.defaultQuantity * 100.0).roundToLong() / 100.0
                } else 1.0
                val safeRatePaise = if (dto.defaultRateInr.isFinite() && dto.defaultRateInr >= 0.0) {
                    (dto.defaultRateInr * 100.0).roundToLong()
                } else 0L
                val pricingMode = MilkPricingMode.fromId(dto.pricingMode)
                val safeFat = if (dto.defaultFat.isFinite() && dto.defaultFat > 0.0) {
                    (dto.defaultFat * 100.0).roundToLong() / 100.0
                } else 0.0
                val safeRatePerFatPaise = if (dto.ratePerFatInr.isFinite() && dto.ratePerFatInr >= 0.0) {
                    (dto.ratePerFatInr * 100.0).roundToLong()
                } else 0L
                val safeYear = dto.startYear.coerceIn(1990, 2100)
                val safeMonth = dto.startMonth.coerceIn(1, 12)
                val maxDay = IndianFormatUtils.daysInMonth(safeYear, safeMonth)
                val safeDay = dto.startDay.coerceIn(1, maxDay)
                MilkPurchasePlan(
                    id = dto.legacyId,
                    vendorName = cleanVendor,
                    itemName = dto.itemName.trim().ifBlank { "Buffalo Milk" }.take(60),
                    unitLabel = dto.unitLabel.trim().ifBlank { "kg" }.take(16),
                    defaultQuantity = safeQty,
                    defaultRatePaise = safeRatePaise,
                    pricingMode = pricingMode,
                    defaultFat = safeFat,
                    ratePerFatPaise = safeRatePerFatPaise,
                    paymentMode = PaymentMode.fromId(dto.paymentModeId),
                    autoAddToExpense = dto.autoAddToExpense,
                    startYear = safeYear,
                    startMonth = safeMonth,
                    startDay = safeDay,
                    startDateMillis = IndianFormatUtils.ymdToUtcMillis(safeYear, safeMonth, safeDay),
                    isActive = dto.isActive,
                    createdAtMillis = if (dto.createdAtMillis > 0L) dto.createdAtMillis else System.currentTimeMillis()
                )
            }

            val parsedMilkPurchaseEntries = payload.milkPurchaseEntries.mapNotNull { dto ->
                val cleanVendor = dto.vendorName.trim().take(80)
                if (cleanVendor.isEmpty()) return@mapNotNull null
                val safeYear = dto.year.coerceIn(1990, 2100)
                val safeMonth = dto.month.coerceIn(1, 12)
                val maxDay = IndianFormatUtils.daysInMonth(safeYear, safeMonth)
                val safeDay = dto.day.coerceIn(1, maxDay)
                val status = MilkSaleStatus.fromId(dto.status)
                val safeQty = if (status == MilkSaleStatus.ABSENT) {
                    0.0
                } else if (dto.quantity.isFinite() && dto.quantity > 0.0) {
                    (dto.quantity * 100.0).roundToLong() / 100.0
                } else 0.0
                val safeRatePaise = if (dto.rateInr.isFinite() && dto.rateInr >= 0.0) {
                    (dto.rateInr * 100.0).roundToLong()
                } else 0L
                val safeTotalPaise = if (status == MilkSaleStatus.ABSENT) {
                    0L
                } else if (dto.totalAmountInr.isFinite() && dto.totalAmountInr >= 0.0) {
                    (dto.totalAmountInr * 100.0).roundToLong()
                } else {
                    IndianFormatUtils.computeSaleAmountPaise(safeQty, safeRatePaise)
                }
                val pricingMode = MilkPricingMode.fromId(dto.pricingMode)
                val safeFat = if (dto.fatValue.isFinite() && dto.fatValue > 0.0) {
                    (dto.fatValue * 100.0).roundToLong() / 100.0
                } else 0.0
                val safeRatePerFatPaise = if (dto.ratePerFatInr.isFinite() && dto.ratePerFatInr >= 0.0) {
                    (dto.ratePerFatInr * 100.0).roundToLong()
                } else 0L
                MilkPurchaseEntry(
                    id = 0L,
                    planId = dto.planLegacyId,
                    vendorName = cleanVendor,
                    itemName = dto.itemName.trim().ifBlank { "Buffalo Milk" }.take(60),
                    unitLabel = dto.unitLabel.trim().ifBlank { "kg" }.take(16),
                    year = safeYear,
                    month = safeMonth,
                    day = safeDay,
                    dateMillis = IndianFormatUtils.ymdToUtcMillis(safeYear, safeMonth, safeDay),
                    status = status,
                    quantity = safeQty,
                    ratePaise = safeRatePaise,
                    totalAmountPaise = safeTotalPaise,
                    pricingMode = pricingMode,
                    fatValue = safeFat,
                    ratePerFatPaise = safeRatePerFatPaise,
                    paymentMode = PaymentMode.fromId(dto.paymentModeId),
                    linkedTransactionId = null,
                    isAutoAdded = dto.isAutoAdded,
                    note = dto.note.trim().take(160),
                    createdAtMillis = if (dto.createdAtMillis > 0L) dto.createdAtMillis else System.currentTimeMillis()
                )
            }

            val parsedMilkPayments = payload.milkPayments.mapNotNull { dto ->
                val cleanParty = dto.partyName.trim().take(80)
                if (cleanParty.isEmpty() || !dto.amountInr.isFinite() || dto.amountInr <= 0.0) return@mapNotNull null
                val safeYear = dto.year.coerceIn(1990, 2100)
                val safeMonth = dto.month.coerceIn(1, 12)
                val maxDay = IndianFormatUtils.daysInMonth(safeYear, safeMonth)
                val safeDay = dto.day.coerceIn(1, maxDay)
                MilkPayment(
                    id = 0L,
                    direction = MilkPaymentDirection.fromId(dto.direction),
                    partyId = dto.partyLegacyId,
                    partyName = cleanParty,
                    amountPaise = (dto.amountInr * 100.0).roundToLong().coerceAtLeast(1L),
                    paymentMode = PaymentMode.fromId(dto.paymentModeId),
                    year = safeYear,
                    month = safeMonth,
                    day = safeDay,
                    dateMillis = IndianFormatUtils.ymdToUtcMillis(safeYear, safeMonth, safeDay),
                    linkedTransactionId = null,
                    note = dto.note.trim().take(160),
                    createdAtMillis = if (dto.createdAtMillis > 0L) dto.createdAtMillis else System.currentTimeMillis()
                )
            }

            ParsedBackupData(
                transactions = parsedTransactions,
                budgets = parsedBudgets,
                udharEntries = parsedUdhar,
                nextDayPlans = parsedPlans,
                milkCustomers = parsedMilkCustomers,
                milkSaleEntries = parsedMilkSales,
                shopUdharEntries = parsedShopUdhar,
                milkPurchasePlans = parsedMilkPurchasePlans,
                milkPurchaseEntries = parsedMilkPurchaseEntries,
                milkPayments = parsedMilkPayments
            )
        }
    }

    fun exportToCsv(transactions: List<FamilyTransaction>): String {
        val sb = StringBuilder()
        sb.append('\uFEFF')
        sb.appendLine("Date,Type,Category,Customer,Payment Mode,Amount (INR),Formatted INR,Note")
        transactions.sortedWith(compareByDescending<FamilyTransaction> { it.dateMillis }.thenByDescending { it.id })
            .forEach { tx ->
                val isoDate = String.format(Locale.US, "%04d-%02d-%02d", tx.year, tx.month, tx.day)
                val amountNumeric = String.format(Locale.US, "%.2f", tx.amountPaise / 100.0)
                val formatted = IndianFormatUtils.formatInr(tx.amountPaise)
                val row = listOf(
                    isoDate,
                    "${tx.type.label} (${tx.type.hinglishLabel})",
                    tx.category.displayName,
                    tx.customerName,
                    tx.paymentMode.label,
                    amountNumeric,
                    formatted,
                    tx.note
                ).joinToString(",") { escapeCsv(it) }
                sb.appendLine(row)
            }
        return sb.toString()
    }

    private fun escapeCsv(value: String): String {
        val needsQuoting = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        if (!needsQuoting) return value
        return "\"${value.replace("\"", "\"\"")}\""
    }
}
