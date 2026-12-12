package com.example.data.local

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey
import com.example.model.CategoryBudget
import com.example.model.FamilyTransaction
import com.example.model.HouseholdCategory
import com.example.model.PaymentMode
import com.example.model.TransactionType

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
    val createdAtMillis: Long = System.currentTimeMillis()
)

@Entity(tableName = "category_budgets")
data class CategoryBudgetEntity(
    @PrimaryKey val categoryId: String,
    val monthlyLimitPaise: Long,
    val updatedAtMillis: Long = System.currentTimeMillis()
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
    createdAtMillis = createdAtMillis
)

fun CategoryBudgetEntity.toDomain(): CategoryBudget = CategoryBudget(
    category = HouseholdCategory.fromId(categoryId, TransactionType.EXPENSE),
    monthlyLimitPaise = monthlyLimitPaise
)
