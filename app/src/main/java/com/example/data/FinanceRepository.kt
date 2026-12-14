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
import com.example.model.MilkCustomer
import com.example.model.MilkSaleEntry
import com.example.model.MilkSaleStatus
import com.example.model.NextDayPlanItem
import com.example.model.PaymentMode
import com.example.model.ShopUdharEntry
import com.example.model.ShopUdharType
import com.example.model.TransactionType
import com.example.model.UdharEntry
import com.example.util.IndianFormatUtils
import com.example.util.YmdDate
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
    private val milkSalesDao = database.milkSalesDao()
    private val shopUdharDao = database.shopUdharDao()

    val allTransactions: Flow<List<FamilyTransaction>> =
        transactionDao.observeAllTransactions().map { list -> list.map { it.toDomain() } }

    val allBudgets: Flow<List<CategoryBudget>> =
        budgetDao.observeAllBudgets().map { list -> list.map { it.toDomain() } }

    val allUdharEntries: Flow<List<UdharEntry>> =
        udharDao.observeAllUdhar().map { list -> list.map { it.toDomain() } }

    val allNextDayPlans: Flow<List<NextDayPlanItem>> =
        nextDayPlanDao.observeAllPlans().map { list -> list.map { it.toDomain() } }

    val allMilkCustomers: Flow<List<MilkCustomer>> =
        milkSalesDao.observeAllCustomers().map { list -> list.map { it.toDomain() } }

    val allMilkSaleEntries: Flow<List<MilkSaleEntry>> =
        milkSalesDao.observeAllSaleEntries().map { list -> list.map { it.toDomain() } }

    val allShopUdharEntries: Flow<List<ShopUdharEntry>> =
        shopUdharDao.observeAllShopUdhar().map { list -> list.map { it.toDomain() } }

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

    suspend fun saveMilkCustomer(customer: MilkCustomer): Long {
        return if (customer.id == 0L) {
            milkSalesDao.insertCustomer(customer.toEntity())
        } else {
            milkSalesDao.updateCustomer(customer.toEntity())
            customer.id
        }
    }

    suspend fun deleteMilkCustomer(customerId: Long) {
        database.withTransaction {
            milkSalesDao.deleteSaleEntriesByCustomerId(customerId)
            milkSalesDao.deleteCustomerById(customerId)
        }
    }

    suspend fun upsertMilkSaleEntry(
        customer: MilkCustomer,
        year: Int,
        month: Int,
        day: Int,
        status: MilkSaleStatus,
        quantity: Double,
        ratePaise: Long,
        note: String = ""
    ) {
        database.withTransaction {
            val existing = milkSalesDao.getSaleEntryForCustomerAndDate(customer.id, year, month, day)
            val safeQty = if (status == MilkSaleStatus.ABSENT) 0.0 else quantity.coerceAtLeast(0.0)
            val safeRate = ratePaise.coerceAtLeast(0L)
            val totalPaise = if (status == MilkSaleStatus.ABSENT) {
                0L
            } else {
                IndianFormatUtils.computeSaleAmountPaise(safeQty, safeRate)
            }
            val dateMillis = IndianFormatUtils.ymdToUtcMillis(year, month, day)
            val entry = MilkSaleEntry(
                id = existing?.id ?: 0L,
                customerId = customer.id,
                customerName = customer.customerName,
                itemName = customer.itemName,
                unitLabel = customer.unitLabel,
                year = year,
                month = month,
                day = day,
                dateMillis = dateMillis,
                status = status,
                quantity = safeQty,
                ratePaise = safeRate,
                totalAmountPaise = totalPaise,
                note = note.trim(),
                createdAtMillis = existing?.createdAtMillis ?: System.currentTimeMillis()
            )
            if (existing == null) {
                milkSalesDao.insertSaleEntry(entry.toEntity())
            } else {
                milkSalesDao.updateSaleEntry(entry.toEntity())
            }
        }
    }

    suspend fun markAllPendingCustomersSameForDate(
        customers: List<MilkCustomer>,
        year: Int,
        month: Int,
        day: Int
    ): Int {
        var savedCount = 0
        database.withTransaction {
            val dateMillis = IndianFormatUtils.ymdToUtcMillis(year, month, day)
            customers.filter { it.isActive }.forEach { customer ->
                val existing = milkSalesDao.getSaleEntryForCustomerAndDate(customer.id, year, month, day)
                if (existing == null) {
                    val totalPaise = IndianFormatUtils.computeSaleAmountPaise(
                        customer.defaultQuantity,
                        customer.defaultRatePaise
                    )
                    milkSalesDao.insertSaleEntry(
                        MilkSaleEntry(
                            id = 0L,
                            customerId = customer.id,
                            customerName = customer.customerName,
                            itemName = customer.itemName,
                            unitLabel = customer.unitLabel,
                            year = year,
                            month = month,
                            day = day,
                            dateMillis = dateMillis,
                            status = MilkSaleStatus.DELIVERED,
                            quantity = customer.defaultQuantity,
                            ratePaise = customer.defaultRatePaise,
                            totalAmountPaise = totalPaise,
                            note = ""
                        ).toEntity()
                    )
                    savedCount += 1
                }
            }
        }
        return savedCount
    }

    suspend fun deleteMilkSaleEntry(entryId: Long) {
        milkSalesDao.deleteSaleEntryById(entryId)
    }

    /**
     * Bulk-saves past daily milk entries for an existing customer across a date range [startDate..endDate].
     * Any date included in [absentDates] is recorded as ABSENT (0 kg, ₹0); all other dates in the range
     * are saved as DELIVERED with [quantity] and [ratePaise]. Existing entries on those dates are updated in place.
     */
    suspend fun saveBulkPastMilkSales(
        customer: MilkCustomer,
        startDate: YmdDate,
        endDate: YmdDate,
        absentDates: Set<YmdDate>,
        quantity: Double,
        ratePaise: Long,
        note: String = ""
    ): Int {
        val startMillis = IndianFormatUtils.ymdToUtcMillis(startDate.year, startDate.month, startDate.day)
        val endMillis = IndianFormatUtils.ymdToUtcMillis(endDate.year, endDate.month, endDate.day)
        if (endMillis < startMillis) return 0

        var savedDays = 0
        database.withTransaction {
            var current = startDate
            var safetyCounter = 0
            while (safetyCounter < 92) {
                val curMillis = IndianFormatUtils.ymdToUtcMillis(current.year, current.month, current.day)
                if (curMillis > endMillis) break

                val isAbsent = current in absentDates
                val status = if (isAbsent) MilkSaleStatus.ABSENT else MilkSaleStatus.DELIVERED
                val safeQty = if (isAbsent) 0.0 else quantity.coerceAtLeast(0.0)
                val safeRate = ratePaise.coerceAtLeast(0L)
                val totalPaise = if (isAbsent) 0L else IndianFormatUtils.computeSaleAmountPaise(safeQty, safeRate)

                val existing = milkSalesDao.getSaleEntryForCustomerAndDate(
                    customerId = customer.id,
                    year = current.year,
                    month = current.month,
                    day = current.day
                )
                val entry = MilkSaleEntry(
                    id = existing?.id ?: 0L,
                    customerId = customer.id,
                    customerName = customer.customerName,
                    itemName = customer.itemName,
                    unitLabel = customer.unitLabel,
                    year = current.year,
                    month = current.month,
                    day = current.day,
                    dateMillis = curMillis,
                    status = status,
                    quantity = safeQty,
                    ratePaise = safeRate,
                    totalAmountPaise = totalPaise,
                    note = note.trim(),
                    createdAtMillis = existing?.createdAtMillis ?: System.currentTimeMillis()
                )
                if (existing == null) {
                    milkSalesDao.insertSaleEntry(entry.toEntity())
                } else {
                    milkSalesDao.updateSaleEntry(entry.toEntity())
                }
                savedDays += 1
                current = IndianFormatUtils.stepYmd(current, 1)
                safetyCounter += 1
            }
        }
        return savedDays
    }

    suspend fun saveShopUdharEntry(
        entry: ShopUdharEntry,
        paymentMode: PaymentMode = PaymentMode.UPI,
        autoRecordExpense: Boolean = true
    ) {
        database.withTransaction {
            if (entry.id == 0L) {
                shopUdharDao.insertShopUdhar(entry.toEntity())
                if (entry.type == ShopUdharType.PAID && autoRecordExpense && entry.amountPaise > 0L) {
                    val expenseNote = buildShopPaymentExpenseNote(entry)
                    transactionDao.insertTransaction(
                        FamilyTransaction(
                            id = 0L,
                            type = TransactionType.EXPENSE,
                            amountPaise = entry.amountPaise,
                            category = HouseholdCategory.UDHAR_SHOP,
                            paymentMode = paymentMode,
                            year = entry.year,
                            month = entry.month,
                            day = entry.day,
                            dateMillis = entry.dateMillis,
                            note = expenseNote,
                            customerName = entry.shopName
                        ).toEntity()
                    )
                }
            } else {
                shopUdharDao.updateShopUdhar(entry.toEntity())
            }
        }
    }

    private fun buildShopPaymentExpenseNote(entry: ShopUdharEntry): String {
        val cleanItem = entry.itemName.trim()
        val cleanNote = entry.note.trim()
        return buildString {
            append("Udhar Dukan: ${entry.shopName}")
            if (cleanItem.isNotBlank() && !cleanItem.equals("Payment Diya", ignoreCase = true)) {
                append(" · $cleanItem")
            }
            if (cleanNote.isNotBlank()) {
                append(" ($cleanNote)")
            }
        }.take(160)
    }

    suspend fun deleteShopUdharEntry(id: Long) {
        shopUdharDao.deleteShopUdharById(id)
    }

    suspend fun exportJsonBackup(): String {
        val transactions = transactionDao.getAllTransactionsSnapshot().map { it.toDomain() }
        val budgets = budgetDao.getAllBudgetsSnapshot().map { it.toDomain() }
        val udhar = udharDao.getAllUdharSnapshot().map { it.toDomain() }
        val plans = nextDayPlanDao.getAllPlansSnapshot().map { it.toDomain() }
        val milkCustomers = milkSalesDao.getAllCustomersSnapshot().map { it.toDomain() }
        val milkSales = milkSalesDao.getAllSaleEntriesSnapshot().map { it.toDomain() }
        val shopUdhar = shopUdharDao.getAllShopUdharSnapshot().map { it.toDomain() }
        return backupExportManager.exportToJson(
            transactions = transactions,
            budgets = budgets,
            udharEntries = udhar,
            nextDayPlans = plans,
            milkCustomers = milkCustomers,
            milkSaleEntries = milkSales,
            shopUdharEntries = shopUdhar
        )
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
                milkSalesDao.deleteAllSaleEntries()
                milkSalesDao.deleteAllCustomers()
                shopUdharDao.deleteAllShopUdhar()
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
            if (data.shopUdharEntries.isNotEmpty()) {
                shopUdharDao.insertAll(data.shopUdharEntries.map { it.copy(id = 0L).toEntity() })
            }

            if (data.milkCustomers.isNotEmpty() || data.milkSaleEntries.isNotEmpty()) {
                val existingCustomers = milkSalesDao.getAllCustomersSnapshot().map { it.toDomain() }
                val legacyIdToNewId = mutableMapOf<Long, Long>()
                val nameToNewId = mutableMapOf<String, Long>()
                existingCustomers.forEach { c ->
                    nameToNewId[c.customerName.trim().lowercase()] = c.id
                }

                data.milkCustomers.forEach { customer ->
                    val nameKey = customer.customerName.trim().lowercase()
                    val resolvedId = nameToNewId[nameKey] ?: milkSalesDao.insertCustomer(
                        customer.copy(id = 0L).toEntity()
                    ).also { newId ->
                        nameToNewId[nameKey] = newId
                    }
                    if (customer.id > 0L) {
                        legacyIdToNewId[customer.id] = resolvedId
                    }
                }

                data.milkSaleEntries.forEach { entry ->
                    val nameKey = entry.customerName.trim().lowercase()
                    val resolvedCustomerId = legacyIdToNewId[entry.customerId]
                        ?: nameToNewId[nameKey]
                        ?: milkSalesDao.insertCustomer(
                            MilkCustomer(
                                id = 0L,
                                customerName = entry.customerName,
                                itemName = entry.itemName,
                                unitLabel = entry.unitLabel,
                                defaultQuantity = if (entry.quantity > 0.0) entry.quantity else 1.0,
                                defaultRatePaise = if (entry.ratePaise > 0L) entry.ratePaise else 7000L
                            ).toEntity()
                        ).also { newId ->
                            nameToNewId[nameKey] = newId
                        }

                    val existingEntry = milkSalesDao.getSaleEntryForCustomerAndDate(
                        customerId = resolvedCustomerId,
                        year = entry.year,
                        month = entry.month,
                        day = entry.day
                    )
                    if (existingEntry == null) {
                        milkSalesDao.insertSaleEntry(
                            entry.copy(id = 0L, customerId = resolvedCustomerId).toEntity()
                        )
                    }
                }
            }
        }
    }

    suspend fun clearAllData() {
        database.withTransaction {
            transactionDao.deleteAllTransactions()
            budgetDao.deleteAllBudgets()
            udharDao.deleteAllUdhar()
            nextDayPlanDao.deleteAllPlans()
            milkSalesDao.deleteAllSaleEntries()
            milkSalesDao.deleteAllCustomers()
            shopUdharDao.deleteAllShopUdhar()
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
