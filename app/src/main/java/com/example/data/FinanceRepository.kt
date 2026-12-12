package com.example.data

import androidx.room.withTransaction
import com.example.data.export.BackupExportManager
import com.example.data.export.ParsedBackupData
import com.example.data.local.AppDatabase
import com.example.data.local.CategoryBudgetEntity
import com.example.data.local.toDomain
import com.example.data.local.toEntity
import com.example.model.CategoryBudget
import com.example.model.FamilyTransaction
import com.example.model.HouseholdCategory
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map

class FinanceRepository(
    private val database: AppDatabase,
    private val backupExportManager: BackupExportManager = BackupExportManager()
) {
    private val transactionDao = database.transactionDao()
    private val budgetDao = database.budgetDao()

    val allTransactions: Flow<List<FamilyTransaction>> =
        transactionDao.observeAllTransactions().map { list -> list.map { it.toDomain() } }

    val allBudgets: Flow<List<CategoryBudget>> =
        budgetDao.observeAllBudgets().map { list -> list.map { it.toDomain() } }

    suspend fun saveTransaction(transaction: FamilyTransaction) {
        if (transaction.id == 0L) {
            transactionDao.insertTransaction(transaction.toEntity())
        } else {
            transactionDao.updateTransaction(transaction.toEntity())
        }
    }

    suspend fun deleteTransaction(id: Long) {
        transactionDao.deleteTransactionById(id)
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
        return backupExportManager.exportToJson(transactions, budgets)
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
        }
    }

    suspend fun clearAllData() {
        database.withTransaction {
            transactionDao.deleteAllTransactions()
            budgetDao.deleteAllBudgets()
        }
    }
}
