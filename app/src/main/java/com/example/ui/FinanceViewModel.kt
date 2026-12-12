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
import com.example.model.FamilyTransaction
import com.example.model.HouseholdCategory
import com.example.model.MonthlyComparisonPoint
import com.example.model.PaymentMode
import com.example.model.PeriodMode
import com.example.model.ThemePreference
import com.example.model.TransactionType
import com.example.util.IndianFormatUtils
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

data class PaymentModeSummary(
    val mode: PaymentMode,
    val totalPaise: Long,
    val count: Int,
    val sharePercent: Float
)

data class FinanceUiState(
    val selectedTab: AppTab = AppTab.HOME,
    val periodMode: PeriodMode = PeriodMode.MONTHLY,
    val selectedYear: Int = IndianFormatUtils.todayYmd().year,
    val selectedMonth: Int = IndianFormatUtils.todayYmd().month,
    val typeFilter: TransactionType? = null,
    val searchQuery: String = "",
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
    val totalAllTimeTransactions: Int = 0,
    val totalConfiguredBudgets: Int = 0,
    val pendingRestoreData: ParsedBackupData? = null
)

private data class FilterState(
    val selectedTab: AppTab = AppTab.HOME,
    val periodMode: PeriodMode = PeriodMode.MONTHLY,
    val selectedYear: Int = IndianFormatUtils.todayYmd().year,
    val selectedMonth: Int = IndianFormatUtils.todayYmd().month,
    val typeFilter: TransactionType? = null,
    val searchQuery: String = "",
    val pendingRestoreData: ParsedBackupData? = null
)

class FinanceViewModel(application: Application) : AndroidViewModel(application) {
    private val repository = FinanceRepository(AppDatabase.getInstance(application))
    private val preferencesRepository = UserPreferencesRepository(application)

    private val filterState = MutableStateFlow(FilterState())

    private val _events = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val events: SharedFlow<String> = _events.asSharedFlow()

    val uiState: StateFlow<FinanceUiState> = combine(
        repository.allTransactions,
        repository.allBudgets,
        preferencesRepository.themePreference,
        filterState
    ) { allTransactions, allBudgets, themePref, filter ->
        buildUiState(
            allTransactions = allTransactions,
            allBudgets = allBudgets,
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

    fun setPeriodMode(mode: PeriodMode) {
        filterState.update { it.copy(periodMode = mode) }
    }

    fun selectMonthYear(year: Int, month: Int) {
        filterState.update {
            it.copy(
                selectedYear = year.coerceIn(2000, 2100),
                selectedMonth = month.coerceIn(1, 12)
            )
        }
    }

    fun stepPeriod(delta: Int) {
        filterState.update { current ->
            if (current.periodMode == PeriodMode.YEARLY) {
                current.copy(selectedYear = (current.selectedYear + delta).coerceIn(2000, 2100))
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
                    selectedMonth = newMonth
                )
            }
        }
    }

    fun jumpToCurrentPeriod() {
        val today = IndianFormatUtils.todayYmd()
        filterState.update {
            it.copy(selectedYear = today.year, selectedMonth = today.month)
        }
    }

    fun setTypeFilter(type: TransactionType?) {
        filterState.update { it.copy(typeFilter = type) }
    }

    fun setSearchQuery(query: String) {
        filterState.update { it.copy(searchQuery = query) }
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
        note: String
    ) {
        viewModelScope.launch {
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
                note = note.trim()
            )
            repository.saveTransaction(tx)
            val label = if (existingId == 0L) {
                "Added ${IndianFormatUtils.formatInr(amountPaise)} (${category.shortName})"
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

    suspend fun generateJsonBackup(): String = repository.exportJsonBackup()

    suspend fun generateCsvExport(): String = repository.exportCsv()

    fun stageJsonRestore(rawJson: String) {
        val parsed = repository.parseJsonBackup(rawJson)
        parsed.onSuccess { data ->
            if (data.transactions.isEmpty() && data.budgets.isEmpty()) {
                _events.tryEmit("No valid entries or budgets found in backup file.")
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
            _events.emit("$modeText ${pending.transactions.size} entries and ${pending.budgets.size} budgets")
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
        themePref: ThemePreference,
        filter: FilterState
    ): FinanceUiState {
        val periodTransactions = allTransactions.filter { tx ->
            when (filter.periodMode) {
                PeriodMode.MONTHLY -> tx.year == filter.selectedYear && tx.month == filter.selectedMonth
                PeriodMode.YEARLY -> tx.year == filter.selectedYear
            }
        }

        val query = filter.searchQuery.trim()
        val filteredTransactions = periodTransactions.filter { tx ->
            val matchesType = filter.typeFilter == null || tx.type == filter.typeFilter
            val matchesQuery = query.isEmpty() ||
                tx.note.contains(query, ignoreCase = true) ||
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

        // Monthly budgets always evaluate the selected month's expense totals.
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

        return FinanceUiState(
            selectedTab = filter.selectedTab,
            periodMode = filter.periodMode,
            selectedYear = filter.selectedYear,
            selectedMonth = filter.selectedMonth,
            typeFilter = filter.typeFilter,
            searchQuery = filter.searchQuery,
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
            totalAllTimeTransactions = allTransactions.size,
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
            // 6-month rolling window ending on selectedYear/selectedMonth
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
}
