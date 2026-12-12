package com.example.ui

import android.net.Uri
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
import androidx.compose.material.icons.outlined.Home
import androidx.compose.material.icons.outlined.PieChartOutline
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CloudDownload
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
import com.example.model.FamilyTransaction
import com.example.ui.components.AddEditTransactionSheet
import com.example.ui.screens.BudgetsScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.DataSettingsScreen
import com.example.ui.screens.InsightsScreen
import com.example.ui.theme.GharKhataTheme
import com.example.util.IndianFormatUtils
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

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
    viewModel: FinanceViewModel = viewModel()
) {
    val uiState by viewModel.uiState.collectAsStateWithLifecycle()
    val context = LocalContext.current
    val scope = rememberCoroutineScope()
    val snackbarHostState = remember { SnackbarHostState() }

    var showEntrySheet by remember { mutableStateOf(false) }
    var editingTransaction by remember { mutableStateOf<FamilyTransaction?>(null) }

    LaunchedEffect(Unit) {
        viewModel.events.collect { message ->
            snackbarHostState.showSnackbar(message)
        }
    }

    BackHandler(enabled = uiState.selectedTab != AppTab.HOME) {
        viewModel.selectTab(AppTab.HOME)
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
                            onPeriodModeChange = viewModel::setPeriodMode,
                            onStepPeriod = viewModel::stepPeriod,
                            onSelectMonthYear = viewModel::selectMonthYear,
                            onJumpToToday = viewModel::jumpToCurrentPeriod,
                            onTypeFilterChange = viewModel::setTypeFilter,
                            onSearchQueryChange = viewModel::setSearchQuery,
                            onAddClick = {
                                editingTransaction = null
                                showEntrySheet = true
                            },
                            onTransactionClick = { tx ->
                                editingTransaction = tx
                                showEntrySheet = true
                            },
                            onOpenBudgets = { viewModel.selectTab(AppTab.BUDGETS) },
                            modifier = constrainedModifier
                        )

                        AppTab.INSIGHTS -> InsightsScreen(
                            uiState = uiState,
                            onPeriodModeChange = viewModel::setPeriodMode,
                            onStepPeriod = viewModel::stepPeriod,
                            onSelectMonthYear = viewModel::selectMonthYear,
                            onJumpToToday = viewModel::jumpToCurrentPeriod,
                            modifier = constrainedModifier
                        )

                        AppTab.BUDGETS -> BudgetsScreen(
                            uiState = uiState,
                            onStepMonth = { delta ->
                                // Ensure monthly step even if user was in Yearly mode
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
                                    onClick = {
                                        editingTransaction = null
                                        showEntrySheet = true
                                    },
                                    containerColor = MaterialTheme.colorScheme.primary,
                                    contentColor = MaterialTheme.colorScheme.onPrimary,
                                    shape = RoundedCornerShape(16.dp),
                                    modifier = Modifier.testTag("add_entry_fab")
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = stringResource(R.string.action_add_entry)
                                    )
                                }
                                Spacer(modifier = Modifier.height(12.dp))
                            },
                            modifier = Modifier.fillMaxHeight()
                        ) {
                            appDestinations.forEach { dest ->
                                val selected = uiState.selectedTab == dest.tab
                                NavigationRailItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        TabIconWithBadge(
                                            dest = dest,
                                            selected = selected,
                                            alertCount = if (dest.tab == AppTab.BUDGETS) totalBudgetAlerts else 0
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
                                onClick = {
                                    editingTransaction = null
                                    showEntrySheet = true
                                },
                                icon = {
                                    Icon(
                                        imageVector = Icons.Rounded.Add,
                                        contentDescription = null
                                    )
                                },
                                text = {
                                    Text(
                                        text = stringResource(R.string.action_add_entry),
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
                                NavigationBarItem(
                                    selected = selected,
                                    onClick = { viewModel.selectTab(dest.tab) },
                                    icon = {
                                        TabIconWithBadge(
                                            dest = dest,
                                            selected = selected,
                                            alertCount = if (dest.tab == AppTab.BUDGETS) totalBudgetAlerts else 0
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
                onDismiss = {
                    showEntrySheet = false
                    editingTransaction = null
                },
                onSave = { existingId, type, amountPaise, category, paymentMode, year, month, day, note ->
                    viewModel.saveTransaction(
                        existingId = existingId,
                        type = type,
                        amountPaise = amountPaise,
                        category = category,
                        paymentMode = paymentMode,
                        year = year,
                        month = month,
                        day = day,
                        note = note
                    )
                    showEntrySheet = false
                    editingTransaction = null
                },
                onDelete = { id ->
                    viewModel.deleteTransaction(id)
                    showEntrySheet = false
                    editingTransaction = null
                }
            )
        }
    }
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
