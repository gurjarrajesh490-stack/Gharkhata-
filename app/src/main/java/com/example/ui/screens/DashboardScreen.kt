package com.example.ui.screens

import androidx.activity.compose.BackHandler
import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.ExperimentalFoundationApi
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.combinedClickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowForward
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.Checklist
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.layout.ContentScale
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.DailyMilkCustomerRow
import com.example.model.DailyMilkPurchaseRow
import com.example.model.DateFilterRange
import com.example.model.FamilyTransaction
import com.example.model.HomeSubTab
import com.example.model.HouseholdCategory
import com.example.model.MilkCustomer
import com.example.model.MilkDailyFilter
import com.example.model.MilkPurchasePlan
import com.example.model.MilkSubTab
import com.example.model.NextDayPlanItem
import com.example.model.PeriodMode
import com.example.model.TransactionType
import com.example.ui.FinanceUiState
import com.example.ui.components.DateWiseFilterBar
import com.example.ui.components.PeriodControlHeader
import com.example.ui.theme.LocalFinancialColors
import com.example.util.IndianFormatUtils
import com.example.util.YmdDate

@Composable
fun DashboardScreen(
    uiState: FinanceUiState,
    onSelectHomeSubTab: (HomeSubTab) -> Unit,
    onPeriodModeChange: (PeriodMode) -> Unit,
    onStepPeriod: (Int) -> Unit,
    onSelectMonthYear: (Int, Int) -> Unit,
    onJumpToToday: () -> Unit,
    onTypeFilterChange: (TransactionType?) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onDateFilterChange: (DateFilterRange?) -> Unit,
    onAddClick: () -> Unit,
    onTransactionClick: (FamilyTransaction) -> Unit,
    onOpenBudgets: () -> Unit,
    onShareKharcha: () -> Unit,
    onShareSelectedTransactions: (List<FamilyTransaction>) -> Unit,
    onAddPlanClick: () -> Unit,
    onEditPlanItem: (NextDayPlanItem) -> Unit,
    onMarkBoughtOrUpdatePayment: (NextDayPlanItem) -> Unit,
    onSharePlanList: () -> Unit,
    onStepMilkDate: (Int) -> Unit,
    onSelectMilkDate: (YmdDate) -> Unit,
    onJumpMilkToday: () -> Unit,
    onMilkFilterChange: (MilkDailyFilter) -> Unit,
    onMilkSearchQueryChange: (String) -> Unit,
    onAddMilkCustomerClick: () -> Unit,
    onEditMilkCustomerClick: (MilkCustomer) -> Unit,
    onMarkMilkSame: (MilkCustomer) -> Unit,
    onMarkMilkAbsent: (MilkCustomer) -> Unit,
    onEditDailyMilkSale: (DailyMilkCustomerRow) -> Unit,
    onOpenMilkCustomerBill: (MilkCustomer) -> Unit,
    onOpenMilkPastRecord: (MilkCustomer) -> Unit,
    onShareMilkCustomerExcel: (MilkCustomer) -> Unit,
    onShareMilkCustomerPdf: (MilkCustomer) -> Unit,
    onSettleMilkCustomerUdhar: (MilkCustomer, Long) -> Unit,
    onMarkAllMilkPendingSame: () -> Unit,
    onShareDailyMilkRegister: () -> Unit,
    onSelectMilkSubTab: (MilkSubTab) -> Unit,
    onStepMilkPurchaseDate: (Int) -> Unit,
    onSelectMilkPurchaseDate: (YmdDate) -> Unit,
    onJumpMilkPurchaseToday: () -> Unit,
    onAddMilkPurchasePlanClick: () -> Unit,
    onEditMilkPurchasePlanClick: (MilkPurchasePlan) -> Unit,
    onMarkMilkPurchaseSame: (MilkPurchasePlan) -> Unit,
    onMarkMilkPurchaseAbsent: (MilkPurchasePlan) -> Unit,
    onEditDailyMilkPurchase: (DailyMilkPurchaseRow) -> Unit,
    onOpenMilkVendorBill: (MilkPurchasePlan) -> Unit,
    onShareMilkVendorExcel: (MilkPurchasePlan) -> Unit,
    onShareMilkVendorPdf: (MilkPurchasePlan) -> Unit,
    onSettleMilkVendorUdhar: (MilkPurchasePlan, Long) -> Unit,
    onShareDailyMilkPurchase: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchExpanded by remember { mutableStateOf(uiState.searchQuery.isNotEmpty()) }
    var selectionMode by remember { mutableStateOf(false) }
    var selectedIds by remember { mutableStateOf(setOf<Long>()) }

    val selectedTransactions = remember(uiState.filteredTransactions, selectedIds) {
        uiState.filteredTransactions.filter { it.id in selectedIds }
    }
    val selectedTotalPaise = remember(selectedTransactions) {
        selectedTransactions.sumOf { it.amountPaise }
    }

    LaunchedEffect(uiState.homeSubTab, uiState.filteredTransactions.isEmpty()) {
        if (uiState.homeSubTab != HomeSubTab.HISAB || uiState.filteredTransactions.isEmpty()) {
            selectionMode = false
            selectedIds = emptySet()
        }
    }

    BackHandler(enabled = selectionMode) {
        selectionMode = false
        selectedIds = emptySet()
    }

    val groupedByDate = remember(uiState.filteredTransactions) {
        uiState.filteredTransactions
            .groupBy { Triple(it.year, it.month, it.day) }
            .entries
            .toList()
    }

    Column(modifier = modifier.fillMaxSize()) {
        HomeSubTabToggleBar(
            selectedSubTab = uiState.homeSubTab,
            pendingMilkCount = uiState.milkDayPendingCount,
            pendingPlanCount = uiState.pendingToBuyCount + uiState.pendingPaymentUpdateCount,
            hasPaymentPending = uiState.pendingPaymentUpdateCount > 0,
            onSelect = onSelectHomeSubTab
        )

        when (uiState.homeSubTab) {
            HomeSubTab.MILK_SALES -> {
                MilkSubTabSwitcher(
                    selectedSubTab = uiState.milkSubTab,
                    purchasePlanCount = uiState.milkPurchasePlans.size,
                    onSelect = onSelectMilkSubTab
                )
                if (uiState.milkSubTab == MilkSubTab.PURCHASE) {
                    MilkPurchaseView(
                        uiState = uiState,
                        onStepDate = onStepMilkPurchaseDate,
                        onSelectDate = onSelectMilkPurchaseDate,
                        onJumpToToday = onJumpMilkPurchaseToday,
                        onAddPlanClick = onAddMilkPurchasePlanClick,
                        onEditPlanClick = onEditMilkPurchasePlanClick,
                        onMarkSame = onMarkMilkPurchaseSame,
                        onMarkAbsent = onMarkMilkPurchaseAbsent,
                        onEditDailyPurchase = onEditDailyMilkPurchase,
                        onOpenVendorBill = onOpenMilkVendorBill,
                        onShareVendorExcel = onShareMilkVendorExcel,
                        onShareVendorPdf = onShareMilkVendorPdf,
                        onSettleVendorMilkUdhar = onSettleMilkVendorUdhar,
                        onShareDailyPurchase = onShareDailyMilkPurchase,
                        modifier = Modifier.weight(1f)
                    )
                } else {
                    MilkSalesView(
                        uiState = uiState,
                        onStepDate = onStepMilkDate,
                        onSelectDate = onSelectMilkDate,
                        onJumpToToday = onJumpMilkToday,
                        onFilterChange = onMilkFilterChange,
                        onSearchQueryChange = onMilkSearchQueryChange,
                        onAddCustomerClick = onAddMilkCustomerClick,
                        onEditCustomerClick = onEditMilkCustomerClick,
                        onMarkSame = onMarkMilkSame,
                        onMarkAbsent = onMarkMilkAbsent,
                        onEditDailySale = onEditDailyMilkSale,
                        onOpenCustomerBill = onOpenMilkCustomerBill,
                        onOpenPastRecord = onOpenMilkPastRecord,
                        onShareCustomerExcel = onShareMilkCustomerExcel,
                        onShareCustomerPdf = onShareMilkCustomerPdf,
                        onSettleCustomerMilkUdhar = onSettleMilkCustomerUdhar,
                        onMarkAllPendingSame = onMarkAllMilkPendingSame,
                        onShareDailyRegister = onShareDailyMilkRegister,
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            HomeSubTab.NEXT_DAY_PLAN -> {
                NextDayPlanView(
                    uiState = uiState,
                    onAddPlanClick = onAddPlanClick,
                    onEditPlanItem = onEditPlanItem,
                    onMarkBoughtOrUpdatePayment = onMarkBoughtOrUpdatePayment,
                    onSharePlanList = onSharePlanList,
                    modifier = Modifier.weight(1f)
                )
            }

            HomeSubTab.HISAB -> {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = 104.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
                item(key = "header") {
                    PeriodControlHeader(
                        title = stringResource(R.string.app_name),
                        subtitle = stringResource(R.string.app_tagline),
                        periodMode = uiState.periodMode,
                        selectedYear = uiState.selectedYear,
                        selectedMonth = uiState.selectedMonth,
                        onPeriodModeChange = onPeriodModeChange,
                        onStepPeriod = onStepPeriod,
                        onSelectMonthYear = onSelectMonthYear,
                        onJumpToToday = onJumpToToday
                    )
                }

                item(key = "hero_summary") {
                    HeroBalanceCard(
                        periodMode = uiState.periodMode,
                        activeDateFilterLabel = uiState.transactionDateFilter?.label,
                        totalIncomePaise = uiState.totalIncomePaise,
                        totalExpensePaise = uiState.totalExpensePaise,
                        netSavingsPaise = uiState.netSavingsPaise,
                        savingsRatePercent = uiState.savingsRatePercent,
                        onShareKharcha = {
                            if (selectionMode && selectedTransactions.isNotEmpty()) {
                                onShareSelectedTransactions(selectedTransactions)
                                selectionMode = false
                                selectedIds = emptySet()
                            } else {
                                onShareKharcha()
                            }
                        }
                    )
                }

                if (uiState.pendingPaymentUpdateCount > 0) {
                    item(key = "pending_payment_banner") {
                        PendingPaymentUpdateBanner(
                            pendingCount = uiState.pendingPaymentUpdateCount,
                            onClick = { onSelectHomeSubTab(HomeSubTab.NEXT_DAY_PLAN) }
                        )
                    }
                }

                if (uiState.budgetExceededCount > 0 || uiState.budgetWarningCount > 0) {
            item(key = "budget_alert_banner") {
                BudgetAlertBanner(
                    exceededCount = uiState.budgetExceededCount,
                    warningCount = uiState.budgetWarningCount,
                    monthLabel = IndianFormatUtils.formatShortMonthYear(
                        uiState.selectedYear,
                        uiState.selectedMonth
                    ),
                    onClick = onOpenBudgets
                )
            }
        }

        item(key = "filter_strip") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        modifier = Modifier
                            .weight(1f)
                            .horizontalScroll(rememberScrollState()),
                        horizontalArrangement = Arrangement.spacedBy(5.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        FilterPill(
                            text = stringResource(R.string.label_all),
                            selected = uiState.typeFilter == null,
                            onClick = { onTypeFilterChange(null) },
                            testTag = "filter_all"
                        )
                        FilterPill(
                            text = stringResource(R.string.label_income_short),
                            selected = uiState.typeFilter == TransactionType.INCOME,
                            onClick = { onTypeFilterChange(TransactionType.INCOME) },
                            testTag = "filter_income"
                        )
                        FilterPill(
                            text = stringResource(R.string.label_expense_short),
                            selected = uiState.typeFilter == TransactionType.EXPENSE,
                            onClick = { onTypeFilterChange(TransactionType.EXPENSE) },
                            testTag = "filter_expense"
                        )
                    }

                    Spacer(modifier = Modifier.width(5.dp))

                    Row(
                        horizontalArrangement = Arrangement.spacedBy(4.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        if (uiState.filteredTransactions.isNotEmpty()) {
                            SelectModePill(
                                active = selectionMode,
                                onClick = {
                                    if (selectionMode) {
                                        selectionMode = false
                                        selectedIds = emptySet()
                                    } else {
                                        selectionMode = true
                                    }
                                }
                            )
                        }

                        Surface(
                            shape = CircleShape,
                            color = if (searchExpanded) {
                                MaterialTheme.colorScheme.primaryContainer
                            } else {
                                MaterialTheme.colorScheme.surface
                            },
                            border = BorderStroke(
                                1.dp,
                                if (searchExpanded) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    LocalFinancialColors.current.cardBorder
                                }
                            ),
                            modifier = Modifier
                                .size(34.dp)
                                .clip(CircleShape)
                                .clickable {
                                    if (searchExpanded && uiState.searchQuery.isNotEmpty()) {
                                        onSearchQueryChange("")
                                    }
                                    searchExpanded = !searchExpanded
                                }
                                .testTag("toggle_search_button")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (searchExpanded) Icons.Rounded.Close else Icons.Rounded.Search,
                                    contentDescription = stringResource(R.string.cd_search_entries),
                                    tint = if (searchExpanded) {
                                        MaterialTheme.colorScheme.primary
                                    } else {
                                        MaterialTheme.colorScheme.onSurfaceVariant
                                    },
                                    modifier = Modifier.size(18.dp)
                                )
                            }
                        }
                    }
                }

                DateWiseFilterBar(
                    activeFilter = uiState.transactionDateFilter,
                    allDatesLabel = if (uiState.periodMode == PeriodMode.MONTHLY) "Poora Mahina" else "Poora Saal",
                    testTagPrefix = "hisab",
                    onFilterChange = onDateFilterChange
                )

                AnimatedVisibility(visible = selectionMode && uiState.filteredTransactions.isNotEmpty()) {
                    val allVisibleSelected =
                        selectedTransactions.size == uiState.filteredTransactions.size &&
                            uiState.filteredTransactions.isNotEmpty()
                    InlineSelectionShareBar(
                        selectedCount = selectedTransactions.size,
                        totalVisibleCount = uiState.filteredTransactions.size,
                        selectedTotalPaise = selectedTotalPaise,
                        allSelected = allVisibleSelected,
                        onToggleSelectAll = {
                            selectedIds = if (allVisibleSelected) {
                                emptySet()
                            } else {
                                uiState.filteredTransactions.map { it.id }.toSet()
                            }
                        },
                        onShareSelected = {
                            if (selectedTransactions.isNotEmpty()) {
                                onShareSelectedTransactions(selectedTransactions)
                                selectionMode = false
                                selectedIds = emptySet()
                            }
                        },
                        onCancel = {
                            selectionMode = false
                            selectedIds = emptySet()
                        }
                    )
                }

                AnimatedVisibility(visible = searchExpanded) {
                    OutlinedTextField(
                        value = uiState.searchQuery,
                        onValueChange = onSearchQueryChange,
                        placeholder = { Text("Search Doodh, Bijli, Customer, UPI...") },
                        leadingIcon = {
                            Icon(
                                imageVector = Icons.Rounded.Search,
                                contentDescription = null
                            )
                        },
                        trailingIcon = {
                            if (uiState.searchQuery.isNotEmpty()) {
                                IconButton(onClick = { onSearchQueryChange("") }) {
                                    Icon(
                                        imageVector = Icons.Rounded.Close,
                                        contentDescription = stringResource(R.string.cd_clear_search)
                                    )
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("search_entries_input")
                    )
                }
            }
        }

        if (groupedByDate.isEmpty()) {
            item(key = "empty_state") {
                EmptyLedgerCard(
                    hasActiveFilter = uiState.typeFilter != null ||
                        uiState.searchQuery.isNotBlank() ||
                        uiState.transactionDateFilter != null,
                    onClearFilter = {
                        onTypeFilterChange(null)
                        onSearchQueryChange("")
                        onDateFilterChange(null)
                        searchExpanded = false
                    },
                    onAddClick = onAddClick
                )
            }
        } else {
            groupedByDate.forEach { (ymd, entries) ->
                item(key = "date_${ymd.first}_${ymd.second}_${ymd.third}") {
                    val dayNetPaise = entries.sumOf { tx ->
                        if (tx.type == TransactionType.INCOME) tx.amountPaise else -tx.amountPaise
                    }
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(top = 4.dp, bottom = 2.dp, start = 2.dp, end = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = IndianFormatUtils.formatFriendlyDateHeader(ymd.first, ymd.second, ymd.third),
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = IndianFormatUtils.formatInr(dayNetPaise, showPlusSign = true),
                            style = MaterialTheme.typography.labelMedium,
                            color = if (dayNetPaise >= 0L) {
                                LocalFinancialColors.current.income
                            } else {
                                LocalFinancialColors.current.expense
                            }
                        )
                    }
                }

                items(items = entries, key = { it.id }) { tx ->
                    val isSelected = tx.id in selectedIds
                    TransactionRowCard(
                        transaction = tx,
                        selectionMode = selectionMode,
                        selected = isSelected,
                        onClick = {
                            if (selectionMode) {
                                selectedIds = if (isSelected) selectedIds - tx.id else selectedIds + tx.id
                            } else {
                                onTransactionClick(tx)
                            }
                        },
                        onLongClick = {
                            selectionMode = true
                            selectedIds = selectedIds + tx.id
                        }
                    )
                }
            }
        }
            }
            }
        }
    }
}

@Composable
private fun HomeSubTabToggleBar(
    selectedSubTab: HomeSubTab,
    pendingMilkCount: Int,
    pendingPlanCount: Int,
    hasPaymentPending: Boolean,
    onSelect: (HomeSubTab) -> Unit
) {
    val financialColors = LocalFinancialColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, financialColors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            HomeSubTabChip(
                label = "Hisab",
                icon = Icons.Rounded.AccountBalanceWallet,
                selected = selectedSubTab == HomeSubTab.HISAB,
                badgeCount = 0,
                badgeWarning = false,
                onClick = { onSelect(HomeSubTab.HISAB) },
                testTag = "subtab_hisab",
                modifier = Modifier.weight(1f)
            )
            HomeSubTabChip(
                label = "Doodh",
                icon = Icons.Rounded.LocalDrink,
                selected = selectedSubTab == HomeSubTab.MILK_SALES,
                badgeCount = pendingMilkCount,
                badgeWarning = false,
                onClick = { onSelect(HomeSubTab.MILK_SALES) },
                testTag = "subtab_milk_sales",
                modifier = Modifier.weight(1f)
            )
            HomeSubTabChip(
                label = "Kal Plan",
                icon = Icons.Rounded.ShoppingBag,
                selected = selectedSubTab == HomeSubTab.NEXT_DAY_PLAN,
                badgeCount = pendingPlanCount,
                badgeWarning = hasPaymentPending,
                onClick = { onSelect(HomeSubTab.NEXT_DAY_PLAN) },
                testTag = "subtab_next_day_plan",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun HomeSubTabChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    badgeCount: Int,
    badgeWarning: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val financialColors = LocalFinancialColors.current
    val bgColor = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
    val contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 9.dp, horizontal = 6.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(15.dp)
            )
            Spacer(modifier = Modifier.width(4.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
                softWrap = false,
                overflow = TextOverflow.Ellipsis
            )
            if (badgeCount > 0) {
                Spacer(modifier = Modifier.width(4.dp))
                val badgeBg = when {
                    badgeWarning -> financialColors.warning
                    selected -> Color.White.copy(alpha = 0.22f)
                    else -> MaterialTheme.colorScheme.primaryContainer
                }
                val badgeText = when {
                    badgeWarning -> Color.White
                    selected -> Color.White
                    else -> MaterialTheme.colorScheme.primary
                }
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = badgeBg
                ) {
                    Text(
                        text = badgeCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = badgeText,
                        modifier = Modifier.padding(horizontal = 5.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun PendingPaymentUpdateBanner(
    pendingCount: Int,
    onClick: () -> Unit
) {
    val financialColors = LocalFinancialColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = financialColors.warningContainer,
        border = BorderStroke(1.dp, financialColors.warning.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("pending_payment_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.NotificationsActive,
                contentDescription = "Pending payment update",
                tint = financialColors.warning,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$pendingCount ${if (pendingCount == 1) "item ka" else "items ka"} ₹ price update baki hai",
                    style = MaterialTheme.typography.bodyMedium,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Tap karein — bina delete kiye kharcha auto-update hoga",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "Open Next Day Plan",
                tint = financialColors.warning,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun HeroBalanceCard(
    periodMode: PeriodMode,
    activeDateFilterLabel: String?,
    totalIncomePaise: Long,
    totalExpensePaise: Long,
    netSavingsPaise: Long,
    savingsRatePercent: Int,
    onShareKharcha: () -> Unit
) {
    val financialColors = LocalFinancialColors.current
    val gradientBrush = Brush.linearGradient(
        colors = listOf(financialColors.heroStart, financialColors.heroEnd)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(gradientBrush)
            .drawBehind {
                // Warm decorative concentric rings in top-right for editorial depth
                drawCircle(
                    color = Color.White.copy(alpha = 0.06f),
                    radius = size.height * 0.65f,
                    center = Offset(size.width * 0.92f, size.height * 0.12f)
                )
                drawCircle(
                    color = financialColors.heroAccent.copy(alpha = 0.12f),
                    radius = size.height * 0.36f,
                    center = Offset(size.width * 0.95f, size.height * 0.08f)
                )
            }
            .padding(20.dp)
            .testTag("hero_summary_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = when {
                        activeDateFilterLabel != null -> "$activeDateFilterLabel · Bachat"
                        periodMode == PeriodMode.MONTHLY -> "Monthly Bachat (Net Balance)"
                        else -> "Yearly Bachat (Net Balance)"
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                val badgeText = when {
                    totalIncomePaise == 0L && totalExpensePaise == 0L -> "Fresh Period"
                    netSavingsPaise >= 0L && totalIncomePaise > 0L -> "$savingsRatePercent% Saved"
                    else -> "Deficit"
                }
                val badgeBg = if (netSavingsPaise >= 0L) {
                    financialColors.heroAccent.copy(alpha = 0.22f)
                } else {
                    Color(0xFFFF6B6B).copy(alpha = 0.28f)
                }
                val badgeInk = if (netSavingsPaise >= 0L) Color(0xFFFFE59E) else Color(0xFFFFD6D6)

                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = badgeBg
                ) {
                    Text(
                        text = badgeText,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = badgeInk,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = IndianFormatUtils.formatInr(netSavingsPaise),
                    style = MaterialTheme.typography.displayMedium,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("net_savings_amount")
                )

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .clickable(onClick = onShareKharcha)
                        .testTag("share_kharcha_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = stringResource(R.string.cd_share_kharcha),
                            tint = Color.White,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Share Kharcha",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Kamai & Kharcha split tiles
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                HeroSubStatTile(
                    label = "Kamai (Income)",
                    amountText = IndianFormatUtils.formatInr(totalIncomePaise),
                    icon = Icons.Rounded.ArrowDownward,
                    iconTint = Color(0xFF6EE7B7),
                    iconBg = Color(0xFF065F46).copy(alpha = 0.7f),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("total_income_card")
                )
                HeroSubStatTile(
                    label = "Kharcha (Expense)",
                    amountText = IndianFormatUtils.formatInr(totalExpensePaise),
                    icon = Icons.Rounded.ArrowUpward,
                    iconTint = Color(0xFFFCA5A5),
                    iconBg = Color(0xFF7F1D1D).copy(alpha = 0.55f),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("total_expense_card")
                )
            }
        }
    }
}

@Composable
private fun HeroSubStatTile(
    label: String,
    amountText: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    iconBg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.11f),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = iconTint,
                    modifier = Modifier.size(18.dp)
                )
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.78f),
                    maxLines = 1
                )
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = amountText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun BudgetAlertBanner(
    exceededCount: Int,
    warningCount: Int,
    monthLabel: String,
    onClick: () -> Unit
) {
    val financialColors = LocalFinancialColors.current
    val isExceeded = exceededCount > 0
    val containerColor = if (isExceeded) financialColors.dangerContainer else financialColors.warningContainer
    val accentColor = if (isExceeded) financialColors.danger else financialColors.warning

    val message = buildString {
        if (exceededCount > 0) {
            append("$exceededCount ${if (exceededCount == 1) "category" else "categories"} crossed 100% budget")
        }
        if (warningCount > 0) {
            if (isNotEmpty()) append(" · ")
            append("$warningCount above 80% in $monthLabel")
        } else {
            append(" in $monthLabel")
        }
    }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = containerColor,
        border = BorderStroke(1.dp, accentColor.copy(alpha = 0.35f)),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag("budget_alert_banner")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.WarningAmber,
                contentDescription = "Budget alert",
                tint = accentColor,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.width(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.bodyMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.onSurface,
                modifier = Modifier.weight(1f)
            )
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.ArrowForward,
                contentDescription = "View budgets",
                tint = accentColor,
                modifier = Modifier.size(18.dp)
            )
        }
    }
}

@Composable
private fun FilterPill(
    text: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val financialColors = LocalFinancialColors.current
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = if (selected) null else BorderStroke(1.dp, financialColors.cardBorder),
        modifier = Modifier
            .clip(RoundedCornerShape(100.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Text(
            text = text,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun SelectModePill(
    active: Boolean,
    onClick: () -> Unit
) {
    val financialColors = LocalFinancialColors.current
    val bgColor = if (active) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface
    val contentColor = if (active) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurface
    val borderColor = if (active) MaterialTheme.colorScheme.primary else financialColors.cardBorder

    Surface(
        shape = RoundedCornerShape(100.dp),
        color = bgColor,
        border = BorderStroke(1.dp, borderColor),
        modifier = Modifier
            .clip(RoundedCornerShape(100.dp))
            .clickable(onClick = onClick)
            .testTag("toggle_select_mode_button")
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 9.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            Icon(
                imageVector = Icons.Rounded.Checklist,
                contentDescription = stringResource(R.string.cd_toggle_select_mode),
                tint = contentColor,
                modifier = Modifier.size(14.dp)
            )
            Text(
                text = stringResource(R.string.action_select),
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = contentColor,
                maxLines = 1,
                softWrap = false
            )
        }
    }
}

@Composable
private fun InlineSelectionShareBar(
    selectedCount: Int,
    totalVisibleCount: Int,
    selectedTotalPaise: Long,
    allSelected: Boolean,
    onToggleSelectAll: () -> Unit,
    onShareSelected: () -> Unit,
    onCancel: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("inline_selection_share_bar")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (selectedCount == 0) {
                            "Kharcha select karein ($totalVisibleCount entries)"
                        } else {
                            "$selectedCount selected · ${IndianFormatUtils.formatInr(selectedTotalPaise)}"
                        },
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "Jitne entry share karne hain un par tick lagayein",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onCancel,
                    modifier = Modifier.testTag("inline_cancel_selection_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_cancel_selection),
                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onToggleSelectAll)
                        .testTag("inline_select_all_button")
                ) {
                    Text(
                        text = if (allSelected) {
                            stringResource(R.string.action_clear)
                        } else {
                            "Select All ($totalVisibleCount)"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp)
                    )
                }

                Button(
                    onClick = onShareSelected,
                    enabled = selectedCount > 0,
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("inline_share_selected_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(16.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = if (selectedCount > 0) {
                            "${stringResource(R.string.action_share)} ($selectedCount)"
                        } else {
                            stringResource(R.string.action_share)
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1
                    )
                }
            }
        }
    }
}

@OptIn(ExperimentalFoundationApi::class)
@Composable
private fun TransactionRowCard(
    transaction: FamilyTransaction,
    selectionMode: Boolean,
    selected: Boolean,
    onClick: () -> Unit,
    onLongClick: () -> Unit
) {
    val financialColors = LocalFinancialColors.current
    val isIncome = transaction.type == TransactionType.INCOME
    val amountColor = if (isIncome) financialColors.income else financialColors.expense
    val cardColor = if (selectionMode && selected) {
        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.35f)
    } else {
        MaterialTheme.colorScheme.surface
    }
    val cardBorderColor = if (selectionMode && selected) {
        MaterialTheme.colorScheme.primary
    } else {
        financialColors.cardBorder
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = cardColor,
        border = BorderStroke(if (selectionMode && selected) 1.5.dp else 1.dp, cardBorderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .combinedClickable(
                onClick = onClick,
                onLongClick = onLongClick
            )
            .testTag("transaction_card_${transaction.id}")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 13.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            AnimatedVisibility(visible = selectionMode) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = selected,
                        onCheckedChange = { onClick() },
                        colors = CheckboxDefaults.colors(
                            checkedColor = MaterialTheme.colorScheme.primary,
                            checkmarkColor = MaterialTheme.colorScheme.onPrimary
                        ),
                        modifier = Modifier.testTag("transaction_checkbox_${transaction.id}")
                    )
                    Spacer(modifier = Modifier.width(4.dp))
                }
            }

            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(14.dp))
                    .background(transaction.category.accentColor.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = transaction.category.icon,
                    contentDescription = transaction.category.displayName,
                    tint = transaction.category.accentColor,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            val isShopPayment = transaction.category == HouseholdCategory.UDHAR_SHOP
            val displayTitle = when {
                isShopPayment && transaction.customerName.isNotBlank() &&
                    (transaction.note.isBlank() || transaction.note.startsWith("Udhar Dukan:", ignoreCase = true)) ->
                    transaction.customerName
                isShopPayment ->
                    transaction.note
                        .removePrefix("Udhar Dukan:")
                        .removePrefix("udhar dukan:")
                        .trim()
                        .ifBlank { transaction.customerName.ifBlank { "Dukan Payment" } }
                else -> transaction.note.ifBlank { transaction.category.displayName }
            }
            val displayCategoryLabel = if (isShopPayment) "Dukan" else transaction.category.shortName
            val showCustomerChip = transaction.customerName.isNotBlank() &&
                !displayTitle.contains(transaction.customerName, ignoreCase = true)

            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = displayTitle,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.SemiBold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Spacer(modifier = Modifier.height(3.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = displayCategoryLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = "•",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant
                    ) {
                        Text(
                            text = transaction.paymentMode.shortLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                    if (showCustomerChip) {
                        Surface(
                            shape = RoundedCornerShape(6.dp),
                            color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.PersonOutline,
                                    contentDescription = null,
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(11.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = transaction.customerName,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.width(10.dp))

            val isPricePending = !isIncome && transaction.amountPaise == 0L
            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = when {
                        isPricePending -> "₹ Pending"
                        isIncome -> IndianFormatUtils.formatInr(transaction.amountPaise, showPlusSign = true)
                        else -> "-${IndianFormatUtils.formatInr(transaction.amountPaise)}"
                    },
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = if (isPricePending) financialColors.warning else amountColor,
                    maxLines = 1
                )
                if (isPricePending) {
                    Text(
                        text = "Tap to update",
                        style = MaterialTheme.typography.labelSmall,
                        color = financialColors.warning
                    )
                }
            }
        }
    }
}

@Composable
private fun EmptyLedgerCard(
    hasActiveFilter: Boolean,
    onClearFilter: () -> Unit,
    onAddClick: () -> Unit
) {
    val financialColors = LocalFinancialColors.current
    Surface(
        shape = RoundedCornerShape(24.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, financialColors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("empty_ledger_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Image(
                painter = painterResource(id = R.drawable.img_empty_ledger_1797086877876),
                contentDescription = stringResource(R.string.cd_empty_ledger),
                contentScale = ContentScale.Crop,
                modifier = Modifier
                    .fillMaxWidth(0.76f)
                    .height(152.dp)
                    .clip(RoundedCornerShape(18.dp))
            )
            Spacer(modifier = Modifier.height(16.dp))
            Text(
                text = if (hasActiveFilter) {
                    "No matching entries found"
                } else {
                    stringResource(R.string.empty_entries_title)
                },
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (hasActiveFilter) {
                    "Try clearing your search or type filter to see all family records."
                } else {
                    stringResource(R.string.empty_entries_subtitle)
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = if (hasActiveFilter) onClearFilter else onAddClick,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("empty_state_cta")
            ) {
                if (!hasActiveFilter) {
                    Icon(
                        imageVector = Icons.Rounded.Add,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(text = if (hasActiveFilter) "Clear Filters" else "Add First Entry")
            }
        }
    }
}

@Composable
private fun MilkSubTabSwitcher(
    selectedSubTab: MilkSubTab,
    purchasePlanCount: Int,
    onSelect: (MilkSubTab) -> Unit
) {
    val financialColors = LocalFinancialColors.current
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 4.dp),
        horizontalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        val salesSelected = selectedSubTab == MilkSubTab.SALES
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (salesSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                1.dp,
                if (salesSelected) MaterialTheme.colorScheme.primary else financialColors.cardBorder
            ),
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .clickable { onSelect(MilkSubTab.SALES) }
                .testTag("milk_subtab_sales")
        ) {
            Text(
                text = "Doodh Bech",
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (salesSelected) FontWeight.Bold else FontWeight.Medium,
                color = if (salesSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center,
                modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp)
            )
        }

        val purchaseSelected = selectedSubTab == MilkSubTab.PURCHASE
        Surface(
            shape = RoundedCornerShape(12.dp),
            color = if (purchaseSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
            border = BorderStroke(
                1.dp,
                if (purchaseSelected) MaterialTheme.colorScheme.primary else financialColors.cardBorder
            ),
            modifier = Modifier
                .weight(1f)
                .clip(RoundedCornerShape(12.dp))
                .clickable { onSelect(MilkSubTab.PURCHASE) }
                .testTag("milk_subtab_purchase")
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(vertical = 8.dp, horizontal = 8.dp),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Doodh Kharid",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = if (purchaseSelected) FontWeight.Bold else FontWeight.Medium,
                    color = if (purchaseSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                if (purchasePlanCount > 0) {
                    Spacer(modifier = Modifier.width(5.dp))
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = if (purchaseSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.primaryContainer
                    ) {
                        Text(
                            text = purchasePlanCount.toString(),
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (purchaseSelected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                        )
                    }
                }
            }
        }
    }
}

