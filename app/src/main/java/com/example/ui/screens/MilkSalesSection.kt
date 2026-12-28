package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DoneAll
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.minimumInteractiveComponentSize
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import com.example.model.DailyMilkCustomerRow
import com.example.model.MilkCustomer
import com.example.model.MilkDailyFilter
import com.example.model.MilkPricingMode
import com.example.model.MilkSaleStatus
import com.example.ui.FinanceUiState
import com.example.ui.theme.LocalFinancialColors
import com.example.util.IndianFormatUtils
import com.example.util.YmdDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MilkSalesView(
    uiState: FinanceUiState,
    onStepDate: (Int) -> Unit,
    onSelectDate: (YmdDate) -> Unit,
    onJumpToToday: () -> Unit,
    onFilterChange: (MilkDailyFilter) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onAddCustomerClick: () -> Unit,
    onEditCustomerClick: (MilkCustomer) -> Unit,
    onMarkSame: (MilkCustomer) -> Unit,
    onMarkAbsent: (MilkCustomer) -> Unit,
    onEditDailySale: (DailyMilkCustomerRow) -> Unit,
    onOpenCustomerBill: (MilkCustomer) -> Unit,
    onOpenPastRecord: (MilkCustomer) -> Unit,
    onShareCustomerExcel: (MilkCustomer) -> Unit,
    onShareCustomerPdf: (MilkCustomer) -> Unit,
    onSettleCustomerMilkUdhar: (MilkCustomer, Long) -> Unit,
    onMarkAllPendingSame: () -> Unit,
    onShareDailyRegister: () -> Unit,
    modifier: Modifier = Modifier
) {
    var searchExpanded by remember { mutableStateOf(uiState.milkSearchQuery.isNotEmpty()) }
    var showDatePicker by remember { mutableStateOf(false) }

    val selectedDate = uiState.milkSelectedDate
    val today = IndianFormatUtils.todayYmd()
    val isToday = selectedDate == today

    Column(modifier = modifier.fillMaxWidth()) {
        Box(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 16.dp, vertical = 4.dp)
        ) {
            MilkDateHeaderBar(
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

        item(key = "milk_hero_summary") {
            MilkSalesHeroCard(
                selectedDate = selectedDate,
                dayTotalQty = uiState.milkDayTotalQty,
                dayTotalAmountPaise = uiState.milkDayTotalAmountPaise,
                deliveredCount = uiState.milkDayDeliveredCount,
                absentCount = uiState.milkDayAbsentCount,
                pendingCount = uiState.milkDayPendingCount,
                monthTotalQty = uiState.milkMonthTotalQty,
                monthTotalAmountPaise = uiState.milkMonthTotalAmountPaise,
                onShareDailyRegister = onShareDailyRegister
            )
        }

        if (uiState.milkDayPendingCount > 0 && uiState.milkCustomers.isNotEmpty()) {
            item(key = "bulk_same_banner") {
                BulkMarkSameBanner(
                    pendingCount = uiState.milkDayPendingCount,
                    onMarkAllSame = onMarkAllPendingSame
                )
            }
        } else if (uiState.milkCustomers.any { it.autoAddDaily }) {
            item(key = "milk_auto_info_banner") {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = LocalFinancialColors.current.incomeContainer.copy(alpha = 0.72f),
                    border = BorderStroke(1.dp, LocalFinancialColors.current.income.copy(alpha = 0.25f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 12.dp, vertical = 9.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Sync,
                            contentDescription = null,
                            tint = LocalFinancialColors.current.income,
                            modifier = Modifier.size(17.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Roj same doodh auto Udhar (Lena Hai) me judta rehta hai. Paisa aate hi Chukta karein — Income me auto jud jayega.",
                            style = MaterialTheme.typography.bodySmall,
                            color = LocalFinancialColors.current.onIncomeContainer
                        )
                    }
                }
            }
        }

        if (uiState.milkCustomers.isNotEmpty()) {
            item(key = "milk_filter_strip") {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Row(
                            modifier = Modifier
                                .weight(1f)
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            MilkFilterChip(
                                text = "All (${uiState.allDailyMilkRows.size})",
                                selected = uiState.milkFilter == MilkDailyFilter.ALL,
                                onClick = { onFilterChange(MilkDailyFilter.ALL) },
                                testTag = "milk_filter_all"
                            )
                            MilkFilterChip(
                                text = "Baki (${uiState.milkDayPendingCount})",
                                selected = uiState.milkFilter == MilkDailyFilter.PENDING,
                                onClick = { onFilterChange(MilkDailyFilter.PENDING) },
                                testTag = "milk_filter_pending"
                            )
                            MilkFilterChip(
                                text = "Diya (${uiState.milkDayDeliveredCount})",
                                selected = uiState.milkFilter == MilkDailyFilter.DELIVERED,
                                onClick = { onFilterChange(MilkDailyFilter.DELIVERED) },
                                testTag = "milk_filter_delivered"
                            )
                            MilkFilterChip(
                                text = "Absent (${uiState.milkDayAbsentCount})",
                                selected = uiState.milkFilter == MilkDailyFilter.ABSENT,
                                onClick = { onFilterChange(MilkDailyFilter.ABSENT) },
                                testTag = "milk_filter_absent"
                            )
                        }

                        Spacer(modifier = Modifier.width(6.dp))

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
                                    if (searchExpanded && uiState.milkSearchQuery.isNotEmpty()) {
                                        onSearchQueryChange("")
                                    }
                                    searchExpanded = !searchExpanded
                                }
                                .testTag("milk_search_toggle")
                        ) {
                            Box(contentAlignment = Alignment.Center) {
                                Icon(
                                    imageVector = if (searchExpanded) Icons.Rounded.Close else Icons.Rounded.Search,
                                    contentDescription = "Search milk customers",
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

                    AnimatedVisibility(visible = searchExpanded) {
                        OutlinedTextField(
                            value = uiState.milkSearchQuery,
                            onValueChange = onSearchQueryChange,
                            placeholder = { Text("Search customer ya item...") },
                            leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                            trailingIcon = {
                                if (uiState.milkSearchQuery.isNotEmpty()) {
                                    IconButton(onClick = { onSearchQueryChange("") }) {
                                        Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                                    }
                                }
                            },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .testTag("milk_search_input")
                        )
                    }
                }
            }
        }

        if (uiState.milkCustomers.isEmpty()) {
            item(key = "milk_empty_state") {
                EmptyMilkSalesCard(onAddCustomerClick = onAddCustomerClick)
            }
        } else if (uiState.dailyMilkRows.isEmpty()) {
            item(key = "milk_no_match") {
                Surface(
                    shape = RoundedCornerShape(18.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, LocalFinancialColors.current.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(20.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Text(
                            text = "Is filter me koi customer nahi mila",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        TextButton(
                            onClick = {
                                onFilterChange(MilkDailyFilter.ALL)
                                onSearchQueryChange("")
                            }
                        ) {
                            Text("Sabhi Customers Dekhein")
                        }
                    }
                }
            }
        } else {
            items(items = uiState.dailyMilkRows, key = { it.customer.id }) { row ->
                MilkCustomerDailyCard(
                    row = row,
                    selectedDate = selectedDate,
                    monthShortLabel = IndianFormatUtils.monthShortName(selectedDate.month),
                    onMarkSame = { onMarkSame(row.customer) },
                    onMarkAbsent = { onMarkAbsent(row.customer) },
                    onEditDailySale = { onEditDailySale(row) },
                    onEditCustomer = { onEditCustomerClick(row.customer) },
                    onOpenMonthlyBill = { onOpenCustomerBill(row.customer) },
                    onOpenPastRecord = { onOpenPastRecord(row.customer) },
                    onShareExcel = { onShareCustomerExcel(row.customer) },
                    onSharePdf = { onShareCustomerPdf(row.customer) },
                    onReceivePayment = { onSettleCustomerMilkUdhar(row.customer, row.udharRemainingPaise) }
                )
            }
        }
        }
    }

    if (showDatePicker) {
        val initialMillis = IndianFormatUtils.ymdToUtcMillis(
            selectedDate.year,
            selectedDate.month,
            selectedDate.day
        )
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            onSelectDate(IndianFormatUtils.utcMillisToYmd(millis))
                        }
                        showDatePicker = false
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

@Composable
private fun MilkDateHeaderBar(
    selectedDate: YmdDate,
    isToday: Boolean,
    onPrevDay: () -> Unit,
    onNextDay: () -> Unit,
    onOpenCalendar: () -> Unit,
    onJumpToday: () -> Unit
) {
    val financialColors = LocalFinancialColors.current
    val friendlyDate = IndianFormatUtils.formatFriendlyDateHeader(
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
                .padding(horizontal = 6.dp, vertical = 4.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            IconButton(
                onClick = onPrevDay,
                modifier = Modifier.testTag("milk_prev_day_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                    contentDescription = "Previous day",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }

            Row(
                modifier = Modifier
                    .weight(1f)
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onOpenCalendar)
                    .padding(horizontal = 8.dp, vertical = 8.dp)
                    .testTag("milk_date_picker_button"),
                horizontalArrangement = Arrangement.Center,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = Icons.Rounded.CalendarMonth,
                    contentDescription = "Choose date",
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text(
                    text = friendlyDate,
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
                        .testTag("milk_jump_today_button")
                ) {
                    Text(
                        text = "Aaj",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            IconButton(
                onClick = onNextDay,
                modifier = Modifier.testTag("milk_next_day_button")
            ) {
                Icon(
                    imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = "Next day",
                    tint = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}

@Composable
private fun MilkSalesHeroCard(
    selectedDate: YmdDate,
    dayTotalQty: Double,
    dayTotalAmountPaise: Long,
    deliveredCount: Int,
    absentCount: Int,
    pendingCount: Int,
    monthTotalQty: Double,
    monthTotalAmountPaise: Long,
    onShareDailyRegister: () -> Unit
) {
    val financialColors = LocalFinancialColors.current
    val gradientBrush = Brush.linearGradient(
        colors = listOf(financialColors.heroStart, financialColors.heroEnd)
    )
    val monthLabel = IndianFormatUtils.formatShortMonthYear(selectedDate.year, selectedDate.month)

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(22.dp))
            .background(gradientBrush)
            .drawBehind {
                drawCircle(
                    color = Color.White.copy(alpha = 0.06f),
                    radius = size.height * 0.62f,
                    center = Offset(size.width * 0.92f, size.height * 0.12f)
                )
                drawCircle(
                    color = financialColors.heroAccent.copy(alpha = 0.14f),
                    radius = size.height * 0.34f,
                    center = Offset(size.width * 0.95f, size.height * 0.08f)
                )
            }
            .padding(18.dp)
            .testTag("milk_hero_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.LocalDrink,
                        contentDescription = null,
                        tint = Color(0xFFFFE59E),
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Daily Doodh / Item Sales",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color.White.copy(alpha = 0.88f)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = Color.White.copy(alpha = 0.16f),
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .clickable(onClick = onShareDailyRegister)
                        .testTag("milk_share_day_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Share,
                            contentDescription = "Share daily milk register",
                            tint = Color.White,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Share Day",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = Color.White
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(8.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Column {
                    Text(
                        text = IndianFormatUtils.formatInr(dayTotalAmountPaise),
                        style = MaterialTheme.typography.headlineLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White,
                        modifier = Modifier.testTag("milk_day_total_amount")
                    )
                    Text(
                        text = "Total Qty: ${IndianFormatUtils.formatQty(dayTotalQty, "kg")}",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color(0xFFFFE59E),
                        fontWeight = FontWeight.SemiBold
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    HeroMiniBadge("Diya $deliveredCount", Color(0xFF6EE7B7), Color(0xFF065F46).copy(alpha = 0.7f))
                    HeroMiniBadge("Abs $absentCount", Color(0xFFFCA5A5), Color(0xFF7F1D1D).copy(alpha = 0.6f))
                    if (pendingCount > 0) {
                        HeroMiniBadge("Baki $pendingCount", Color(0xFFFDE68A), Color(0xFF78350F).copy(alpha = 0.65f))
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = Color.White.copy(alpha = 0.11f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$monthLabel Total",
                        style = MaterialTheme.typography.labelMedium,
                        color = Color.White.copy(alpha = 0.82f)
                    )
                    Text(
                        text = "${IndianFormatUtils.formatQty(monthTotalQty, "kg")}  ·  ${IndianFormatUtils.formatInr(monthTotalAmountPaise)}",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = Color.White
                    )
                }
            }
        }
    }
}

@Composable
private fun HeroMiniBadge(
    label: String,
    textColor: Color,
    bgColor: Color
) {
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = bgColor
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.Bold,
            color = textColor,
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
        )
    }
}

@Composable
private fun BulkMarkSameBanner(
    pendingCount: Int,
    onMarkAllSame: () -> Unit
) {
    val financialColors = LocalFinancialColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
        border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
        modifier = Modifier.fillMaxWidth()
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 10.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = "$pendingCount ${if (pendingCount == 1) "customer baki hai" else "customers baki hain"}",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = "Sabko rozana same kg & rate par save karein",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Spacer(modifier = Modifier.width(8.dp))
            Button(
                onClick = onMarkAllSame,
                shape = RoundedCornerShape(12.dp),
                contentPadding = PaddingValues(horizontal = 12.dp, vertical = 8.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = financialColors.income,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("milk_mark_all_same_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.DoneAll,
                    contentDescription = null,
                    modifier = Modifier.size(16.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
                Text(
                    text = "Sab Same",
                    style = MaterialTheme.typography.labelMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

@Composable
private fun MilkFilterChip(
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
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 7.dp)
        )
    }
}

@Composable
private fun MilkCustomerDailyCard(
    row: DailyMilkCustomerRow,
    selectedDate: YmdDate,
    monthShortLabel: String,
    onMarkSame: () -> Unit,
    onMarkAbsent: () -> Unit,
    onEditDailySale: () -> Unit,
    onEditCustomer: () -> Unit,
    onOpenMonthlyBill: () -> Unit,
    onOpenPastRecord: () -> Unit,
    onShareExcel: () -> Unit,
    onSharePdf: () -> Unit,
    onReceivePayment: () -> Unit
) {
    val financialColors = LocalFinancialColors.current
    val customer = row.customer
    val entry = row.entryForDate
    val shortDateLabel = IndianFormatUtils.formatShortDate(
        selectedDate.year,
        selectedDate.month,
        selectedDate.day
    )
    val isDelivered = entry?.status == MilkSaleStatus.DELIVERED
    val isAbsent = entry?.status == MilkSaleStatus.ABSENT
    val effectiveDefaultRate = customer.effectiveDefaultRatePaise()
    val defaultTotalPaise = IndianFormatUtils.computeSaleAmountPaise(
        customer.defaultQuantity,
        effectiveDefaultRate
    )
    val regularSummary = if (customer.pricingMode == MilkPricingMode.FAT && customer.defaultFat > 0.0 && customer.ratePerFatPaise > 0L) {
        "${IndianFormatUtils.formatQty(customer.defaultQuantity, customer.unitLabel)} · ${IndianFormatUtils.formatFat(customer.defaultFat)} Fat × ${IndianFormatUtils.formatInr(customer.ratePerFatPaise)} = ${IndianFormatUtils.formatInr(effectiveDefaultRate)}/${customer.unitLabel}"
    } else {
        "${IndianFormatUtils.formatQty(customer.defaultQuantity, customer.unitLabel)} × ${IndianFormatUtils.formatInr(effectiveDefaultRate)}/${customer.unitLabel}"
    }

    val borderColor = when {
        isDelivered -> financialColors.income.copy(alpha = 0.45f)
        isAbsent -> financialColors.danger.copy(alpha = 0.45f)
        else -> financialColors.cardBorder
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (entry != null) 1.25.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("milk_customer_card_${customer.id}")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(14.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            // Top header: Avatar + Name + Item + Edit customer / Monthly Bill
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(40.dp)
                        .clip(CircleShape)
                        .background(
                            when {
                                isDelivered -> financialColors.income.copy(alpha = 0.14f)
                                isAbsent -> financialColors.danger.copy(alpha = 0.14f)
                                else -> MaterialTheme.colorScheme.primaryContainer
                            }
                        ),
                    contentAlignment = Alignment.Center
                ) {
                    Text(
                        text = customer.customerName.firstOrNull()?.uppercaseChar()?.toString() ?: "D",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = when {
                            isDelivered -> financialColors.income
                            isAbsent -> financialColors.danger
                            else -> MaterialTheme.colorScheme.primary
                        }
                    )
                }

                Spacer(modifier = Modifier.width(10.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = customer.customerName,
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis,
                            modifier = Modifier.weight(1f, fill = false)
                        )
                        if (customer.autoAddDaily) {
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = financialColors.income.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = "Auto ON",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = financialColors.income,
                                    modifier = Modifier.padding(horizontal = 7.dp, vertical = 2.dp)
                                )
                            }
                        }
                    }
                    Text(
                        text = "${customer.itemName} · $regularSummary",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                IconButton(
                    onClick = onEditCustomer,
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("milk_edit_customer_${customer.id}")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Edit,
                        contentDescription = "Edit customer settings",
                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(18.dp)
                    )
                }
            }

            // Status Banner showing today's saved or regular expected status
            val statusBg = when {
                isDelivered -> financialColors.income.copy(alpha = 0.10f)
                isAbsent -> financialColors.dangerContainer
                else -> financialColors.warningContainer.copy(alpha = 0.65f)
            }
            val statusInk = when {
                isDelivered -> financialColors.income
                isAbsent -> financialColors.danger
                else -> MaterialTheme.colorScheme.onSurface
            }

            Surface(
                shape = RoundedCornerShape(12.dp),
                color = statusBg,
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(12.dp))
                    .clickable(onClick = onEditDailySale)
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
                            isAbsent -> "$shortDateLabel · Absent · Nahi lekar gaye"
                            isDelivered && entry.isAutoAdded ->
                                "$shortDateLabel · Auto Saved ✓ · ${IndianFormatUtils.formatQty(entry.quantity, entry.unitLabel)} × ${IndianFormatUtils.formatInr(entry.ratePaise)}"
                            isDelivered && row.isSameAsDefault ->
                                "$shortDateLabel · Same Saved · ${IndianFormatUtils.formatQty(entry.quantity, entry.unitLabel)} × ${IndianFormatUtils.formatInr(entry.ratePaise)}"
                            isDelivered ->
                                "$shortDateLabel · Updated · ${IndianFormatUtils.formatQty(entry.quantity, entry.unitLabel)} × ${IndianFormatUtils.formatInr(entry.ratePaise)}"
                            else ->
                                "$shortDateLabel · Same: ${IndianFormatUtils.formatQty(customer.defaultQuantity, customer.unitLabel)} × ${IndianFormatUtils.formatInr(effectiveDefaultRate)} (Pending)"
                        }
                        Text(
                            text = statusTitle,
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold,
                            color = statusInk,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        val fatLine = if (isDelivered && entry.pricingMode == MilkPricingMode.FAT && entry.fatValue > 0.0 && entry.ratePerFatPaise > 0L) {
                            IndianFormatUtils.formatFatRateSummary(entry.fatValue, entry.ratePerFatPaise, entry.unitLabel)
                        } else ""
                        val detailLine = listOf(fatLine, entry?.note?.trim().orEmpty())
                            .filter { it.isNotBlank() }
                            .joinToString(" · ")
                        if (detailLine.isNotBlank()) {
                            Text(
                                text = detailLine,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }

                    Spacer(modifier = Modifier.width(8.dp))

                    Text(
                        text = when {
                            isAbsent -> "₹0"
                            isDelivered -> IndianFormatUtils.formatInr(entry.totalAmountPaise)
                            else -> IndianFormatUtils.formatInr(defaultTotalPaise)
                        },
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = statusInk
                    )
                }
            }

            // 3 Quick 1-Tap Action Buttons: Same | Change Qty/Rate | Absent
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val sameActive = isDelivered && row.isSameAsDefault
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (sameActive) financialColors.income else financialColors.income.copy(alpha = 0.12f),
                    border = if (sameActive) null else BorderStroke(1.dp, financialColors.income.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .weight(1.15f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onMarkSame)
                        .testTag("milk_same_btn_${customer.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = if (sameActive) Color.White else financialColors.income,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Same (${IndianFormatUtils.quantityToEditableString(customer.defaultQuantity)} ${customer.unitLabel})",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (sameActive) Color.White else financialColors.income,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }

                val customActive = isDelivered && !row.isSameAsDefault
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (customActive) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.7f),
                    modifier = Modifier
                        .weight(0.95f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onEditDailySale)
                        .testTag("milk_change_btn_${customer.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Edit,
                            contentDescription = null,
                            tint = if (customActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = if (customer.pricingMode == MilkPricingMode.FAT) "Fat/Qty" else "Update",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = if (customActive) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isAbsent) financialColors.danger else financialColors.dangerContainer.copy(alpha = 0.75f),
                    border = if (isAbsent) null else BorderStroke(1.dp, financialColors.danger.copy(alpha = 0.35f)),
                    modifier = Modifier
                        .weight(0.9f)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable(onClick = onMarkAbsent)
                        .testTag("milk_absent_btn_${customer.id}")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 9.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = if (isAbsent) Color.White else financialColors.danger,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "Absent",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (isAbsent) Color.White else financialColors.danger,
                            maxLines = 1
                        )
                    }
                }
            }

            // Monthly customer footer + Udhar Baki (Paisa Aaya) + Purana / Bill / Excel buttons
            Column(
                modifier = Modifier.fillMaxWidth(),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "$monthShortLabel: ${IndianFormatUtils.formatQty(row.monthTotalQty, customer.unitLabel)} · ${IndianFormatUtils.formatInr(row.monthTotalAmountPaise)} (${row.monthPresentDays}d, ${row.monthAbsentDays} abs)",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f)
                    )
                }

                if (row.udharRemainingPaise > 0L) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = financialColors.incomeContainer.copy(alpha = 0.65f),
                        border = BorderStroke(1.dp, financialColors.income.copy(alpha = 0.3f)),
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
                                    text = "Kul Udhar Baki (Lena Hai)",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = financialColors.onIncomeContainer.copy(alpha = 0.8f)
                                )
                                Text(
                                    text = IndianFormatUtils.formatInr(row.udharRemainingPaise),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = financialColors.income
                                )
                                if (row.udharPaidPaise > 0L) {
                                    Text(
                                        text = "Kul ${IndianFormatUtils.formatInr(row.udharBilledPaise)} · Jama ${IndianFormatUtils.formatInr(row.udharPaidPaise)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = financialColors.onIncomeContainer.copy(alpha = 0.85f),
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
                                    .clickable(onClick = onReceivePayment)
                                    .testTag("milk_customer_paisa_aaya_${customer.id}")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.CheckCircleOutline,
                                        contentDescription = "Paisa Aaya",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Paisa Aaya",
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
                                text = "Jama ${IndianFormatUtils.formatInr(row.udharPaidPaise)}",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.SemiBold,
                                color = financialColors.onIncomeContainer
                            )
                        }
                    }
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(5.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer.copy(alpha = 0.85f),
                        modifier = Modifier
                            .weight(1.05f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(100.dp))
                            .clickable(onClick = onOpenPastRecord)
                            .testTag("milk_past_record_btn_${customer.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.History,
                                contentDescription = "Purana Record",
                                tint = MaterialTheme.colorScheme.onSecondaryContainer,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "Purana",
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSecondaryContainer,
                                maxLines = 1
                            )
                        }
                    }

                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.75f),
                        modifier = Modifier
                            .weight(0.95f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(100.dp))
                            .clickable(onClick = onOpenMonthlyBill)
                            .testTag("milk_bill_btn_${customer.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ReceiptLong,
                                contentDescription = "Monthly Bill",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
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
                            .clickable(onClick = onShareExcel)
                            .testTag("milk_excel_btn_${customer.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.TableChart,
                                contentDescription = "Share Excel",
                                tint = financialColors.income,
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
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
                            .weight(0.9f)
                            .minimumInteractiveComponentSize()
                            .clip(RoundedCornerShape(100.dp))
                            .clickable(onClick = onSharePdf)
                            .testTag("milk_pdf_btn_${customer.id}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 5.dp, vertical = 7.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.PictureAsPdf,
                                contentDescription = "Share PDF",
                                tint = Color(0xFFB91C1C),
                                modifier = Modifier.size(12.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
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
}

@Composable
private fun EmptyMilkSalesCard(
    onAddCustomerClick: () -> Unit
) {
    val financialColors = LocalFinancialColors.current
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, financialColors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("milk_empty_card")
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(24.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(64.dp)
                    .clip(CircleShape)
                    .background(MaterialTheme.colorScheme.primaryContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalDrink,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(34.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = "Buffalo Milk / Item Sales Register",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = "Apne daily customers jodein (rozana kg aur ₹ rate ke sath). Har din 1 tap me 'Same' ya 'Absent' save karein aur mahine ke end me WhatsApp bill bhejein.",
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = onAddCustomerClick,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("milk_add_first_customer_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Add,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(6.dp))
                Text("Add First Customer")
            }
        }
    }
}
