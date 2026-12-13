package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.model.CategoryBudget
import com.example.model.FamilyTransaction
import com.example.model.HouseholdCategory
import com.example.model.NextDayPlanItem
import com.example.model.PaymentMode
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
