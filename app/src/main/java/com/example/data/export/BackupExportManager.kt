package com.example.data.export

import com.example.model.CategoryBudget
import com.example.model.FamilyTransaction
import com.example.model.HouseholdCategory
import com.example.model.PaymentMode
import com.example.model.TransactionType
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
    val createdAtMillis: Long = System.currentTimeMillis()
)

@JsonClass(generateAdapter = true)
data class BackupBudgetDto(
    val categoryId: String,
    val monthlyLimitInr: Double
)

@JsonClass(generateAdapter = true)
data class GharKhataBackupPayload(
    val app: String = "GharKhata",
    val schemaVersion: Int = 1,
    val currency: String = "INR",
    val exportedAtMillis: Long = System.currentTimeMillis(),
    val transactions: List<BackupTransactionDto> = emptyList(),
    val budgets: List<BackupBudgetDto> = emptyList()
)

data class ParsedBackupData(
    val transactions: List<FamilyTransaction>,
    val budgets: List<CategoryBudget>
)

class BackupExportManager {
    private val moshi: Moshi = Moshi.Builder().build()
    private val backupAdapter = moshi.adapter(GharKhataBackupPayload::class.java).indent("  ")

    fun exportToJson(
        transactions: List<FamilyTransaction>,
        budgets: List<CategoryBudget>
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
                    createdAtMillis = tx.createdAtMillis
                )
            },
            budgets = budgets.map { budget ->
                BackupBudgetDto(
                    categoryId = budget.category.id,
                    monthlyLimitInr = budget.monthlyLimitPaise / 100.0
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
                if (!dto.amountInr.isFinite() || dto.amountInr <= 0.0) return@mapNotNull null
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
                    amountPaise = (dto.amountInr * 100.0).roundToLong().coerceAtLeast(1L),
                    category = category,
                    paymentMode = PaymentMode.fromId(dto.paymentModeId),
                    year = safeYear,
                    month = safeMonth,
                    day = safeDay,
                    dateMillis = IndianFormatUtils.ymdToUtcMillis(safeYear, safeMonth, safeDay),
                    note = dto.note.trim().take(160),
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

            ParsedBackupData(
                transactions = parsedTransactions,
                budgets = parsedBudgets
            )
        }
    }

    fun exportToCsv(transactions: List<FamilyTransaction>): String {
        val sb = StringBuilder()
        // UTF-8 BOM so Microsoft Excel and Google Sheets preserve UTF-8 symbols & Hinglish text cleanly.
        sb.append('\uFEFF')
        sb.appendLine("Date,Type,Category,Payment Mode,Amount (INR),Formatted INR,Note")
        transactions.sortedWith(compareByDescending<FamilyTransaction> { it.dateMillis }.thenByDescending { it.id })
            .forEach { tx ->
                val isoDate = String.format(Locale.US, "%04d-%02d-%02d", tx.year, tx.month, tx.day)
                val amountNumeric = String.format(Locale.US, "%.2f", tx.amountPaise / 100.0)
                val formatted = IndianFormatUtils.formatInr(tx.amountPaise)
                val row = listOf(
                    isoDate,
                    "${tx.type.label} (${tx.type.hinglishLabel})",
                    tx.category.displayName,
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
