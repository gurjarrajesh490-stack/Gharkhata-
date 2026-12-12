package com.example.ui.screens

import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.ErrorOutline
import androidx.compose.material.icons.rounded.TaskAlt
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.BudgetAlertLevel
import com.example.model.CategoryBudgetStatus
import com.example.model.HouseholdCategory
import com.example.model.PeriodMode
import com.example.ui.FinanceUiState
import com.example.ui.components.PeriodControlHeader
import com.example.ui.theme.LocalFinancialColors
import com.example.util.IndianFormatUtils
import kotlin.math.roundToInt

@Composable
fun BudgetsScreen(
    uiState: FinanceUiState,
    onStepMonth: (Int) -> Unit,
    onSelectMonthYear: (Int, Int) -> Unit,
    onJumpToToday: () -> Unit,
    onSaveBudget: (HouseholdCategory, Long) -> Unit,
    onRemoveBudget: (HouseholdCategory) -> Unit,
    modifier: Modifier = Modifier
) {
    var editingStatus by remember { mutableStateOf<CategoryBudgetStatus?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = 104.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "budgets_header") {
            PeriodControlHeader(
                title = "Monthly Budgets",
                subtitle = "Category limits with 80% & 100% alerts",
                periodMode = PeriodMode.MONTHLY,
                selectedYear = uiState.selectedYear,
                selectedMonth = uiState.selectedMonth,
                onPeriodModeChange = {},
                onStepPeriod = onStepMonth,
                onSelectMonthYear = onSelectMonthYear,
                onJumpToToday = onJumpToToday,
                showPeriodModeToggle = false
            )
        }

        item(key = "budget_overview") {
            MonthlyBudgetOverviewCard(
                monthLabel = IndianFormatUtils.formatMonthYear(uiState.selectedYear, uiState.selectedMonth),
                totalLimitPaise = uiState.totalBudgetLimitPaise,
                totalSpentPaise = uiState.totalBudgetedSpentPaise,
                configuredCount = uiState.totalConfiguredBudgets,
                warningCount = uiState.budgetWarningCount,
                exceededCount = uiState.budgetExceededCount
            )
        }

        items(items = uiState.budgetStatuses, key = { it.category.id }) { status ->
            CategoryBudgetCard(
                status = status,
                onClick = { editingStatus = status }
            )
        }
    }

    editingStatus?.let { status ->
        EditBudgetLimitDialog(
            status = status,
            onDismiss = { editingStatus = null },
            onSave = { paise ->
                onSaveBudget(status.category, paise)
                editingStatus = null
            },
            onRemove = {
                onRemoveBudget(status.category)
                editingStatus = null
            }
        )
    }
}

@Composable
private fun MonthlyBudgetOverviewCard(
    monthLabel: String,
    totalLimitPaise: Long,
    totalSpentPaise: Long,
    configuredCount: Int,
    warningCount: Int,
    exceededCount: Int
) {
    val financialColors = LocalFinancialColors.current
    val overallRatio = if (totalLimitPaise > 0L) {
        (totalSpentPaise.toFloat() / totalLimitPaise.toFloat())
    } else {
        0f
    }
    val animatedProgress by animateFloatAsState(
        targetValue = overallRatio.coerceIn(0f, 1f),
        animationSpec = spring(),
        label = "overall_budget_progress"
    )
    val barColor = when {
        totalLimitPaise <= 0L -> MaterialTheme.colorScheme.primary
        overallRatio >= 1.0f -> financialColors.danger
        overallRatio >= 0.8f -> financialColors.warning
        else -> financialColors.income
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, financialColors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("budget_overview_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "$monthLabel Budget",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (configuredCount == 0) {
                            "Tap any category below to set a monthly limit"
                        } else {
                            "$configuredCount ${if (configuredCount == 1) "category" else "categories"} tracked"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (totalLimitPaise > 0L) {
                    val pct = (overallRatio * 100f).roundToInt()
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = barColor.copy(alpha = 0.14f)
                    ) {
                        Text(
                            text = "$pct% used",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = barColor,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                        )
                    }
                }
            }

            if (totalLimitPaise > 0L) {
                Spacer(modifier = Modifier.height(14.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Column {
                        Text(
                            text = "Spent (Budgeted)",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = IndianFormatUtils.formatInr(totalSpentPaise),
                            style = MaterialTheme.typography.titleLarge,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        val remaining = totalLimitPaise - totalSpentPaise
                        Text(
                            text = if (remaining >= 0L) "Remaining" else "Exceeded By",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = IndianFormatUtils.formatInr(kotlin.math.abs(remaining)),
                            style = MaterialTheme.typography.titleLarge,
                            color = if (remaining >= 0L) financialColors.income else financialColors.danger
                        )
                    }
                }

                Spacer(modifier = Modifier.height(10.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(10.dp)
                        .clip(RoundedCornerShape(100.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .height(10.dp)
                            .clip(RoundedCornerShape(100.dp))
                            .background(barColor)
                    )
                }

                Spacer(modifier = Modifier.height(10.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Total Monthly Limit: ${IndianFormatUtils.formatInr(totalLimitPaise)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    if (exceededCount > 0 || warningCount > 0) {
                        Text(
                            text = buildString {
                                if (exceededCount > 0) append("$exceededCount over")
                                if (warningCount > 0) {
                                    if (isNotEmpty()) append(" · ")
                                    append("$warningCount alert")
                                }
                            },
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (exceededCount > 0) financialColors.danger else financialColors.warning
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryBudgetCard(
    status: CategoryBudgetStatus,
    onClick: () -> Unit
) {
    val financialColors = LocalFinancialColors.current
    val hasLimit = status.limitPaise != null && status.limitPaise > 0L

    val statusColor = when (status.alertLevel) {
        BudgetAlertLevel.EXCEEDED_100 -> financialColors.danger
        BudgetAlertLevel.WARNING_80 -> financialColors.warning
        BudgetAlertLevel.SAFE -> financialColors.income
        BudgetAlertLevel.NO_BUDGET -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    val animatedProgress by animateFloatAsState(
        targetValue = if (hasLimit) status.progressRatio.coerceIn(0f, 1f) else 0f,
        animationSpec = spring(),
        label = "category_budget_bar"
    )

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(
            width = if (status.alertLevel == BudgetAlertLevel.EXCEEDED_100 || status.alertLevel == BudgetAlertLevel.WARNING_80) 1.5.dp else 1.dp,
            color = if (status.alertLevel == BudgetAlertLevel.EXCEEDED_100 || status.alertLevel == BudgetAlertLevel.WARNING_80) {
                statusColor.copy(alpha = 0.45f)
            } else {
                financialColors.cardBorder
            }
        ),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onClick)
            .testTag("budget_category_${status.category.id.lowercase()}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(status.category.accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = status.category.icon,
                        contentDescription = status.category.displayName,
                        tint = status.category.accentColor,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = status.category.displayName,
                        style = MaterialTheme.typography.titleSmall,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = if (hasLimit) {
                            "${IndianFormatUtils.formatInr(status.spentPaise)} of ${IndianFormatUtils.formatInr(status.limitPaise!!)}"
                        } else {
                            "Spent this month: ${IndianFormatUtils.formatInr(status.spentPaise)}"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = if (hasLimit) MaterialTheme.colorScheme.surfaceVariant else MaterialTheme.colorScheme.primaryContainer
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = if (hasLimit) Icons.Rounded.Edit else Icons.Rounded.Tune,
                            contentDescription = null,
                            tint = if (hasLimit) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (hasLimit) "Edit" else "Set Limit",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (hasLimit) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                }
            }

            if (hasLimit) {
                val limit = status.limitPaise!!
                val pct = (status.progressRatio * 100f).roundToInt()

                Spacer(modifier = Modifier.height(12.dp))
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(8.dp)
                        .clip(RoundedCornerShape(100.dp))
                        .background(MaterialTheme.colorScheme.surfaceVariant)
                ) {
                    Box(
                        modifier = Modifier
                            .fillMaxWidth(animatedProgress)
                            .height(8.dp)
                            .clip(RoundedCornerShape(100.dp))
                            .background(statusColor)
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        val icon = when (status.alertLevel) {
                            BudgetAlertLevel.EXCEEDED_100 -> Icons.Rounded.ErrorOutline
                            BudgetAlertLevel.WARNING_80 -> Icons.Rounded.WarningAmber
                            else -> Icons.Rounded.TaskAlt
                        }
                        val statusLabel = when (status.alertLevel) {
                            BudgetAlertLevel.EXCEEDED_100 ->
                                "Over budget by ${IndianFormatUtils.formatInr(status.spentPaise - limit)}"
                            BudgetAlertLevel.WARNING_80 ->
                                "80%+ Alert · ${IndianFormatUtils.formatInr(limit - status.spentPaise)} left"
                            else ->
                                "${IndianFormatUtils.formatInr(limit - status.spentPaise)} remaining"
                        }
                        Icon(
                            imageVector = icon,
                            contentDescription = null,
                            tint = statusColor,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = statusLabel,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = statusColor
                        )
                    }

                    Text(
                        text = "$pct%",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = statusColor
                    )
                }
            }
        }
    }
}

@Composable
private fun EditBudgetLimitDialog(
    status: CategoryBudgetStatus,
    onDismiss: () -> Unit,
    onSave: (Long) -> Unit,
    onRemove: () -> Unit
) {
    val financialColors = LocalFinancialColors.current
    var inputText by remember(status) {
        mutableStateOf(
            status.limitPaise?.let { IndianFormatUtils.paiseToEditableString(it) } ?: ""
        )
    }
    var errorText by remember { mutableStateOf<String?>(null) }
    val parsedPaise = remember(inputText) { IndianFormatUtils.parseRupeeInputToPaise(inputText) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Column {
                Text(
                    text = status.category.shortName,
                    style = MaterialTheme.typography.titleLarge
                )
                Text(
                    text = "Set monthly budget limit (INR ₹)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                OutlinedTextField(
                    value = inputText,
                    onValueChange = { raw ->
                        inputText = raw.filter { it.isDigit() || it == '.' }.take(10)
                        errorText = null
                    },
                    label = { Text("Monthly Limit (₹)") },
                    prefix = { Text("₹ ") },
                    singleLine = true,
                    isError = errorText != null,
                    supportingText = {
                        if (errorText != null) {
                            Text(errorText!!, color = MaterialTheme.colorScheme.error)
                        } else if (parsedPaise != null) {
                            Text(
                                text = "Warning at 80%: ${IndianFormatUtils.formatInr((parsedPaise * 0.8).toLong())}",
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                    },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("budget_limit_input")
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    listOf(2000L, 5000L, 10000L, 20000L).forEach { preset ->
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .clickable {
                                    inputText = preset.toString()
                                    errorText = null
                                }
                        ) {
                            Text(
                                text = "₹${preset / 1000}K",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurface,
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center,
                                modifier = Modifier.padding(vertical = 8.dp)
                            )
                        }
                    }
                }

                if (status.limitPaise != null) {
                    TextButton(
                        onClick = onRemove,
                        modifier = Modifier.align(Alignment.Start)
                    ) {
                        Text(
                            text = "Remove Budget Limit",
                            color = financialColors.danger
                        )
                    }
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val paise = IndianFormatUtils.parseRupeeInputToPaise(inputText)
                    if (paise == null || paise <= 0L) {
                        errorText = "Enter a valid budget amount in ₹"
                    } else {
                        onSave(paise)
                    }
                },
                modifier = Modifier.testTag("save_budget_button")
            ) {
                Text("Save Limit")
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
