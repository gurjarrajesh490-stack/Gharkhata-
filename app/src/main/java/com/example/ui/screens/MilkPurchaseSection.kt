package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.AutoAwesome
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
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
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DailyMilkPurchaseRow
import com.example.model.MilkPricingMode
import com.example.model.MilkPurchasePlan
import com.example.model.MilkSaleStatus
import com.example.ui.FinanceUiState
import com.example.ui.theme.LocalFinancialColors
import com.example.util.IndianFormatUtils
import com.example.util.YmdDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MilkPurchaseView(
    uiState: FinanceUiState,
    onStepDate: (Int) -> Unit,
    onSelectDate: (YmdDate) -> Unit,
    onJumpToToday: () -> Unit,
    onAddPlanClick: () -> Unit,
    onEditPlanClick: (MilkPurchasePlan) -> Unit,
    onMarkSame: (MilkPurchasePlan) -> Unit,
    onMarkAbsent: (MilkPurchasePlan) -> Unit,
    onEditDailyPurchase: (DailyMilkPurchaseRow) -> Unit,
    onOpenVendorBill: (MilkPurchasePlan) -> Unit,
    onShareVendorExcel: (MilkPurchasePlan) -> Unit,
    onShareVendorPdf: (MilkPurchasePlan) -> Unit,
    onSettleVendorMilkUdhar: (MilkPurchasePlan, Long) -> Unit,
    onShareDailyPurchase: () -> Unit,
    modifier: Modifier = Modifier
) {
    var showDatePicker by remember { mutableStateOf(false) }

    val selectedDate = uiState.milkPurchaseSelectedDate
    val today = IndianFormatUtils.todayYmd()
    val isToday = selectedDate == today

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            MilkPurchaseDateBar(
                selectedDate = selectedDate,
                isToday = isToday,
                onPrevDay = { onStepDate(-1) },
                onNextDay = { onStepDate(1) },
                onOpenCalendar = { showDatePicker = true },
                onJumpToday = onJumpToToday
            )
        }

        LazyColumn(
            modifier = Modifier
                .fillMaxWidth()
                .weight(1f),
            contentPadding = PaddingValues(
                start = 16.dp,
                end = 16.dp,
                top = 6.dp,
                bottom = 104.dp
            ),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {

        item(key = "purchase_hero_card") {
            MilkPurchaseHeroCard(
                selectedDate = selectedDate,
                dayTotalQty = uiState.milkPurchaseDayTotalQty,
                dayTotalAmountPaise = uiState.milkPurchaseDayTotalAmountPaise,
                boughtCount = uiState.milkPurchaseDayBoughtCount,
                absentCount = uiState.milkPurchaseDayAbsentCount,
                monthTotalQty = uiState.milkPurchaseMonthTotalQty,
                monthTotalAmountPaise = uiState.milkPurchaseMonthTotalAmountPaise,
                onShareClick = onShareDailyPurchase
            )
        }

        if (uiState.dailyMilkPurchaseRows.isEmpty()) {
            item(key = "purchase_empty_state") {
                EmptyMilkPurchaseCard(onAddPlanClick = onAddPlanClick)
            }
        } else {
            item(key = "purchase_auto_info_banner") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = LocalFinancialColors.current.incomeContainer.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, LocalFinancialColors.current.income.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sync,
                            contentDescription = null,
                            tint = LocalFinancialColors.current.income,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Roj ka doodh auto Udhar (Dena Hai) me judta hai — Hisab Kharcha me mahine par Chukta karne ke baad jayega.",
                            style = MaterialTheme.typography.bodySmall,
                            color = LocalFinancialColors.current.onIncomeContainer
                        )
                    }
                }
            }

            items(
                items = uiState.dailyMilkPurchaseRows,
                key = { "purchase_plan_${it.plan.id}" }
            ) { row ->
                MilkPurchasePlanCard(
                    row = row,
                    selectedDate = selectedDate,
                    onEditPlan = { onEditPlanClick(row.plan) },
                    onMarkSame = { onMarkSame(row.plan) },
                    onMarkAbsent = { onMarkAbsent(row.plan) },
                    onEditDay = { onEditDailyPurchase(row) },
                    onOpenVendorBill = { onOpenVendorBill(row.plan) },
                    onShareVendorExcel = { onShareVendorExcel(row.plan) },
                    onShareVendorPdf = { onShareVendorPdf(row.plan) },
                    onChukta = { onSettleVendorMilkUdhar(row.plan, row.udharRemainingPaise) }
                )
            }
        }
        }
    }

    if (showDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = IndianFormatUtils.ymdToUtcMillis(
                selectedDate.year,
                selectedDate.month,
                selectedDate.day
            )
        )
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            onSelectDate(IndianFormatUtils.utcMillisToYmd(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("Select")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }
}

@Composable
private fun MilkPurchaseDateBar(
    selectedDate: YmdDate,
    isToday: Boolean,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onOpenCalendar: () -> Unit,
    onJumpToday: () -> Unit
) {
    val financialColors = LocalFinancialColors.current
    val dateLabel = IndianFormatUtils.formatFriendlyDateHeader(
        selectedDate.year,
        selectedDate.month,
        selectedDate.day
    )

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, financialColors.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 6.dp, vertical = 6.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onPrevDay,
                modifier = Modifier.testTag("milk_purchase_prev_day")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Previous day"
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenCalendar)
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .testTag("milk_purchase_date_picker"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = "Pick date",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = dateLabel,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            if (!isToday) {
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .clickable(onClick = onJumpToday)
                        .testTag("milk_purchase_jump_today")
                ) {
                    Text(
                        text = "Today",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                    )
                }
            }

            IconButton(
                onClick = onNextDay,
                modifier = Modifier.testTag("milk_purchase_next_day")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Next day"
                )
            }
        }
    }
}

@Composable
private fun MilkPurchaseHeroCard(
    selectedDate: YmdDate,
    dayTotalQty: Double,
    dayTotalAmountPaise: Long,
    boughtCount: Int,
    absentCount: Int,
    monthTotalQty: Double,
    monthTotalAmountPaise: Long,
    onShareClick: () -> Unit
) {
    val financialColors = LocalFinancialColors.current
    val brush = Brush.linearGradient(
        colors = listOf(Color(0xFF0E4D64), Color(0xFF14746F))
    )
    val monthShort = IndianFormatUtils.monthShortName(selectedDate.month)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(brush)
            .drawBehind {
                drawCircle(
                    color = Color.White.copy(alpha = 0.06f),
                    radius = size.height * 0.65f,
                    center = Offset(size.width * 0.9f, size.height * 0.12f)
                )
            }
            .padding(18.dp)
            .testTag("milk_purchase_hero_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = "Doodh Kharid",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = Color.White.copy(alpha = 0.18f)
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.AutoAwesome,
                                contentDescription = null,
                                tint = Color(0xFFFDE68A),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "Auto Udhar",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = Color.White
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .clickable(onClick = onShareClick)
                        .testTag("milk_purchase_share_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share daily milk purchase",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Share",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                verticalAlignment = Alignment.Bottom,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text(
                    text = IndianFormatUtils.formatInr(dayTotalAmountPaise),
                    style = MaterialTheme.typography.displaySmall,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
                Text(
                    text = IndianFormatUtils.formatQty(dayTotalQty, "kg"),
                    style = MaterialTheme.typography.titleMedium,
                    color = Color(0xFFA7F3D0),
                    modifier = Modifier.padding(bottom = 4.dp)
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.12f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                        Text(
                            text = "Aaj Status",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                        Text(
                            text = "$boughtCount Liya · $absentCount Absent",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color.White,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = Color.White.copy(alpha = 0.12f),
                    modifier = Modifier.weight(1f)
                ) {
                    Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp)) {
                        Text(
                            text = "$monthShort Total",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color.White.copy(alpha = 0.78f)
                        )
                        Text(
                            text = "${IndianFormatUtils.formatInr(monthTotalAmountPaise)} (${IndianFormatUtils.formatQty(monthTotalQty, "kg")})",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFFDE68A),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun MilkPurchasePlanCard(
    row: DailyMilkPurchaseRow,
    selectedDate: YmdDate,
    onEditPlan: () -> Unit,
    onMarkSame: () -> Unit,
    onMarkAbsent: () -> Unit,
    onEditDay: () -> Unit,
    onOpenVendorBill: () -> Unit,
    onShareVendorExcel: () -> Unit,
    onShareVendorPdf: () -> Unit,
    onChukta: () -> Unit
) {
    val financialColors = LocalFinancialColors.current
    val plan = row.plan
    val entry = row.entryForDate
    val effectiveDefaultRate = plan.effectiveDefaultRatePaise()
    val defaultDailyPaise = IndianFormatUtils.computeSaleAmountPaise(
        plan.defaultQuantity,
        effectiveDefaultRate
    )
    val monthShort = IndianFormatUtils.monthShortName(selectedDate.month)

    val isDelivered = entry?.status == MilkSaleStatus.DELIVERED
    val isAbsent = entry?.status == MilkSaleStatus.ABSENT

    val statusBg = when {
        isDelivered -> financialColors.incomeContainer
        isAbsent -> financialColors.expenseContainer
        else -> MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
    }
    val statusInk = when {
        isDelivered -> financialColors.onIncomeContainer
        isAbsent -> financialColors.onExpenseContainer
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, financialColors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("milk_purchase_card_${plan.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.LocalDrink,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = plan.vendorName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = if (plan.autoAddToExpense) {
                                financialColors.income.copy(alpha = 0.14f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant
                            }
                        ) {
                            Text(
                                text = if (plan.autoAddToExpense) "Auto ON" else "Manual",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = if (plan.autoAddToExpense) {
                                    financialColors.income
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                            )
                        }
                    }
                    val planRateSummary = if (plan.pricingMode == MilkPricingMode.FAT && plan.defaultFat > 0.0 && plan.ratePerFatPaise > 0L) {
                        "${IndianFormatUtils.formatQty(plan.defaultQuantity, plan.unitLabel)} · ${IndianFormatUtils.formatFat(plan.defaultFat)} Fat × ${IndianFormatUtils.formatInr(plan.ratePerFatPaise)} = ${IndianFormatUtils.formatInr(effectiveDefaultRate)}/${plan.unitLabel}"
                    } else {
                        "Roj ${IndianFormatUtils.formatQty(plan.defaultQuantity, plan.unitLabel)} × ${IndianFormatUtils.formatInr(effectiveDefaultRate)} = ${IndianFormatUtils.formatInr(defaultDailyPaise)}"
                    }
                    Text(
                        text = "${plan.itemName} · $planRateSummary",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onEditPlan,
                    modifier = Modifier.testTag("milk_purchase_edit_plan_${plan.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit regular milk plan",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(19.dp)
                    )
                }
            }

            // Selected day status strip
            val shortDateLabel = IndianFormatUtils.formatShortDate(
                selectedDate.year,
                selectedDate.month,
                selectedDate.day
            )
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = statusBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onEditDay)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 9.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column(modifier = Modifier.weight(1f)) {
                        val statusTitle = when {
                            isDelivered && entry?.isAutoAdded == true ->
                                "$shortDateLabel · Auto Udhar Saved ✓"
                            isDelivered && row.isSameAsDefault ->
                                "$shortDateLabel · Liya (Regular) ✓"
                            isDelivered ->
                                "$shortDateLabel · Updated ✓"
                            isAbsent ->
                                "$shortDateLabel · Absent (Nahi Liya)"
                            else ->
                                "$shortDateLabel · Abhi Entry Nahi"
                        }
                        val statusSub = when {
                            isDelivered && entry != null -> buildString {
                                append("${IndianFormatUtils.formatQty(entry.quantity, entry.unitLabel)} × ${IndianFormatUtils.formatInr(entry.ratePaise)}")
                                if (entry.pricingMode == MilkPricingMode.FAT && entry.fatValue > 0.0 && entry.ratePerFatPaise > 0L) {
                                    append(" (${IndianFormatUtils.formatFat(entry.fatValue)} Fat × ${IndianFormatUtils.formatInr(entry.ratePerFatPaise)})")
                                }
                                if (entry.note.isNotBlank()) append(" · ${entry.note}")
                            }
                            isAbsent ->
                                if (!entry?.note.isNullOrBlank()) "₹0 · ${entry?.note}" else "Udhar me ₹0 (nahi juda)"
                            else ->
                                "Default: ${IndianFormatUtils.formatQty(plan.defaultQuantity, plan.unitLabel)} (${IndianFormatUtils.formatInr(defaultDailyPaise)})"
                        }
                        Text(
                            text = statusTitle,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = statusInk
                        )
                        Text(
                            text = statusSub,
                            style = MaterialTheme.typography.bodySmall,
                            color = statusInk.copy(alpha = 0.85f),
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }

                    Text(
                        text = when {
                            isDelivered && entry != null -> IndianFormatUtils.formatInr(entry.totalAmountPaise)
                            isAbsent -> "₹0"
                            else -> "—"
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = statusInk
                    )
                }
            }

            // Always-visible 1-tap actions: Update / Kam-Zyada & Absent / Liya
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                if (!isDelivered) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = financialColors.income,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onMarkSame)
                            .testTag("milk_purchase_same_${plan.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = Color.White,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Liya (${IndianFormatUtils.formatQty(plan.defaultQuantity, plan.unitLabel)})",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onEditDay)
                        .testTag("milk_purchase_update_${plan.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (isDelivered) "Kam / Update" else "Custom Qty",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                if (!isAbsent) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = financialColors.expenseContainer,
                        border = BorderStroke(1.dp, financialColors.expense.copy(alpha = 0.35f)),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onMarkAbsent)
                            .testTag("milk_purchase_absent_${plan.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                tint = financialColors.expense,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Absent",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = financialColors.onExpenseContainer,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            if (row.udharRemainingPaise > 0L) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = financialColors.expenseContainer.copy(alpha = 0.65f),
                    border = BorderStroke(1.dp, financialColors.expense.copy(alpha = 0.3f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Kul Udhar Baki (Dena Hai)",
                                style = MaterialTheme.typography.labelSmall,
                                color = financialColors.onExpenseContainer.copy(alpha = 0.85f)
                            )
                            Text(
                                text = IndianFormatUtils.formatInr(row.udharRemainingPaise),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = financialColors.expense
                            )
                            if (row.udharPaidPaise > 0L) {
                                Text(
                                    text = "Kul ${IndianFormatUtils.formatInr(row.udharBilledPaise)} · Diya ${IndianFormatUtils.formatInr(row.udharPaidPaise)}",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = financialColors.onExpenseContainer.copy(alpha = 0.85f),
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                        }
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = financialColors.income,
                            modifier = Modifier
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(100.dp))
                                .clickable(onClick = onChukta)
                                .testTag("milk_purchase_chukta_${plan.id}")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircleOutline,
                                    contentDescription = "Chukta",
                                    tint = Color.White,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Chukta",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            } else if (row.udharPaidPaise > 0L) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = financialColors.incomeContainer.copy(alpha = 0.4f),
                    border = BorderStroke(1.dp, financialColors.income.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 10.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Poora Chukta ✓",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = financialColors.income
                        )
                        Text(
                            text = "Diya ${IndianFormatUtils.formatInr(row.udharPaidPaise)}",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = financialColors.onIncomeContainer
                        )
                    }
                }
            }

            HorizontalDivider(color = financialColors.cardBorder.copy(alpha = 0.7f))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "$monthShort: ${row.monthPresentDays} din liya · ${row.monthAbsentDays} absent",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = "${IndianFormatUtils.formatQty(row.monthTotalQty, plan.unitLabel)} · ${IndianFormatUtils.formatInr(row.monthTotalAmountPaise)}",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.primary
                )
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                    modifier = Modifier
                        .weight(1.1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(100.dp))
                        .clickable(onClick = onOpenVendorBill)
                        .testTag("milk_purchase_bill_btn_${plan.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ReceiptLong,
                            contentDescription = "Monthly Hisab",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Bill",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = financialColors.income.copy(alpha = 0.14f),
                    border = BorderStroke(1.dp, financialColors.income.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(100.dp))
                        .clickable(onClick = onShareVendorExcel)
                        .testTag("milk_purchase_excel_btn_${plan.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.TableChart,
                            contentDescription = "Share Excel",
                            tint = financialColors.income,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Excel",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = financialColors.income,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = Color(0xFFDC2626).copy(alpha = 0.12f),
                    border = BorderStroke(1.dp, Color(0xFFDC2626).copy(alpha = 0.35f)),
                    modifier = Modifier
                        .weight(1f)
                        .minimumInteractiveComponentSize()
                        .clip(RoundedCornerShape(100.dp))
                        .clickable(onClick = onShareVendorPdf)
                        .testTag("milk_purchase_pdf_btn_${plan.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 7.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.PictureAsPdf,
                            contentDescription = "Share PDF",
                            tint = Color(0xFFB91C1C),
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "PDF",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = Color(0xFFB91C1C),
                            maxLines = 1
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun EmptyMilkPurchaseCard(
    onAddPlanClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, LocalFinancialColors.current.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(58.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalDrink,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Regular Doodh Kharid Set Karein",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Ek baar roj ka doodh (kg aur Fix/Fat rate) set kar dein — fir roj apne aap Doodh Udhar (Dena Hai) me judta rahega. Mahine par Chukta karte hi Kharcha me add ho jayega aur aap Excel ya PDF dono share kar sakte hain.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(18.dp))
            Button(
                onClick = onAddPlanClick,
                shape = RoundedCornerShape(14.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = MaterialTheme.colorScheme.primary,
                    contentColor = MaterialTheme.colorScheme.onPrimary
                ),
                modifier = Modifier.testTag("empty_add_milk_purchase_plan")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add Regular Doodh")
            }
        }
    }
}
