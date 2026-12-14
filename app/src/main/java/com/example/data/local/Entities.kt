package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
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

@Entity(
    tableName = "transactions",
    indices = [
        Index(value = ["year", "month"]),
        Index(value = ["dateMillis"])
    ]
)
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val type: String,
    val amountPaise: Long,
    val categoryId: String,
    val paymentModeId: String,
    val year: Int,
    val month: Int,
    val day: Int,
    val dateMillis: Long,
    val note: String,
    val customerName: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "category_budgets")
data class CategoryBudgetEntity(
    @PrimaryKey val categoryId: String,
    val monthlyLimitPaise: Long,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "udhar_entries",
    indices = [
        Index(value = ["customerName"]),
        Index(value = ["dateMillis"])
    ]
)
data class UdharEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val customerName: String,
    val customerPhone: String = "",
    val type: String,
    val amountPaise: Long,
    val year: Int,
    val month: Int,
    val day: Int,
    val dateMillis: Long,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "next_day_plans",
    indices = [
        Index(value = ["planDateMillis"]),
        Index(value = ["linkedTransactionId"])
    ]
)
data class NextDayPlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val title: String,
    val categoryId: String,
    val paymentModeId: String,
    val planYear: Int,
    val planMonth: Int,
    val planDay: Int,
    val planDateMillis: Long,
    val estimatedAmountPaise: Long = 0L,
    val actualAmountPaise: Long = 0L,
    val isPurchased: Boolean = false,
    val needsPaymentUpdate: Boolean = false,
    val linkedTransactionId: Long? = null,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "milk_customers",
    indices = [
        Index(value = ["customerName"])
    ]
)
data class MilkCustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val customerName: String,
    val customerPhone: String = "",
    val itemName: String = "Buffalo Milk",
    val unitLabel: String = "kg",
    val defaultQuantity: Double = 1.0,
    val defaultRatePaise: Long = 7000L,
    val pricingMode: String = MilkPricingMode.FIXED.id,
    val defaultFat: Double = 0.0,
    val ratePerFatPaise: Long = 0L,
    val autoAddDaily: Boolean = true,
    val autoStartDateMillis: Long = 0L,
    val isActive: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "milk_sale_entries",
    indices = [
        Index(value = ["customerId", "year", "month", "day"], unique = true),
        Index(value = ["dateMillis"]),
        Index(value = ["year", "month"])
    ]
)
data class MilkSaleEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val customerId: Long,
    val customerName: String,
    val itemName: String = "Buffalo Milk",
    val unitLabel: String = "kg",
    val year: Int,
    val month: Int,
    val day: Int,
    val dateMillis: Long,
    val status: String = MilkSaleStatus.DELIVERED.id,
    val quantity: Double = 0.0,
    val ratePaise: Long = 0L,
    val totalAmountPaise: Long = 0L,
    val pricingMode: String = MilkPricingMode.FIXED.id,
    val fatValue: Double = 0.0,
    val ratePerFatPaise: Long = 0L,
    val isAutoAdded: Boolean = false,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "shop_udhar_entries",
    indices = [
        Index(value = ["shopName"]),
        Index(value = ["dateMillis"])
    ]
)
data class ShopUdharEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val shopName: String,
    val shopPhone: String = "",
    val type: String = ShopUdharType.BOUGHT.id,
    val itemName: String = "",
    val amountPaise: Long,
    val year: Int,
    val month: Int,
    val day: Int,
    val dateMillis: Long,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "milk_purchase_plans",
    indices = [
        Index(value = ["vendorName"])
    ]
)
data class MilkPurchasePlanEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val vendorName: String,
    val itemName: String = "Buffalo Milk",
    val unitLabel: String = "kg",
    val defaultQuantity: Double = 1.0,
    val defaultRatePaise: Long = 7000L,
    val pricingMode: String = MilkPricingMode.FIXED.id,
    val defaultFat: Double = 0.0,
    val ratePerFatPaise: Long = 0L,
    val paymentModeId: String = PaymentMode.CASH.id,
    val autoAddToExpense: Boolean = true,
    val startYear: Int,
    val startMonth: Int,
    val startDay: Int,
    val startDateMillis: Long,
    val isActive: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "milk_purchase_entries",
    indices = [
        Index(value = ["planId", "year", "month", "day"], unique = true),
        Index(value = ["dateMillis"]),
        Index(value = ["linkedTransactionId"])
    ]
)
data class MilkPurchaseEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val planId: Long,
    val vendorName: String,
    val itemName: String = "Buffalo Milk",
    val unitLabel: String = "kg",
    val year: Int,
    val month: Int,
    val day: Int,
    val dateMillis: Long,
    val status: String = MilkSaleStatus.DELIVERED.id,
    val quantity: Double = 0.0,
    val ratePaise: Long = 0L,
    val totalAmountPaise: Long = 0L,
    val pricingMode: String = MilkPricingMode.FIXED.id,
    val fatValue: Double = 0.0,
    val ratePerFatPaise: Long = 0L,
    val paymentModeId: String = PaymentMode.CASH.id,
    val linkedTransactionId: Long? = null,
    val isAutoAdded: Boolean = false,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "milk_payments",
    indices = [
        Index(value = ["direction", "partyId"]),
        Index(value = ["dateMillis"]),
        Index(value = ["linkedTransactionId"])
    ]
)
data class MilkPaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val direction: String,
    val partyId: Long,
    val partyName: String,
    val amountPaise: Long,
    val paymentModeId: String = PaymentMode.CASH.id,
    val year: Int,
    val month: Int,
    val day: Int,
    val dateMillis: Long,
    val linkedTransactionId: Long? = null,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

fun TransactionEntity.toDomain(): FamilyTransaction {
    val txType = TransactionType.fromId(type)
    return FamilyTransaction(
        id = id,
        type = txType,
        amountPaise = amountPaise,
        category = HouseholdCategory.fromId(categoryId, fallbackType = txType),
        paymentMode = PaymentMode.fromId(paymentModeId),
        year = year,
        month = month,
        day = day,
        dateMillis = dateMillis,
        note = note,
        customerName = customerName,
        createdAtMillis = createdAtMillis
    )
}

fun FamilyTransaction.toEntity(): TransactionEntity = TransactionEntity(
    id = id,
    type = type.id,
    amountPaise = amountPaise,
    categoryId = category.id,
    paymentModeId = paymentMode.id,
    year = year,
    month = month,
    day = day,
    dateMillis = dateMillis,
    note = note,
    customerName = customerName,
    createdAtMillis = createdAtMillis
)

fun CategoryBudgetEntity.toDomain(): CategoryBudget = CategoryBudget(
    category = HouseholdCategory.fromId(categoryId, TransactionType.EXPENSE),
    monthlyLimitPaise = monthlyLimitPaise
)

fun UdharEntryEntity.toDomain(): UdharEntry = UdharEntry(
    id = id,
    customerName = customerName,
    customerPhone = customerPhone,
    type = UdharType.fromId(type),
    amountPaise = amountPaise,
    year = year,
    month = month,
    day = day,
    dateMillis = dateMillis,
    note = note,
    createdAtMillis = createdAtMillis
)

fun UdharEntry.toEntity(): UdharEntryEntity = UdharEntryEntity(
    id = id,
    customerName = customerName,
    customerPhone = customerPhone,
    type = type.id,
    amountPaise = amountPaise,
    year = year,
    month = month,
    day = day,
    dateMillis = dateMillis,
    note = note,
    createdAtMillis = createdAtMillis
)

fun NextDayPlanEntity.toDomain(): NextDayPlanItem = NextDayPlanItem(
    id = id,
    title = title,
    category = HouseholdCategory.fromId(categoryId, TransactionType.EXPENSE),
    paymentMode = PaymentMode.fromId(paymentModeId),
    planYear = planYear,
    planMonth = planMonth,
    planDay = planDay,
    planDateMillis = planDateMillis,
    estimatedAmountPaise = estimatedAmountPaise,
    actualAmountPaise = actualAmountPaise,
    isPurchased = isPurchased,
    needsPaymentUpdate = needsPaymentUpdate,
    linkedTransactionId = linkedTransactionId,
    note = note,
    createdAtMillis = createdAtMillis
)

fun NextDayPlanItem.toEntity(): NextDayPlanEntity = NextDayPlanEntity(
    id = id,
    title = title,
    categoryId = category.id,
    paymentModeId = paymentMode.id,
    planYear = planYear,
    planMonth = planMonth,
    planDay = planDay,
    planDateMillis = planDateMillis,
    estimatedAmountPaise = estimatedAmountPaise,
    actualAmountPaise = actualAmountPaise,
    isPurchased = isPurchased,
    needsPaymentUpdate = needsPaymentUpdate,
    linkedTransactionId = linkedTransactionId,
    note = note,
    createdAtMillis = createdAtMillis
)

fun MilkCustomerEntity.toDomain(): MilkCustomer = MilkCustomer(
    id = id,
    customerName = customerName,
    customerPhone = customerPhone,
    itemName = itemName,
    unitLabel = unitLabel,
    defaultQuantity = defaultQuantity,
    defaultRatePaise = defaultRatePaise,
    pricingMode = MilkPricingMode.fromId(pricingMode),
    defaultFat = defaultFat,
    ratePerFatPaise = ratePerFatPaise,
    autoAddDaily = autoAddDaily,
    autoStartDateMillis = autoStartDateMillis,
    isActive = isActive,
    createdAtMillis = createdAtMillis
)

fun MilkCustomer.toEntity(): MilkCustomerEntity = MilkCustomerEntity(
    id = id,
    customerName = customerName,
    customerPhone = customerPhone,
    itemName = itemName,
    unitLabel = unitLabel,
    defaultQuantity = defaultQuantity,
    defaultRatePaise = defaultRatePaise,
    pricingMode = pricingMode.id,
    defaultFat = defaultFat,
    ratePerFatPaise = ratePerFatPaise,
    autoAddDaily = autoAddDaily,
    autoStartDateMillis = autoStartDateMillis,
    isActive = isActive,
    createdAtMillis = createdAtMillis
)

fun MilkSaleEntryEntity.toDomain(): MilkSaleEntry = MilkSaleEntry(
    id = id,
    customerId = customerId,
    customerName = customerName,
    itemName = itemName,
    unitLabel = unitLabel,
    year = year,
    month = month,
    day = day,
    dateMillis = dateMillis,
    status = MilkSaleStatus.fromId(status),
    quantity = quantity,
    ratePaise = ratePaise,
    totalAmountPaise = totalAmountPaise,
    pricingMode = MilkPricingMode.fromId(pricingMode),
    fatValue = fatValue,
    ratePerFatPaise = ratePerFatPaise,
    isAutoAdded = isAutoAdded,
    note = note,
    createdAtMillis = createdAtMillis
)

fun MilkSaleEntry.toEntity(): MilkSaleEntryEntity = MilkSaleEntryEntity(
    id = id,
    customerId = customerId,
    customerName = customerName,
    itemName = itemName,
    unitLabel = unitLabel,
    year = year,
    month = month,
    day = day,
    dateMillis = dateMillis,
    status = status.id,
    quantity = quantity,
    ratePaise = ratePaise,
    totalAmountPaise = totalAmountPaise,
    pricingMode = pricingMode.id,
    fatValue = fatValue,
    ratePerFatPaise = ratePerFatPaise,
    isAutoAdded = isAutoAdded,
    note = note,
    createdAtMillis = createdAtMillis
)

fun ShopUdharEntryEntity.toDomain(): ShopUdharEntry = ShopUdharEntry(
    id = id,
    shopName = shopName,
    shopPhone = shopPhone,
    type = ShopUdharType.fromId(type),
    itemName = itemName,
    amountPaise = amountPaise,
    year = year,
    month = month,
    day = day,
    dateMillis = dateMillis,
    note = note,
    createdAtMillis = createdAtMillis
)

fun ShopUdharEntry.toEntity(): ShopUdharEntryEntity = ShopUdharEntryEntity(
    id = id,
    shopName = shopName,
    shopPhone = shopPhone,
    type = type.id,
    itemName = itemName,
    amountPaise = amountPaise,
    year = year,
    month = month,
    day = day,
    dateMillis = dateMillis,
    note = note,
    createdAtMillis = createdAtMillis
)

fun MilkPurchasePlanEntity.toDomain(): MilkPurchasePlan = MilkPurchasePlan(
    id = id,
    vendorName = vendorName,
    itemName = itemName,
    unitLabel = unitLabel,
    defaultQuantity = defaultQuantity,
    defaultRatePaise = defaultRatePaise,
    pricingMode = MilkPricingMode.fromId(pricingMode),
    defaultFat = defaultFat,
    ratePerFatPaise = ratePerFatPaise,
    paymentMode = PaymentMode.fromId(paymentModeId),
    autoAddToExpense = autoAddToExpense,
    startYear = startYear,
    startMonth = startMonth,
    startDay = startDay,
    startDateMillis = startDateMillis,
    isActive = isActive,
    createdAtMillis = createdAtMillis
)

fun MilkPurchasePlan.toEntity(): MilkPurchasePlanEntity = MilkPurchasePlanEntity(
    id = id,
    vendorName = vendorName,
    itemName = itemName,
    unitLabel = unitLabel,
    defaultQuantity = defaultQuantity,
    defaultRatePaise = defaultRatePaise,
    pricingMode = pricingMode.id,
    defaultFat = defaultFat,
    ratePerFatPaise = ratePerFatPaise,
    paymentModeId = paymentMode.id,
    autoAddToExpense = autoAddToExpense,
    startYear = startYear,
    startMonth = startMonth,
    startDay = startDay,
    startDateMillis = startDateMillis,
    isActive = isActive,
    createdAtMillis = createdAtMillis
)

fun MilkPurchaseEntryEntity.toDomain(): MilkPurchaseEntry = MilkPurchaseEntry(
    id = id,
    planId = planId,
    vendorName = vendorName,
    itemName = itemName,
    unitLabel = unitLabel,
    year = year,
    month = month,
    day = day,
    dateMillis = dateMillis,
    status = MilkSaleStatus.fromId(status),
    quantity = quantity,
    ratePaise = ratePaise,
    totalAmountPaise = totalAmountPaise,
    pricingMode = MilkPricingMode.fromId(pricingMode),
    fatValue = fatValue,
    ratePerFatPaise = ratePerFatPaise,
    paymentMode = PaymentMode.fromId(paymentModeId),
    linkedTransactionId = linkedTransactionId,
    isAutoAdded = isAutoAdded,
    note = note,
    createdAtMillis = createdAtMillis
)

fun MilkPurchaseEntry.toEntity(): MilkPurchaseEntryEntity = MilkPurchaseEntryEntity(
    id = id,
    planId = planId,
    vendorName = vendorName,
    itemName = itemName,
    unitLabel = unitLabel,
    year = year,
    month = month,
    day = day,
    dateMillis = dateMillis,
    status = status.id,
    quantity = quantity,
    ratePaise = ratePaise,
    totalAmountPaise = totalAmountPaise,
    pricingMode = pricingMode.id,
    fatValue = fatValue,
    ratePerFatPaise = ratePerFatPaise,
    paymentModeId = paymentMode.id,
    linkedTransactionId = linkedTransactionId,
    isAutoAdded = isAutoAdded,
    note = note,
    createdAtMillis = createdAtMillis
)

fun MilkPaymentEntity.toDomain(): MilkPayment = MilkPayment(
    id = id,
    direction = MilkPaymentDirection.fromId(direction),
    partyId = partyId,
    partyName = partyName,
    amountPaise = amountPaise,
    paymentMode = PaymentMode.fromId(paymentModeId),
    year = year,
    month = month,
    day = day,
    dateMillis = dateMillis,
    linkedTransactionId = linkedTransactionId,
    note = note,
    createdAtMillis = createdAtMillis
)

fun MilkPayment.toEntity(): MilkPaymentEntity = MilkPaymentEntity(
    id = id,
    direction = direction.id,
    partyId = partyId,
    partyName = partyName,
    amountPaise = amountPaise,
    paymentModeId = paymentMode.id,
    year = year,
    month = month,
    day = day,
    dateMillis = dateMillis,
    linkedTransactionId = linkedTransactionId,
    note = note,
    createdAtMillis = createdAtMillis
)

