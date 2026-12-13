package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.CategorySpendingSummary
import com.example.model.DateFilterRange
import com.example.model.HouseholdCategory
import com.example.model.MonthlyComparisonPoint
import com.example.model.PeriodMode
import com.example.ui.FinanceUiState
import com.example.ui.PaymentModeSummary
import com.example.ui.components.DateWiseFilterBar
import com.example.ui.components.PeriodControlHeader
import com.example.ui.theme.LocalFinancialColors
import com.example.util.IndianFormatUtils
import kotlin.math.max
import kotlin.math.roundToInt

@Composable
fun InsightsScreen(
    uiState: FinanceUiState,
    onPeriodModeChange: (PeriodMode) -> Unit,
    onStepPeriod: (Int) -> Unit,
    onSelectMonthYear: (Int, Int) -> Unit,
    onJumpToToday: () -> Unit,
    onDateFilterChange: (DateFilterRange?) -> Unit,
    onShareKharcha: () -> Unit,
    modifier: Modifier = Modifier
) {
    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = 104.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "insights_header") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                PeriodControlHeader(
                    title = "Visual Insights",
                    subtitle = "Kamai vs Kharcha & category breakdown",
                    periodMode = uiState.periodMode,
                    selectedYear = uiState.selectedYear,
                    selectedMonth = uiState.selectedMonth,
                    onPeriodModeChange = onPeriodModeChange,
                    onStepPeriod = onStepPeriod,
                    onSelectMonthYear = onSelectMonthYear,
                    onJumpToToday = onJumpToToday
                )
                DateWiseFilterBar(
                    activeFilter = uiState.transactionDateFilter,
                    allDatesLabel = if (uiState.periodMode == PeriodMode.MONTHLY) "Poora Mahina" else "Poora Saal",
                    testTagPrefix = "insights",
                    onFilterChange = onDateFilterChange
                )
                FilledTonalButton(
                    onClick = onShareKharcha,
                    shape = RoundedCornerShape(14.dp),
                    colors = ButtonDefaults.filledTonalButtonColors(
                        containerColor = MaterialTheme.colorScheme.primaryContainer,
                        contentColor = MaterialTheme.colorScheme.onPrimaryContainer
                    ),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("insights_share_kharcha_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Share,
                        contentDescription = null,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("Share Kharcha Report")
                }
            }
        }

        item(key = "income_vs_expense_chart") {
            IncomeVsExpenseComparisonCard(
                periodMode = uiState.periodMode,
                selectedYear = uiState.selectedYear,
                selectedMonth = uiState.selectedMonth,
                points = uiState.comparisonPoints
            )
        }

        item(key = "expense_donut_breakdown") {
            CategoryBreakdownCard(
                title = "Expense Breakdown (Kharcha)",
                emptyHint = "Add expenses in this period to see category-wise spending chart.",
                totalPaise = uiState.totalExpensePaise,
                breakdown = uiState.expenseBreakdown
            )
        }

        if (uiState.incomeBreakdown.isNotEmpty()) {
            item(key = "income_breakdown") {
                CategoryBreakdownCard(
                    title = "Income Sources (Kamai)",
                    emptyHint = "",
                    totalPaise = uiState.totalIncomePaise,
                    breakdown = uiState.incomeBreakdown
                )
            }
        }

        if (uiState.paymentModeBreakdown.isNotEmpty()) {
            item(key = "payment_mode_split") {
                PaymentModeSplitCard(modes = uiState.paymentModeBreakdown)
            }
        }
    }
}

@Composable
private fun IncomeVsExpenseComparisonCard(
    periodMode: PeriodMode,
    selectedYear: Int,
    selectedMonth: Int,
    points: List<MonthlyComparisonPoint>
) {
    val financialColors = LocalFinancialColors.current
    val defaultIndex = remember(points, periodMode, selectedYear, selectedMonth) {
        val exact = points.indexOfFirst { it.year == selectedYear && it.month == selectedMonth }
        if (exact >= 0) exact else (points.lastIndex).coerceAtLeast(0)
    }
    var selectedIdx by remember(points, defaultIndex) { mutableIntStateOf(defaultIndex) }
    val safeIdx = selectedIdx.coerceIn(0, (points.size - 1).coerceAtLeast(0))
    val activePoint = points.getOrNull(safeIdx)
    val maxVal = remember(points) {
        points.maxOfOrNull { max(it.incomePaise, it.expensePaise) }?.coerceAtLeast(100L) ?: 100L
    }
    val hasAnyData = remember(points) {
        points.any { it.incomePaise > 0L || it.expensePaise > 0L }
    }

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, financialColors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("income_vs_expense_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Kamai vs Kharcha",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (periodMode == PeriodMode.YEARLY) {
                            "Month-by-month comparison ($selectedYear)"
                        } else {
                            "6-month household trend"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LegendDot(color = financialColors.income, label = "Kamai")
                    LegendDot(color = financialColors.expense, label = "Kharcha")
                }
            }

            if (activePoint != null) {
                Spacer(modifier = Modifier.height(14.dp))
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = IndianFormatUtils.formatShortMonthYear(activePoint.year, activePoint.month),
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            val diff = activePoint.incomePaise - activePoint.expensePaise
                            Text(
                                text = "Bachat: ${IndianFormatUtils.formatInr(diff)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (diff >= 0L) financialColors.income else financialColors.expense
                            )
                        }
                        Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Kamai",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = IndianFormatUtils.formatInr(activePoint.incomePaise),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = financialColors.income,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = "Kharcha",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = IndianFormatUtils.formatInr(activePoint.expensePaise),
                                    style = MaterialTheme.typography.titleSmall,
                                    color = financialColors.expense,
                                    fontWeight = FontWeight.Bold
                                )
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            if (!hasAnyData) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(132.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = "No entries recorded in this range yet.\nAdd Kamai & Kharcha to compare months.",
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                // Reference top scale label
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "Peak: ${IndianFormatUtils.formatInrCompact(maxVal)}",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "Tap any month to inspect",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Spacer(modifier = Modifier.height(8.dp))

                // Interactive grouped bar columns
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(156.dp),
                    horizontalArrangement = Arrangement.spacedBy(if (points.size > 6) 3.dp else 8.dp),
                    verticalAlignment = Alignment.Bottom
                ) {
                    val gridLineColor = MaterialTheme.colorScheme.outlineVariant
                    val incomeColor = financialColors.income
                    val expenseColor = financialColors.expense

                    points.forEachIndexed { idx, point ->
                        val isSelected = idx == safeIdx
                        Column(
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(10.dp))
                                .background(
                                    if (isSelected) {
                                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                                    } else {
                                        Color.Transparent
                                    }
                                )
                                .clickable { selectedIdx = idx }
                                .padding(vertical = 6.dp, horizontal = 2.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Canvas(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .weight(1f)
                            ) {
                                val chartHeight = size.height
                                val baseY = chartHeight
                                // Baseline
                                drawLine(
                                    color = gridLineColor,
                                    start = Offset(0f, baseY),
                                    end = Offset(size.width, baseY),
                                    strokeWidth = 1.dp.toPx()
                                )

                                val gap = (size.width * 0.12f).coerceAtLeast(2.dp.toPx())
                                val barWidth = ((size.width - gap * 3f) / 2f).coerceAtLeast(3.dp.toPx())

                                val incRatio = (point.incomePaise.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)
                                val expRatio = (point.expensePaise.toFloat() / maxVal.toFloat()).coerceIn(0f, 1f)

                                val incHeight = if (point.incomePaise > 0L) (chartHeight * incRatio).coerceAtLeast(4.dp.toPx()) else 0f
                                val expHeight = if (point.expensePaise > 0L) (chartHeight * expRatio).coerceAtLeast(4.dp.toPx()) else 0f

                                val radius = CornerRadius(4.dp.toPx(), 4.dp.toPx())

                                if (incHeight > 0f) {
                                    drawRoundRect(
                                        color = if (isSelected) incomeColor else incomeColor.copy(alpha = 0.72f),
                                        topLeft = Offset(gap, baseY - incHeight),
                                        size = Size(barWidth, incHeight),
                                        cornerRadius = radius
                                    )
                                }
                                if (expHeight > 0f) {
                                    drawRoundRect(
                                        color = if (isSelected) expenseColor else expenseColor.copy(alpha = 0.72f),
                                        topLeft = Offset(gap * 2f + barWidth, baseY - expHeight),
                                        size = Size(barWidth, expHeight),
                                        cornerRadius = radius
                                    )
                                }
                            }

                            Spacer(modifier = Modifier.height(6.dp))
                            Text(
                                text = if (points.size > 6) point.label.take(1) else point.label,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Normal,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun CategoryBreakdownCard(
    title: String,
    emptyHint: String,
    totalPaise: Long,
    breakdown: List<CategorySpendingSummary>
) {
    val financialColors = LocalFinancialColors.current
    var highlightedCategory by remember(breakdown) {
        mutableStateOf<HouseholdCategory?>(breakdown.firstOrNull()?.category)
    }
    val activeSummary = breakdown.firstOrNull { it.category == highlightedCategory } ?: breakdown.firstOrNull()

    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, financialColors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("category_breakdown_card")
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )

            if (breakdown.isEmpty()) {
                Spacer(modifier = Modifier.height(20.dp))
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 12.dp),
                    horizontalAlignment = Alignment.CenterHorizontally
                ) {
                    Icon(
                        imageVector = Icons.Rounded.PieChart,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.onSurfaceVariant.copy(alpha = 0.45f),
                        modifier = Modifier.size(40.dp)
                    )
                    Spacer(modifier = Modifier.height(8.dp))
                    Text(
                        text = emptyHint,
                        style = MaterialTheme.typography.bodyMedium,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        textAlign = TextAlign.Center
                    )
                }
            } else {
                Spacer(modifier = Modifier.height(16.dp))

                // Donut Chart + Center Total / Active Slice
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(196.dp),
                    contentAlignment = Alignment.Center
                ) {
                    val trackBg = MaterialTheme.colorScheme.surfaceVariant
                    Canvas(modifier = Modifier.size(182.dp)) {
                        val strokeWidth = 26.dp.toPx()
                        val selectedStrokeWidth = 31.dp.toPx()
                        val diameter = size.minDimension - selectedStrokeWidth
                        val topLeft = Offset(
                            (size.width - diameter) / 2f,
                            (size.height - diameter) / 2f
                        )
                        val arcSize = Size(diameter, diameter)

                        drawArc(
                            color = trackBg,
                            startAngle = 0f,
                            sweepAngle = 360f,
                            useCenter = false,
                            topLeft = topLeft,
                            size = arcSize,
                            style = Stroke(width = strokeWidth)
                        )

                        var startAngle = -90f
                        val gapAngle = if (breakdown.size > 1) 2.2f else 0f
                        breakdown.forEach { item ->
                            val sweep = ((item.sharePercent / 100f) * 360f - gapAngle).coerceAtLeast(2f)
                            val isActive = item.category == activeSummary?.category
                            drawArc(
                                color = item.category.accentColor,
                                startAngle = startAngle,
                                sweepAngle = sweep,
                                useCenter = false,
                                topLeft = topLeft,
                                size = arcSize,
                                style = Stroke(
                                    width = if (isActive) selectedStrokeWidth else strokeWidth,
                                    cap = StrokeCap.Butt
                                )
                            )
                            startAngle += sweep + gapAngle
                        }
                    }

                    Column(
                        horizontalAlignment = Alignment.CenterHorizontally,
                        modifier = Modifier.padding(horizontal = 24.dp)
                    ) {
                        Text(
                            text = activeSummary?.category?.shortName ?: "Total",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Text(
                            text = IndianFormatUtils.formatInr(activeSummary?.totalPaise ?: totalPaise),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        if (activeSummary != null) {
                            Text(
                                text = "${activeSummary.sharePercent.roundToInt()}% of ${IndianFormatUtils.formatInrCompact(totalPaise)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = activeSummary.category.accentColor,
                                fontWeight = FontWeight.SemiBold
                            )
                        }
                    }
                }

                Spacer(modifier = Modifier.height(14.dp))

                // Ranked Category List
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    breakdown.forEach { item ->
                        val isSelected = item.category == activeSummary?.category
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(
                                    if (isSelected) {
                                        item.category.accentColor.copy(alpha = 0.09f)
                                    } else {
                                        Color.Transparent
                                    }
                                )
                                .clickable { highlightedCategory = item.category }
                                .padding(horizontal = 10.dp, vertical = 8.dp)
                        ) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(item.category.accentColor.copy(alpha = 0.16f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = item.category.icon,
                                        contentDescription = null,
                                        tint = item.category.accentColor,
                                        modifier = Modifier.size(18.dp)
                                    )
                                }
                                Spacer(modifier = Modifier.width(10.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = item.category.displayName,
                                        style = MaterialTheme.typography.titleSmall,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = "${item.transactionCount} ${if (item.transactionCount == 1) "entry" else "entries"} · ${item.sharePercent.roundToInt()}%",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = IndianFormatUtils.formatInr(item.totalPaise),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                            Spacer(modifier = Modifier.height(6.dp))
                            Box(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .height(6.dp)
                                    .clip(RoundedCornerShape(100.dp))
                                    .background(MaterialTheme.colorScheme.surfaceVariant)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .fillMaxWidth((item.sharePercent / 100f).coerceIn(0.02f, 1f))
                                        .height(6.dp)
                                        .clip(RoundedCornerShape(100.dp))
                                        .background(item.category.accentColor)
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
private fun PaymentModeSplitCard(
    modes: List<PaymentModeSummary>
) {
    val financialColors = LocalFinancialColors.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, financialColors.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(18.dp)) {
            Text(
                text = "Spending by Payment Mode",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(12.dp))
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                modes.forEach { item ->
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .size(34.dp)
                                .clip(RoundedCornerShape(10.dp))
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = item.mode.icon,
                                contentDescription = item.mode.label,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(18.dp)
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = item.mode.label,
                                style = MaterialTheme.typography.titleSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${item.count} ${if (item.count == 1) "payment" else "payments"} · ${item.sharePercent.roundToInt()}%",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = IndianFormatUtils.formatInr(item.totalPaise),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendDot(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Box(
            modifier = Modifier
                .size(9.dp)
                .clip(CircleShape)
                .background(color)
        )
        Spacer(modifier = Modifier.width(5.dp))
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}
