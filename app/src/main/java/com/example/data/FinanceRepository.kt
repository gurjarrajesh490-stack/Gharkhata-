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
import com.example.util.IndianFormatUtils
import com.example.util.YmdDate
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock

data class AutoMilkPurchaseSyncResult(
    val addedDaysCount: Int,
    val addedTotalPaise: Long
)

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
    private val milkPurchaseDao = database.milkPurchaseDao()
    private val milkPaymentDao = database.milkPaymentDao()
    private val autoMilkSyncMutex = Mutex()
    private val autoMilkSalesSyncMutex = Mutex()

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

    val allMilkPurchasePlans: Flow<List<MilkPurchasePlan>> =
        milkPurchaseDao.observeAllPlans().map { list -> list.map { it.toDomain() } }

    val allMilkPurchaseEntries: Flow<List<MilkPurchaseEntry>> =
        milkPurchaseDao.observeAllEntries().map { list -> list.map { it.toDomain() } }

    val allMilkPayments: Flow<List<MilkPayment>> =
        milkPaymentDao.observeAllPayments().map { list -> list.map { it.toDomain() } }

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
            milkPurchaseDao.clearLinkedTransaction(id)
            milkPaymentDao.clearLinkedTransaction(id)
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
        val today = IndianFormatUtils.todayYmd()
        val todayMillis = IndianFormatUtils.ymdToUtcMillis(today.year, today.month, today.day)
        val normalized = if (customer.autoStartDateMillis == 0L) {
            customer.copy(autoStartDateMillis = todayMillis)
        } else {
            customer
        }
        val savedId = database.withTransaction {
            if (normalized.id == 0L) {
                milkSalesDao.insertCustomer(normalized.toEntity())
            } else {
                milkSalesDao.updateCustomer(normalized.toEntity())
                normalized.id
            }
        }
        if (normalized.isActive && normalized.autoAddDaily) {
            syncAutoMilkSalesUpToToday()
        }
        return savedId
    }

    /**
     * Automatically adds missing daily milk sales entries from each active auto-daily customer's
     * autoStartDateMillis (capped at last 31 days) up to today.
     * NEVER overwrites a day that already has an entry (manual edit or Absent stays intact).
     */
    suspend fun syncAutoMilkSalesUpToToday(
        today: YmdDate = IndianFormatUtils.todayYmd()
    ): Int = autoMilkSalesSyncMutex.withLock {
        val todayMillis = IndianFormatUtils.ymdToUtcMillis(today.year, today.month, today.day)
        val earliestAllowed = IndianFormatUtils.stepYmd(today, -31)
        val earliestMillis = IndianFormatUtils.ymdToUtcMillis(
            earliestAllowed.year,
            earliestAllowed.month,
            earliestAllowed.day
        )

        var addedDays = 0
        database.withTransaction {
            val activeAutoCustomers = milkSalesDao.getAllCustomersSnapshot()
                .map { it.toDomain() }
                .filter {
                    it.isActive &&
                        it.autoAddDaily &&
                        it.defaultQuantity > 0.0 &&
                        it.effectiveDefaultRatePaise() > 0L
                }

            for (customer in activeAutoCustomers) {
                val resolvedStartMillis = if (customer.autoStartDateMillis > 0L) {
                    customer.autoStartDateMillis
                } else {
                    // Legacy customer upgraded from v6: anchor auto-daily from today forward
                    milkSalesDao.updateCustomer(customer.copy(autoStartDateMillis = todayMillis).toEntity())
                    todayMillis
                }
                if (resolvedStartMillis > todayMillis) continue

                val effectiveStartMillis = maxOf(resolvedStartMillis, earliestMillis)
                var current = IndianFormatUtils.utcMillisToYmd(effectiveStartMillis)
                var safetyCounter = 0

                while (safetyCounter < 35) {
                    val currentMillis = IndianFormatUtils.ymdToUtcMillis(current.year, current.month, current.day)
                    if (currentMillis > todayMillis) break

                    val existing = milkSalesDao.getSaleEntryForCustomerAndDate(
                        customerId = customer.id,
                        year = current.year,
                        month = current.month,
                        day = current.day
                    )
                    if (existing == null) {
                        val effectiveRate = customer.effectiveDefaultRatePaise()
                        val totalPaise = IndianFormatUtils.computeSaleAmountPaise(
                            customer.defaultQuantity,
                            effectiveRate
                        )
                        val isFat = customer.pricingMode == MilkPricingMode.FAT
                        milkSalesDao.insertSaleEntry(
                            MilkSaleEntry(
                                id = 0L,
                                customerId = customer.id,
                                customerName = customer.customerName,
                                itemName = customer.itemName,
                                unitLabel = customer.unitLabel,
                                year = current.year,
                                month = current.month,
                                day = current.day,
                                dateMillis = currentMillis,
                                status = MilkSaleStatus.DELIVERED,
                                quantity = customer.defaultQuantity,
                                ratePaise = effectiveRate,
                                totalAmountPaise = totalPaise,
                                pricingMode = customer.pricingMode,
                                fatValue = if (isFat) customer.defaultFat else 0.0,
                                ratePerFatPaise = if (isFat) customer.ratePerFatPaise else 0L,
                                isAutoAdded = true,
                                note = ""
                            ).toEntity()
                        )
                        addedDays += 1
                    }

                    current = IndianFormatUtils.stepYmd(current, 1)
                    safetyCounter += 1
                }
            }
        }
        addedDays
    }

    suspend fun deleteMilkCustomer(customerId: Long) {
        database.withTransaction {
            milkPaymentDao.deletePaymentsByParty(MilkPaymentDirection.SALE_RECEIVED.id, customerId)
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
        pricingMode: MilkPricingMode = customer.pricingMode,
        fatValue: Double = if (pricingMode == MilkPricingMode.FAT) customer.defaultFat else 0.0,
        ratePerFatPaise: Long = if (pricingMode == MilkPricingMode.FAT) customer.ratePerFatPaise else 0L,
        note: String = ""
    ) {
        database.withTransaction {
            val existing = milkSalesDao.getSaleEntryForCustomerAndDate(customer.id, year, month, day)
            val safeQty = if (status == MilkSaleStatus.ABSENT) 0.0 else quantity.coerceAtLeast(0.0)
            val safeFat = if (pricingMode == MilkPricingMode.FAT) fatValue.coerceAtLeast(0.0) else 0.0
            val safeRatePerFat = if (pricingMode == MilkPricingMode.FAT) ratePerFatPaise.coerceAtLeast(0L) else 0L
            val safeRate = if (pricingMode == MilkPricingMode.FAT && safeFat > 0.0 && safeRatePerFat > 0L) {
                IndianFormatUtils.computeFatRatePerUnitPaise(safeFat, safeRatePerFat)
            } else {
                ratePaise.coerceAtLeast(0L)
            }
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
                pricingMode = pricingMode,
                fatValue = safeFat,
                ratePerFatPaise = safeRatePerFat,
                isAutoAdded = false,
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
                    val effectiveRate = customer.effectiveDefaultRatePaise()
                    val totalPaise = IndianFormatUtils.computeSaleAmountPaise(
                        customer.defaultQuantity,
                        effectiveRate
                    )
                    val isFat = customer.pricingMode == MilkPricingMode.FAT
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
                            ratePaise = effectiveRate,
                            totalAmountPaise = totalPaise,
                            pricingMode = customer.pricingMode,
                            fatValue = if (isFat) customer.defaultFat else 0.0,
                            ratePerFatPaise = if (isFat) customer.ratePerFatPaise else 0L,
                            isAutoAdded = false,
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
        val isFat = customer.pricingMode == MilkPricingMode.FAT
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
                    pricingMode = customer.pricingMode,
                    fatValue = if (isFat) customer.defaultFat else 0.0,
                    ratePerFatPaise = if (isFat) customer.ratePerFatPaise else 0L,
                    isAutoAdded = false,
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
        return entry.shopName.trim().take(160)
    }

    suspend fun deleteShopUdharEntry(id: Long) {
        shopUdharDao.deleteShopUdharById(id)
    }

    suspend fun saveMilkPurchasePlan(plan: MilkPurchasePlan): Long {
        val savedId = database.withTransaction {
            if (plan.id == 0L) {
                milkPurchaseDao.insertPlan(plan.toEntity())
            } else {
                milkPurchaseDao.updatePlan(plan.toEntity())
                plan.id
            }
        }
        if (plan.isActive && plan.autoAddToExpense) {
            syncAutoMilkPurchasesUpToToday()
        }
        return savedId
    }

    suspend fun deleteMilkPurchasePlan(planId: Long) {
        database.withTransaction {
            milkPaymentDao.deletePaymentsByParty(MilkPaymentDirection.PURCHASE_PAID.id, planId)
            milkPurchaseDao.deleteEntriesByPlanId(planId)
            milkPurchaseDao.deletePlanById(planId)
        }
    }

    /**
     * Records a Milk Udhar settlement/payment (full or partial):
     * - SALE_RECEIVED (Doodh Bech customer paid) -> automatically inserts Income (MILK_SALES_INCOME) into Hisab.
     * - PURCHASE_PAID (Doodh Kharid vendor paid) -> automatically inserts Expense (MILK_DAILY) into Hisab.
     */
    suspend fun recordMilkPayment(
        direction: MilkPaymentDirection,
        partyId: Long,
        partyName: String,
        amountPaise: Long,
        paymentMode: PaymentMode,
        year: Int,
        month: Int,
        day: Int,
        note: String = ""
    ) {
        val cleanParty = partyName.trim().take(80)
        val safeAmount = amountPaise.coerceAtLeast(0L)
        if (cleanParty.isEmpty() || safeAmount <= 0L) return
        val dateMillis = IndianFormatUtils.ymdToUtcMillis(year, month, day)
        val cleanNote = note.trim().take(160)

        database.withTransaction {
            val isSaleReceived = direction == MilkPaymentDirection.SALE_RECEIVED
            val txId = transactionDao.insertTransaction(
                FamilyTransaction(
                    id = 0L,
                    type = if (isSaleReceived) TransactionType.INCOME else TransactionType.EXPENSE,
                    amountPaise = safeAmount,
                    category = if (isSaleReceived) HouseholdCategory.MILK_SALES_INCOME else HouseholdCategory.MILK_DAILY,
                    paymentMode = paymentMode,
                    year = year,
                    month = month,
                    day = day,
                    dateMillis = dateMillis,
                    note = cleanParty,
                    customerName = cleanParty
                ).toEntity()
            )

            milkPaymentDao.insertPayment(
                MilkPayment(
                    id = 0L,
                    direction = direction,
                    partyId = partyId,
                    partyName = cleanParty,
                    amountPaise = safeAmount,
                    paymentMode = paymentMode,
                    year = year,
                    month = month,
                    day = day,
                    dateMillis = dateMillis,
                    linkedTransactionId = txId,
                    note = cleanNote
                ).toEntity()
            )
        }
    }

    /**
     * Automatically adds missing daily regular milk purchase entries into the Milk Udhar register
     * from each active plan's start date (capped at last 31 days) up to today.
     * Does NOT insert daily Kharcha into Hisab — expense is recorded when monthly/partial payment
     * is made (Chukta), just like Udhar Dukan. Never overwrites manual edits or Absent days.
     */
    suspend fun syncAutoMilkPurchasesUpToToday(
        today: YmdDate = IndianFormatUtils.todayYmd()
    ): AutoMilkPurchaseSyncResult = autoMilkSyncMutex.withLock {
        val todayMillis = IndianFormatUtils.ymdToUtcMillis(today.year, today.month, today.day)
        val earliestAllowed = IndianFormatUtils.stepYmd(today, -31)
        val earliestMillis = IndianFormatUtils.ymdToUtcMillis(
            earliestAllowed.year,
            earliestAllowed.month,
            earliestAllowed.day
        )

        var addedDays = 0
        var addedPaise = 0L

        database.withTransaction {
            val activeAutoPlans = milkPurchaseDao.getAllPlansSnapshot()
                .map { it.toDomain() }
                .filter {
                    it.isActive &&
                        it.autoAddToExpense &&
                        it.defaultQuantity > 0.0 &&
                        it.effectiveDefaultRatePaise() > 0L
                }

            for (plan in activeAutoPlans) {
                val planStartMillis = plan.startDateMillis
                if (planStartMillis > todayMillis) continue

                val effectiveStartMillis = maxOf(planStartMillis, earliestMillis)
                var current = IndianFormatUtils.utcMillisToYmd(effectiveStartMillis)
                var safetyCounter = 0

                while (safetyCounter < 35) {
                    val currentMillis = IndianFormatUtils.ymdToUtcMillis(current.year, current.month, current.day)
                    if (currentMillis > todayMillis) break

                    val existing = milkPurchaseDao.getEntryForPlanAndDate(
                        planId = plan.id,
                        year = current.year,
                        month = current.month,
                        day = current.day
                    )
                    if (existing == null) {
                        val effectiveRate = plan.effectiveDefaultRatePaise()
                        val isFat = plan.pricingMode == MilkPricingMode.FAT
                        val totalPaise = IndianFormatUtils.computeSaleAmountPaise(
                            plan.defaultQuantity,
                            effectiveRate
                        )

                        milkPurchaseDao.insertEntry(
                            MilkPurchaseEntry(
                                id = 0L,
                                planId = plan.id,
                                vendorName = plan.vendorName,
                                itemName = plan.itemName,
                                unitLabel = plan.unitLabel,
                                year = current.year,
                                month = current.month,
                                day = current.day,
                                dateMillis = currentMillis,
                                status = MilkSaleStatus.DELIVERED,
                                quantity = plan.defaultQuantity,
                                ratePaise = effectiveRate,
                                totalAmountPaise = totalPaise,
                                pricingMode = plan.pricingMode,
                                fatValue = if (isFat) plan.defaultFat else 0.0,
                                ratePerFatPaise = if (isFat) plan.ratePerFatPaise else 0L,
                                paymentMode = plan.paymentMode,
                                linkedTransactionId = null,
                                isAutoAdded = true,
                                note = ""
                            ).toEntity()
                        )
                        addedDays += 1
                        addedPaise += totalPaise
                    }

                    current = IndianFormatUtils.stepYmd(current, 1)
                    safetyCounter += 1
                }
            }
        }

        AutoMilkPurchaseSyncResult(
            addedDaysCount = addedDays,
            addedTotalPaise = addedPaise
        )
    }

    /**
     * Updates a specific day's milk purchase (kam/zyada quantity, rate, fat, or Absent)
     * inside the vendor's Milk Udhar register. Does NOT add daily Kharcha to Hisab;
     * expense is added when the user settles/pays the vendor (Udhar Chukta).
     */
    suspend fun saveDailyMilkPurchase(
        plan: MilkPurchasePlan,
        year: Int,
        month: Int,
        day: Int,
        status: MilkSaleStatus,
        quantity: Double,
        ratePaise: Long,
        pricingMode: MilkPricingMode = plan.pricingMode,
        fatValue: Double = if (pricingMode == MilkPricingMode.FAT) plan.defaultFat else 0.0,
        ratePerFatPaise: Long = if (pricingMode == MilkPricingMode.FAT) plan.ratePerFatPaise else 0L,
        paymentMode: PaymentMode = plan.paymentMode,
        note: String = ""
    ) {
        val dateMillis = IndianFormatUtils.ymdToUtcMillis(year, month, day)
        val cleanNote = note.trim().take(160)
        val safeFat = if (pricingMode == MilkPricingMode.FAT) fatValue.coerceAtLeast(0.0) else 0.0
        val safeRatePerFat = if (pricingMode == MilkPricingMode.FAT) ratePerFatPaise.coerceAtLeast(0L) else 0L
        val safeRate = if (pricingMode == MilkPricingMode.FAT && safeFat > 0.0 && safeRatePerFat > 0L) {
            IndianFormatUtils.computeFatRatePerUnitPaise(safeFat, safeRatePerFat)
        } else {
            ratePaise.coerceAtLeast(0L)
        }

        database.withTransaction {
            val existing = milkPurchaseDao.getEntryForPlanAndDate(plan.id, year, month, day)

            // Clean up any legacy auto-inserted daily expense from older versions to avoid double-counting
            existing?.linkedTransactionId?.let { legacyTxId ->
                transactionDao.deleteTransactionById(legacyTxId)
            }

            if (status == MilkSaleStatus.ABSENT) {
                val absentEntry = MilkPurchaseEntry(
                    id = existing?.id ?: 0L,
                    planId = plan.id,
                    vendorName = plan.vendorName,
                    itemName = plan.itemName,
                    unitLabel = plan.unitLabel,
                    year = year,
                    month = month,
                    day = day,
                    dateMillis = dateMillis,
                    status = MilkSaleStatus.ABSENT,
                    quantity = 0.0,
                    ratePaise = safeRate,
                    totalAmountPaise = 0L,
                    pricingMode = pricingMode,
                    fatValue = safeFat,
                    ratePerFatPaise = safeRatePerFat,
                    paymentMode = paymentMode,
                    linkedTransactionId = null,
                    isAutoAdded = false,
                    note = cleanNote,
                    createdAtMillis = existing?.createdAtMillis ?: System.currentTimeMillis()
                )
                if (existing == null) {
                    milkPurchaseDao.insertEntry(absentEntry.toEntity())
                } else {
                    milkPurchaseDao.updateEntry(absentEntry.toEntity())
                }
            } else {
                val safeQty = quantity.coerceAtLeast(0.0)
                val totalPaise = IndianFormatUtils.computeSaleAmountPaise(safeQty, safeRate)

                val deliveredEntry = MilkPurchaseEntry(
                    id = existing?.id ?: 0L,
                    planId = plan.id,
                    vendorName = plan.vendorName,
                    itemName = plan.itemName,
                    unitLabel = plan.unitLabel,
                    year = year,
                    month = month,
                    day = day,
                    dateMillis = dateMillis,
                    status = MilkSaleStatus.DELIVERED,
                    quantity = safeQty,
                    ratePaise = safeRate,
                    totalAmountPaise = totalPaise,
                    pricingMode = pricingMode,
                    fatValue = safeFat,
                    ratePerFatPaise = safeRatePerFat,
                    paymentMode = paymentMode,
                    linkedTransactionId = null,
                    isAutoAdded = false,
                    note = cleanNote,
                    createdAtMillis = existing?.createdAtMillis ?: System.currentTimeMillis()
                )
                if (existing == null) {
                    milkPurchaseDao.insertEntry(deliveredEntry.toEntity())
                } else {
                    milkPurchaseDao.updateEntry(deliveredEntry.toEntity())
                }
            }
        }
    }

    suspend fun exportJsonBackup(): String {
        val transactions = transactionDao.getAllTransactionsSnapshot().map { it.toDomain() }
        val budgets = budgetDao.getAllBudgetsSnapshot().map { it.toDomain() }
        val udhar = udharDao.getAllUdharSnapshot().map { it.toDomain() }
        val plans = nextDayPlanDao.getAllPlansSnapshot().map { it.toDomain() }
        val milkCustomers = milkSalesDao.getAllCustomersSnapshot().map { it.toDomain() }
        val milkSales = milkSalesDao.getAllSaleEntriesSnapshot().map { it.toDomain() }
        val shopUdhar = shopUdharDao.getAllShopUdharSnapshot().map { it.toDomain() }
        val milkPurchasePlans = milkPurchaseDao.getAllPlansSnapshot().map { it.toDomain() }
        val milkPurchaseEntries = milkPurchaseDao.getAllEntriesSnapshot().map { it.toDomain() }
        val milkPayments = milkPaymentDao.getAllPaymentsSnapshot().map { it.toDomain() }
        return backupExportManager.exportToJson(
            transactions = transactions,
            budgets = budgets,
            udharEntries = udhar,
            nextDayPlans = plans,
            milkCustomers = milkCustomers,
            milkSaleEntries = milkSales,
            shopUdharEntries = shopUdhar,
            milkPurchasePlans = milkPurchasePlans,
            milkPurchaseEntries = milkPurchaseEntries,
            milkPayments = milkPayments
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
                milkPaymentDao.deleteAllPayments()
                milkSalesDao.deleteAllSaleEntries()
                milkSalesDao.deleteAllCustomers()
                shopUdharDao.deleteAllShopUdhar()
                milkPurchaseDao.deleteAllEntries()
                milkPurchaseDao.deleteAllPlans()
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

            if (data.milkPurchasePlans.isNotEmpty() || data.milkPurchaseEntries.isNotEmpty()) {
                val existingPlans = milkPurchaseDao.getAllPlansSnapshot().map { it.toDomain() }
                val legacyPlanIdToNewId = mutableMapOf<Long, Long>()
                val vendorKeyToNewId = mutableMapOf<String, Long>()
                existingPlans.forEach { p ->
                    vendorKeyToNewId["${p.vendorName.trim().lowercase()}|${p.itemName.trim().lowercase()}"] = p.id
                }

                data.milkPurchasePlans.forEach { plan ->
                    val key = "${plan.vendorName.trim().lowercase()}|${plan.itemName.trim().lowercase()}"
                    val resolvedId = vendorKeyToNewId[key] ?: milkPurchaseDao.insertPlan(
                        plan.copy(id = 0L).toEntity()
                    ).also { newId ->
                        vendorKeyToNewId[key] = newId
                    }
                    if (plan.id > 0L) {
                        legacyPlanIdToNewId[plan.id] = resolvedId
                    }
                }

                data.milkPurchaseEntries.forEach { entry ->
                    val key = "${entry.vendorName.trim().lowercase()}|${entry.itemName.trim().lowercase()}"
                    val resolvedPlanId = legacyPlanIdToNewId[entry.planId]
                        ?: vendorKeyToNewId[key]
                        ?: milkPurchaseDao.insertPlan(
                            MilkPurchasePlan(
                                id = 0L,
                                vendorName = entry.vendorName,
                                itemName = entry.itemName,
                                unitLabel = entry.unitLabel,
                                defaultQuantity = if (entry.quantity > 0.0) entry.quantity else 1.0,
                                defaultRatePaise = if (entry.ratePaise > 0L) entry.ratePaise else 7000L,
                                paymentMode = entry.paymentMode,
                                autoAddToExpense = true,
                                startYear = entry.year,
                                startMonth = entry.month,
                                startDay = entry.day,
                                startDateMillis = entry.dateMillis
                            ).toEntity()
                        ).also { newId ->
                            vendorKeyToNewId[key] = newId
                        }

                    val existingEntry = milkPurchaseDao.getEntryForPlanAndDate(
                        planId = resolvedPlanId,
                        year = entry.year,
                        month = entry.month,
                        day = entry.day
                    )
                    if (existingEntry == null) {
                        milkPurchaseDao.insertEntry(
                            entry.copy(id = 0L, planId = resolvedPlanId, linkedTransactionId = null).toEntity()
                        )
                    }
                }
            }

            if (data.milkPayments.isNotEmpty()) {
                val customersByName = milkSalesDao.getAllCustomersSnapshot()
                    .associate { it.customerName.trim().lowercase() to it.id }
                val plansByName = milkPurchaseDao.getAllPlansSnapshot()
                    .associate { it.vendorName.trim().lowercase() to it.id }
                val remapped = data.milkPayments.map { payment ->
                    val nameKey = payment.partyName.trim().lowercase()
                    val resolvedPartyId = if (payment.direction == MilkPaymentDirection.SALE_RECEIVED) {
                        customersByName[nameKey] ?: payment.partyId
                    } else {
                        plansByName[nameKey] ?: payment.partyId
                    }
                    payment.copy(id = 0L, partyId = resolvedPartyId, linkedTransactionId = null).toEntity()
                }
                milkPaymentDao.insertAll(remapped)
            }
        }
    }

    suspend fun clearAllData() {
        database.withTransaction {
            transactionDao.deleteAllTransactions()
            budgetDao.deleteAllBudgets()
            udharDao.deleteAllUdhar()
            nextDayPlanDao.deleteAllPlans()
            milkPaymentDao.deleteAllPayments()
            milkSalesDao.deleteAllSaleEntries()
            milkSalesDao.deleteAllCustomers()
            shopUdharDao.deleteAllShopUdhar()
            milkPurchaseDao.deleteAllEntries()
            milkPurchaseDao.deleteAllPlans()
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
