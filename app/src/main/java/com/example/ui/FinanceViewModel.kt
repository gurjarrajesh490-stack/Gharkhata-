package com.example.ui

import android.app.Application
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.FinanceRepository
import com.example.data.export.ParsedBackupData
import com.example.data.local.AppDatabase
import com.example.data.preferences.UserPreferencesRepository
import com.example.model.AppTab
import com.example.model.BudgetAlertLevel
import com.example.model.CategoryBudget
import com.example.model.CategoryBudgetStatus
import com.example.model.CategorySpendingSummary
import com.example.model.CustomerMonthlyMilkSummary
import com.example.model.CustomerUdharSummary
import com.example.model.DailyMilkCustomerRow
import com.example.model.DailyMilkPurchaseRow
import com.example.model.DateFilterRange
import com.example.model.FamilyTransaction
import com.example.model.HomeSubTab
import com.example.model.HouseholdCategory
import com.example.model.MilkCustomer
import com.example.model.MilkDailyFilter
import com.example.model.MilkPayment
import com.example.model.MilkPaymentDirection
import com.example.model.MilkPricingMode
import com.example.model.MilkPurchaseEntry
import com.example.model.MilkPurchasePlan
import com.example.model.MilkSaleEntry
import com.example.model.MilkSaleStatus
import com.example.model.MilkSubTab
import com.example.model.MilkUdharPartySummary
import com.example.model.MonthlyComparisonPoint
import com.example.model.NextDayPlanItem
import com.example.model.PaymentMode
import com.example.model.PeriodMode
import com.example.model.ShopUdharEntry
import com.example.model.ShopUdharFilter
import com.example.model.ShopUdharSummary
import com.example.model.ShopUdharType
import com.example.model.ThemePreference
import com.example.model.TransactionType
import com.example.model.UdharEntry
import com.example.model.UdharFilter
import com.example.model.UdharSubTab
import com.example.model.UdharType
import com.example.model.VendorMonthlyMilkPurchaseSummary
import com.example.util.IndianFormatUtils
import com.example.util.PaymentNotificationHelper
import com.example.util.YmdDate
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import kotlin.math.abs

data class PaymentModeSummary(
    val mode: PaymentMode,
    val totalPaise: Long,
    val count: Int,
    val sharePercent: Float
)

data class FinanceUiState(
    val selectedTab: AppTab = AppTab.HOME,
    val homeSubTab: HomeSubTab = HomeSubTab.HISAB,
    val periodMode: PeriodMode = PeriodMode.MONTHLY,
    val selectedYear: Int = IndianFormatUtils.todayYmd().year,
    val selectedMonth: Int = IndianFormatUtils.todayYmd().month,
    val typeFilter: TransactionType? = null,
    val searchQuery: String = "",
    val transactionDateFilter: DateFilterRange? = null,
    val udharSubTab: UdharSubTab = UdharSubTab.CUSTOMER,
    val udharFilter: UdharFilter = UdharFilter.ALL,
    val udharSearchQuery: String = "",
    val udharDateFilter: DateFilterRange? = null,
    val shopUdharFilter: ShopUdharFilter = ShopUdharFilter.ALL,
    val shopUdharSearchQuery: String = "",
    val shopUdharDateFilter: DateFilterRange? = null,
    val themePreference: ThemePreference = ThemePreference.LIGHT,
    val periodTransactions: List<FamilyTransaction> = emptyList(),
    val filteredTransactions: List<FamilyTransaction> = emptyList(),
    val totalIncomePaise: Long = 0L,
    val totalExpensePaise: Long = 0L,
    val netSavingsPaise: Long = 0L,
    val savingsRatePercent: Int = 0,
    val expenseBreakdown: List<CategorySpendingSummary> = emptyList(),
    val incomeBreakdown: List<CategorySpendingSummary> = emptyList(),
    val paymentModeBreakdown: List<PaymentModeSummary> = emptyList(),
    val comparisonPoints: List<MonthlyComparisonPoint> = emptyList(),
    val budgetStatuses: List<CategoryBudgetStatus> = emptyList(),
    val totalBudgetLimitPaise: Long = 0L,
    val totalBudgetedSpentPaise: Long = 0L,
    val budgetWarningCount: Int = 0,
    val budgetExceededCount: Int = 0,
    val allCustomerUdharSummaries: List<CustomerUdharSummary> = emptyList(),
    val filteredCustomerUdharSummaries: List<CustomerUdharSummary> = emptyList(),
    val totalUdharToReceivePaise: Long = 0L,
    val totalUdharToGivePaise: Long = 0L,
    val netUdharBalancePaise: Long = 0L,
    val knownCustomerNames: List<String> = emptyList(),
    val syncedShopUdharForCustomerTab: List<ShopUdharSummary> = emptyList(),
    val syncedMilkSaleUdharForCustomerTab: List<MilkUdharPartySummary> = emptyList(),
    val syncedMilkPurchaseUdharForCustomerTab: List<MilkUdharPartySummary> = emptyList(),
    val allShopUdharSummaries: List<ShopUdharSummary> = emptyList(),
    val filteredShopUdharSummaries: List<ShopUdharSummary> = emptyList(),
    val totalShopBoughtPaise: Long = 0L,
    val totalShopPaidPaise: Long = 0L,
    val totalShopRemainingPaise: Long = 0L,
    val pendingShopCount: Int = 0,
    val knownShopNames: List<String> = emptyList(),
    val nextDayPlans: List<NextDayPlanItem> = emptyList(),
    val pendingToBuyCount: Int = 0,
    val pendingPaymentUpdateCount: Int = 0,
    val milkSubTab: MilkSubTab = MilkSubTab.SALES,
    val milkSelectedDate: YmdDate = IndianFormatUtils.todayYmd(),
    val milkFilter: MilkDailyFilter = MilkDailyFilter.ALL,
    val milkSearchQuery: String = "",
    val milkCustomers: List<MilkCustomer> = emptyList(),
    val allMilkSaleEntries: List<MilkSaleEntry> = emptyList(),
    val allDailyMilkRows: List<DailyMilkCustomerRow> = emptyList(),
    val dailyMilkRows: List<DailyMilkCustomerRow> = emptyList(),
    val milkDayTotalQty: Double = 0.0,
    val milkDayTotalAmountPaise: Long = 0L,
    val milkDayDeliveredCount: Int = 0,
    val milkDayAbsentCount: Int = 0,
    val milkDayPendingCount: Int = 0,
    val milkMonthTotalQty: Double = 0.0,
    val milkMonthTotalAmountPaise: Long = 0L,
    val milkPurchaseSelectedDate: YmdDate = IndianFormatUtils.todayYmd(),
    val milkPurchasePlans: List<MilkPurchasePlan> = emptyList(),
    val allMilkPurchaseEntries: List<MilkPurchaseEntry> = emptyList(),
    val allMilkPayments: List<MilkPayment> = emptyList(),
    val dailyMilkPurchaseRows: List<DailyMilkPurchaseRow> = emptyList(),
    val milkPurchaseDayTotalQty: Double = 0.0,
    val milkPurchaseDayTotalAmountPaise: Long = 0L,
    val milkPurchaseDayBoughtCount: Int = 0,
    val milkPurchaseDayAbsentCount: Int = 0,
    val milkPurchaseMonthTotalQty: Double = 0.0,
    val milkPurchaseMonthTotalAmountPaise: Long = 0L,
    val totalAllTimeTransactions: Int = 0,
    val totalAllTimeUdharEntries: Int = 0,
    val totalAllTimeShopUdharEntries: Int = 0,
    val totalAllTimePlans: Int = 0,
    val totalAllTimeMilkCustomers: Int = 0,
    val totalAllTimeMilkSales: Int = 0,
    val totalConfiguredBudgets: Int = 0,
    val pendingRestoreData: ParsedBackupData? = null
)

private data class FilterState(
    val selectedTab: AppTab = AppTab.HOME,
    val homeSubTab: HomeSubTab = HomeSubTab.HISAB,
    val periodMode: PeriodMode = PeriodMode.MONTHLY,
    val selectedYear: Int = IndianFormatUtils.todayYmd().year,
    val selectedMonth: Int = IndianFormatUtils.todayYmd().month,
    val typeFilter: TransactionType? = null,
    val searchQuery: String = "",
    val transactionDateFilter: DateFilterRange? = null,
    val udharSubTab: UdharSubTab = UdharSubTab.CUSTOMER,
    val udharFilter: UdharFilter = UdharFilter.ALL,
    val udharSearchQuery: String = "",
    val udharDateFilter: DateFilterRange? = null,
    val shopUdharFilter: ShopUdharFilter = ShopUdharFilter.ALL,
    val shopUdharSearchQuery: String = "",
    val shopUdharDateFilter: DateFilterRange? = null,
    val milkSubTab: MilkSubTab = MilkSubTab.SALES,
    val milkSelectedDate: YmdDate = IndianFormatUtils.todayYmd(),
    val milkFilter: MilkDailyFilter = MilkDailyFilter.ALL,
    val milkSearchQuery: String = "",
    val milkPurchaseSelectedDate: YmdDate = IndianFormatUtils.todayYmd(),
    val pendingRestoreData: ParsedBackupData? = null
)

private data class MilkPurchaseAndPaymentBundle(
    val milkPurchasePlans: List<MilkPurchasePlan>,
    val milkPurchaseEntries: List<MilkPurchaseEntry>,
    val milkPayments: List<MilkPayment>
)

private data class MilkAndShopBundle(
    val milkCustomers: List<MilkCustomer>,
    val milkSaleEntries: List<MilkSaleEntry>,
    val shopUdharEntries: List<ShopUdharEntry>,
    val milkPurchasePlans: List<MilkPurchasePlan>,
    val milkPurchaseEntries: List<MilkPurchaseEntry>,
    val milkPayments: List<MilkPayment>
)

private data class RepositorySnapshot(
    val transactions: List<FamilyTransaction>,
    val budgets: List<CategoryBudget>,
    val udharEntries: List<UdharEntry>,
    val plans: List<NextDayPlanItem>,
    val milkCustomers: List<MilkCustomer>,
    val milkSaleEntries: List<MilkSaleEntry>,
    val shopUdharEntries: List<ShopUdharEntry>,
    val milkPurchasePlans: List<MilkPurchasePlan>,
    val milkPurchaseEntries: List<MilkPurchaseEntry>,
    val milkPayments: List<MilkPayment>
)

class FinanceViewModel(application: Application) : AndroidViewModel(application) {
    private val appContext = application.applicationContext
    private val repository = FinanceRepository(AppDatabase.getInstance(application))
    private val preferencesRepository = UserPreferencesRepository(application)

    private val filterState = MutableStateFlow(FilterState())

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    init {
        syncAutoMilkSales(showMessage = false)
        syncAutoMilkPurchases(showMessage = false)
    }

    private val milkPurchaseAndPaymentFlow = combine(
        repository.allMilkPurchasePlans,
        repository.allMilkPurchaseEntries,
        repository.allMilkPayments
    ) { purchasePlans, purchaseEntries, milkPayments ->
        MilkPurchaseAndPaymentBundle(
            milkPurchasePlans = purchasePlans,
            milkPurchaseEntries = purchaseEntries,
            milkPayments = milkPayments
        )
    }

    private val milkAndShopFlow = combine(
        repository.allMilkCustomers,
        repository.allMilkSaleEntries,
        repository.allShopUdharEntries,
        milkPurchaseAndPaymentFlow
    ) { customers, sales, shopUdhar, purchaseBundle ->
        MilkAndShopBundle(
            milkCustomers = customers,
            milkSaleEntries = sales,
            shopUdharEntries = shopUdhar,
            milkPurchasePlans = purchaseBundle.milkPurchasePlans,
            milkPurchaseEntries = purchaseBundle.milkPurchaseEntries,
            milkPayments = purchaseBundle.milkPayments
        )
    }

    private val repoFlow = combine(
        repository.allTransactions,
        repository.allBudgets,
        repository.allUdharEntries,
        repository.allNextDayPlans,
        milkAndShopFlow
    ) { transactions, budgets, udhar, plans, bundle ->
        RepositorySnapshot(
            transactions = transactions,
            budgets = budgets,
            udharEntries = udhar,
            plans = plans,
            milkCustomers = bundle.milkCustomers,
            milkSaleEntries = bundle.milkSaleEntries,
            shopUdharEntries = bundle.shopUdharEntries,
            milkPurchasePlans = bundle.milkPurchasePlans,
            milkPurchaseEntries = bundle.milkPurchaseEntries,
            milkPayments = bundle.milkPayments
        )
    }

    val uiState: StateFlow<FinanceUiState> = combine(
        repoFlow,
        preferencesRepository.themePreference,
        filterState
    ) { snapshot, themePref, filter ->
        buildUiState(
            allTransactions = snapshot.transactions,
            allBudgets = snapshot.budgets,
            allUdharEntries = snapshot.udharEntries,
            allPlans = snapshot.plans,
            allMilkCustomers = snapshot.milkCustomers,
            allMilkSales = snapshot.milkSaleEntries,
            allShopUdharEntries = snapshot.shopUdharEntries,
            allMilkPurchasePlans = snapshot.milkPurchasePlans,
            allMilkPurchaseEntries = snapshot.milkPurchaseEntries,
            allMilkPayments = snapshot.milkPayments,
            themePref = themePref,
            filter = filter
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5_000),
        initialValue = FinanceUiState()
    )

    fun selectTab(tab: AppTab) {
        filterState.update { it.copy(selectedTab = tab) }
    }

    fun selectHomeSubTab(subTab: HomeSubTab) {
        filterState.update { it.copy(selectedTab = AppTab.HOME, homeSubTab = subTab) }
        if (subTab == HomeSubTab.MILK_SALES) {
            syncAutoMilkSales(showMessage = false)
            syncAutoMilkPurchases(showMessage = false)
        }
    }

    fun selectMilkSubTab(subTab: MilkSubTab) {
        filterState.update { it.copy(milkSubTab = subTab) }
        if (subTab == MilkSubTab.SALES) {
            syncAutoMilkSales(showMessage = true)
        } else if (subTab == MilkSubTab.PURCHASE) {
            syncAutoMilkPurchases(showMessage = true)
        }
    }

    fun syncAutoMilkSales(showMessage: Boolean = false) {
        viewModelScope.launch {
            val addedDays = repository.syncAutoMilkSalesUpToToday()
            if (showMessage && addedDays > 0) {
                val label = if (addedDays == 1) "1 auto doodh entry" else "$addedDays auto doodh entries"
                _events.emit("Auto Doodh Bech: $label update ho gayi (Absent/Edit kar sakte hain)")
            }
        }
    }

    fun syncAutoMilkPurchases(showMessage: Boolean = false) {
        viewModelScope.launch {
            val result = repository.syncAutoMilkPurchasesUpToToday()
            if (showMessage && result.addedDaysCount > 0) {
                val daysLabel = if (result.addedDaysCount == 1) "1 din" else "${result.addedDaysCount} din"
                _events.emit(
                    "Auto Doodh Kharid: $daysLabel ka doodh (${IndianFormatUtils.formatInr(result.addedTotalPaise)}) Udhar (Dena Hai) me jud gaya"
                )
            }
        }
    }

    fun setPeriodMode(mode: PeriodMode) {
        filterState.update { it.copy(periodMode = mode, transactionDateFilter = null) }
    }

    fun selectMonthYear(year: Int, month: Int) {
        filterState.update {
            it.copy(
                selectedYear = year.coerceIn(2000, 2100),
                selectedMonth = month.coerceIn(1, 12),
                transactionDateFilter = null
            )
        }
    }

    fun stepPeriod(delta: Int) {
        filterState.update { current ->
            if (current.periodMode == PeriodMode.YEARLY) {
                current.copy(
                    selectedYear = (current.selectedYear + delta).coerceIn(2000, 2100),
                    transactionDateFilter = null
                )
            } else {
                var newMonth = current.selectedMonth + delta
                var newYear = current.selectedYear
                while (newMonth > 12) {
                    newMonth -= 12
                    newYear += 1
                }
                while (newMonth < 1) {
                    newMonth += 12
                    newYear -= 1
                }
                current.copy(
                    selectedYear = newYear.coerceIn(2000, 2100),
                    selectedMonth = newMonth,
                    transactionDateFilter = null
                )
            }
        }
    }

    fun jumpToCurrentPeriod() {
        val today = IndianFormatUtils.todayYmd()
        filterState.update {
            it.copy(selectedYear = today.year, selectedMonth = today.month, transactionDateFilter = null)
        }
    }

    fun setTypeFilter(type: TransactionType?) {
        filterState.update { it.copy(typeFilter = type) }
    }

    fun setSearchQuery(query: String) {
        filterState.update { it.copy(searchQuery = query) }
    }

    fun setTransactionDateFilter(range: DateFilterRange?) {
        filterState.update { it.copy(transactionDateFilter = range) }
    }

    fun selectUdharSubTab(subTab: UdharSubTab) {
        filterState.update { it.copy(selectedTab = AppTab.UDHAR, udharSubTab = subTab) }
    }

    fun setUdharFilter(filter: UdharFilter) {
        filterState.update { it.copy(udharFilter = filter) }
    }

    fun setUdharSearchQuery(query: String) {
        filterState.update { it.copy(udharSearchQuery = query) }
    }

    fun setUdharDateFilter(range: DateFilterRange?) {
        filterState.update { it.copy(udharDateFilter = range) }
    }

    fun setShopUdharFilter(filter: ShopUdharFilter) {
        filterState.update { it.copy(shopUdharFilter = filter) }
    }

    fun setShopUdharSearchQuery(query: String) {
        filterState.update { it.copy(shopUdharSearchQuery = query) }
    }

    fun setShopUdharDateFilter(range: DateFilterRange?) {
        filterState.update { it.copy(shopUdharDateFilter = range) }
    }

    fun setMilkSelectedDate(date: YmdDate) {
        filterState.update { it.copy(milkSelectedDate = date) }
    }

    fun stepMilkSelectedDate(deltaDays: Int) {
        filterState.update { current ->
            current.copy(milkSelectedDate = IndianFormatUtils.stepYmd(current.milkSelectedDate, deltaDays))
        }
    }

    fun jumpMilkDateToToday() {
        filterState.update { it.copy(milkSelectedDate = IndianFormatUtils.todayYmd()) }
        syncAutoMilkSales(showMessage = false)
    }

    fun setMilkFilter(filter: MilkDailyFilter) {
        filterState.update { it.copy(milkFilter = filter) }
    }

    fun setMilkSearchQuery(query: String) {
        filterState.update { it.copy(milkSearchQuery = query) }
    }

    fun setThemePreference(preference: ThemePreference) {
        viewModelScope.launch {
            preferencesRepository.setThemePreference(preference)
        }
    }

    fun saveTransaction(
        existingId: Long,
        type: TransactionType,
        amountPaise: Long,
        category: HouseholdCategory,
        paymentMode: PaymentMode,
        year: Int,
        month: Int,
        day: Int,
        note: String,
        customerName: String
    ) {
        viewModelScope.launch {
            val cleanCustomer = customerName.trim().take(80)
            val tx = FamilyTransaction(
                id = existingId,
                type = type,
                amountPaise = amountPaise,
                category = category,
                paymentMode = paymentMode,
                year = year,
                month = month,
                day = day,
                dateMillis = IndianFormatUtils.ymdToUtcMillis(year, month, day),
                note = note.trim(),
                customerName = cleanCustomer
            )
            val clearedPlanId = repository.saveTransaction(tx)
            if (clearedPlanId != null) {
                PaymentNotificationHelper.cancelPaymentNotification(appContext, clearedPlanId)
            }
            val suffix = if (cleanCustomer.isNotEmpty()) " · $cleanCustomer" else ""
            val label = if (existingId == 0L) {
                "Added ${IndianFormatUtils.formatInr(amountPaise)} (${category.shortName}$suffix)"
            } else {
                "Updated ${category.shortName} entry"
            }
            _events.emit(label)
        }
    }

    fun deleteTransaction(id: Long) {
        viewModelScope.launch {
            repository.deleteTransaction(id)
            _events.emit("Entry deleted")
        }
    }

    fun saveNextDayPlan(
        existingId: Long,
        title: String,
        category: HouseholdCategory,
        paymentMode: PaymentMode,
        planYear: Int,
        planMonth: Int,
        planDay: Int,
        estimatedAmountPaise: Long,
        note: String
    ) {
        val cleanTitle = title.trim().take(100)
        if (cleanTitle.isEmpty()) return
        viewModelScope.launch {
            val plan = NextDayPlanItem(
                id = existingId,
                title = cleanTitle,
                category = category,
                paymentMode = paymentMode,
                planYear = planYear,
                planMonth = planMonth,
                planDay = planDay,
                planDateMillis = IndianFormatUtils.ymdToUtcMillis(planYear, planMonth, planDay),
                estimatedAmountPaise = estimatedAmountPaise.coerceAtLeast(0L),
                note = note.trim().take(160)
            )
            repository.saveNextDayPlan(plan)
            val msg = if (existingId == 0L) {
                "Plan added: $cleanTitle"
            } else {
                "Plan updated: $cleanTitle"
            }
            _events.emit(msg)
        }
    }

    /**
     * Marks a planned item as brought home ("Le Aaye") or updates its final ₹ payment
     * IN PLACE without deleting the linked Kharcha transaction.
     * Fires a local Android notification whenever payment price still needs updating.
     */
    fun markPlanPurchasedOrUpdatePayment(
        planId: Long,
        amountPaise: Long,
        paymentMode: PaymentMode,
        needsPaymentUpdateLater: Boolean,
        noteOverride: String? = null
    ) {
        viewModelScope.launch {
            val updated = repository.markPlanPurchasedAndSyncKharcha(
                planId = planId,
                amountPaise = amountPaise,
                paymentMode = paymentMode,
                needsPaymentUpdateLater = needsPaymentUpdateLater,
                noteOverride = noteOverride
            ) ?: return@launch

            if (updated.needsPaymentUpdate) {
                val notified = PaymentNotificationHelper.showPaymentUpdateNotification(
                    context = appContext,
                    planItemId = updated.id,
                    itemTitle = updated.title,
                    currentAmountPaise = updated.actualAmountPaise
                )
                val suffix = if (notified) " · Notification bhej diya gaya!" else ""
                _events.emit("${updated.title} kharcha me jud gaya (Price update pending)$suffix")
            } else {
                PaymentNotificationHelper.cancelPaymentNotification(appContext, updated.id)
                _events.emit(
                    "${updated.title} · ${IndianFormatUtils.formatInr(updated.actualAmountPaise)} kharcha auto-updated!"
                )
            }
        }
    }

    fun deleteNextDayPlan(id: Long) {
        viewModelScope.launch {
            PaymentNotificationHelper.cancelPaymentNotification(appContext, id)
            repository.deleteNextDayPlan(id)
            _events.emit("Plan item removed")
        }
    }

    fun saveUdharEntry(
        existingId: Long,
        customerName: String,
        customerPhone: String,
        type: UdharType,
        amountPaise: Long,
        year: Int,
        month: Int,
        day: Int,
        note: String
    ) {
        val cleanName = customerName.trim().take(80)
        if (cleanName.isEmpty() || amountPaise <= 0L) return
        viewModelScope.launch {
            val entry = UdharEntry(
                id = existingId,
                customerName = cleanName,
                customerPhone = customerPhone.trim().take(24),
                type = type,
                amountPaise = amountPaise,
                year = year,
                month = month,
                day = day,
                dateMillis = IndianFormatUtils.ymdToUtcMillis(year, month, day),
                note = note.trim().take(160)
            )
            repository.saveUdharEntry(entry)
            val actionText = if (existingId == 0L) {
                if (type == UdharType.GAVE) "Udhar Diya" else "Udhar Liya"
            } else {
                "Updated Udhar"
            }
            _events.emit("$actionText: ${IndianFormatUtils.formatInr(amountPaise)} ($cleanName)")
        }
    }

    fun deleteUdharEntry(id: Long) {
        viewModelScope.launch {
            repository.deleteUdharEntry(id)
            _events.emit("Udhar entry deleted")
        }
    }

    fun settleCustomerUdhar(
        summary: CustomerUdharSummary,
        paidAmountPaise: Long = abs(summary.netBalancePaise),
        note: String = ""
    ) {
        val currentRemaining = abs(summary.netBalancePaise)
        val safeAmount = paidAmountPaise.coerceAtLeast(0L)
        if (currentRemaining == 0L || safeAmount <= 0L) return
        val today = IndianFormatUtils.todayYmd()
        val isReceiving = summary.netBalancePaise > 0L
        val settleType = if (isReceiving) UdharType.GOT else UdharType.GAVE
        val remainingAfter = currentRemaining - safeAmount
        val isFullSettle = remainingAfter <= 0L
        val defaultNote = when {
            isFullSettle -> "Hisab Chukta (Poora)"
            isReceiving -> "Partial Payment Aaya (Baki ${IndianFormatUtils.formatInr(remainingAfter)})"
            else -> "Partial Payment Diya (Baki ${IndianFormatUtils.formatInr(remainingAfter)})"
        }
        viewModelScope.launch {
            repository.saveUdharEntry(
                UdharEntry(
                    id = 0L,
                    customerName = summary.customerName.trim(),
                    customerPhone = summary.customerPhone.trim(),
                    type = settleType,
                    amountPaise = safeAmount,
                    year = today.year,
                    month = today.month,
                    day = today.day,
                    dateMillis = IndianFormatUtils.ymdToUtcMillis(today.year, today.month, today.day),
                    note = note.trim().ifBlank { defaultNote }
                )
            )
            val actionWord = if (isReceiving) "Paisa Aaya" else "Paisa Diya"
            val tail = when {
                remainingAfter == 0L -> "Poora Chukta ✓"
                remainingAfter > 0L -> "Baki ${IndianFormatUtils.formatInr(remainingAfter)}"
                else -> "Advance ${IndianFormatUtils.formatInr(abs(remainingAfter))}"
            }
            _events.emit("$actionWord ${IndianFormatUtils.formatInr(safeAmount)} (${summary.customerName}) · $tail")
        }
    }

    fun saveCategoryBudget(category: HouseholdCategory, monthlyLimitPaise: Long) {
        viewModelScope.launch {
            repository.setCategoryBudget(category, monthlyLimitPaise)
            _events.emit("Saved ${category.shortName} limit: ${IndianFormatUtils.formatInr(monthlyLimitPaise)}")
        }
    }

    fun removeCategoryBudget(category: HouseholdCategory) {
        viewModelScope.launch {
            repository.removeCategoryBudget(category)
            _events.emit("Removed budget limit for ${category.shortName}")
        }
    }

    fun buildPeriodKharchaShareText(): String {
        val state = uiState.value
        val periodLabel = state.transactionDateFilter?.label ?: if (state.periodMode == PeriodMode.MONTHLY) {
            IndianFormatUtils.formatMonthYear(state.selectedYear, state.selectedMonth)
        } else {
            "Year ${state.selectedYear}"
        }
        return buildString {
            appendLine("GharKhata — $periodLabel Hisab")
            appendLine("-----------------------------")
            appendLine("Kamai (Income): ${IndianFormatUtils.formatInr(state.totalIncomePaise)}")
            appendLine("Kharcha (Expense): ${IndianFormatUtils.formatInr(state.totalExpensePaise)}")
            appendLine("Bachat (Net Balance): ${IndianFormatUtils.formatInr(state.netSavingsPaise)}")
            if (state.expenseBreakdown.isNotEmpty()) {
                appendLine()
                appendLine("Category-wise Kharcha:")
                state.expenseBreakdown.forEach { item ->
                    appendLine("• ${item.category.displayName}: ${IndianFormatUtils.formatInr(item.totalPaise)} (${item.sharePercent.toInt()}%)")
                }
            }
            val recentExpenses = state.periodTransactions
                .filter { it.type == TransactionType.EXPENSE }
                .take(15)
            if (recentExpenses.isNotEmpty()) {
                appendLine()
                appendLine("Kharcha Entries:")
                recentExpenses.forEach { tx ->
                    val dateStr = IndianFormatUtils.formatFullDate(tx.year, tx.month, tx.day)
                    val customerPart = if (tx.customerName.isNotBlank()) " [${tx.customerName}]" else ""
                    val notePart = if (tx.note.isNotBlank()) " - ${tx.note}" else ""
                    appendLine("• $dateStr | ${tx.category.shortName}$customerPart: ${IndianFormatUtils.formatInr(tx.amountPaise)} (${tx.paymentMode.shortLabel})$notePart")
                }
            }
        }.trimEnd()
    }

    fun buildSingleTransactionShareText(tx: FamilyTransaction): String =
        formatSingleTransactionReceipt(tx)

    fun buildSelectedTransactionsReceiptShareText(selected: List<FamilyTransaction>): String {
        if (selected.isEmpty()) return buildPeriodKharchaShareText()
        return formatSelectedTransactionsReceipt(selected)
    }

    fun buildWhatsAppUdharReminderText(summary: CustomerUdharSummary): String {
        val pendingAmount = IndianFormatUtils.formatInr(abs(summary.netBalancePaise))
        val today = IndianFormatUtils.todayYmd()
        val todayStr = IndianFormatUtils.formatFullDate(today.year, today.month, today.day)
        return buildString {
            appendLine("Namaste ${summary.customerName} ji,")
            appendLine()
            when {
                summary.netBalancePaise > 0L -> {
                    appendLine("GharKhata Udhar Reminder ($todayStr):")
                    appendLine("Aapka *$pendingAmount* udhar baki hai (Lena Hai).")
                    appendLine("Kripya suvidha anusar payment kar dein. Dhanyawad!")
                }
                summary.netBalancePaise < 0L -> {
                    appendLine("GharKhata Udhar Update ($todayStr):")
                    appendLine("Meri taraf se aapka *$pendingAmount* baki hai (Dena Hai).")
                }
                else -> {
                    appendLine("GharKhata Update ($todayStr):")
                    appendLine("Aapka udhar hisab poora chukta ho gaya hai (₹0 baki). Dhanyawad!")
                }
            }
            if (summary.entries.isNotEmpty()) {
                appendLine()
                appendLine("Recent Hisab:")
                summary.entries.take(5).forEach { entry ->
                    val dateStr = IndianFormatUtils.formatFullDate(entry.year, entry.month, entry.day)
                    val tag = if (entry.type == UdharType.GAVE) "Diya" else "Liya"
                    val notePart = if (entry.note.isNotBlank()) " - ${entry.note}" else ""
                    appendLine("• $dateStr | $tag ${IndianFormatUtils.formatInr(entry.amountPaise)}$notePart")
                }
            }
        }.trimEnd()
    }

    fun buildCustomerUdharShareText(summary: CustomerUdharSummary): String {
        val statusLine = when {
            summary.netBalancePaise > 0L ->
                "Baki (Lena Hai): ${IndianFormatUtils.formatInr(summary.netBalancePaise)}"
            summary.netBalancePaise < 0L ->
                "Baki (Dena Hai): ${IndianFormatUtils.formatInr(abs(summary.netBalancePaise))}"
            else -> "Hisab Chukta (₹0 Baki)"
        }
        return buildString {
            appendLine("GharKhata Udhar Hisab — ${summary.customerName}")
            appendLine("-----------------------------")
            appendLine(statusLine)
            appendLine("Total Diya: ${IndianFormatUtils.formatInr(summary.totalGavePaise)}")
            appendLine("Total Liya: ${IndianFormatUtils.formatInr(summary.totalGotPaise)}")
            if (summary.entries.isNotEmpty()) {
                appendLine()
                appendLine("Recent Entries:")
                summary.entries.take(10).forEach { entry ->
                    val dateStr = IndianFormatUtils.formatFullDate(entry.year, entry.month, entry.day)
                    val tag = if (entry.type == UdharType.GAVE) "Diya" else "Liya"
                    val notePart = if (entry.note.isNotBlank()) " (${entry.note})" else ""
                    appendLine("• $dateStr | $tag: ${IndianFormatUtils.formatInr(entry.amountPaise)}$notePart")
                }
            }
        }.trimEnd()
    }

    fun buildAllUdharShareText(): String {
        val state = uiState.value
        val dateSuffix = state.udharDateFilter?.let { " (${it.label})" } ?: ""
        return buildString {
            appendLine("GharKhata — Udhar Khata Summary$dateSuffix")
            appendLine("-----------------------------")
            appendLine("Total Lena Hai (To Receive): ${IndianFormatUtils.formatInr(state.totalUdharToReceivePaise)}")
            appendLine("Total Dena Hai (To Give): ${IndianFormatUtils.formatInr(state.totalUdharToGivePaise)}")
            val pending = state.allCustomerUdharSummaries.filter { it.netBalancePaise != 0L }
            val pendingShops = state.allShopUdharSummaries.filter { it.remainingToPayPaise > 0L }
            val pendingMilkSales = state.syncedMilkSaleUdharForCustomerTab.filter { it.remainingPaise > 0L }
            val pendingMilkPurchases = state.syncedMilkPurchaseUdharForCustomerTab.filter { it.remainingPaise > 0L }
            if (pending.isNotEmpty()) {
                appendLine()
                appendLine("Pending Customers:")
                pending.forEach { customer ->
                    val tag = if (customer.netBalancePaise > 0L) "Lena Hai" else "Dena Hai"
                    appendLine("• ${customer.customerName}: ${IndianFormatUtils.formatInr(abs(customer.netBalancePaise))} ($tag)")
                }
            }
            if (pendingMilkSales.isNotEmpty()) {
                appendLine()
                appendLine("Doodh Bech Udhar (Lena Hai):")
                pendingMilkSales.forEach { party ->
                    appendLine("• ${party.partyName}: ${IndianFormatUtils.formatInr(party.remainingPaise)} (Lena Hai)")
                }
            }
            if (pendingMilkPurchases.isNotEmpty()) {
                appendLine()
                appendLine("Doodh Kharid Udhar (Dena Hai):")
                pendingMilkPurchases.forEach { party ->
                    appendLine("• ${party.partyName}: ${IndianFormatUtils.formatInr(party.remainingPaise)} (Dena Hai)")
                }
            }
            if (pendingShops.isNotEmpty()) {
                appendLine()
                appendLine("Udhar Shop (Dena Hai):")
                pendingShops.forEach { shop ->
                    appendLine("• ${shop.shopName}: ${IndianFormatUtils.formatInr(shop.remainingToPayPaise)} (Dena Hai)")
                }
            }
        }.trimEnd()
    }

    fun buildNextDayPlanShareText(): String {
        val pending = uiState.value.nextDayPlans.filter { !it.isPurchased }
        return buildString {
            appendLine("GharKhata — Kal Kya Lana Hai (Next Day Plan)")
            appendLine("-----------------------------")
            if (pending.isEmpty()) {
                appendLine("Sab saman aa gaya hai!")
            } else {
                pending.forEachIndexed { idx, item ->
                    val dateStr = IndianFormatUtils.formatFullDate(item.planYear, item.planMonth, item.planDay)
                    val est = if (item.estimatedAmountPaise > 0L) " (~${IndianFormatUtils.formatInr(item.estimatedAmountPaise)})" else ""
                    val notePart = if (item.note.isNotBlank()) " - ${item.note}" else ""
                    appendLine("${idx + 1}. ${item.title}$est$notePart [$dateStr]")
                }
            }
        }.trimEnd()
    }

    fun saveMilkCustomer(
        existingId: Long,
        customerName: String,
        customerPhone: String,
        itemName: String,
        unitLabel: String,
        defaultQuantity: Double,
        defaultRatePaise: Long,
        pricingMode: MilkPricingMode = MilkPricingMode.FIXED,
        defaultFat: Double = 0.0,
        ratePerFatPaise: Long = 0L,
        autoAddDaily: Boolean = true
    ) {
        val cleanName = customerName.trim()
        if (cleanName.isEmpty()) return
        val cleanItem = itemName.trim().ifBlank { "Buffalo Milk" }
        val cleanUnit = unitLabel.trim().ifBlank { "kg" }
        val safeQty = defaultQuantity.coerceAtLeast(0.05)
        val safeFat = if (pricingMode == MilkPricingMode.FAT) defaultFat.coerceAtLeast(0.0) else 0.0
        val safeRatePerFat = if (pricingMode == MilkPricingMode.FAT) ratePerFatPaise.coerceAtLeast(0L) else 0L
        val effectiveRate = if (pricingMode == MilkPricingMode.FAT && safeFat > 0.0 && safeRatePerFat > 0L) {
            IndianFormatUtils.computeFatRatePerUnitPaise(safeFat, safeRatePerFat)
        } else {
            defaultRatePaise.coerceAtLeast(0L)
        }
        val existingCustomer = if (existingId != 0L) {
            uiState.value.milkCustomers.firstOrNull { it.id == existingId }
        } else {
            null
        }
        viewModelScope.launch {
            repository.saveMilkCustomer(
                MilkCustomer(
                    id = existingId,
                    customerName = cleanName,
                    customerPhone = customerPhone.trim(),
                    itemName = cleanItem,
                    unitLabel = cleanUnit,
                    defaultQuantity = safeQty,
                    defaultRatePaise = effectiveRate,
                    pricingMode = pricingMode,
                    defaultFat = safeFat,
                    ratePerFatPaise = safeRatePerFat,
                    autoAddDaily = autoAddDaily,
                    autoStartDateMillis = existingCustomer?.autoStartDateMillis ?: 0L,
                    isActive = true,
                    createdAtMillis = existingCustomer?.createdAtMillis ?: System.currentTimeMillis()
                )
            )
            val rateInfo = if (pricingMode == MilkPricingMode.FAT && safeFat > 0.0 && safeRatePerFat > 0L) {
                IndianFormatUtils.formatFatRateSummary(safeFat, safeRatePerFat, cleanUnit)
            } else {
                "${IndianFormatUtils.formatInr(effectiveRate)}/$cleanUnit"
            }
            _events.emit(
                if (existingId == 0L) "$cleanName added (${IndianFormatUtils.formatQty(safeQty, cleanUnit)} · $rateInfo)"
                else "$cleanName updated ($rateInfo)"
            )
        }
    }

    fun deleteMilkCustomer(customerId: Long) {
        viewModelScope.launch {
            repository.deleteMilkCustomer(customerId)
            _events.emit("Customer deleted")
        }
    }

    fun markMilkCustomerSame(customer: MilkCustomer) {
        val date = filterState.value.milkSelectedDate
        val effectiveRate = customer.effectiveDefaultRatePaise()
        viewModelScope.launch {
            repository.upsertMilkSaleEntry(
                customer = customer,
                year = date.year,
                month = date.month,
                day = date.day,
                status = MilkSaleStatus.DELIVERED,
                quantity = customer.defaultQuantity,
                ratePaise = effectiveRate,
                pricingMode = customer.pricingMode,
                fatValue = customer.defaultFat,
                ratePerFatPaise = customer.ratePerFatPaise,
                note = ""
            )
            val totalPaise = IndianFormatUtils.computeSaleAmountPaise(customer.defaultQuantity, effectiveRate)
            _events.emit(
                "${customer.customerName}: Same ${IndianFormatUtils.formatQty(customer.defaultQuantity, customer.unitLabel)} (${IndianFormatUtils.formatInr(totalPaise)}) saved"
            )
        }
    }

    fun markMilkCustomerAbsent(customer: MilkCustomer) {
        val date = filterState.value.milkSelectedDate
        viewModelScope.launch {
            repository.upsertMilkSaleEntry(
                customer = customer,
                year = date.year,
                month = date.month,
                day = date.day,
                status = MilkSaleStatus.ABSENT,
                quantity = 0.0,
                ratePaise = customer.effectiveDefaultRatePaise(),
                pricingMode = customer.pricingMode,
                fatValue = customer.defaultFat,
                ratePerFatPaise = customer.ratePerFatPaise,
                note = ""
            )
            _events.emit("${customer.customerName}: Absent saved")
        }
    }

    fun saveCustomMilkSale(
        customer: MilkCustomer,
        year: Int,
        month: Int,
        day: Int,
        status: MilkSaleStatus,
        quantity: Double,
        ratePaise: Long,
        note: String,
        pricingMode: MilkPricingMode = customer.pricingMode,
        fatValue: Double = if (pricingMode == MilkPricingMode.FAT) customer.defaultFat else 0.0,
        ratePerFatPaise: Long = if (pricingMode == MilkPricingMode.FAT) customer.ratePerFatPaise else 0L
    ) {
        val effectiveRate = if (pricingMode == MilkPricingMode.FAT && fatValue > 0.0 && ratePerFatPaise > 0L) {
            IndianFormatUtils.computeFatRatePerUnitPaise(fatValue, ratePerFatPaise)
        } else {
            ratePaise
        }
        viewModelScope.launch {
            repository.upsertMilkSaleEntry(
                customer = customer,
                year = year,
                month = month,
                day = day,
                status = status,
                quantity = quantity,
                ratePaise = effectiveRate,
                pricingMode = pricingMode,
                fatValue = fatValue,
                ratePerFatPaise = ratePerFatPaise,
                note = note
            )
            val dateTag = IndianFormatUtils.formatShortDate(year, month, day)
            if (status == MilkSaleStatus.ABSENT) {
                _events.emit("${customer.customerName} ($dateTag): Absent saved")
            } else {
                val totalPaise = IndianFormatUtils.computeSaleAmountPaise(quantity, effectiveRate)
                _events.emit(
                    "${customer.customerName} ($dateTag): ${IndianFormatUtils.formatQty(quantity, customer.unitLabel)} (${IndianFormatUtils.formatInr(totalPaise)}) saved"
                )
            }
        }
    }

    fun clearMilkSaleEntry(entryId: Long) {
        viewModelScope.launch {
            repository.deleteMilkSaleEntry(entryId)
            _events.emit("Entry reset to pending")
        }
    }

    fun markAllPendingMilkCustomersSame() {
        val state = uiState.value
        val date = state.milkSelectedDate
        viewModelScope.launch {
            val count = repository.markAllPendingCustomersSameForDate(
                customers = state.milkCustomers,
                year = date.year,
                month = date.month,
                day = date.day
            )
            if (count > 0) {
                _events.emit("$count customers ka regular doodh same save ho gaya")
            } else {
                _events.emit("Sabhi customers ki entry pehle se save hai")
            }
        }
    }

    fun saveBulkPastMilkSales(
        customer: MilkCustomer,
        startDate: YmdDate,
        endDate: YmdDate,
        absentDates: Set<YmdDate>,
        quantity: Double,
        ratePaise: Long,
        note: String
    ) {
        viewModelScope.launch {
            val savedDays = repository.saveBulkPastMilkSales(
                customer = customer,
                startDate = startDate,
                endDate = endDate,
                absentDates = absentDates,
                quantity = quantity,
                ratePaise = ratePaise,
                note = note
            )
            if (savedDays > 0) {
                val absentInRange = absentDates.count { d ->
                    val m = IndianFormatUtils.ymdToUtcMillis(d.year, d.month, d.day)
                    val s = IndianFormatUtils.ymdToUtcMillis(startDate.year, startDate.month, startDate.day)
                    val e = IndianFormatUtils.ymdToUtcMillis(endDate.year, endDate.month, endDate.day)
                    m in s..e
                }
                val presentDays = (savedDays - absentInRange).coerceAtLeast(0)
                val absPart = if (absentInRange > 0) ", $absentInRange Absent" else ""
                _events.emit("${customer.customerName}: $presentDays din purana record save ho gaya$absPart")
            } else {
                _events.emit("Sahi start aur end date chunein")
            }
        }
    }

    fun saveShopUdharEntry(
        existingId: Long,
        shopName: String,
        shopPhone: String,
        type: ShopUdharType,
        itemName: String,
        amountPaise: Long,
        year: Int,
        month: Int,
        day: Int,
        note: String,
        paymentMode: PaymentMode = PaymentMode.UPI
    ) {
        val cleanShop = shopName.trim().take(80)
        if (cleanShop.isEmpty() || amountPaise <= 0L) return
        val cleanItem = itemName.trim().take(120).ifBlank {
            if (type == ShopUdharType.BOUGHT) "Udhar Saman" else "Payment Diya"
        }
        viewModelScope.launch {
            val entry = ShopUdharEntry(
                id = existingId,
                shopName = cleanShop,
                shopPhone = shopPhone.trim().take(24),
                type = type,
                itemName = cleanItem,
                amountPaise = amountPaise,
                year = year,
                month = month,
                day = day,
                dateMillis = IndianFormatUtils.ymdToUtcMillis(year, month, day),
                note = note.trim().take(160)
            )
            repository.saveShopUdharEntry(
                entry = entry,
                paymentMode = paymentMode,
                autoRecordExpense = existingId == 0L && type == ShopUdharType.PAID
            )
            val msg = when {
                existingId != 0L -> "Shop entry updated: $cleanItem ($cleanShop)"
                type == ShopUdharType.BOUGHT ->
                    "Saman added: $cleanItem · ${IndianFormatUtils.formatInr(amountPaise)} ($cleanShop)"
                else ->
                    "Chukta/Payment ${IndianFormatUtils.formatInr(amountPaise)} ($cleanShop) · Kharcha me auto-save ho gaya!"
            }
            _events.emit(msg)
        }
    }

    fun deleteShopUdharEntry(id: Long) {
        viewModelScope.launch {
            repository.deleteShopUdharEntry(id)
            _events.emit("Shop entry deleted")
        }
    }

    fun settleShopUdhar(
        summary: ShopUdharSummary,
        paidAmountPaise: Long = summary.remainingToPayPaise,
        paymentMode: PaymentMode = PaymentMode.UPI,
        note: String = ""
    ) {
        val safeAmount = paidAmountPaise.coerceAtLeast(0L)
        if (safeAmount <= 0L) return
        val today = IndianFormatUtils.todayYmd()
        val remainingAfter = summary.remainingToPayPaise - safeAmount
        val isFullSettle = remainingAfter <= 0L && summary.remainingToPayPaise > 0L
        val itemLabel = if (isFullSettle) "Udhar Chukta (Full Payment)" else "Udhar Payment (Partial)"
        val resolvedNote = note.trim().ifBlank {
            when {
                isFullSettle -> "Dukan ka poora hisab chukta kiya"
                remainingAfter > 0L -> "Kuch payment diya (Baki ${IndianFormatUtils.formatInr(remainingAfter)})"
                else -> "Dukan payment diya"
            }
        }
        viewModelScope.launch {
            repository.saveShopUdharEntry(
                entry = ShopUdharEntry(
                    id = 0L,
                    shopName = summary.shopName.trim(),
                    shopPhone = summary.shopPhone.trim(),
                    type = ShopUdharType.PAID,
                    itemName = itemLabel,
                    amountPaise = safeAmount,
                    year = today.year,
                    month = today.month,
                    day = today.day,
                    dateMillis = IndianFormatUtils.ymdToUtcMillis(today.year, today.month, today.day),
                    note = resolvedNote
                ),
                paymentMode = paymentMode,
                autoRecordExpense = true
            )
            val tail = when {
                remainingAfter == 0L -> "Poora Chukta ✓"
                remainingAfter > 0L -> "Baki ${IndianFormatUtils.formatInr(remainingAfter)}"
                else -> "Advance ${IndianFormatUtils.formatInr(abs(remainingAfter))}"
            }
            _events.emit(
                "Dukan Payment ${IndianFormatUtils.formatInr(safeAmount)} (${summary.shopName}) · $tail · Kharcha me save!"
            )
        }
    }

    fun buildShopUdharShareText(summary: ShopUdharSummary): String {
        val statusLine = when {
            summary.remainingToPayPaise > 0L ->
                "Baki (Dena Hai): ${IndianFormatUtils.formatInr(summary.remainingToPayPaise)}"
            summary.remainingToPayPaise < 0L ->
                "Advance Jama: ${IndianFormatUtils.formatInr(abs(summary.remainingToPayPaise))}"
            else -> "Hisab Clear (₹0 Baki)"
        }
        return buildString {
            appendLine("GharKhata — Udhar Shop Hisab (${summary.shopName})")
            appendLine("-----------------------------")
            appendLine(statusLine)
            appendLine("Total Saman Laya: ${IndianFormatUtils.formatInr(summary.totalBoughtPaise)}")
            appendLine("Total Payment Diya: ${IndianFormatUtils.formatInr(summary.totalPaidPaise)}")
            if (summary.entries.isNotEmpty()) {
                appendLine()
                appendLine("Saman & Payment Details:")
                summary.entries.take(15).forEach { entry ->
                    val d = IndianFormatUtils.formatFullDate(entry.year, entry.month, entry.day)
                    val tag = if (entry.type == ShopUdharType.BOUGHT) "Saman" else "Paid"
                    val notePart = if (entry.note.isNotBlank()) " (${entry.note})" else ""
                    appendLine("• $d | $tag: ${entry.itemName} — ${IndianFormatUtils.formatInr(entry.amountPaise)}$notePart")
                }
            }
        }.trimEnd()
    }

    fun buildAllShopUdharShareText(): String {
        val state = uiState.value
        val dateSuffix = state.shopUdharDateFilter?.let { " (${it.label})" } ?: ""
        return buildString {
            appendLine("GharKhata — Udhar Shop Summary$dateSuffix")
            appendLine("-----------------------------")
            appendLine("Total Dukan Baki (Dena Hai): ${IndianFormatUtils.formatInr(state.totalShopRemainingPaise)}")
            appendLine("Total Saman Laya: ${IndianFormatUtils.formatInr(state.totalShopBoughtPaise)}")
            appendLine("Total Payment Diya: ${IndianFormatUtils.formatInr(state.totalShopPaidPaise)}")
            val pending = state.allShopUdharSummaries.filter { it.remainingToPayPaise > 0L }
            if (pending.isNotEmpty()) {
                appendLine()
                appendLine("Dukan-wise Baki:")
                pending.forEach { shop ->
                    appendLine("• ${shop.shopName}: ${IndianFormatUtils.formatInr(shop.remainingToPayPaise)} baki")
                }
            }
        }.trimEnd()
    }

    fun recordMilkBillToKamai(summary: CustomerMonthlyMilkSummary, paymentMode: PaymentMode = PaymentMode.CASH) {
        if (summary.totalAmountPaise <= 0L) return
        val today = IndianFormatUtils.todayYmd()
        val monthLabel = IndianFormatUtils.formatShortMonthYear(summary.year, summary.month)
        val qtyStr = IndianFormatUtils.formatQty(summary.totalQuantity, summary.customer.unitLabel)
        saveTransaction(
            existingId = 0L,
            type = TransactionType.INCOME,
            amountPaise = summary.totalAmountPaise,
            category = HouseholdCategory.MILK_SALES_INCOME,
            paymentMode = paymentMode,
            year = today.year,
            month = today.month,
            day = today.day,
            note = "${summary.customer.itemName} Bill ($monthLabel · $qtyStr)",
            customerName = summary.customer.customerName
        )
    }

    fun recordMilkBillToUdhar(summary: CustomerMonthlyMilkSummary) {
        if (summary.totalAmountPaise <= 0L) return
        val today = IndianFormatUtils.todayYmd()
        val monthLabel = IndianFormatUtils.formatShortMonthYear(summary.year, summary.month)
        val qtyStr = IndianFormatUtils.formatQty(summary.totalQuantity, summary.customer.unitLabel)
        saveUdharEntry(
            existingId = 0L,
            customerName = summary.customer.customerName,
            customerPhone = summary.customer.customerPhone,
            type = UdharType.GAVE,
            amountPaise = summary.totalAmountPaise,
            year = today.year,
            month = today.month,
            day = today.day,
            note = "${summary.customer.itemName} Bill ($monthLabel · $qtyStr)"
        )
    }

    fun buildCustomerMonthlyMilkSummary(
        customer: MilkCustomer,
        year: Int,
        month: Int
    ): CustomerMonthlyMilkSummary {
        val monthEntries = uiState.value.allMilkSaleEntries
            .filter { it.customerId == customer.id && it.year == year && it.month == month }
            .sortedBy { it.day }
        val present = monthEntries.filter { it.status == MilkSaleStatus.DELIVERED }
        val absent = monthEntries.filter { it.status == MilkSaleStatus.ABSENT }
        return CustomerMonthlyMilkSummary(
            customer = customer,
            year = year,
            month = month,
            entries = monthEntries,
            presentDays = present.size,
            absentDays = absent.size,
            totalQuantity = present.sumOf { it.quantity },
            totalAmountPaise = present.sumOf { it.totalAmountPaise }
        )
    }

    fun buildCustomerMonthlyMilkBillText(summary: CustomerMonthlyMilkSummary): String {
        val monthLabel = IndianFormatUtils.formatMonthYear(summary.year, summary.month)
        val unit = summary.customer.unitLabel
        return buildString {
            appendLine("Namaste ${summary.customer.customerName} ji,")
            appendLine("GharKhata — ${summary.customer.itemName} Bill ($monthLabel)")
            appendLine("-----------------------------")
            appendLine("Present Days: ${summary.presentDays} | Absent: ${summary.absentDays}")
            appendLine("Total Qty: ${IndianFormatUtils.formatQty(summary.totalQuantity, unit)}")
            appendLine("Total Bill: ${IndianFormatUtils.formatInr(summary.totalAmountPaise)}")
            if (summary.entries.isNotEmpty()) {
                appendLine("-----------------------------")
                summary.entries.forEach { entry ->
                    val d = IndianFormatUtils.formatShortDate(entry.year, entry.month, entry.day)
                    if (entry.status == MilkSaleStatus.ABSENT) {
                        appendLine("• $d: Absent (0 $unit)")
                    } else {
                        val qtyStr = IndianFormatUtils.formatQty(entry.quantity, entry.unitLabel)
                        val rateStr = IndianFormatUtils.formatInr(entry.ratePaise)
                        val amtStr = IndianFormatUtils.formatInr(entry.totalAmountPaise)
                        val fatPart = if (entry.pricingMode == MilkPricingMode.FAT && entry.fatValue > 0.0 && entry.ratePerFatPaise > 0L) {
                            " [${IndianFormatUtils.formatFat(entry.fatValue)} Fat × ${IndianFormatUtils.formatInr(entry.ratePerFatPaise)}]"
                        } else ""
                        appendLine("• $d: $qtyStr × $rateStr$fatPart = $amtStr")
                    }
                }
            }
            appendLine("-----------------------------")
            append("Dhanyawad!")
        }.trimEnd()
    }

    fun buildDailyMilkRegisterShareText(): String {
        val state = uiState.value
        val d = state.milkSelectedDate
        val dateStr = IndianFormatUtils.formatFullDate(d.year, d.month, d.day)
        return buildString {
            appendLine("GharKhata — Daily Doodh / Item Sales ($dateStr)")
            appendLine("-----------------------------")
            appendLine("Delivered: ${state.milkDayDeliveredCount} | Absent: ${state.milkDayAbsentCount} | Pending: ${state.milkDayPendingCount}")
            appendLine("Total Qty: ${IndianFormatUtils.formatQty(state.milkDayTotalQty, "kg")}")
            appendLine("Total Sales: ${IndianFormatUtils.formatInr(state.milkDayTotalAmountPaise)}")
            if (state.allDailyMilkRows.isNotEmpty()) {
                appendLine("-----------------------------")
                state.allDailyMilkRows.forEachIndexed { idx, row ->
                    val entry = row.entryForDate
                    val statusLine = when {
                        entry == null -> "Pending (Regular ${IndianFormatUtils.formatQty(row.customer.defaultQuantity, row.customer.unitLabel)})"
                        entry.status == MilkSaleStatus.ABSENT -> "Absent"
                        else -> {
                            val fatPart = if (entry.pricingMode == MilkPricingMode.FAT && entry.fatValue > 0.0 && entry.ratePerFatPaise > 0L) {
                                " [${IndianFormatUtils.formatFat(entry.fatValue)} Fat × ${IndianFormatUtils.formatInr(entry.ratePerFatPaise)}]"
                            } else ""
                            "${IndianFormatUtils.formatQty(entry.quantity, entry.unitLabel)} × ${IndianFormatUtils.formatInr(entry.ratePaise)}$fatPart = ${IndianFormatUtils.formatInr(entry.totalAmountPaise)}"
                        }
                    }
                    appendLine("${idx + 1}. ${row.customer.customerName} (${row.customer.itemName}): $statusLine")
                }
            }
        }.trimEnd()
    }

    fun setMilkPurchaseDate(date: YmdDate) {
        filterState.update { it.copy(milkPurchaseSelectedDate = date) }
    }

    fun stepMilkPurchaseDate(deltaDays: Int) {
        filterState.update { current ->
            current.copy(milkPurchaseSelectedDate = IndianFormatUtils.stepYmd(current.milkPurchaseSelectedDate, deltaDays))
        }
    }

    fun jumpMilkPurchaseDateToToday() {
        filterState.update { it.copy(milkPurchaseSelectedDate = IndianFormatUtils.todayYmd()) }
        syncAutoMilkPurchases(showMessage = false)
    }

    fun saveMilkPurchasePlan(
        existingId: Long,
        vendorName: String,
        itemName: String,
        unitLabel: String,
        defaultQuantity: Double,
        defaultRatePaise: Long,
        paymentMode: PaymentMode,
        autoAddToExpense: Boolean,
        startDate: YmdDate,
        pricingMode: MilkPricingMode = MilkPricingMode.FIXED,
        defaultFat: Double = 0.0,
        ratePerFatPaise: Long = 0L
    ) {
        val cleanVendor = vendorName.trim().take(80).ifBlank { "Regular Doodhwala" }
        val cleanItem = itemName.trim().take(60).ifBlank { "Buffalo Milk" }
        val cleanUnit = unitLabel.trim().take(16).ifBlank { "kg" }
        val safeFat = if (pricingMode == MilkPricingMode.FAT) defaultFat.coerceAtLeast(0.0) else 0.0
        val safeRatePerFat = if (pricingMode == MilkPricingMode.FAT) ratePerFatPaise.coerceAtLeast(0L) else 0L
        val effectiveRate = if (pricingMode == MilkPricingMode.FAT && safeFat > 0.0 && safeRatePerFat > 0L) {
            IndianFormatUtils.computeFatRatePerUnitPaise(safeFat, safeRatePerFat)
        } else {
            defaultRatePaise
        }
        if (defaultQuantity <= 0.0 || effectiveRate <= 0L) return

        viewModelScope.launch {
            val plan = MilkPurchasePlan(
                id = existingId,
                vendorName = cleanVendor,
                itemName = cleanItem,
                unitLabel = cleanUnit,
                defaultQuantity = defaultQuantity,
                defaultRatePaise = effectiveRate,
                pricingMode = pricingMode,
                defaultFat = safeFat,
                ratePerFatPaise = safeRatePerFat,
                paymentMode = paymentMode,
                autoAddToExpense = autoAddToExpense,
                startYear = startDate.year,
                startMonth = startDate.month,
                startDay = startDate.day,
                startDateMillis = IndianFormatUtils.ymdToUtcMillis(startDate.year, startDate.month, startDate.day),
                isActive = true
            )
            repository.saveMilkPurchasePlan(plan)
            val dailyAmt = IndianFormatUtils.computeSaleAmountPaise(defaultQuantity, effectiveRate)
            val msg = if (existingId == 0L) {
                if (autoAddToExpense) {
                    "$cleanVendor added · Roj ${IndianFormatUtils.formatInr(dailyAmt)} auto Udhar (Dena Hai) me judega"
                } else {
                    "$cleanVendor added"
                }
            } else {
                "$cleanVendor plan updated"
            }
            _events.emit(msg)
        }
    }

    fun deleteMilkPurchasePlan(planId: Long) {
        viewModelScope.launch {
            repository.deleteMilkPurchasePlan(planId)
            _events.emit("Regular doodh plan deleted")
        }
    }

    fun markMilkPurchaseSame(plan: MilkPurchasePlan) {
        val date = filterState.value.milkPurchaseSelectedDate
        val effectiveRate = plan.effectiveDefaultRatePaise()
        viewModelScope.launch {
            repository.saveDailyMilkPurchase(
                plan = plan,
                year = date.year,
                month = date.month,
                day = date.day,
                status = MilkSaleStatus.DELIVERED,
                quantity = plan.defaultQuantity,
                ratePaise = effectiveRate,
                pricingMode = plan.pricingMode,
                fatValue = plan.defaultFat,
                ratePerFatPaise = plan.ratePerFatPaise,
                paymentMode = plan.paymentMode,
                note = ""
            )
            val totalPaise = IndianFormatUtils.computeSaleAmountPaise(plan.defaultQuantity, effectiveRate)
            _events.emit(
                "${plan.vendorName}: ${IndianFormatUtils.formatQty(plan.defaultQuantity, plan.unitLabel)} (${IndianFormatUtils.formatInr(totalPaise)}) · Udhar updated"
            )
        }
    }

    fun markMilkPurchaseAbsent(plan: MilkPurchasePlan) {
        val date = filterState.value.milkPurchaseSelectedDate
        viewModelScope.launch {
            repository.saveDailyMilkPurchase(
                plan = plan,
                year = date.year,
                month = date.month,
                day = date.day,
                status = MilkSaleStatus.ABSENT,
                quantity = 0.0,
                ratePaise = plan.effectiveDefaultRatePaise(),
                pricingMode = plan.pricingMode,
                fatValue = plan.defaultFat,
                ratePerFatPaise = plan.ratePerFatPaise,
                paymentMode = plan.paymentMode,
                note = ""
            )
            _events.emit("${plan.vendorName}: Absent marked · Udhar me ₹0 (nahi juda)")
        }
    }

    fun saveCustomMilkPurchase(
        plan: MilkPurchasePlan,
        year: Int,
        month: Int,
        day: Int,
        status: MilkSaleStatus,
        quantity: Double,
        ratePaise: Long,
        paymentMode: PaymentMode,
        note: String,
        pricingMode: MilkPricingMode = plan.pricingMode,
        fatValue: Double = if (pricingMode == MilkPricingMode.FAT) plan.defaultFat else 0.0,
        ratePerFatPaise: Long = if (pricingMode == MilkPricingMode.FAT) plan.ratePerFatPaise else 0L
    ) {
        val effectiveRate = if (pricingMode == MilkPricingMode.FAT && fatValue > 0.0 && ratePerFatPaise > 0L) {
            IndianFormatUtils.computeFatRatePerUnitPaise(fatValue, ratePerFatPaise)
        } else {
            ratePaise
        }
        viewModelScope.launch {
            repository.saveDailyMilkPurchase(
                plan = plan,
                year = year,
                month = month,
                day = day,
                status = status,
                quantity = if (status == MilkSaleStatus.ABSENT) 0.0 else quantity,
                ratePaise = effectiveRate,
                pricingMode = pricingMode,
                fatValue = fatValue,
                ratePerFatPaise = ratePerFatPaise,
                paymentMode = paymentMode,
                note = note
            )
            val dateTag = IndianFormatUtils.formatShortDate(year, month, day)
            val msg = if (status == MilkSaleStatus.ABSENT) {
                "${plan.vendorName} ($dateTag): Absent · Udhar me ₹0"
            } else {
                val totalPaise = IndianFormatUtils.computeSaleAmountPaise(quantity, effectiveRate)
                "${plan.vendorName} ($dateTag): ${IndianFormatUtils.formatQty(quantity, plan.unitLabel)} (${IndianFormatUtils.formatInr(totalPaise)}) · Udhar updated"
            }
            _events.emit(msg)
        }
    }

    fun settleMilkSaleUdhar(
        customerId: Long,
        customerName: String,
        receivedAmountPaise: Long,
        paymentMode: PaymentMode = PaymentMode.CASH,
        note: String = ""
    ) {
        val safeAmount = receivedAmountPaise.coerceAtLeast(0L)
        if (safeAmount <= 0L || customerName.isBlank()) return
        val currentRemaining = getCustomerRemainingUdharPaise(customerId)
        val remainingAfter = currentRemaining - safeAmount
        val today = IndianFormatUtils.todayYmd()
        val resolvedNote = note.trim().ifBlank {
            when {
                currentRemaining > 0L && remainingAfter == 0L -> "Poora payment mila"
                remainingAfter > 0L -> "Kuch mila (Baki ${IndianFormatUtils.formatInr(remainingAfter)})"
                else -> "Milk payment mila"
            }
        }
        viewModelScope.launch {
            repository.recordMilkPayment(
                direction = MilkPaymentDirection.SALE_RECEIVED,
                partyId = customerId,
                partyName = customerName,
                amountPaise = safeAmount,
                paymentMode = paymentMode,
                year = today.year,
                month = today.month,
                day = today.day,
                note = resolvedNote
            )
            val tail = when {
                remainingAfter == 0L -> "Poora Chukta ✓"
                remainingAfter > 0L -> "Baki ${IndianFormatUtils.formatInr(remainingAfter)}"
                else -> "Advance ${IndianFormatUtils.formatInr(abs(remainingAfter))}"
            }
            _events.emit(
                "Paisa Aaya ${IndianFormatUtils.formatInr(safeAmount)} ($customerName) · $tail · Income me save!"
            )
        }
    }

    fun settleMilkPurchaseUdhar(
        planId: Long,
        vendorName: String,
        paidAmountPaise: Long,
        paymentMode: PaymentMode = PaymentMode.CASH,
        note: String = ""
    ) {
        val safeAmount = paidAmountPaise.coerceAtLeast(0L)
        if (safeAmount <= 0L || vendorName.isBlank()) return
        val currentRemaining = getVendorRemainingUdharPaise(planId)
        val remainingAfter = currentRemaining - safeAmount
        val today = IndianFormatUtils.todayYmd()
        val resolvedNote = note.trim().ifBlank {
            when {
                currentRemaining > 0L && remainingAfter == 0L -> "Poora hisab chukta"
                remainingAfter > 0L -> "Kuch diya (Baki ${IndianFormatUtils.formatInr(remainingAfter)})"
                else -> "Milk payment diya"
            }
        }
        viewModelScope.launch {
            repository.recordMilkPayment(
                direction = MilkPaymentDirection.PURCHASE_PAID,
                partyId = planId,
                partyName = vendorName,
                amountPaise = safeAmount,
                paymentMode = paymentMode,
                year = today.year,
                month = today.month,
                day = today.day,
                note = resolvedNote
            )
            val tail = when {
                remainingAfter == 0L -> "Poora Chukta ✓"
                remainingAfter > 0L -> "Baki ${IndianFormatUtils.formatInr(remainingAfter)}"
                else -> "Advance ${IndianFormatUtils.formatInr(abs(remainingAfter))}"
            }
            _events.emit(
                "Chukta ${IndianFormatUtils.formatInr(safeAmount)} ($vendorName) · $tail · Kharcha me save!"
            )
        }
    }

    fun buildVendorMonthlyMilkPurchaseSummary(
        plan: MilkPurchasePlan,
        year: Int,
        month: Int
    ): VendorMonthlyMilkPurchaseSummary {
        val monthEntries = uiState.value.allMilkPurchaseEntries
            .filter { it.planId == plan.id && it.year == year && it.month == month }
            .sortedBy { it.day }
        val present = monthEntries.filter { it.status == MilkSaleStatus.DELIVERED }
        val absent = monthEntries.filter { it.status == MilkSaleStatus.ABSENT }
        return VendorMonthlyMilkPurchaseSummary(
            plan = plan,
            year = year,
            month = month,
            entries = monthEntries,
            presentDays = present.size,
            absentDays = absent.size,
            totalQuantity = present.sumOf { it.quantity },
            totalAmountPaise = present.sumOf { it.totalAmountPaise }
        )
    }

    fun buildVendorMonthlyMilkBillText(summary: VendorMonthlyMilkPurchaseSummary): String {
        val monthLabel = IndianFormatUtils.formatMonthYear(summary.year, summary.month)
        val unit = summary.plan.unitLabel
        val remainingUdhar = getVendorRemainingUdharPaise(summary.plan.id)
        return buildString {
            appendLine("Namaste ${summary.plan.vendorName} ji,")
            appendLine("GharKhata — ${summary.plan.itemName} Kharid Hisab ($monthLabel)")
            appendLine("-----------------------------")
            appendLine("Present Days: ${summary.presentDays} | Absent: ${summary.absentDays}")
            appendLine("Total Qty: ${IndianFormatUtils.formatQty(summary.totalQuantity, unit)}")
            appendLine("Month Bill: ${IndianFormatUtils.formatInr(summary.totalAmountPaise)}")
            if (remainingUdhar > 0L) {
                appendLine("Kul Baki Udhar (Dena Hai): ${IndianFormatUtils.formatInr(remainingUdhar)}")
            }
            if (summary.entries.isNotEmpty()) {
                appendLine("-----------------------------")
                summary.entries.forEach { entry ->
                    val d = IndianFormatUtils.formatShortDate(entry.year, entry.month, entry.day)
                    if (entry.status == MilkSaleStatus.ABSENT) {
                        appendLine("• $d: Absent (0 $unit)")
                    } else {
                        val qtyStr = IndianFormatUtils.formatQty(entry.quantity, entry.unitLabel)
                        val rateStr = IndianFormatUtils.formatInr(entry.ratePaise)
                        val amtStr = IndianFormatUtils.formatInr(entry.totalAmountPaise)
                        val fatPart = if (entry.pricingMode == MilkPricingMode.FAT && entry.fatValue > 0.0 && entry.ratePerFatPaise > 0L) {
                            " [${IndianFormatUtils.formatFat(entry.fatValue)} Fat × ${IndianFormatUtils.formatInr(entry.ratePerFatPaise)}]"
                        } else ""
                        appendLine("• $d: $qtyStr × $rateStr$fatPart = $amtStr")
                    }
                }
            }
            appendLine("-----------------------------")
            append("Dhanyawad!")
        }.trimEnd()
    }

    fun getCustomerRemainingUdharPaise(customerId: Long): Long {
        val state = uiState.value
        val billed = state.allMilkSaleEntries
            .filter { it.customerId == customerId && it.status == MilkSaleStatus.DELIVERED }
            .sumOf { it.totalAmountPaise }
        val paid = state.allMilkPayments
            .filter { it.direction == MilkPaymentDirection.SALE_RECEIVED && it.partyId == customerId }
            .sumOf { it.amountPaise }
        return billed - paid
    }

    fun getCustomerTotalPaidPaise(customerId: Long): Long {
        return uiState.value.allMilkPayments
            .filter { it.direction == MilkPaymentDirection.SALE_RECEIVED && it.partyId == customerId }
            .sumOf { it.amountPaise }
    }

    fun getCustomerMonthReceivedPaise(customerId: Long, year: Int, month: Int): Long {
        return uiState.value.allMilkPayments
            .filter {
                it.direction == MilkPaymentDirection.SALE_RECEIVED &&
                    it.partyId == customerId &&
                    it.year == year &&
                    it.month == month
            }
            .sumOf { it.amountPaise }
    }

    fun getVendorRemainingUdharPaise(planId: Long): Long {
        val state = uiState.value
        val billed = state.allMilkPurchaseEntries
            .filter { it.planId == planId && it.status == MilkSaleStatus.DELIVERED }
            .sumOf { it.totalAmountPaise }
        val paid = state.allMilkPayments
            .filter { it.direction == MilkPaymentDirection.PURCHASE_PAID && it.partyId == planId }
            .sumOf { it.amountPaise }
        return billed - paid
    }

    fun getVendorTotalPaidPaise(planId: Long): Long {
        return uiState.value.allMilkPayments
            .filter { it.direction == MilkPaymentDirection.PURCHASE_PAID && it.partyId == planId }
            .sumOf { it.amountPaise }
    }

    fun getVendorMonthPaidPaise(planId: Long, year: Int, month: Int): Long {
        return uiState.value.allMilkPayments
            .filter {
                it.direction == MilkPaymentDirection.PURCHASE_PAID &&
                    it.partyId == planId &&
                    it.year == year &&
                    it.month == month
            }
            .sumOf { it.amountPaise }
    }

    fun buildDailyMilkPurchaseShareText(): String {
        val state = uiState.value
        val d = state.milkPurchaseSelectedDate
        val dateLabel = IndianFormatUtils.formatFullDate(d.year, d.month, d.day)
        val monthLabel = IndianFormatUtils.formatMonthYear(d.year, d.month)
        return buildString {
            appendLine("GharKhata — Regular Doodh Kharid ($dateLabel)")
            appendLine("-----------------------------")
            appendLine("Aaj Kharida: ${IndianFormatUtils.formatQty(state.milkPurchaseDayTotalQty, "kg")} · ${IndianFormatUtils.formatInr(state.milkPurchaseDayTotalAmountPaise)}")
            appendLine("$monthLabel Total: ${IndianFormatUtils.formatQty(state.milkPurchaseMonthTotalQty, "kg")} · ${IndianFormatUtils.formatInr(state.milkPurchaseMonthTotalAmountPaise)}")
            if (state.dailyMilkPurchaseRows.isNotEmpty()) {
                appendLine()
                state.dailyMilkPurchaseRows.forEachIndexed { idx, row ->
                    val entry = row.entryForDate
                    val statusLine = when {
                        entry == null -> "Pending"
                        entry.status == MilkSaleStatus.ABSENT -> "Absent (₹0)"
                        else -> {
                            val fatPart = if (entry.pricingMode == MilkPricingMode.FAT && entry.fatValue > 0.0 && entry.ratePerFatPaise > 0L) {
                                " [${IndianFormatUtils.formatFat(entry.fatValue)} Fat × ${IndianFormatUtils.formatInr(entry.ratePerFatPaise)}]"
                            } else ""
                            "${IndianFormatUtils.formatQty(entry.quantity, entry.unitLabel)} × ${IndianFormatUtils.formatInr(entry.ratePaise)}$fatPart = ${IndianFormatUtils.formatInr(entry.totalAmountPaise)}"
                        }
                    }
                    appendLine("${idx + 1}. ${row.plan.vendorName} (${row.plan.itemName}): $statusLine")
                }
            }
        }.trimEnd()
    }

    suspend fun generateJsonBackup(): String = repository.exportJsonBackup()

    suspend fun generateCsvExport(): String = repository.exportCsv()

    fun stageJsonRestore(rawJson: String) {
        val parsed = repository.parseJsonBackup(rawJson)
        parsed.onSuccess { data ->
            if (data.transactions.isEmpty() &&
                data.budgets.isEmpty() &&
                data.udharEntries.isEmpty() &&
                data.nextDayPlans.isEmpty() &&
                data.milkCustomers.isEmpty() &&
                data.milkSaleEntries.isEmpty() &&
                data.shopUdharEntries.isEmpty() &&
                data.milkPurchasePlans.isEmpty() &&
                data.milkPurchaseEntries.isEmpty() &&
                data.milkPayments.isEmpty()
            ) {
                _events.tryEmit("No valid records found in backup file.")
            } else {
                filterState.update { it.copy(pendingRestoreData = data) }
            }
        }.onFailure { err ->
            _events.tryEmit(err.message ?: "Could not read JSON backup file.")
        }
    }

    fun confirmRestore(replaceExisting: Boolean) {
        val pending = filterState.value.pendingRestoreData ?: return
        filterState.update { it.copy(pendingRestoreData = null) }
        viewModelScope.launch {
            repository.applyRestoredBackup(pending, replaceExisting = replaceExisting)
            val modeText = if (replaceExisting) "Restored" else "Merged"
            _events.emit(
                "$modeText ${pending.transactions.size} entries, ${pending.udharEntries.size} udhar, ${pending.shopUdharEntries.size} shop udhar & ${pending.milkCustomers.size} milk customers"
            )
        }
    }

    fun dismissPendingRestore() {
        filterState.update { it.copy(pendingRestoreData = null) }
    }

    fun clearAllData() {
        viewModelScope.launch {
            repository.clearAllData()
            _events.emit("All local records cleared")
        }
    }

    fun notifyMessage(message: String) {
        _events.tryEmit(message)
    }

    private fun buildUiState(
        allTransactions: List<FamilyTransaction>,
        allBudgets: List<CategoryBudget>,
        allUdharEntries: List<UdharEntry>,
        allPlans: List<NextDayPlanItem>,
        allMilkCustomers: List<MilkCustomer>,
        allMilkSales: List<MilkSaleEntry>,
        allShopUdharEntries: List<ShopUdharEntry>,
        allMilkPurchasePlans: List<MilkPurchasePlan>,
        allMilkPurchaseEntries: List<MilkPurchaseEntry>,
        allMilkPayments: List<MilkPayment>,
        themePref: ThemePreference,
        filter: FilterState
    ): FinanceUiState {
        val activeTxDateRange = filter.transactionDateFilter
        val periodTransactions = allTransactions.filter { tx ->
            if (activeTxDateRange != null) {
                val txDayMillis = IndianFormatUtils.ymdToUtcMillis(tx.year, tx.month, tx.day)
                activeTxDateRange.contains(txDayMillis)
            } else {
                when (filter.periodMode) {
                    PeriodMode.MONTHLY -> tx.year == filter.selectedYear && tx.month == filter.selectedMonth
                    PeriodMode.YEARLY -> tx.year == filter.selectedYear
                }
            }
        }

        val query = filter.searchQuery.trim()
        val filteredTransactions = periodTransactions.filter { tx ->
            val matchesType = filter.typeFilter == null || tx.type == filter.typeFilter
            val matchesQuery = query.isEmpty() ||
                tx.note.contains(query, ignoreCase = true) ||
                tx.customerName.contains(query, ignoreCase = true) ||
                tx.category.displayName.contains(query, ignoreCase = true) ||
                tx.category.hinglishHint.contains(query, ignoreCase = true) ||
                tx.paymentMode.label.contains(query, ignoreCase = true)
            matchesType && matchesQuery
        }

        val totalIncome = periodTransactions
            .filter { it.type == TransactionType.INCOME }
            .sumOf { it.amountPaise }
        val totalExpense = periodTransactions
            .filter { it.type == TransactionType.EXPENSE }
            .sumOf { it.amountPaise }
        val netSavings = totalIncome - totalExpense
        val savingsRate = if (totalIncome > 0L) {
            ((netSavings.toDouble() / totalIncome.toDouble()) * 100.0).toInt()
        } else {
            0
        }

        val expenseBreakdown = buildCategoryBreakdown(
            transactions = periodTransactions.filter { it.type == TransactionType.EXPENSE },
            grandTotalPaise = totalExpense
        )
        val incomeBreakdown = buildCategoryBreakdown(
            transactions = periodTransactions.filter { it.type == TransactionType.INCOME },
            grandTotalPaise = totalIncome
        )

        val paymentModeBreakdown = buildPaymentModeBreakdown(
            transactions = periodTransactions.filter { it.type == TransactionType.EXPENSE },
            grandTotalPaise = totalExpense
        )

        val comparisonPoints = buildComparisonPoints(
            allTransactions = allTransactions,
            periodMode = filter.periodMode,
            selectedYear = filter.selectedYear,
            selectedMonth = filter.selectedMonth
        )

        val monthExpenses = allTransactions.filter {
            it.type == TransactionType.EXPENSE &&
                it.year == filter.selectedYear &&
                it.month == filter.selectedMonth
        }
        val spentByCategory = monthExpenses.groupBy { it.category }
            .mapValues { (_, items) -> items.sumOf { it.amountPaise } }
        val budgetByCategory = allBudgets.associateBy { it.category }

        val budgetStatuses = HouseholdCategory.expenseCategories.map { category ->
            val spent = spentByCategory[category] ?: 0L
            val limit = budgetByCategory[category]?.monthlyLimitPaise
            val ratio = if (limit != null && limit > 0L) {
                spent.toFloat() / limit.toFloat()
            } else {
                0f
            }
            val alertLevel = when {
                limit == null || limit <= 0L -> BudgetAlertLevel.NO_BUDGET
                ratio >= 1.0f -> BudgetAlertLevel.EXCEEDED_100
                ratio >= 0.8f -> BudgetAlertLevel.WARNING_80
                else -> BudgetAlertLevel.SAFE
            }
            CategoryBudgetStatus(
                category = category,
                spentPaise = spent,
                limitPaise = limit,
                progressRatio = ratio,
                alertLevel = alertLevel
            )
        }.sortedWith(
            compareByDescending<CategoryBudgetStatus> { it.limitPaise != null }
                .thenByDescending { it.progressRatio }
                .thenByDescending { it.spentPaise }
        )

        val configuredStatuses = budgetStatuses.filter { it.limitPaise != null }
        val totalBudgetLimit = configuredStatuses.sumOf { it.limitPaise ?: 0L }
        val totalBudgetedSpent = configuredStatuses.sumOf { it.spentPaise }
        val warningCount = configuredStatuses.count { it.alertLevel == BudgetAlertLevel.WARNING_80 }
        val exceededCount = configuredStatuses.count { it.alertLevel == BudgetAlertLevel.EXCEEDED_100 }

        val activeUdharDateRange = filter.udharDateFilter
        val udharEntriesInDateScope = if (activeUdharDateRange != null) {
            allUdharEntries.filter { entry ->
                val entryDayMillis = IndianFormatUtils.ymdToUtcMillis(entry.year, entry.month, entry.day)
                activeUdharDateRange.contains(entryDayMillis)
            }
        } else {
            allUdharEntries
        }

        val customerSummaries = udharEntriesInDateScope
            .groupBy { it.customerName.trim().lowercase() }
            .values
            .map { entries ->
                val sorted = entries.sortedWith(
                    compareByDescending<UdharEntry> { it.dateMillis }.thenByDescending { it.id }
                )
                val displayName = sorted.first().customerName.trim()
                val phone = sorted.firstOrNull { it.customerPhone.isNotBlank() }?.customerPhone ?: ""
                val totalGave = sorted.filter { it.type == UdharType.GAVE }.sumOf { it.amountPaise }
                val totalGot = sorted.filter { it.type == UdharType.GOT }.sumOf { it.amountPaise }
                CustomerUdharSummary(
                    customerName = displayName,
                    customerPhone = phone,
                    totalGavePaise = totalGave,
                    totalGotPaise = totalGot,
                    netBalancePaise = totalGave - totalGot,
                    entryCount = sorted.size,
                    lastDateMillis = sorted.first().dateMillis,
                    entries = sorted
                )
            }
            .sortedWith(
                compareByDescending<CustomerUdharSummary> { it.netBalancePaise != 0L }
                    .thenByDescending { it.lastDateMillis }
            )

        val totalToReceive = customerSummaries
            .filter { it.netBalancePaise > 0L }
            .sumOf { it.netBalancePaise }
        val totalToGive = customerSummaries
            .filter { it.netBalancePaise < 0L }
            .sumOf { abs(it.netBalancePaise) }

        val udharQuery = filter.udharSearchQuery.trim()
        val filteredCustomers = customerSummaries.filter { summary ->
            val matchesFilter = when (filter.udharFilter) {
                UdharFilter.ALL -> true
                UdharFilter.TO_RECEIVE -> summary.netBalancePaise > 0L
                UdharFilter.TO_GIVE -> summary.netBalancePaise < 0L
                UdharFilter.SETTLED -> summary.netBalancePaise == 0L
            }
            val matchesQuery = udharQuery.isEmpty() ||
                summary.customerName.contains(udharQuery, ignoreCase = true) ||
                summary.customerPhone.contains(udharQuery, ignoreCase = true) ||
                summary.entries.any { it.note.contains(udharQuery, ignoreCase = true) }
            matchesFilter && matchesQuery
        }

        val knownCustomers = linkedMapOf<String, String>()
        allUdharEntries.forEach { entry ->
            val name = entry.customerName.trim()
            if (name.isNotEmpty()) {
                knownCustomers.putIfAbsent(name.lowercase(), name)
            }
        }
        allTransactions.forEach { tx ->
            val name = tx.customerName.trim()
            if (name.isNotEmpty()) {
                knownCustomers.putIfAbsent(name.lowercase(), name)
            }
        }
        allMilkCustomers.forEach { c ->
            val name = c.customerName.trim()
            if (name.isNotEmpty()) {
                knownCustomers.putIfAbsent(name.lowercase(), name)
            }
        }

        val pendingToBuy = allPlans.count { !it.isPurchased }
        val pendingPaymentUpdates = allPlans.count { it.isPurchased && it.needsPaymentUpdate }

        val milkDate = filter.milkSelectedDate
        val entriesForMilkDate = allMilkSales
            .filter { it.year == milkDate.year && it.month == milkDate.month && it.day == milkDate.day }
            .associateBy { it.customerId }
        val entriesForMilkMonthByCustomer = allMilkSales
            .filter { it.year == milkDate.year && it.month == milkDate.month }
            .groupBy { it.customerId }

        val allTimeMilkSaleBilledByCustomer = allMilkSales
            .filter { it.status == MilkSaleStatus.DELIVERED }
            .groupBy { it.customerId }
            .mapValues { (_, list) -> list.sumOf { it.totalAmountPaise } }
        val allTimeMilkSalePaidByCustomer = allMilkPayments
            .filter { it.direction == MilkPaymentDirection.SALE_RECEIVED }
            .groupBy { it.partyId }
            .mapValues { (_, list) -> list.sumOf { it.amountPaise } }

        val activeMilkCustomers = allMilkCustomers.filter { it.isActive }
        val allDailyMilkRows = activeMilkCustomers.map { customer ->
            val entry = entriesForMilkDate[customer.id]
            val isSame = entry != null &&
                entry.status == MilkSaleStatus.DELIVERED &&
                abs(entry.quantity - customer.defaultQuantity) < 0.001 &&
                entry.ratePaise == customer.effectiveDefaultRatePaise()
            val monthEntries = entriesForMilkMonthByCustomer[customer.id].orEmpty()
            val monthPresent = monthEntries.filter { it.status == MilkSaleStatus.DELIVERED }
            val monthAbsent = monthEntries.filter { it.status == MilkSaleStatus.ABSENT }
            val billedAllTime = allTimeMilkSaleBilledByCustomer[customer.id] ?: 0L
            val paidAllTime = allTimeMilkSalePaidByCustomer[customer.id] ?: 0L
            DailyMilkCustomerRow(
                customer = customer,
                entryForDate = entry,
                isSameAsDefault = isSame,
                monthTotalQty = monthPresent.sumOf { it.quantity },
                monthTotalAmountPaise = monthPresent.sumOf { it.totalAmountPaise },
                monthPresentDays = monthPresent.size,
                monthAbsentDays = monthAbsent.size,
                udharRemainingPaise = billedAllTime - paidAllTime,
                udharBilledPaise = billedAllTime,
                udharPaidPaise = paidAllTime
            )
        }

        val milkQuery = filter.milkSearchQuery.trim()
        val filteredDailyMilkRows = allDailyMilkRows.filter { row ->
            val matchesFilter = when (filter.milkFilter) {
                MilkDailyFilter.ALL -> true
                MilkDailyFilter.PENDING -> row.entryForDate == null
                MilkDailyFilter.DELIVERED -> row.entryForDate?.status == MilkSaleStatus.DELIVERED
                MilkDailyFilter.ABSENT -> row.entryForDate?.status == MilkSaleStatus.ABSENT
            }
            val matchesQuery = milkQuery.isEmpty() ||
                row.customer.customerName.contains(milkQuery, ignoreCase = true) ||
                row.customer.itemName.contains(milkQuery, ignoreCase = true) ||
                row.customer.customerPhone.contains(milkQuery, ignoreCase = true)
            matchesFilter && matchesQuery
        }

        val deliveredToday = allDailyMilkRows.mapNotNull { it.entryForDate }.filter { it.status == MilkSaleStatus.DELIVERED }
        val absentToday = allDailyMilkRows.mapNotNull { it.entryForDate }.filter { it.status == MilkSaleStatus.ABSENT }
        val pendingTodayCount = allDailyMilkRows.count { it.entryForDate == null }
        val monthDeliveredEntries = allMilkSales.filter {
            it.year == milkDate.year && it.month == milkDate.month && it.status == MilkSaleStatus.DELIVERED
        }

        val activeShopDateRange = filter.shopUdharDateFilter
        val shopEntriesInDateScope = if (activeShopDateRange != null) {
            allShopUdharEntries.filter { entry ->
                val entryDayMillis = IndianFormatUtils.ymdToUtcMillis(entry.year, entry.month, entry.day)
                activeShopDateRange.contains(entryDayMillis)
            }
        } else {
            allShopUdharEntries
        }

        val shopSummaries = shopEntriesInDateScope
            .groupBy { it.shopName.trim().lowercase() }
            .values
            .map { entries ->
                val sorted = entries.sortedWith(
                    compareByDescending<ShopUdharEntry> { it.dateMillis }.thenByDescending { it.id }
                )
                val displayName = sorted.first().shopName.trim()
                val phone = sorted.firstOrNull { it.shopPhone.isNotBlank() }?.shopPhone ?: ""
                val totalBought = sorted.filter { it.type == ShopUdharType.BOUGHT }.sumOf { it.amountPaise }
                val totalPaid = sorted.filter { it.type == ShopUdharType.PAID }.sumOf { it.amountPaise }
                ShopUdharSummary(
                    shopName = displayName,
                    shopPhone = phone,
                    totalBoughtPaise = totalBought,
                    totalPaidPaise = totalPaid,
                    remainingToPayPaise = totalBought - totalPaid,
                    entryCount = sorted.size,
                    lastDateMillis = sorted.first().dateMillis,
                    entries = sorted
                )
            }
            .sortedWith(
                compareByDescending<ShopUdharSummary> { it.remainingToPayPaise > 0L }
                    .thenByDescending { it.lastDateMillis }
            )

        val totalShopBought = shopSummaries.sumOf { it.totalBoughtPaise }
        val totalShopPaid = shopSummaries.sumOf { it.totalPaidPaise }
        val totalShopRemaining = shopSummaries.filter { it.remainingToPayPaise > 0L }.sumOf { it.remainingToPayPaise }
        val pendingShopCount = shopSummaries.count { it.remainingToPayPaise > 0L }

        val shopQuery = filter.shopUdharSearchQuery.trim()
        val filteredShops = shopSummaries.filter { summary ->
            val matchesFilter = when (filter.shopUdharFilter) {
                ShopUdharFilter.ALL -> true
                ShopUdharFilter.PENDING -> summary.remainingToPayPaise > 0L
                ShopUdharFilter.SETTLED -> summary.remainingToPayPaise <= 0L
            }
            val matchesQuery = shopQuery.isEmpty() ||
                summary.shopName.contains(shopQuery, ignoreCase = true) ||
                summary.shopPhone.contains(shopQuery, ignoreCase = true) ||
                summary.entries.any {
                    it.itemName.contains(shopQuery, ignoreCase = true) ||
                        it.note.contains(shopQuery, ignoreCase = true)
                }
            matchesFilter && matchesQuery
        }

        val knownShops = linkedMapOf<String, String>()
        allShopUdharEntries.forEach { entry ->
            val name = entry.shopName.trim()
            if (name.isNotEmpty()) {
                knownShops.putIfAbsent(name.lowercase(), name)
            }
        }

        // Auto-sync Udhar Shop totals into Customer Udhar ("Dena Hai") — total only!
        val syncedShopEntriesInUdharScope = if (activeUdharDateRange != null) {
            allShopUdharEntries.filter { entry ->
                val entryDayMillis = IndianFormatUtils.ymdToUtcMillis(entry.year, entry.month, entry.day)
                activeUdharDateRange.contains(entryDayMillis)
            }
        } else {
            allShopUdharEntries
        }
        val syncedShopSummariesAll = syncedShopEntriesInUdharScope
            .groupBy { it.shopName.trim().lowercase() }
            .values
            .map { entries ->
                val sorted = entries.sortedWith(
                    compareByDescending<ShopUdharEntry> { it.dateMillis }.thenByDescending { it.id }
                )
                val displayName = sorted.first().shopName.trim()
                val phone = sorted.firstOrNull { it.shopPhone.isNotBlank() }?.shopPhone ?: ""
                val totalBought = sorted.filter { it.type == ShopUdharType.BOUGHT }.sumOf { it.amountPaise }
                val totalPaid = sorted.filter { it.type == ShopUdharType.PAID }.sumOf { it.amountPaise }
                ShopUdharSummary(
                    shopName = displayName,
                    shopPhone = phone,
                    totalBoughtPaise = totalBought,
                    totalPaidPaise = totalPaid,
                    remainingToPayPaise = totalBought - totalPaid,
                    entryCount = sorted.size,
                    lastDateMillis = sorted.first().dateMillis,
                    entries = sorted
                )
            }
            .sortedWith(
                compareByDescending<ShopUdharSummary> { it.remainingToPayPaise > 0L }
                    .thenByDescending { it.lastDateMillis }
            )

        val syncedShopDenaHaiPaise = syncedShopSummariesAll
            .filter { it.remainingToPayPaise > 0L }
            .sumOf { it.remainingToPayPaise }
        val syncedShopAdvancePaise = syncedShopSummariesAll
            .filter { it.remainingToPayPaise < 0L }
            .sumOf { abs(it.remainingToPayPaise) }

        // Auto-sync Doodh Bech (Lena Hai) & Doodh Kharid (Dena Hai) totals into Udhar tab — total only!
        val milkSalesInUdharScope = if (activeUdharDateRange != null) {
            allMilkSales.filter { entry ->
                val dayMillis = IndianFormatUtils.ymdToUtcMillis(entry.year, entry.month, entry.day)
                activeUdharDateRange.contains(dayMillis)
            }
        } else {
            allMilkSales
        }
        val milkPurchasesInUdharScope = if (activeUdharDateRange != null) {
            allMilkPurchaseEntries.filter { entry ->
                val dayMillis = IndianFormatUtils.ymdToUtcMillis(entry.year, entry.month, entry.day)
                activeUdharDateRange.contains(dayMillis)
            }
        } else {
            allMilkPurchaseEntries
        }
        val milkPaymentsInUdharScope = if (activeUdharDateRange != null) {
            allMilkPayments.filter { p ->
                val dayMillis = IndianFormatUtils.ymdToUtcMillis(p.year, p.month, p.day)
                activeUdharDateRange.contains(dayMillis)
            }
        } else {
            allMilkPayments
        }

        val milkSalesByCustomerInScope = milkSalesInUdharScope
            .filter { it.status == MilkSaleStatus.DELIVERED }
            .groupBy { it.customerId }
        val milkSalePaymentsByCustomerInScope = milkPaymentsInUdharScope
            .filter { it.direction == MilkPaymentDirection.SALE_RECEIVED }
            .groupBy { it.partyId }
        val syncedMilkSaleSummariesAll = activeMilkCustomers.mapNotNull { customer ->
            val sales = milkSalesByCustomerInScope[customer.id].orEmpty()
            val pays = milkSalePaymentsByCustomerInScope[customer.id].orEmpty()
            val totalBilled = sales.sumOf { it.totalAmountPaise }
            val totalPaid = pays.sumOf { it.amountPaise }
            if (totalBilled == 0L && totalPaid == 0L) return@mapNotNull null
            val lastMillis = maxOf(
                sales.maxOfOrNull { it.dateMillis } ?: 0L,
                pays.maxOfOrNull { it.dateMillis } ?: 0L
            )
            MilkUdharPartySummary(
                direction = MilkPaymentDirection.SALE_RECEIVED,
                partyId = customer.id,
                partyName = customer.customerName,
                partyPhone = customer.customerPhone,
                itemName = customer.itemName,
                totalBilledPaise = totalBilled,
                totalSettledPaise = totalPaid,
                remainingPaise = totalBilled - totalPaid,
                entryCount = sales.size + pays.size,
                lastDateMillis = lastMillis
            )
        }.sortedWith(
            compareByDescending<MilkUdharPartySummary> { it.remainingPaise > 0L }
                .thenByDescending { it.lastDateMillis }
        )

        val milkPurchasesByPlanInScope = milkPurchasesInUdharScope
            .filter { it.status == MilkSaleStatus.DELIVERED }
            .groupBy { it.planId }
        val milkPurchasePaymentsByPlanInScope = milkPaymentsInUdharScope
            .filter { it.direction == MilkPaymentDirection.PURCHASE_PAID }
            .groupBy { it.partyId }
        val activePurchasePlans = allMilkPurchasePlans.filter { it.isActive }
        val syncedMilkPurchaseSummariesAll = activePurchasePlans.mapNotNull { plan ->
            val purchases = milkPurchasesByPlanInScope[plan.id].orEmpty()
            val pays = milkPurchasePaymentsByPlanInScope[plan.id].orEmpty()
            val totalBilled = purchases.sumOf { it.totalAmountPaise }
            val totalPaid = pays.sumOf { it.amountPaise }
            if (totalBilled == 0L && totalPaid == 0L) return@mapNotNull null
            val lastMillis = maxOf(
                purchases.maxOfOrNull { it.dateMillis } ?: 0L,
                pays.maxOfOrNull { it.dateMillis } ?: 0L
            )
            MilkUdharPartySummary(
                direction = MilkPaymentDirection.PURCHASE_PAID,
                partyId = plan.id,
                partyName = plan.vendorName,
                partyPhone = "",
                itemName = plan.itemName,
                totalBilledPaise = totalBilled,
                totalSettledPaise = totalPaid,
                remainingPaise = totalBilled - totalPaid,
                entryCount = purchases.size + pays.size,
                lastDateMillis = lastMillis
            )
        }.sortedWith(
            compareByDescending<MilkUdharPartySummary> { it.remainingPaise > 0L }
                .thenByDescending { it.lastDateMillis }
        )

        val syncedMilkSaleLenaHaiPaise = syncedMilkSaleSummariesAll
            .filter { it.remainingPaise > 0L }
            .sumOf { it.remainingPaise }
        val syncedMilkSaleAdvancePaise = syncedMilkSaleSummariesAll
            .filter { it.remainingPaise < 0L }
            .sumOf { abs(it.remainingPaise) }
        val syncedMilkPurchaseDenaHaiPaise = syncedMilkPurchaseSummariesAll
            .filter { it.remainingPaise > 0L }
            .sumOf { it.remainingPaise }
        val syncedMilkPurchaseAdvancePaise = syncedMilkPurchaseSummariesAll
            .filter { it.remainingPaise < 0L }
            .sumOf { abs(it.remainingPaise) }

        val combinedUdharToReceive = totalToReceive + syncedShopAdvancePaise + syncedMilkSaleLenaHaiPaise + syncedMilkPurchaseAdvancePaise
        val combinedUdharToGive = totalToGive + syncedShopDenaHaiPaise + syncedMilkPurchaseDenaHaiPaise + syncedMilkSaleAdvancePaise

        val syncedShopUdharForCustomerTab = syncedShopSummariesAll.filter { shop ->
            val matchesFilter = when (filter.udharFilter) {
                UdharFilter.ALL -> true
                UdharFilter.TO_RECEIVE -> shop.remainingToPayPaise < 0L
                UdharFilter.TO_GIVE -> shop.remainingToPayPaise > 0L
                UdharFilter.SETTLED -> shop.remainingToPayPaise == 0L
            }
            val matchesQuery = udharQuery.isEmpty() ||
                shop.shopName.contains(udharQuery, ignoreCase = true) ||
                shop.shopPhone.contains(udharQuery, ignoreCase = true)
            matchesFilter && matchesQuery
        }

        val syncedMilkSaleUdharForCustomerTab = syncedMilkSaleSummariesAll.filter { party ->
            val matchesFilter = when (filter.udharFilter) {
                UdharFilter.ALL -> true
                UdharFilter.TO_RECEIVE -> party.remainingPaise > 0L
                UdharFilter.TO_GIVE -> party.remainingPaise < 0L
                UdharFilter.SETTLED -> party.remainingPaise == 0L
            }
            val matchesQuery = udharQuery.isEmpty() ||
                party.partyName.contains(udharQuery, ignoreCase = true) ||
                party.partyPhone.contains(udharQuery, ignoreCase = true) ||
                party.itemName.contains(udharQuery, ignoreCase = true)
            matchesFilter && matchesQuery
        }

        val syncedMilkPurchaseUdharForCustomerTab = syncedMilkPurchaseSummariesAll.filter { party ->
            val matchesFilter = when (filter.udharFilter) {
                UdharFilter.ALL -> true
                UdharFilter.TO_RECEIVE -> party.remainingPaise < 0L
                UdharFilter.TO_GIVE -> party.remainingPaise > 0L
                UdharFilter.SETTLED -> party.remainingPaise == 0L
            }
            val matchesQuery = udharQuery.isEmpty() ||
                party.partyName.contains(udharQuery, ignoreCase = true) ||
                party.itemName.contains(udharQuery, ignoreCase = true)
            matchesFilter && matchesQuery
        }

        // Regular Daily Milk Purchase (Doodh Kharid -> Auto Udhar Dena Hai)
        val purchaseDate = filter.milkPurchaseSelectedDate
        val purchaseEntriesForDateByPlan = allMilkPurchaseEntries
            .filter { it.year == purchaseDate.year && it.month == purchaseDate.month && it.day == purchaseDate.day }
            .associateBy { it.planId }
        val purchaseEntriesForMonthByPlan = allMilkPurchaseEntries
            .filter { it.year == purchaseDate.year && it.month == purchaseDate.month }
            .groupBy { it.planId }
        val allTimeMilkPurchaseBilledByPlan = allMilkPurchaseEntries
            .filter { it.status == MilkSaleStatus.DELIVERED }
            .groupBy { it.planId }
            .mapValues { (_, list) -> list.sumOf { it.totalAmountPaise } }
        val allTimeMilkPurchasePaidByPlan = allMilkPayments
            .filter { it.direction == MilkPaymentDirection.PURCHASE_PAID }
            .groupBy { it.partyId }
            .mapValues { (_, list) -> list.sumOf { it.amountPaise } }

        val dailyMilkPurchaseRows = activePurchasePlans.map { plan ->
            val entryForDate = purchaseEntriesForDateByPlan[plan.id]
            val monthEntries = purchaseEntriesForMonthByPlan[plan.id].orEmpty()
            val monthDelivered = monthEntries.filter { it.status == MilkSaleStatus.DELIVERED }
            val monthAbsentCount = monthEntries.count { it.status == MilkSaleStatus.ABSENT }
            val isSame = entryForDate != null &&
                entryForDate.status == MilkSaleStatus.DELIVERED &&
                abs(entryForDate.quantity - plan.defaultQuantity) < 0.001 &&
                entryForDate.ratePaise == plan.effectiveDefaultRatePaise()
            val billedAllTime = allTimeMilkPurchaseBilledByPlan[plan.id] ?: 0L
            val paidAllTime = allTimeMilkPurchasePaidByPlan[plan.id] ?: 0L
            DailyMilkPurchaseRow(
                plan = plan,
                entryForDate = entryForDate,
                isSameAsDefault = isSame,
                monthTotalQty = monthDelivered.sumOf { it.quantity },
                monthTotalAmountPaise = monthDelivered.sumOf { it.totalAmountPaise },
                monthPresentDays = monthDelivered.size,
                monthAbsentDays = monthAbsentCount,
                udharRemainingPaise = billedAllTime - paidAllTime,
                udharBilledPaise = billedAllTime,
                udharPaidPaise = paidAllTime
            )
        }
        val purchaseDeliveredToday = purchaseEntriesForDateByPlan.values.filter { it.status == MilkSaleStatus.DELIVERED }
        val purchaseAbsentToday = purchaseEntriesForDateByPlan.values.filter { it.status == MilkSaleStatus.ABSENT }
        val purchaseMonthDelivered = allMilkPurchaseEntries.filter {
            it.year == purchaseDate.year && it.month == purchaseDate.month && it.status == MilkSaleStatus.DELIVERED
        }

        return FinanceUiState(
            selectedTab = filter.selectedTab,
            homeSubTab = filter.homeSubTab,
            periodMode = filter.periodMode,
            selectedYear = filter.selectedYear,
            selectedMonth = filter.selectedMonth,
            typeFilter = filter.typeFilter,
            searchQuery = filter.searchQuery,
            transactionDateFilter = filter.transactionDateFilter,
            udharSubTab = filter.udharSubTab,
            udharFilter = filter.udharFilter,
            udharSearchQuery = filter.udharSearchQuery,
            udharDateFilter = filter.udharDateFilter,
            shopUdharFilter = filter.shopUdharFilter,
            shopUdharSearchQuery = filter.shopUdharSearchQuery,
            shopUdharDateFilter = filter.shopUdharDateFilter,
            themePreference = themePref,
            periodTransactions = periodTransactions,
            filteredTransactions = filteredTransactions,
            totalIncomePaise = totalIncome,
            totalExpensePaise = totalExpense,
            netSavingsPaise = netSavings,
            savingsRatePercent = savingsRate,
            expenseBreakdown = expenseBreakdown,
            incomeBreakdown = incomeBreakdown,
            paymentModeBreakdown = paymentModeBreakdown,
            comparisonPoints = comparisonPoints,
            budgetStatuses = budgetStatuses,
            totalBudgetLimitPaise = totalBudgetLimit,
            totalBudgetedSpentPaise = totalBudgetedSpent,
            budgetWarningCount = warningCount,
            budgetExceededCount = exceededCount,
            allCustomerUdharSummaries = customerSummaries,
            filteredCustomerUdharSummaries = filteredCustomers,
            totalUdharToReceivePaise = combinedUdharToReceive,
            totalUdharToGivePaise = combinedUdharToGive,
            netUdharBalancePaise = combinedUdharToReceive - combinedUdharToGive,
            knownCustomerNames = knownCustomers.values.take(15),
            syncedShopUdharForCustomerTab = syncedShopUdharForCustomerTab,
            syncedMilkSaleUdharForCustomerTab = syncedMilkSaleUdharForCustomerTab,
            syncedMilkPurchaseUdharForCustomerTab = syncedMilkPurchaseUdharForCustomerTab,
            allShopUdharSummaries = shopSummaries,
            filteredShopUdharSummaries = filteredShops,
            totalShopBoughtPaise = totalShopBought,
            totalShopPaidPaise = totalShopPaid,
            totalShopRemainingPaise = totalShopRemaining,
            pendingShopCount = pendingShopCount,
            knownShopNames = knownShops.values.take(15),
            nextDayPlans = allPlans,
            pendingToBuyCount = pendingToBuy,
            pendingPaymentUpdateCount = pendingPaymentUpdates,
            milkSubTab = filter.milkSubTab,
            milkSelectedDate = milkDate,
            milkFilter = filter.milkFilter,
            milkSearchQuery = filter.milkSearchQuery,
            milkCustomers = activeMilkCustomers,
            allMilkSaleEntries = allMilkSales,
            allDailyMilkRows = allDailyMilkRows,
            dailyMilkRows = filteredDailyMilkRows,
            milkDayTotalQty = deliveredToday.sumOf { it.quantity },
            milkDayTotalAmountPaise = deliveredToday.sumOf { it.totalAmountPaise },
            milkDayDeliveredCount = deliveredToday.size,
            milkDayAbsentCount = absentToday.size,
            milkDayPendingCount = pendingTodayCount,
            milkMonthTotalQty = monthDeliveredEntries.sumOf { it.quantity },
            milkMonthTotalAmountPaise = monthDeliveredEntries.sumOf { it.totalAmountPaise },
            milkPurchaseSelectedDate = purchaseDate,
            milkPurchasePlans = activePurchasePlans,
            allMilkPurchaseEntries = allMilkPurchaseEntries,
            allMilkPayments = allMilkPayments,
            dailyMilkPurchaseRows = dailyMilkPurchaseRows,
            milkPurchaseDayTotalQty = purchaseDeliveredToday.sumOf { it.quantity },
            milkPurchaseDayTotalAmountPaise = purchaseDeliveredToday.sumOf { it.totalAmountPaise },
            milkPurchaseDayBoughtCount = purchaseDeliveredToday.size,
            milkPurchaseDayAbsentCount = purchaseAbsentToday.size,
            milkPurchaseMonthTotalQty = purchaseMonthDelivered.sumOf { it.quantity },
            milkPurchaseMonthTotalAmountPaise = purchaseMonthDelivered.sumOf { it.totalAmountPaise },
            totalAllTimeTransactions = allTransactions.size,
            totalAllTimeUdharEntries = allUdharEntries.size,
            totalAllTimeShopUdharEntries = allShopUdharEntries.size,
            totalAllTimePlans = allPlans.size,
            totalAllTimeMilkCustomers = allMilkCustomers.size,
            totalAllTimeMilkSales = allMilkSales.size,
            totalConfiguredBudgets = allBudgets.size,
            pendingRestoreData = filter.pendingRestoreData
        )
    }

    private fun buildCategoryBreakdown(
        transactions: List<FamilyTransaction>,
        grandTotalPaise: Long
    ): List<CategorySpendingSummary> {
        if (transactions.isEmpty() || grandTotalPaise <= 0L) return emptyList()
        return transactions.groupBy { it.category }
            .map { (category, list) ->
                val sum = list.sumOf { it.amountPaise }
                CategorySpendingSummary(
                    category = category,
                    totalPaise = sum,
                    transactionCount = list.size,
                    sharePercent = (sum.toFloat() / grandTotalPaise.toFloat()) * 100f
                )
            }
            .sortedByDescending { it.totalPaise }
    }

    private fun buildPaymentModeBreakdown(
        transactions: List<FamilyTransaction>,
        grandTotalPaise: Long
    ): List<PaymentModeSummary> {
        if (transactions.isEmpty() || grandTotalPaise <= 0L) return emptyList()
        return transactions.groupBy { it.paymentMode }
            .map { (mode, list) ->
                val sum = list.sumOf { it.amountPaise }
                PaymentModeSummary(
                    mode = mode,
                    totalPaise = sum,
                    count = list.size,
                    sharePercent = (sum.toFloat() / grandTotalPaise.toFloat()) * 100f
                )
            }
            .sortedByDescending { it.totalPaise }
    }

    private fun buildComparisonPoints(
        allTransactions: List<FamilyTransaction>,
        periodMode: PeriodMode,
        selectedYear: Int,
        selectedMonth: Int
    ): List<MonthlyComparisonPoint> {
        val groupedByYearMonth = allTransactions.groupBy { it.year to it.month }
        return if (periodMode == PeriodMode.YEARLY) {
            (1..12).map { month ->
                val list = groupedByYearMonth[selectedYear to month].orEmpty()
                MonthlyComparisonPoint(
                    year = selectedYear,
                    month = month,
                    label = IndianFormatUtils.monthShortName(month),
                    incomePaise = list.filter { it.type == TransactionType.INCOME }.sumOf { it.amountPaise },
                    expensePaise = list.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountPaise }
                )
            }
        } else {
            val points = mutableListOf<MonthlyComparisonPoint>()
            for (offset in -5..0) {
                var m = selectedMonth + offset
                var y = selectedYear
                while (m <= 0) {
                    m += 12
                    y -= 1
                }
                while (m > 12) {
                    m -= 12
                    y += 1
                }
                val list = groupedByYearMonth[y to m].orEmpty()
                points.add(
                    MonthlyComparisonPoint(
                        year = y,
                        month = m,
                        label = IndianFormatUtils.monthShortName(m),
                        incomePaise = list.filter { it.type == TransactionType.INCOME }.sumOf { it.amountPaise },
                        expensePaise = list.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amountPaise }
                    )
                )
            }
            points
        }
    }

    companion object {
        fun formatSingleTransactionReceipt(tx: FamilyTransaction): String {
            val dateStr = IndianFormatUtils.formatFullDate(tx.year, tx.month, tx.day)
            return buildString {
                appendLine("GharKhata ${tx.type.hinglishLabel} Receipt")
                appendLine("Amount: ${IndianFormatUtils.formatInr(tx.amountPaise)}")
                appendLine("Category: ${tx.category.displayName}")
                if (tx.customerName.isNotBlank()) {
                    appendLine("Customer: ${tx.customerName}")
                }
                appendLine("Payment Mode: ${tx.paymentMode.label}")
                appendLine("Date: $dateStr")
                if (tx.note.isNotBlank()) {
                    appendLine("Note: ${tx.note}")
                }
            }.trimEnd()
        }

        fun formatSelectedTransactionsReceipt(selected: List<FamilyTransaction>): String {
            if (selected.isEmpty()) return ""
            if (selected.size == 1) return formatSingleTransactionReceipt(selected.first())

            val allExpense = selected.all { it.type == TransactionType.EXPENSE }
            val allIncome = selected.all { it.type == TransactionType.INCOME }
            val headerLabel = when {
                allExpense -> "Kharcha"
                allIncome -> "Kamai"
                else -> "Hisab"
            }
            val totalPaise = selected.sumOf { it.amountPaise }

            return buildString {
                appendLine("GharKhata $headerLabel Receipt (${selected.size} Items)")
                appendLine("-----------------------------")
                selected.forEachIndexed { index, tx ->
                    val dateStr = IndianFormatUtils.formatFullDate(tx.year, tx.month, tx.day)
                    val typeTag = if (!allExpense && !allIncome) " (${tx.type.hinglishLabel})" else ""
                    appendLine("${index + 1}. Amount: ${IndianFormatUtils.formatInr(tx.amountPaise)}$typeTag")
                    appendLine("   Category: ${tx.category.displayName}")
                    if (tx.customerName.isNotBlank()) {
                        appendLine("   Customer: ${tx.customerName}")
                    }
                    appendLine("   Payment Mode: ${tx.paymentMode.label}")
                    appendLine("   Date: $dateStr")
                    if (tx.note.isNotBlank()) {
                        appendLine("   Note: ${tx.note}")
                    }
                    if (index != selected.lastIndex) {
                        appendLine()
                    }
                }
                appendLine("-----------------------------")
                appendLine("Total $headerLabel: ${IndianFormatUtils.formatInr(totalPaise)}")
            }.trimEnd()
        }
    }
}
