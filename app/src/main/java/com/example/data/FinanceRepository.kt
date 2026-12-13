package com.example.data

import androidx.room.withTransaction
import com.example.data.export.BackupExportManager
import com.example.data.export.ParsedBackupData
import com.example.data.local.AppDatabase
import com.example.data.local.CategoryBudgetEntity
import com.example.data.local.TransactionEntity
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.model.CategoryBudget
import com.example.model.FamilyTransaction
import com.example.model.HouseholdCategory
import com.example.model.NextDayPlanItem
import com.example.model.PaymentMode
import com.example.model.TransactionType
import com.example.model.UdharEntry
import com.example.util.IndianFormatUtils
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FinanceRepository(
    private val database: AppDatabase,
    private val backupExportManager: BackupExportManager = BackupExportManager()
) {
    private val transactionDao = database.transactionDao()
    private val budgetDao = database.budgetDao()
    private val udharDao = database.udharDao()
    private val nextDayPlanDao = database.nextDayPlanDao()

    val allTransactions: Flow<List<FamilyTransaction>> =
        transactionDao.observeAllTransactions().map { list -> list.map { it.toDomain() } }

    val allBudgets: Flow<List<CategoryBudget>> =
        budgetDao.observeAllBudgets().map { list -> list.map { it.toDomain() } }

    val allUdharEntries: Flow<List<UdharEntry>> =
        udharDao.observeAllUdhar().map { list -> list.map { it.toDomain() } }

    val allNextDayPlans: Flow<List<NextDayPlanItem>> =
        nextDayPlanDao.observeAllPlans().map { list -> list.map { it.toDomain() } }

    /**
     * Saves or updates a transaction. If this transaction is linked to a Next Day Plan item,
     * automatically updates that plan item in place (2-way sync without deleting).
     * Returns the linked plan item's ID if its payment update was completed.
     */
    suspend fun saveTransaction(transaction: FamilyTransaction): Long? {
        return database.withTransaction {
            if (transaction.id == 0L) {
                transactionDao.insertTransaction(transaction.toEntity())
                null
            } else {
                transactionDao.updateTransaction(transaction.toEntity())
                val linkedPlan = nextDayPlanDao.getPlanByLinkedTransactionId(transaction.id)
                if (linkedPlan != null) {
                    val paymentCompleted = transaction.amountPaise > 0L
                    nextDayPlanDao.updatePlan(
                        linkedPlan.copy(
                            categoryId = transaction.category.id,
                            paymentModeId = transaction.paymentMode.id,
                            actualAmountPaise = transaction.amountPaise,
                            needsPaymentUpdate = if (paymentCompleted) false else linkedPlan.needsPaymentUpdate
                        )
                    )
                    if (paymentCompleted) linkedPlan.id else null
                } else {
                    null
                }
            }
        }
    }

    suspend fun deleteTransaction(id: Long) {
        database.withTransaction {
            val linkedPlan = nextDayPlanDao.getPlanByLinkedTransactionId(id)
            if (linkedPlan != null) {
                nextDayPlanDao.updatePlan(
                    linkedPlan.copy(
                        linkedTransactionId = null,
                        isPurchased = false,
                        needsPaymentUpdate = false,
                        actualAmountPaise = 0L
                    )
                )
            }
            transactionDao.deleteTransactionById(id)
        }
    }

    suspend fun saveUdharEntry(entry: UdharEntry) {
        if (entry.id == 0L) {
            udharDao.insertUdhar(entry.toEntity())
        } else {
            udharDao.updateUdhar(entry.toEntity())
        }
    }

    suspend fun deleteUdharEntry(id: Long) {
        udharDao.deleteUdharById(id)
    }

    /**
     * Creates or updates a Next Day Plan item. If the item is already purchased and linked
     * to a Kharcha entry, updates the linked Kharcha entry IN PLACE without deleting it.
     */
    suspend fun saveNextDayPlan(item: NextDayPlanItem): NextDayPlanItem {
        return database.withTransaction {
            if (item.id == 0L) {
                val newId = nextDayPlanDao.insertPlan(item.toEntity())
                item.copy(id = newId)
            } else {
                val existing = nextDayPlanDao.getPlanById(item.id)
                val merged = item.copy(
                    isPurchased = existing?.isPurchased ?: item.isPurchased,
                    needsPaymentUpdate = existing?.needsPaymentUpdate ?: item.needsPaymentUpdate,
                    linkedTransactionId = existing?.linkedTransactionId ?: item.linkedTransactionId,
                    actualAmountPaise = existing?.actualAmountPaise ?: item.actualAmountPaise
                )
                nextDayPlanDao.updatePlan(merged.toEntity())

                val linkedId = merged.linkedTransactionId
                if (merged.isPurchased && linkedId != null) {
                    val linkedTx = transactionDao.getTransactionById(linkedId)
                    if (linkedTx != null) {
                        val combinedNote = buildPlanExpenseNote(merged.title, merged.note)
                        transactionDao.updateTransaction(
                            linkedTx.copy(
                                categoryId = merged.category.id,
                                paymentModeId = merged.paymentMode.id,
                                note = combinedNote
                            )
                        )
                    }
                }
                merged
            }
        }
    }

    /**
     * Marks a planned household item as purchased ("Le Aaye") and automatically adds it
     * to Kharcha (or updates the existing linked Kharcha IN PLACE without deleting).
     * When exact price isn't known yet, saves the current estimate/₹0 and flags
     * needsPaymentUpdate = true so a Payment Update notification can remind the user.
     */
    suspend fun markPlanPurchasedAndSyncKharcha(
        planId: Long,
        amountPaise: Long,
        paymentMode: PaymentMode,
        needsPaymentUpdateLater: Boolean,
        noteOverride: String? = null
    ): NextDayPlanItem? {
        return database.withTransaction {
            val existing = nextDayPlanDao.getPlanById(planId) ?: return@withTransaction null
            val finalNote = noteOverride?.trim() ?: existing.note
            val combinedExpenseNote = buildPlanExpenseNote(existing.title, finalNote)
            val safeAmount = amountPaise.coerceAtLeast(0L)
            val today = IndianFormatUtils.todayYmd()
            val todayMillis = IndianFormatUtils.ymdToUtcMillis(today.year, today.month, today.day)

            val existingLinkedTx = existing.linkedTransactionId?.let { transactionDao.getTransactionById(it) }
            val linkedTxId = if (existingLinkedTx != null) {
                // Auto-update IN PLACE without deleting the transaction
                transactionDao.updateTransaction(
                    existingLinkedTx.copy(
                        amountPaise = safeAmount,
                        categoryId = existing.categoryId,
                        paymentModeId = paymentMode.id,
                        note = combinedExpenseNote
                    )
                )
                existingLinkedTx.id
            } else {
                // First time purchased -> auto-add to Kharcha
                transactionDao.insertTransaction(
                    TransactionEntity(
                        id = 0L,
                        type = TransactionType.EXPENSE.id,
                        amountPaise = safeAmount,
                        categoryId = existing.categoryId,
                        paymentModeId = paymentMode.id,
                        year = today.year,
                        month = today.month,
                        day = today.day,
                        dateMillis = todayMillis,
                        note = combinedExpenseNote,
                        customerName = ""
                    )
                )
            }

            val updatedEntity = existing.copy(
                paymentModeId = paymentMode.id,
                actualAmountPaise = safeAmount,
                isPurchased = true,
                needsPaymentUpdate = needsPaymentUpdateLater || safeAmount == 0L,
                linkedTransactionId = linkedTxId,
                note = finalNote
            )
            nextDayPlanDao.updatePlan(updatedEntity)
            updatedEntity.toDomain()
        }
    }

    suspend fun deleteNextDayPlan(id: Long) {
        nextDayPlanDao.deletePlanById(id)
    }

    suspend fun setCategoryBudget(category: HouseholdCategory, monthlyLimitPaise: Long) {
        if (monthlyLimitPaise <= 0L) {
            budgetDao.deleteBudget(category.id)
        } else {
            budgetDao.upsertBudget(
                CategoryBudgetEntity(
                    categoryId = category.id,
                    monthlyLimitPaise = monthlyLimitPaise,
                    updatedAtMillis = System.currentTimeMillis()
                )
            )
        }
    }

    suspend fun removeCategoryBudget(category: HouseholdCategory) {
        budgetDao.deleteBudget(category.id)
    }

    suspend fun exportJsonBackup(): String {
        val transactions = transactionDao.getAllTransactionsSnapshot().map { it.toDomain() }
        val budgets = budgetDao.getAllBudgetsSnapshot().map { it.toDomain() }
        val udhar = udharDao.getAllUdharSnapshot().map { it.toDomain() }
        val plans = nextDayPlanDao.getAllPlansSnapshot().map { it.toDomain() }
        return backupExportManager.exportToJson(transactions, budgets, udhar, plans)
    }

    suspend fun exportCsv(): String {
        val transactions = transactionDao.getAllTransactionsSnapshot().map { it.toDomain() }
        return backupExportManager.exportToCsv(transactions)
    }

    fun parseJsonBackup(rawJson: String): Result<ParsedBackupData> =
        backupExportManager.parseFromJson(rawJson)

    suspend fun applyRestoredBackup(data: ParsedBackupData, replaceExisting: Boolean) {
        database.withTransaction {
            if (replaceExisting) {
                transactionDao.deleteAllTransactions()
                budgetDao.deleteAllBudgets()
                udharDao.deleteAllUdhar()
                nextDayPlanDao.deleteAllPlans()
            }
            if (data.transactions.isNotEmpty()) {
                transactionDao.insertAll(data.transactions.map { it.copy(id = 0L).toEntity() })
            }
            if (data.budgets.isNotEmpty()) {
                budgetDao.upsertAll(
                    data.budgets.map {
                        CategoryBudgetEntity(
                            categoryId = it.category.id,
                            monthlyLimitPaise = it.monthlyLimitPaise,
                            updatedAtMillis = System.currentTimeMillis()
                        )
                    }
                )
            }
            if (data.udharEntries.isNotEmpty()) {
                udharDao.insertAll(data.udharEntries.map { it.copy(id = 0L).toEntity() })
            }
            if (data.nextDayPlans.isNotEmpty()) {
                nextDayPlanDao.insertAll(data.nextDayPlans.map { it.copy(id = 0L, linkedTransactionId = null).toEntity() })
            }
        }
    }

    suspend fun clearAllData() {
        database.withTransaction {
            transactionDao.deleteAllTransactions()
            budgetDao.deleteAllBudgets()
            udharDao.deleteAllUdhar()
            nextDayPlanDao.deleteAllPlans()
        }
    }

    private fun buildPlanExpenseNote(title: String, note: String): String {
        val cleanTitle = title.trim()
        val cleanNote = note.trim()
        return if (cleanNote.isBlank() || cleanNote.equals(cleanTitle, ignoreCase = true)) {
            cleanTitle
        } else {
            "$cleanTitle · $cleanNote"
        }
    }
}
