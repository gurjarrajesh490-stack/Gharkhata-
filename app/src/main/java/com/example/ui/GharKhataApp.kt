package com.example.ui

import android.Manifest
import android.content.Context
import android.content.Intent
import android.net.Uri
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.BoxWithConstraints
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxHeight
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawing
import androidx.compose.foundation.layout.widthIn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CloudDownload
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PieChartOutline
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudDownload
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material3.Badge
import androidx.compose.material3.BadgedBox
import androidx.compose.material3.ExtendedFloatingActionButton
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationRail
import androidx.compose.material3.NavigationRailItem
import androidx.compose.material3.NavigationRailItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import com.example.R
import com.example.model.AppTab
import com.example.model.CustomerMonthlyMilkSummary
import com.example.model.FamilyTransaction
import com.example.model.HomeSubTab
import com.example.model.MilkCustomer
import com.example.model.MilkPaymentDirection
import com.example.model.MilkPricingMode
import com.example.model.MilkPurchaseEntry
import com.example.model.MilkPurchasePlan
import com.example.model.MilkSaleEntry
import com.example.model.MilkSubTab
import com.example.model.NextDayPlanItem
import com.example.model.PaymentMode
import com.example.model.PeriodMode
import com.example.model.ShopUdharEntry
import com.example.model.ShopUdharSummary
import com.example.model.ShopUdharType
import com.example.model.CustomerUdharSummary
import com.example.model.UdharEntry
import com.example.model.UdharSubTab
import com.example.model.UdharType
import com.example.model.VendorMonthlyMilkPurchaseSummary
import com.example.ui.components.AddEditMilkCustomerSheet
import com.example.ui.components.AddEditMilkPurchasePlanSheet
import com.example.ui.components.AddEditNextDayPlanSheet
import com.example.ui.components.AddEditShopUdharSheet
import com.example.ui.components.AddEditTransactionSheet
import com.example.ui.components.AddEditUdharSheet
import com.example.ui.components.AddPastMilkRecordSheet
import com.example.ui.components.ConfirmPurchasePaymentSheet
import com.example.ui.components.CustomerMonthlyMilkBillSheet
import com.example.ui.components.CustomerUdharSettleDialog
import com.example.ui.components.EditDailyMilkPurchaseSheet
import com.example.ui.components.EditDailyMilkSaleSheet
import com.example.ui.components.MilkMonthShareSheet
import com.example.ui.components.MilkMonthShareStats
import com.example.ui.components.MilkSettleDialog
import com.example.ui.components.MilkShareFileFormat
import com.example.ui.components.MilkShareFormatSheet
import com.example.ui.components.ShareKharchaSelectorSheet
import com.example.ui.components.ShopChuktaDialog
import com.example.ui.components.VendorMonthlyMilkPurchaseBillSheet
import com.example.ui.screens.BudgetsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DataSettingsScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.screens.UdharScreen
import com.example.ui.theme.GharKhataTheme
import com.example.util.ExcelShareHelper
import com.example.util.IndianFormatUtils
import com.example.util.MilkPdfShareHelper
import com.example.util.PaymentNotificationHelper
import com.example.util.WhatsAppHelper
import com.example.util.YmdDate
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

private data class PendingNotificationPayment(
    val planId: Long,
    val amountPaise: Long,
    val paymentMode: PaymentMode,
    val note: String
)

private data class MilkSettleTarget(
    val direction: MilkPaymentDirection,
    val partyId: Long,
    val partyName: String,
    val remainingPaise: Long
)

private sealed interface MilkPartyShareTarget {
    val format: MilkShareFileFormat
    val baseYear: Int
    val baseMonth: Int

    data class Customer(
        val customer: MilkCustomer,
        override val format: MilkShareFileFormat,
        override val baseYear: Int,
        override val baseMonth: Int
    ) : MilkPartyShareTarget

    data class Vendor(
        val plan: MilkPurchasePlan,
        override val format: MilkShareFileFormat,
        override val baseYear: Int,
        override val baseMonth: Int
    ) : MilkPartyShareTarget
}

private data class NavDestination(
    val tab: AppTab,
    val labelRes: Int,
    val selectedIcon: ImageVector,
    val unselectedIcon: ImageVector,
    val testTag: String
)

private val appDestinations = listOf(
    NavDestination(
        tab = AppTab.HOME,
        labelRes = R.string.nav_home,
        selectedIcon = Icons.Rounded.Home,
        unselectedIcon = Icons.Outlined.Home,
        testTag = "nav_tab_home"
    ),
    NavDestination(
        tab = AppTab.UDHAR,
        labelRes = R.string.nav_udhar,
        selectedIcon = Icons.Rounded.Groups,
        unselectedIcon = Icons.Outlined.Groups,
        testTag = "nav_tab_udhar"
    ),
    NavDestination(
        tab = AppTab.INSIGHTS,
        labelRes = R.string.nav_insights,
        selectedIcon = Icons.Rounded.PieChart,
        unselectedIcon = Icons.Outlined.PieChartOutline,
        testTag = "nav_tab_insights"
    ),
    NavDestination(
        tab = AppTab.BUDGETS,
        labelRes = R.string.nav_budgets,
        selectedIcon = Icons.Rounded.AccountBalanceWallet,
        unselectedIcon = Icons.Outlined.AccountBalanceWallet,
        testTag = "nav_tab_budgets"
    ),
    NavDestination(
        tab = AppTab.DATA,
        labelRes = R.string.nav_data,
        selectedIcon = Icons.Rounded.CloudDownload,
        unselectedIcon = Icons.Outlined.CloudDownload,
        testTag = "nav_tab_data"
    )
)

@Composable
fun GharKhataApp(
    viewModel: FinanceViewModel = viewModel(),
    openPlanItemIdFromNotification: Long? = null,
    onConsumedNotificationPlanId: () -> Unit = {}
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showEntrySheet by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<FamilyTransaction?>(null) }

    var showUdharSheet by remember { mutableStateOf(false) }
    var editingUdhar by remember { mutableStateOf<UdharEntry?>(null) }
    var prefillUdharCustomer by remember { mutableStateOf("") }
    var prefillUdharPhone by remember { mutableStateOf("") }
    var prefillUdharType by remember { mutableStateOf(UdharType.GAVE) }

    var showPlanSheet by remember { mutableStateOf(false) }
    var editingPlanItem by remember { mutableStateOf<NextDayPlanItem?>(null) }
    var paymentSheetPlanItem by remember { mutableStateOf<NextDayPlanItem?>(null) }
    var pendingNotificationPayment by remember { mutableStateOf<PendingNotificationPayment?>(null) }
    var showShareKharchaSheet by remember { mutableStateOf(false) }

    var showMilkCustomerSheet by remember { mutableStateOf(false) }
    var editingMilkCustomer by remember { mutableStateOf<MilkCustomer?>(null) }
    var editingDailyMilkTarget by remember { mutableStateOf<Triple<MilkCustomer, YmdDate, MilkSaleEntry?>?>(null) }
    var billMilkCustomer by remember { mutableStateOf<MilkCustomer?>(null) }
    var pastRecordMilkCustomer by remember { mutableStateOf<MilkCustomer?>(null) }

    var showMilkPurchasePlanSheet by remember { mutableStateOf(false) }
    var editingMilkPurchasePlan by remember { mutableStateOf<MilkPurchasePlan?>(null) }
    var editingDailyMilkPurchaseTarget by remember { mutableStateOf<Triple<MilkPurchasePlan, YmdDate, MilkPurchaseEntry?>?>(null) }
    var billMilkVendorPlan by remember { mutableStateOf<MilkPurchasePlan?>(null) }
    var settleMilkTarget by remember { mutableStateOf<MilkSettleTarget?>(null) }
    var shareMilkDayMode by remember { mutableStateOf<MilkSubTab?>(null) }
    var milkPartyShareTarget by remember { mutableStateOf<MilkPartyShareTarget?>(null) }

    var showShopUdharSheet by remember { mutableStateOf(false) }
    var editingShopUdhar by remember { mutableStateOf<ShopUdharEntry?>(null) }
    var prefillShopName by remember { mutableStateOf("") }
    var prefillShopPhone by remember { mutableStateOf("") }
    var prefillShopType by remember { mutableStateOf(ShopUdharType.BOUGHT) }
    var chuktaShopTarget by remember { mutableStateOf<ShopUdharSummary?>(null) }
    var settleCustomerTarget by remember { mutableStateOf<CustomerUdharSummary?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { _ ->
        val pending = pendingNotificationPayment
        pendingNotificationPayment = null
        if (pending != null) {
            viewModel.markPlanPurchasedOrUpdatePayment(
                planId = pending.planId,
                amountPaise = pending.amountPaise,
                paymentMode = pending.paymentMode,
                needsPaymentUpdateLater = true,
                noteOverride = pending.note
            )
        }
    }

    LaunchedEffect(Unit) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    LaunchedEffect(openPlanItemIdFromNotification, uiState.nextDayPlans) {
        val targetId = openPlanItemIdFromNotification ?: return@LaunchedEffect
        viewModel.selectHomeSubTab(HomeSubTab.NEXT_DAY_PLAN)
        val matched = uiState.nextDayPlans.firstOrNull { it.id == targetId }
        if (matched != null) {
            paymentSheetPlanItem = matched
            onConsumedNotificationPlanId()
        }
    }

    BackHandler(
        enabled = uiState.selectedTab != AppTab.HOME || uiState.homeSubTab != HomeSubTab.HISAB
    ) {
        when {
            uiState.selectedTab == AppTab.HOME && uiState.homeSubTab != HomeSubTab.HISAB -> {
                viewModel.selectHomeSubTab(HomeSubTab.HISAB)
            }
            uiState.selectedTab == AppTab.UDHAR && uiState.udharSubTab == UdharSubTab.SHOP -> {
                viewModel.selectUdharSubTab(UdharSubTab.CUSTOMER)
            }
            else -> {
                viewModel.selectTab(AppTab.HOME)
            }
        }
    }

    val openNewUdhar: (String, String, UdharType) -> Unit = { name, phone, type ->
        editingUdhar = null
        prefillUdharCustomer = name
        prefillUdharPhone = phone
        prefillUdharType = type
        showUdharSheet = true
    }

    val openNewShopUdhar: (String, String, ShopUdharType) -> Unit = { shopName, phone, type ->
        editingShopUdhar = null
        prefillShopName = shopName
        prefillShopPhone = phone
        prefillShopType = type
        showShopUdharSheet = true
    }

    val shareCustomerExcel: (CustomerMonthlyMilkSummary) -> Unit = { summary ->
        val remaining = viewModel.getCustomerRemainingUdharPaise(summary.customer.id)
        val received = viewModel.getCustomerMonthReceivedPaise(summary.customer.id, summary.year, summary.month)
        val csv = ExcelShareHelper.buildMilkCustomerExcelCsv(
            summary = summary,
            allTimeRemainingPaise = remaining,
            monthReceivedPaise = received
        )
        val fileName = ExcelShareHelper.buildSafeExcelFileName(
            prefix = "DoodhBech",
            partyName = summary.customer.customerName,
            year = summary.year,
            month = summary.month
        )
        val monthLabel = IndianFormatUtils.formatMonthYear(summary.year, summary.month)
        val caption = "${summary.customer.customerName} — Doodh Bech Excel ($monthLabel) · Total ${IndianFormatUtils.formatInr(summary.totalAmountPaise)}"
        ExcelShareHelper.shareExcelCsvFile(
            context = context,
            fileName = fileName,
            csvContent = csv,
            subject = "GharKhata Excel — ${summary.customer.customerName} ($monthLabel)",
            summaryCaption = caption
        ).onFailure {
            viewModel.notifyMessage("Excel share nahi ho paya: ${it.message ?: "Error"}")
        }
    }

    val shareVendorExcel: (VendorMonthlyMilkPurchaseSummary) -> Unit = { summary ->
        val remaining = viewModel.getVendorRemainingUdharPaise(summary.plan.id)
        val paid = viewModel.getVendorMonthPaidPaise(summary.plan.id, summary.year, summary.month)
        val csv = ExcelShareHelper.buildMilkVendorExcelCsv(
            summary = summary,
            allTimeRemainingPaise = remaining,
            monthPaidPaise = paid
        )
        val fileName = ExcelShareHelper.buildSafeExcelFileName(
            prefix = "DoodhKharid",
            partyName = summary.plan.vendorName,
            year = summary.year,
            month = summary.month
        )
        val monthLabel = IndianFormatUtils.formatMonthYear(summary.year, summary.month)
        val caption = "${summary.plan.vendorName} — Doodh Kharid Excel ($monthLabel) · Total ${IndianFormatUtils.formatInr(summary.totalAmountPaise)}"
        ExcelShareHelper.shareExcelCsvFile(
            context = context,
            fileName = fileName,
            csvContent = csv,
            subject = "GharKhata Excel — ${summary.plan.vendorName} ($monthLabel)",
            summaryCaption = caption
        ).onFailure {
            viewModel.notifyMessage("Excel share nahi ho paya: ${it.message ?: "Error"}")
        }
    }

    val shareCustomerPdf: (CustomerMonthlyMilkSummary) -> Unit = { summary ->
        scope.launch {
            val remaining = viewModel.getCustomerRemainingUdharPaise(summary.customer.id)
            val received = viewModel.getCustomerMonthReceivedPaise(summary.customer.id, summary.year, summary.month)
            val reportData = MilkPdfShareHelper.buildCustomerMonthlyReportData(
                summary = summary,
                allTimeRemainingPaise = remaining,
                monthReceivedPaise = received
            )
            val fileName = MilkPdfShareHelper.buildSafePdfFileName(
                prefix = "DoodhBech",
                partyName = summary.customer.customerName,
                year = summary.year,
                month = summary.month
            )
            val monthLabel = IndianFormatUtils.formatMonthYear(summary.year, summary.month)
            val caption = "${summary.customer.customerName} — Doodh Bech PDF ($monthLabel) · Total ${IndianFormatUtils.formatInr(summary.totalAmountPaise)}"
            val result = withContext(Dispatchers.IO) {
                MilkPdfShareHelper.generateAndSharePdf(
                    context = context,
                    fileName = fileName,
                    reportData = reportData,
                    subject = "GharKhata PDF — ${summary.customer.customerName} ($monthLabel)",
                    caption = caption
                )
            }
            result.onFailure {
                viewModel.notifyMessage("PDF share nahi ho paya: ${it.message ?: "Error"}")
            }
        }
    }

    val shareVendorPdf: (VendorMonthlyMilkPurchaseSummary) -> Unit = { summary ->
        scope.launch {
            val remaining = viewModel.getVendorRemainingUdharPaise(summary.plan.id)
            val paid = viewModel.getVendorMonthPaidPaise(summary.plan.id, summary.year, summary.month)
            val reportData = MilkPdfShareHelper.buildVendorMonthlyReportData(
                summary = summary,
                allTimeRemainingPaise = remaining,
                monthPaidPaise = paid
            )
            val fileName = MilkPdfShareHelper.buildSafePdfFileName(
                prefix = "DoodhKharid",
                partyName = summary.plan.vendorName,
                year = summary.year,
                month = summary.month
            )
            val monthLabel = IndianFormatUtils.formatMonthYear(summary.year, summary.month)
            val caption = "${summary.plan.vendorName} — Doodh Kharid PDF ($monthLabel) · Total ${IndianFormatUtils.formatInr(summary.totalAmountPaise)}"
            val result = withContext(Dispatchers.IO) {
                MilkPdfShareHelper.generateAndSharePdf(
                    context = context,
                    fileName = fileName,
                    reportData = reportData,
                    subject = "GharKhata PDF — ${summary.plan.vendorName} ($monthLabel)",
                    caption = caption
                )
            }
            result.onFailure {
                viewModel.notifyMessage("PDF share nahi ho paya: ${it.message ?: "Error"}")
            }
        }
    }

    val shareDailySalesExcel: () -> Unit = {
        val d = uiState.milkSelectedDate
        val csv = ExcelShareHelper.buildDailyMilkSalesExcelCsv(
            date = d,
            rows = uiState.allDailyMilkRows,
            dayTotalQty = uiState.milkDayTotalQty,
            dayTotalAmountPaise = uiState.milkDayTotalAmountPaise,
            deliveredCount = uiState.milkDayDeliveredCount,
            absentCount = uiState.milkDayAbsentCount,
            pendingCount = uiState.milkDayPendingCount
        )
        val fileName = ExcelShareHelper.buildSafeDailyExcelFileName("DoodhBech_Day", d)
        val dateStr = IndianFormatUtils.formatFullDate(d.year, d.month, d.day)
        ExcelShareHelper.shareExcelCsvFile(
            context = context,
            fileName = fileName,
            csvContent = csv,
            subject = "GharKhata Excel — Daily Doodh Sales ($dateStr)",
            summaryCaption = "Daily Doodh Bech ($dateStr) · Total ${IndianFormatUtils.formatInr(uiState.milkDayTotalAmountPaise)}"
        ).onFailure {
            viewModel.notifyMessage("Excel share nahi ho paya: ${it.message ?: "Error"}")
        }
    }

    val shareDailySalesPdf: () -> Unit = {
        scope.launch {
            val d = uiState.milkSelectedDate
            val reportData = MilkPdfShareHelper.buildDailySalesReportData(
                date = d,
                rows = uiState.allDailyMilkRows,
                dayTotalQty = uiState.milkDayTotalQty,
                dayTotalAmountPaise = uiState.milkDayTotalAmountPaise,
                deliveredCount = uiState.milkDayDeliveredCount,
                absentCount = uiState.milkDayAbsentCount,
                pendingCount = uiState.milkDayPendingCount
            )
            val fileName = MilkPdfShareHelper.buildSafeDailyPdfFileName("DoodhBech_Day", d)
            val dateStr = IndianFormatUtils.formatFullDate(d.year, d.month, d.day)
            val result = withContext(Dispatchers.IO) {
                MilkPdfShareHelper.generateAndSharePdf(
                    context = context,
                    fileName = fileName,
                    reportData = reportData,
                    subject = "GharKhata PDF — Daily Doodh Sales ($dateStr)",
                    caption = "Daily Doodh Bech ($dateStr) · Total ${IndianFormatUtils.formatInr(uiState.milkDayTotalAmountPaise)}"
                )
            }
            result.onFailure {
                viewModel.notifyMessage("PDF share nahi ho paya: ${it.message ?: "Error"}")
            }
        }
    }

    val shareDailyPurchaseExcel: () -> Unit = {
        val d = uiState.milkPurchaseSelectedDate
        val csv = ExcelShareHelper.buildDailyMilkPurchaseExcelCsv(
            date = d,
            rows = uiState.dailyMilkPurchaseRows,
            dayTotalQty = uiState.milkPurchaseDayTotalQty,
            dayTotalAmountPaise = uiState.milkPurchaseDayTotalAmountPaise,
            boughtCount = uiState.milkPurchaseDayBoughtCount,
            absentCount = uiState.milkPurchaseDayAbsentCount
        )
        val fileName = ExcelShareHelper.buildSafeDailyExcelFileName("DoodhKharid_Day", d)
        val dateStr = IndianFormatUtils.formatFullDate(d.year, d.month, d.day)
        ExcelShareHelper.shareExcelCsvFile(
            context = context,
            fileName = fileName,
            csvContent = csv,
            subject = "GharKhata Excel — Daily Doodh Kharid ($dateStr)",
            summaryCaption = "Daily Doodh Kharid ($dateStr) · Total ${IndianFormatUtils.formatInr(uiState.milkPurchaseDayTotalAmountPaise)}"
        ).onFailure {
            viewModel.notifyMessage("Excel share nahi ho paya: ${it.message ?: "Error"}")
        }
    }

    val shareDailyPurchasePdf: () -> Unit = {
        scope.launch {
            val d = uiState.milkPurchaseSelectedDate
            val reportData = MilkPdfShareHelper.buildDailyPurchaseReportData(
                date = d,
                rows = uiState.dailyMilkPurchaseRows,
                dayTotalQty = uiState.milkPurchaseDayTotalQty,
                dayTotalAmountPaise = uiState.milkPurchaseDayTotalAmountPaise,
                boughtCount = uiState.milkPurchaseDayBoughtCount,
                absentCount = uiState.milkPurchaseDayAbsentCount
            )
            val fileName = MilkPdfShareHelper.buildSafeDailyPdfFileName("DoodhKharid_Day", d)
            val dateStr = IndianFormatUtils.formatFullDate(d.year, d.month, d.day)
            val result = withContext(Dispatchers.IO) {
                MilkPdfShareHelper.generateAndSharePdf(
                    context = context,
                    fileName = fileName,
                    reportData = reportData,
                    subject = "GharKhata PDF — Daily Doodh Kharid ($dateStr)",
                    caption = "Daily Doodh Kharid ($dateStr) · Total ${IndianFormatUtils.formatInr(uiState.milkPurchaseDayTotalAmountPaise)}"
                )
            }
            result.onFailure {
                viewModel.notifyMessage("PDF share nahi ho paya: ${it.message ?: "Error"}")
            }
        }
    }

    // SAF Launcher: Export JSON Backup
    val createJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val result = runCatching {
                    val json = viewModel.generateJsonBackup()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(json.toByteArray(Charsets.UTF_8))
                        } ?: error("Unable to open file for writing.")
                    }
                }
                result.onSuccess {
                    viewModel.notifyMessage("JSON backup saved successfully")
                }.onFailure {
                    viewModel.notifyMessage("Could not save JSON backup: ${it.message ?: "Error"}")
                }
            }
        }
    }

    // SAF Launcher: Restore JSON Backup
    val openJsonLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val result = runCatching {
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openInputStream(uri)?.bufferedReader(Charsets.UTF_8)?.use {
                            it.readText()
                        } ?: error("Unable to read selected file.")
                    }
                }
                result.onSuccess { rawJson ->
                    viewModel.stageJsonRestore(rawJson)
                }.onFailure {
                    viewModel.notifyMessage("Could not read backup file: ${it.message ?: "Error"}")
                }
            }
        }
    }

    // SAF Launcher: Export CSV Spreadsheet
    val createCsvLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri != null) {
            scope.launch {
                val result = runCatching {
                    val csv = viewModel.generateCsvExport()
                    withContext(Dispatchers.IO) {
                        context.contentResolver.openOutputStream(uri)?.use { stream ->
                            stream.write(csv.toByteArray(Charsets.UTF_8))
                        } ?: error("Unable to open CSV file for writing.")
                    }
                }
                result.onSuccess {
                    viewModel.notifyMessage("CSV exported successfully")
                }.onFailure {
                    viewModel.notifyMessage("Could not export CSV: ${it.message ?: "Error"}")
                }
            }
        }
    }

    GharKhataTheme(themePreference = uiState.themePreference) {
        val totalBudgetAlerts = uiState.budgetExceededCount + uiState.budgetWarningCount
        val isUdharTab = uiState.selectedTab == AppTab.UDHAR
        val isUdharShopMode = isUdharTab && uiState.udharSubTab == UdharSubTab.SHOP
        val isMilkMode = uiState.selectedTab == AppTab.HOME && uiState.homeSubTab == HomeSubTab.MILK_SALES
        val isMilkPurchaseMode = isMilkMode && uiState.milkSubTab == MilkSubTab.PURCHASE
        val isPlanMode = uiState.selectedTab == AppTab.HOME && uiState.homeSubTab == HomeSubTab.NEXT_DAY_PLAN

        val fabLabelRes = when {
            isMilkPurchaseMode -> R.string.action_add_milk_purchase_plan
            isMilkMode -> R.string.action_add_milk_customer
            isPlanMode -> R.string.action_add_plan
            isUdharShopMode -> R.string.action_add_shop_udhar
            isUdharTab -> R.string.action_add_udhar
            else -> R.string.action_add_entry
        }
        val onFabClick: () -> Unit = {
            when {
                isMilkPurchaseMode -> {
                    editingMilkPurchasePlan = null
                    showMilkPurchasePlanSheet = true
                }
                isMilkMode -> {
                    editingMilkCustomer = null
                    showMilkCustomerSheet = true
                }
                isPlanMode -> {
                    editingPlanItem = null
                    showPlanSheet = true
                }
                isUdharShopMode -> openNewShopUdhar("", "", ShopUdharType.BOUGHT)
                isUdharTab -> openNewUdhar("", "", UdharType.GAVE)
                else -> {
                    editingTransaction = null
                    showEntrySheet = true
                }
            }
        }

        BoxWithConstraints(modifier = Modifier.fillMaxSize()) {
            val useNavigationRail = maxWidth >= 600.dp

            val contentSlot: @Composable (Modifier) -> Unit = { contentModifier ->
                Box(
                    modifier = contentModifier.fillMaxSize(),
                    contentAlignment = Alignment.TopCenter
                ) {
                    val constrainedModifier = Modifier
                        .fillMaxSize()
                        .widthIn(max = 760.dp)

                    when (uiState.selectedTab) {
                        AppTab.HOME -> DashboardScreen(
                            uiState = uiState,
                            onSelectHomeSubTab = viewModel::selectHomeSubTab,
                            onPeriodModeChange = viewModel::setPeriodMode,
                            onStepPeriod = viewModel::stepPeriod,
                            onSelectMonthYear = viewModel::selectMonthYear,
                            onJumpToToday = viewModel::jumpToCurrentPeriod,
                            onTypeFilterChange = viewModel::setTypeFilter,
                            onSearchQueryChange = viewModel::setSearchQuery,
                            onDateFilterChange = viewModel::setTransactionDateFilter,
                            onAddClick = {
                                editingTransaction = null
                                showEntrySheet = true
                            },
                            onTransactionClick = { tx ->
                                editingTransaction = tx
                                showEntrySheet = true
                            },
                            onOpenBudgets = { viewModel.selectTab(AppTab.BUDGETS) },
                            onShareKharcha = {
                                if (uiState.filteredTransactions.isNotEmpty()) {
                                    showShareKharchaSheet = true
                                } else {
                                    sharePlainText(
                                        context = context,
                                        subject = "GharKhata Kharcha Summary",
                                        body = viewModel.buildPeriodKharchaShareText()
                                    )
                                }
                            },
                            onShareSelectedTransactions = { selected ->
                                sharePlainText(
                                    context = context,
                                    subject = "GharKhata Kharcha Receipt",
                                    body = viewModel.buildSelectedTransactionsReceiptShareText(selected)
                                )
                            },
                            onAddPlanClick = {
                                editingPlanItem = null
                                showPlanSheet = true
                            },
                            onEditPlanItem = { item ->
                                editingPlanItem = item
                                showPlanSheet = true
                            },
                            onMarkBoughtOrUpdatePayment = { item ->
                                paymentSheetPlanItem = item
                            },
                            onSharePlanList = {
                                sharePlainText(
                                    context = context,
                                    subject = "GharKhata — Kal Kya Lana Hai",
                                    body = viewModel.buildNextDayPlanShareText()
                                )
                            },
                            onStepMilkDate = viewModel::stepMilkSelectedDate,
                            onSelectMilkDate = viewModel::setMilkSelectedDate,
                            onJumpMilkToday = viewModel::jumpMilkDateToToday,
                            onMilkFilterChange = viewModel::setMilkFilter,
                            onMilkSearchQueryChange = viewModel::setMilkSearchQuery,
                            onAddMilkCustomerClick = {
                                editingMilkCustomer = null
                                showMilkCustomerSheet = true
                            },
                            onEditMilkCustomerClick = { customer ->
                                editingMilkCustomer = customer
                                showMilkCustomerSheet = true
                            },
                            onMarkMilkSame = viewModel::markMilkCustomerSame,
                            onMarkMilkAbsent = viewModel::markMilkCustomerAbsent,
                            onEditDailyMilkSale = { row ->
                                editingDailyMilkTarget = Triple(
                                    row.customer,
                                    uiState.milkSelectedDate,
                                    row.entryForDate
                                )
                            },
                            onOpenMilkCustomerBill = { customer ->
                                billMilkCustomer = customer
                            },
                            onOpenMilkPastRecord = { customer ->
                                pastRecordMilkCustomer = customer
                            },
                            onShareMilkCustomerExcel = { customer ->
                                milkPartyShareTarget = MilkPartyShareTarget.Customer(
                                    customer = customer,
                                    format = MilkShareFileFormat.EXCEL,
                                    baseYear = uiState.milkSelectedDate.year,
                                    baseMonth = uiState.milkSelectedDate.month
                                )
                            },
                            onShareMilkCustomerPdf = { customer ->
                                milkPartyShareTarget = MilkPartyShareTarget.Customer(
                                    customer = customer,
                                    format = MilkShareFileFormat.PDF,
                                    baseYear = uiState.milkSelectedDate.year,
                                    baseMonth = uiState.milkSelectedDate.month
                                )
                            },
                            onSettleMilkCustomerUdhar = { customer, remaining ->
                                settleMilkTarget = MilkSettleTarget(
                                    direction = MilkPaymentDirection.SALE_RECEIVED,
                                    partyId = customer.id,
                                    partyName = customer.customerName,
                                    remainingPaise = remaining
                                )
                            },
                            onMarkAllMilkPendingSame = viewModel::markAllPendingMilkCustomersSame,
                            onShareDailyMilkRegister = {
                                shareMilkDayMode = MilkSubTab.SALES
                            },
                            onSelectMilkSubTab = viewModel::selectMilkSubTab,
                            onStepMilkPurchaseDate = viewModel::stepMilkPurchaseDate,
                            onSelectMilkPurchaseDate = viewModel::setMilkPurchaseDate,
                            onJumpMilkPurchaseToday = viewModel::jumpMilkPurchaseDateToToday,
                            onAddMilkPurchasePlanClick = {
                                editingMilkPurchasePlan = null
                                showMilkPurchasePlanSheet = true
                            },
                            onEditMilkPurchasePlanClick = { plan ->
                                editingMilkPurchasePlan = plan
                                showMilkPurchasePlanSheet = true
                            },
                            onMarkMilkPurchaseSame = viewModel::markMilkPurchaseSame,
                            onMarkMilkPurchaseAbsent = viewModel::markMilkPurchaseAbsent,
                            onEditDailyMilkPurchase = { row ->
                                editingDailyMilkPurchaseTarget = Triple(
                                    row.plan,
                                    uiState.milkPurchaseSelectedDate,
                                    row.entryForDate
                                )
                            },
                            onOpenMilkVendorBill = { plan ->
                                billMilkVendorPlan = plan
                            },
                            onShareMilkVendorExcel = { plan ->
                                milkPartyShareTarget = MilkPartyShareTarget.Vendor(
                                    plan = plan,
                                    format = MilkShareFileFormat.EXCEL,
                                    baseYear = uiState.milkPurchaseSelectedDate.year,
                                    baseMonth = uiState.milkPurchaseSelectedDate.month
                                )
                            },
                            onShareMilkVendorPdf = { plan ->
                                milkPartyShareTarget = MilkPartyShareTarget.Vendor(
                                    plan = plan,
                                    format = MilkShareFileFormat.PDF,
                                    baseYear = uiState.milkPurchaseSelectedDate.year,
                                    baseMonth = uiState.milkPurchaseSelectedDate.month
                                )
                            },
                            onSettleMilkVendorUdhar = { plan, remaining ->
                                settleMilkTarget = MilkSettleTarget(
                                    direction = MilkPaymentDirection.PURCHASE_PAID,
                                    partyId = plan.id,
                                    partyName = plan.vendorName,
                                    remainingPaise = remaining
                                )
                            },
                            onShareDailyMilkPurchase = {
                                shareMilkDayMode = MilkSubTab.PURCHASE
                            },
                            modifier = constrainedModifier
                        )

                        AppTab.UDHAR -> UdharScreen(
                            uiState = uiState,
                            onSelectUdharSubTab = viewModel::selectUdharSubTab,
                            onFilterChange = viewModel::setUdharFilter,
                            onSearchQueryChange = viewModel::setUdharSearchQuery,
                            onDateFilterChange = viewModel::setUdharDateFilter,
                            onAddUdharClick = { openNewUdhar("", "", UdharType.GAVE) },
                            onQuickAddForCustomer = { customer, type ->
                                openNewUdhar(customer.customerName, customer.customerPhone, type)
                            },
                            onEditEntry = { entry ->
                                editingUdhar = entry
                                showUdharSheet = true
                            },
                            onSettleCustomer = { customer -> settleCustomerTarget = customer },
                            onSendWhatsAppReminder = { customer ->
                                WhatsAppHelper.sendWhatsAppReminder(
                                    context = context,
                                    rawPhone = customer.customerPhone,
                                    message = viewModel.buildWhatsAppUdharReminderText(customer)
                                )
                            },
                            onShareAllUdhar = {
                                sharePlainText(
                                    context = context,
                                    subject = "GharKhata Udhar Summary",
                                    body = viewModel.buildAllUdharShareText()
                                )
                            },
                            onShareCustomerUdhar = { customer ->
                                sharePlainText(
                                    context = context,
                                    subject = "GharKhata Udhar — ${customer.customerName}",
                                    body = viewModel.buildCustomerUdharShareText(customer)
                                )
                            },
                            onShopFilterChange = viewModel::setShopUdharFilter,
                            onShopSearchQueryChange = viewModel::setShopUdharSearchQuery,
                            onShopDateFilterChange = viewModel::setShopUdharDateFilter,
                            onAddShopUdharClick = { openNewShopUdhar("", "", ShopUdharType.BOUGHT) },
                            onQuickAddForShop = { shop, type ->
                                openNewShopUdhar(shop.shopName, shop.shopPhone, type)
                            },
                            onEditShopEntry = { entry ->
                                editingShopUdhar = entry
                                showShopUdharSheet = true
                            },
                            onSettleShop = { shop ->
                                chuktaShopTarget = shop
                            },
                            onShareAllShopUdhar = {
                                sharePlainText(
                                    context = context,
                                    subject = "GharKhata Udhar Shop Summary",
                                    body = viewModel.buildAllShopUdharShareText()
                                )
                            },
                            onShareShopUdhar = { shop ->
                                sharePlainText(
                                    context = context,
                                    subject = "GharKhata Udhar Shop — ${shop.shopName}",
                                    body = viewModel.buildShopUdharShareText(shop)
                                )
                            },
                            onOpenMilkSales = {
                                viewModel.selectTab(AppTab.HOME)
                                viewModel.selectHomeSubTab(HomeSubTab.MILK_SALES)
                                viewModel.selectMilkSubTab(MilkSubTab.SALES)
                            },
                            onOpenMilkPurchase = {
                                viewModel.selectTab(AppTab.HOME)
                                viewModel.selectHomeSubTab(HomeSubTab.MILK_SALES)
                                viewModel.selectMilkSubTab(MilkSubTab.PURCHASE)
                            },
                            onSettleMilkParty = { party ->
                                settleMilkTarget = MilkSettleTarget(
                                    direction = party.direction,
                                    partyId = party.partyId,
                                    partyName = party.partyName,
                                    remainingPaise = party.remainingPaise
                                )
                            },
                            modifier = constrainedModifier
                        )

                        AppTab.INSIGHTS -> InsightsScreen(
                            uiState = uiState,
                            onPeriodModeChange = viewModel::setPeriodMode,
                            onStepPeriod = viewModel::stepPeriod,
                            onSelectMonthYear = viewModel::selectMonthYear,
                            onJumpToToday = viewModel::jumpToCurrentPeriod,
                            onDateFilterChange = viewModel::setTransactionDateFilter,
                            onShareKharcha = {
                                if (uiState.periodTransactions.isNotEmpty()) {
                                    showShareKharchaSheet = true
                                } else {
                                    sharePlainText(
                                        context = context,
                                        subject = "GharKhata Kharcha Report",
                                        body = viewModel.buildPeriodKharchaShareText()
                                    )
                                }
                            },
                            modifier = constrainedModifier
                        )

                        AppTab.BUDGETS -> BudgetsScreen(
                            uiState = uiState,
                            onStepMonth = { delta ->
                                var newMonth = uiState.selectedMonth + delta
                                var newYear = uiState.selectedYear
                                if (newMonth > 12) {
                                    newMonth = 1
                                    newYear += 1
                                } else if (newMonth < 1) {
                                    newMonth = 12
                                    newYear -= 1
                                }
                                viewModel.selectMonthYear(newYear, newMonth)
                            },
                            onSelectMonthYear = viewModel::selectMonthYear,
                            onJumpToToday = viewModel::jumpToCurrentPeriod,
                            onSaveBudget = viewModel::saveCategoryBudget,
                            onRemoveBudget = viewModel::removeCategoryBudget,
                            modifier = constrainedModifier
                        )

                        AppTab.DATA -> DataSettingsScreen(
                            uiState = uiState,
                            onThemePreferenceChange = viewModel::setThemePreference,
                            onExportJsonClick = {
                                createJsonLauncher.launch("GharKhata_Backup_${IndianFormatUtils.fileStamp()}.json")
                            },
                            onRestoreJsonClick = {
                                openJsonLauncher.launch(arrayOf("application/json", "text/plain", "*/*"))
                            },
                            onExportCsvClick = {
                                createCsvLauncher.launch("GharKhata_Hisab_${IndianFormatUtils.fileStamp()}.csv")
                            },
                            onConfirmRestore = viewModel::confirmRestore,
                            onDismissPendingRestore = viewModel::dismissPendingRestore,
                            onClearAllData = viewModel::clearAllData,
                            modifier = constrainedModifier
                        )
                    }
                }
            }

            if (useNavigationRail) {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    contentWindowInsets = WindowInsets.safeDrawing
                ) { innerPadding ->
                    Row(
                        modifier = Modifier
                            .fillMaxSize()
                            .padding(innerPadding)
                    ) {
                        NavigationRail(
                            containerColor = MaterialTheme.colorScheme.surface,
                            header = {
                                Spacer(modifier = Modifier.height(8.dp))
                                FloatingActionButton(
                                    onClick = onFabClick,
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.testTag("add_entry_fab")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = stringResource(fabLabelRes)
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                            },
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            appDestinations.forEach { dest ->
                                val selected = uiState.selectedTab == dest.tab
                                val tabAlerts = when (dest.tab) {
                                    AppTab.HOME -> uiState.pendingPaymentUpdateCount
                                    AppTab.BUDGETS -> totalBudgetAlerts
                                    else -> 0
                                }
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        TabIconWithBadge(
                                            dest = dest,
                                            selected = selected,
                                            alertCount = tabAlerts
                                        )
                                    },
                                    label = { Text(stringResource(dest.labelRes)) },
                                    colors = NavigationRailItemDefaults.colors(
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }

                        contentSlot(Modifier.weight(1f))
                    }
                }
            } else {
                Scaffold(
                    containerColor = MaterialTheme.colorScheme.background,
                    snackbarHost = { SnackbarHost(hostState = snackbarHostState) },
                    contentWindowInsets = WindowInsets.safeDrawing,
                    floatingActionButton = {
                        if (uiState.selectedTab != AppTab.DATA) {
                            ExtendedFloatingActionButton(
                                onClick = onFabClick,
                                icon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null
                                    )
                                },
                                text = {
                                    Text(
                                        text = stringResource(fabLabelRes),
                                        style = MaterialTheme.typography.labelLarge
                                    )
                                },
                                containerColor = MaterialTheme.colorScheme.primary,
                                contentColor = MaterialTheme.colorScheme.onPrimary,
                                shape = RoundedCornerShape(18.dp),
                                modifier = Modifier.testTag("add_entry_fab")
                            )
                        }
                    },
                    bottomBar = {
                        NavigationBar(
                            containerColor = MaterialTheme.colorScheme.surface,
                            tonalElevation = 2.dp
                        ) {
                            appDestinations.forEach { dest ->
                                val selected = uiState.selectedTab == dest.tab
                                val tabAlerts = when (dest.tab) {
                                    AppTab.HOME -> uiState.pendingPaymentUpdateCount
                                    AppTab.BUDGETS -> totalBudgetAlerts
                                    else -> 0
                                }
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        TabIconWithBadge(
                                            dest = dest,
                                            selected = selected,
                                            alertCount = tabAlerts
                                        )
                                    },
                                    label = { Text(stringResource(dest.labelRes)) },
                                    colors = NavigationBarItemDefaults.colors(
                                        indicatorColor = MaterialTheme.colorScheme.primaryContainer,
                                        selectedIconColor = MaterialTheme.colorScheme.primary,
                                        selectedTextColor = MaterialTheme.colorScheme.primary
                                    ),
                                    modifier = Modifier.testTag(dest.testTag)
                                )
                            }
                        }
                    }
                ) { innerPadding ->
                    contentSlot(Modifier.padding(innerPadding))
                }
            }
        }

        if (showEntrySheet) {
            AddEditTransactionSheet(
                editingTransaction = editingTransaction,
                defaultYear = uiState.selectedYear,
                defaultMonth = uiState.selectedMonth,
                knownCustomerNames = uiState.knownCustomerNames,
                knownShopNames = uiState.knownShopNames,
                onDismiss = {
                    showEntrySheet = false
                    editingTransaction = null
                },
                onSave = { existingId, type, amountPaise, category, paymentMode, year, month, day, note, customerName ->
                    viewModel.saveTransaction(
                        existingId = existingId,
                        type = type,
                        amountPaise = amountPaise,
                        category = category,
                        paymentMode = paymentMode,
                        year = year,
                        month = month,
                        day = day,
                        note = note,
                        customerName = customerName
                    )
                    showEntrySheet = false
                    editingTransaction = null
                },
                onDelete = { id ->
                    viewModel.deleteTransaction(id)
                    showEntrySheet = false
                    editingTransaction = null
                },
                onShareEntry = { tx ->
                    sharePlainText(
                        context = context,
                        subject = "GharKhata Entry",
                        body = viewModel.buildSingleTransactionShareText(tx)
                    )
                }
            )
        }

        if (showUdharSheet) {
            AddEditUdharSheet(
                editingEntry = editingUdhar,
                prefillCustomerName = prefillUdharCustomer,
                prefillCustomerPhone = prefillUdharPhone,
                prefillType = prefillUdharType,
                knownCustomerNames = uiState.knownCustomerNames,
                onDismiss = {
                    showUdharSheet = false
                    editingUdhar = null
                },
                onSave = { existingId, customerName, customerPhone, type, amountPaise, year, month, day, note ->
                    viewModel.saveUdharEntry(
                        existingId = existingId,
                        customerName = customerName,
                        customerPhone = customerPhone,
                        type = type,
                        amountPaise = amountPaise,
                        year = year,
                        month = month,
                        day = day,
                        note = note
                    )
                    showUdharSheet = false
                    editingUdhar = null
                },
                onDelete = { id ->
                    viewModel.deleteUdharEntry(id)
                    showUdharSheet = false
                    editingUdhar = null
                }
            )
        }

        if (showPlanSheet) {
            AddEditNextDayPlanSheet(
                editingItem = editingPlanItem,
                onDismiss = {
                    showPlanSheet = false
                    editingPlanItem = null
                },
                onSave = { existingId, title, category, paymentMode, planYear, planMonth, planDay, estPaise, note ->
                    viewModel.saveNextDayPlan(
                        existingId = existingId,
                        title = title,
                        category = category,
                        paymentMode = paymentMode,
                        planYear = planYear,
                        planMonth = planMonth,
                        planDay = planDay,
                        estimatedAmountPaise = estPaise,
                        note = note
                    )
                    showPlanSheet = false
                    editingPlanItem = null
                },
                onDelete = { id ->
                    viewModel.deleteNextDayPlan(id)
                    showPlanSheet = false
                    editingPlanItem = null
                }
            )
        }

        paymentSheetPlanItem?.let { item ->
            ConfirmPurchasePaymentSheet(
                planItem = item,
                onDismiss = { paymentSheetPlanItem = null },
                onConfirmFinalPrice = { amountPaise, paymentMode, note ->
                    viewModel.markPlanPurchasedOrUpdatePayment(
                        planId = item.id,
                        amountPaise = amountPaise,
                        paymentMode = paymentMode,
                        needsPaymentUpdateLater = false,
                        noteOverride = note
                    )
                    paymentSheetPlanItem = null
                },
                onMarkBoughtPricePending = { estimateOrZeroPaise, paymentMode, note ->
                    paymentSheetPlanItem = null
                    if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU &&
                        !PaymentNotificationHelper.hasNotificationPermission(context)
                    ) {
                        pendingNotificationPayment = PendingNotificationPayment(
                            planId = item.id,
                            amountPaise = estimateOrZeroPaise,
                            paymentMode = paymentMode,
                            note = note
                        )
                        notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        viewModel.markPlanPurchasedOrUpdatePayment(
                            planId = item.id,
                            amountPaise = estimateOrZeroPaise,
                            paymentMode = paymentMode,
                            needsPaymentUpdateLater = true,
                            noteOverride = note
                        )
                    }
                }
            )
        }

        if (showShareKharchaSheet) {
            val candidates = if (uiState.selectedTab == AppTab.HOME && uiState.filteredTransactions.isNotEmpty()) {
                uiState.filteredTransactions
            } else {
                uiState.periodTransactions
            }
            val periodSubtitle = uiState.transactionDateFilter?.label ?: if (uiState.periodMode == PeriodMode.MONTHLY) {
                IndianFormatUtils.formatMonthYear(uiState.selectedYear, uiState.selectedMonth)
            } else {
                "Year ${uiState.selectedYear}"
            }
            ShareKharchaSelectorSheet(
                transactions = candidates,
                periodSubtitle = periodSubtitle,
                onDismiss = { showShareKharchaSheet = false },
                onShareSelected = { selected ->
                    showShareKharchaSheet = false
                    sharePlainText(
                        context = context,
                        subject = "GharKhata Kharcha Receipt",
                        body = viewModel.buildSelectedTransactionsReceiptShareText(selected)
                    )
                },
                onShareFullSummary = {
                    showShareKharchaSheet = false
                    sharePlainText(
                        context = context,
                        subject = "GharKhata Kharcha Summary",
                        body = viewModel.buildPeriodKharchaShareText()
                    )
                }
            )
        }

        if (showMilkCustomerSheet) {
            AddEditMilkCustomerSheet(
                editingCustomer = editingMilkCustomer,
                knownCustomerNames = uiState.knownCustomerNames,
                onDismiss = {
                    showMilkCustomerSheet = false
                    editingMilkCustomer = null
                },
                onSave = { existingId, name, phone, itemName, unitLabel, defaultQty, defaultRatePaise, pricingMode, defaultFat, ratePerFatPaise, autoAddDaily ->
                    viewModel.saveMilkCustomer(
                        existingId = existingId,
                        customerName = name,
                        customerPhone = phone,
                        itemName = itemName,
                        unitLabel = unitLabel,
                        defaultQuantity = defaultQty,
                        defaultRatePaise = defaultRatePaise,
                        pricingMode = pricingMode,
                        defaultFat = defaultFat,
                        ratePerFatPaise = ratePerFatPaise,
                        autoAddDaily = autoAddDaily
                    )
                    showMilkCustomerSheet = false
                    editingMilkCustomer = null
                },
                onDelete = { customerId ->
                    viewModel.deleteMilkCustomer(customerId)
                    showMilkCustomerSheet = false
                    editingMilkCustomer = null
                }
            )
        }

        editingDailyMilkTarget?.let { (customer, date, existingEntry) ->
            EditDailyMilkSaleSheet(
                customer = customer,
                date = date,
                existingEntry = existingEntry,
                allEntriesForCustomer = uiState.allMilkSaleEntries.filter { it.customerId == customer.id },
                onDismiss = { editingDailyMilkTarget = null },
                onSave = { savedDate, status, qty, ratePaise, note, pricingMode, fatValue, ratePerFatPaise ->
                    viewModel.saveCustomMilkSale(
                        customer = customer,
                        year = savedDate.year,
                        month = savedDate.month,
                        day = savedDate.day,
                        status = status,
                        quantity = qty,
                        ratePaise = ratePaise,
                        note = note,
                        pricingMode = pricingMode,
                        fatValue = fatValue,
                        ratePerFatPaise = ratePerFatPaise
                    )
                    viewModel.setMilkSelectedDate(savedDate)
                    editingDailyMilkTarget = null
                },
                onResetToPending = { entryId ->
                    viewModel.clearMilkSaleEntry(entryId)
                    editingDailyMilkTarget = null
                }
            )
        }

        billMilkCustomer?.let { customer ->
            CustomerMonthlyMilkBillSheet(
                customer = customer,
                initialYear = uiState.milkSelectedDate.year,
                initialMonth = uiState.milkSelectedDate.month,
                remainingUdharPaise = viewModel.getCustomerRemainingUdharPaise(customer.id),
                totalPaidPaise = viewModel.getCustomerTotalPaidPaise(customer.id),
                buildSummary = viewModel::buildCustomerMonthlyMilkSummary,
                onDismiss = { billMilkCustomer = null },
                onWhatsAppBill = { summary ->
                    WhatsAppHelper.sendWhatsAppReminder(
                        context = context,
                        rawPhone = summary.customer.customerPhone,
                        message = viewModel.buildCustomerMonthlyMilkBillText(summary)
                    )
                },
                onShareBill = { summary ->
                    sharePlainText(
                        context = context,
                        subject = "GharKhata — ${summary.customer.customerName} Milk Bill",
                        body = viewModel.buildCustomerMonthlyMilkBillText(summary)
                    )
                },
                onShareExcel = shareCustomerExcel,
                onSharePdf = shareCustomerPdf,
                onReceivePayment = { c, rem ->
                    billMilkCustomer = null
                    settleMilkTarget = MilkSettleTarget(
                        direction = MilkPaymentDirection.SALE_RECEIVED,
                        partyId = c.id,
                        partyName = c.customerName,
                        remainingPaise = rem
                    )
                },
                onEditEntry = { entry ->
                    billMilkCustomer = null
                    editingDailyMilkTarget = Triple(
                        customer,
                        YmdDate(entry.year, entry.month, entry.day),
                        entry
                    )
                },
                onOpenPastRecord = {
                    billMilkCustomer = null
                    pastRecordMilkCustomer = customer
                }
            )
        }

        pastRecordMilkCustomer?.let { customer ->
            AddPastMilkRecordSheet(
                customer = customer,
                defaultEndDate = uiState.milkSelectedDate,
                onDismiss = { pastRecordMilkCustomer = null },
                onSaveRange = { startDate, endDate, absentDates, qty, ratePaise, note ->
                    viewModel.saveBulkPastMilkSales(
                        customer = customer,
                        startDate = startDate,
                        endDate = endDate,
                        absentDates = absentDates,
                        quantity = qty,
                        ratePaise = ratePaise,
                        note = note
                    )
                    pastRecordMilkCustomer = null
                },
                onSaveSingle = { date, status, qty, ratePaise, note ->
                    viewModel.saveCustomMilkSale(
                        customer = customer,
                        year = date.year,
                        month = date.month,
                        day = date.day,
                        status = status,
                        quantity = qty,
                        ratePaise = ratePaise,
                        note = note,
                        pricingMode = MilkPricingMode.FIXED,
                        fatValue = 0.0,
                        ratePerFatPaise = 0L
                    )
                    viewModel.setMilkSelectedDate(date)
                    pastRecordMilkCustomer = null
                }
            )
        }

        if (showShopUdharSheet) {
            AddEditShopUdharSheet(
                editingEntry = editingShopUdhar,
                prefillShopName = prefillShopName,
                prefillShopPhone = prefillShopPhone,
                prefillType = prefillShopType,
                knownShopNames = uiState.knownShopNames,
                onDismiss = {
                    showShopUdharSheet = false
                    editingShopUdhar = null
                },
                onSave = { existingId, shopName, shopPhone, type, itemName, amountPaise, year, month, day, note, paymentMode ->
                    viewModel.saveShopUdharEntry(
                        existingId = existingId,
                        shopName = shopName,
                        shopPhone = shopPhone,
                        type = type,
                        itemName = itemName,
                        amountPaise = amountPaise,
                        year = year,
                        month = month,
                        day = day,
                        note = note,
                        paymentMode = paymentMode
                    )
                    showShopUdharSheet = false
                    editingShopUdhar = null
                },
                onDelete = { id ->
                    viewModel.deleteShopUdharEntry(id)
                    showShopUdharSheet = false
                    editingShopUdhar = null
                }
            )
        }

        chuktaShopTarget?.let { shop ->
            ShopChuktaDialog(
                summary = shop,
                onDismiss = { chuktaShopTarget = null },
                onConfirmChukta = { paidAmountPaise, paymentMode, note ->
                    viewModel.settleShopUdhar(
                        summary = shop,
                        paidAmountPaise = paidAmountPaise,
                        paymentMode = paymentMode,
                        note = note
                    )
                    chuktaShopTarget = null
                }
            )
        }

        settleCustomerTarget?.let { customer ->
            CustomerUdharSettleDialog(
                summary = customer,
                onDismiss = { settleCustomerTarget = null },
                onConfirm = { amountPaise, note ->
                    viewModel.settleCustomerUdhar(
                        summary = customer,
                        paidAmountPaise = amountPaise,
                        note = note
                    )
                    settleCustomerTarget = null
                }
            )
        }

        if (showMilkPurchasePlanSheet) {
            AddEditMilkPurchasePlanSheet(
                editingPlan = editingMilkPurchasePlan,
                onDismiss = {
                    showMilkPurchasePlanSheet = false
                    editingMilkPurchasePlan = null
                },
                onSave = { existingId, vendorName, itemName, unitLabel, defaultQty, defaultRatePaise, paymentMode, autoAdd, startDate, pricingMode, defaultFat, ratePerFatPaise ->
                    viewModel.saveMilkPurchasePlan(
                        existingId = existingId,
                        vendorName = vendorName,
                        itemName = itemName,
                        unitLabel = unitLabel,
                        defaultQuantity = defaultQty,
                        defaultRatePaise = defaultRatePaise,
                        paymentMode = paymentMode,
                        autoAddToExpense = autoAdd,
                        startDate = startDate,
                        pricingMode = pricingMode,
                        defaultFat = defaultFat,
                        ratePerFatPaise = ratePerFatPaise
                    )
                    showMilkPurchasePlanSheet = false
                    editingMilkPurchasePlan = null
                },
                onDelete = { planId ->
                    viewModel.deleteMilkPurchasePlan(planId)
                    showMilkPurchasePlanSheet = false
                    editingMilkPurchasePlan = null
                }
            )
        }

        editingDailyMilkPurchaseTarget?.let { (plan, date, existingEntry) ->
            EditDailyMilkPurchaseSheet(
                plan = plan,
                date = date,
                existingEntry = existingEntry,
                allEntriesForPlan = uiState.allMilkPurchaseEntries.filter { it.planId == plan.id },
                onDismiss = { editingDailyMilkPurchaseTarget = null },
                onSave = { savedDate, status, qty, ratePaise, paymentMode, note, pricingMode, fatValue, ratePerFatPaise ->
                    viewModel.saveCustomMilkPurchase(
                        plan = plan,
                        year = savedDate.year,
                        month = savedDate.month,
                        day = savedDate.day,
                        status = status,
                        quantity = qty,
                        ratePaise = ratePaise,
                        paymentMode = paymentMode,
                        note = note,
                        pricingMode = pricingMode,
                        fatValue = fatValue,
                        ratePerFatPaise = ratePerFatPaise
                    )
                    viewModel.setMilkPurchaseDate(savedDate)
                    editingDailyMilkPurchaseTarget = null
                }
            )
        }

        billMilkVendorPlan?.let { plan ->
            VendorMonthlyMilkPurchaseBillSheet(
                plan = plan,
                initialYear = uiState.milkPurchaseSelectedDate.year,
                initialMonth = uiState.milkPurchaseSelectedDate.month,
                remainingUdharPaise = viewModel.getVendorRemainingUdharPaise(plan.id),
                totalPaidPaise = viewModel.getVendorTotalPaidPaise(plan.id),
                buildSummary = viewModel::buildVendorMonthlyMilkPurchaseSummary,
                onDismiss = { billMilkVendorPlan = null },
                onShareExcel = shareVendorExcel,
                onSharePdf = shareVendorPdf,
                onShareBill = { summary ->
                    sharePlainText(
                        context = context,
                        subject = "GharKhata — ${summary.plan.vendorName} Doodh Kharid Bill",
                        body = viewModel.buildVendorMonthlyMilkBillText(summary)
                    )
                },
                onPayUdhar = { p, rem ->
                    billMilkVendorPlan = null
                    settleMilkTarget = MilkSettleTarget(
                        direction = MilkPaymentDirection.PURCHASE_PAID,
                        partyId = p.id,
                        partyName = p.vendorName,
                        remainingPaise = rem
                    )
                },
                onEditEntry = { entry ->
                    billMilkVendorPlan = null
                    editingDailyMilkPurchaseTarget = Triple(
                        plan,
                        YmdDate(entry.year, entry.month, entry.day),
                        entry
                    )
                }
            )
        }

        shareMilkDayMode?.let { mode ->
            val isPurchase = mode == MilkSubTab.PURCHASE
            val activeDate = if (isPurchase) uiState.milkPurchaseSelectedDate else uiState.milkSelectedDate
            val dateLabel = IndianFormatUtils.formatFullDate(activeDate.year, activeDate.month, activeDate.day)
            MilkShareFormatSheet(
                title = if (isPurchase) "Daily Doodh Kharid Share" else "Daily Doodh Bech Share",
                subtitle = "$dateLabel — PDF ya Excel (.csv) dono me share kar sakte hain",
                onDismiss = { shareMilkDayMode = null },
                onSharePdf = {
                    if (isPurchase) shareDailyPurchasePdf() else shareDailySalesPdf()
                },
                onShareExcel = {
                    if (isPurchase) shareDailyPurchaseExcel() else shareDailySalesExcel()
                },
                onShareText = {
                    if (isPurchase) {
                        sharePlainText(
                            context = context,
                            subject = "GharKhata — Regular Doodh Kharid ($dateLabel)",
                            body = viewModel.buildDailyMilkPurchaseShareText()
                        )
                    } else {
                        sharePlainText(
                            context = context,
                            subject = "GharKhata — Daily Doodh Sales ($dateLabel)",
                            body = viewModel.buildDailyMilkRegisterShareText()
                        )
                    }
                }
            )
        }

        milkPartyShareTarget?.let { target ->
            when (target) {
                is MilkPartyShareTarget.Customer -> {
                    MilkMonthShareSheet(
                        partyName = target.customer.customerName,
                        unitLabel = target.customer.unitLabel,
                        format = target.format,
                        baseYear = target.baseYear,
                        baseMonth = target.baseMonth,
                        loadMonthStats = { year, month ->
                            val s = viewModel.buildCustomerMonthlyMilkSummary(target.customer, year, month)
                            MilkMonthShareStats(
                                totalEntries = s.entries.size,
                                presentDays = s.presentDays,
                                absentDays = s.absentDays,
                                totalQuantity = s.totalQuantity,
                                totalAmountPaise = s.totalAmountPaise
                            )
                        },
                        onDismiss = { milkPartyShareTarget = null },
                        onConfirmShare = { year, month ->
                            val summary = viewModel.buildCustomerMonthlyMilkSummary(target.customer, year, month)
                            if (target.format == MilkShareFileFormat.PDF) {
                                shareCustomerPdf(summary)
                            } else {
                                shareCustomerExcel(summary)
                            }
                        }
                    )
                }

                is MilkPartyShareTarget.Vendor -> {
                    MilkMonthShareSheet(
                        partyName = target.plan.vendorName,
                        unitLabel = target.plan.unitLabel,
                        format = target.format,
                        baseYear = target.baseYear,
                        baseMonth = target.baseMonth,
                        loadMonthStats = { year, month ->
                            val s = viewModel.buildVendorMonthlyMilkPurchaseSummary(target.plan, year, month)
                            MilkMonthShareStats(
                                totalEntries = s.entries.size,
                                presentDays = s.presentDays,
                                absentDays = s.absentDays,
                                totalQuantity = s.totalQuantity,
                                totalAmountPaise = s.totalAmountPaise
                            )
                        },
                        onDismiss = { milkPartyShareTarget = null },
                        onConfirmShare = { year, month ->
                            val summary = viewModel.buildVendorMonthlyMilkPurchaseSummary(target.plan, year, month)
                            if (target.format == MilkShareFileFormat.PDF) {
                                shareVendorPdf(summary)
                            } else {
                                shareVendorExcel(summary)
                            }
                        }
                    )
                }
            }
        }

        settleMilkTarget?.let { target ->
            MilkSettleDialog(
                direction = target.direction,
                partyName = target.partyName,
                remainingPaise = target.remainingPaise,
                onDismiss = { settleMilkTarget = null },
                onConfirm = { amountPaise, paymentMode, note ->
                    if (target.direction == MilkPaymentDirection.SALE_RECEIVED) {
                        viewModel.settleMilkSaleUdhar(
                            customerId = target.partyId,
                            customerName = target.partyName,
                            receivedAmountPaise = amountPaise,
                            paymentMode = paymentMode,
                            note = note
                        )
                    } else {
                        viewModel.settleMilkPurchaseUdhar(
                            planId = target.partyId,
                            vendorName = target.partyName,
                            paidAmountPaise = amountPaise,
                            paymentMode = paymentMode,
                            note = note
                        )
                    }
                    settleMilkTarget = null
                }
            )
        }
    }
}

private fun sharePlainText(context: Context, subject: String, body: String) {
    val sendIntent = Intent(Intent.ACTION_SEND).apply {
        type = "text/plain"
        putExtra(Intent.EXTRA_SUBJECT, subject)
        putExtra(Intent.EXTRA_TEXT, body)
    }
    val chooser = Intent.createChooser(sendIntent, subject)
    context.startActivity(chooser)
}

@Composable
private fun TabIconWithBadge(
    dest: NavDestination,
    selected: Boolean,
    alertCount: Int
) {
    val iconVector = if (selected) dest.selectedIcon else dest.unselectedIcon
    if (alertCount > 0) {
        BadgedBox(
            badge = {
                Badge(
                    containerColor = MaterialTheme.colorScheme.error,
                    contentColor = MaterialTheme.colorScheme.onError
                ) {
                    Text(alertCount.toString())
                }
            }
        ) {
            Icon(
                imageVector = iconVector,
                contentDescription = stringResource(dest.labelRes)
            )
        }
    } else {
        Icon(
            imageVector = iconVector,
            contentDescription = stringResource(dest.labelRes)
        )
    }
}
