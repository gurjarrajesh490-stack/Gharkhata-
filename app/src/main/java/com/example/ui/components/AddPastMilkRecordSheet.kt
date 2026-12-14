package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.History
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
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
import androidx.compose.ui.text.style.TextDecoration
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.MilkCustomer
import com.example.model.MilkSaleStatus
import com.example.ui.theme.LocalFinancialColors
import com.example.util.IndianFormatUtils
import com.example.util.YmdDate

private enum class PastMilkEntryMode {
    DATE_RANGE,
    SINGLE_OR_TOTAL
}

private enum class PastDatePickerTarget {
    RANGE_START,
    RANGE_END,
    SINGLE_DATE
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddPastMilkRecordSheet(
    customer: MilkCustomer,
    defaultEndDate: YmdDate,
    onDismiss: () -> Unit,
    onSaveRange: (
        startDate: YmdDate,
        endDate: YmdDate,
        absentDates: Set<YmdDate>,
        quantity: Double,
        ratePaise: Long,
        note: String
    ) -> Unit,
    onSaveSingle: (
        date: YmdDate,
        status: MilkSaleStatus,
        quantity: Double,
        ratePaise: Long,
        note: String
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val financialColors = LocalFinancialColors.current
    val today = remember { IndianFormatUtils.todayYmd() }

    var mode by remember(customer.id) { mutableStateOf(PastMilkEntryMode.DATE_RANGE) }
    var startDate by remember(customer.id, defaultEndDate) {
        mutableStateOf(YmdDate(defaultEndDate.year, defaultEndDate.month, 1))
    }
    var endDate by remember(customer.id, defaultEndDate) {
        mutableStateOf(defaultEndDate)
    }
    var absentDates by remember(customer.id) { mutableStateOf(setOf<YmdDate>()) }

    var singleDate by remember(customer.id, defaultEndDate) {
        mutableStateOf(IndianFormatUtils.stepYmd(defaultEndDate, -1))
    }
    var singleStatus by remember(customer.id) { mutableStateOf(MilkSaleStatus.DELIVERED) }

    var qtyText by remember(customer.id) {
        mutableStateOf(IndianFormatUtils.quantityToEditableString(customer.defaultQuantity))
    }
    var rateText by remember(customer.id) {
        mutableStateOf(IndianFormatUtils.paiseToEditableString(customer.effectiveDefaultRatePaise()))
    }
    var note by remember(customer.id) { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var activeDatePicker by remember { mutableStateOf<PastDatePickerTarget?>(null) }

    val datesInRange = remember(startDate, endDate) {
        buildDateList(startDate, endDate, maxDays = 92)
    }
    val validAbsentDates = remember(datesInRange, absentDates) {
        val set = datesInRange.toHashSet()
        absentDates.filter { it in set }.toSet()
    }
    val parsedQty = IndianFormatUtils.parseQuantityInput(qtyText) ?: 0.0
    val parsedRatePaise = IndianFormatUtils.parseRupeeInputToPaise(rateText) ?: 0L

    val presentDaysCount = (datesInRange.size - validAbsentDates.size).coerceAtLeast(0)
    val rangeTotalQty = presentDaysCount * parsedQty
    val rangeTotalPaise = presentDaysCount * IndianFormatUtils.computeSaleAmountPaise(parsedQty, parsedRatePaise)

    val singleTotalPaise = if (singleStatus == MilkSaleStatus.ABSENT) {
        0L
    } else {
        IndianFormatUtils.computeSaleAmountPaise(parsedQty, parsedRatePaise)
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.primaryContainer
                ) {
                    Icon(
                        imageVector = Icons.Rounded.History,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(9.dp).size(20.dp)
                    )
                }
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Purana Record Chadayein",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${customer.customerName} · ${customer.itemName} (${IndianFormatUtils.formatQty(customer.defaultQuantity, customer.unitLabel)} @ ${IndianFormatUtils.formatInr(customer.defaultRatePaise)})",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            // 2-mode toggle: Date Range vs Single / Purana Total
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(4.dp),
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    ModePill(
                        label = "Date Range (Multi-Day)",
                        selected = mode == PastMilkEntryMode.DATE_RANGE,
                        onClick = {
                            mode = PastMilkEntryMode.DATE_RANGE
                            errorText = null
                        },
                        testTag = "past_milk_mode_range",
                        modifier = Modifier.weight(1f)
                    )
                    ModePill(
                        label = "Single / Total",
                        selected = mode == PastMilkEntryMode.SINGLE_OR_TOTAL,
                        onClick = {
                            mode = PastMilkEntryMode.SINGLE_OR_TOTAL
                            errorText = null
                        },
                        testTag = "past_milk_mode_single",
                        modifier = Modifier.weight(1f)
                    )
                }
            }

            if (mode == PastMilkEntryMode.DATE_RANGE) {
                // Quick presets
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PastPresetChip(label = "1 Tarikh se Aaj") {
                        startDate = YmdDate(today.year, today.month, 1)
                        endDate = today
                        absentDates = emptySet()
                        errorText = null
                    }
                    PastPresetChip(label = "1 se Kal") {
                        val yest = IndianFormatUtils.stepYmd(today, -1)
                        startDate = YmdDate(yest.year, yest.month, 1)
                        endDate = yest
                        absentDates = emptySet()
                        errorText = null
                    }
                    PastPresetChip(label = "Pichle 7 Din") {
                        val yest = IndianFormatUtils.stepYmd(today, -1)
                        startDate = IndianFormatUtils.stepYmd(yest, -6)
                        endDate = yest
                        absentDates = emptySet()
                        errorText = null
                    }
                    PastPresetChip(label = "Pichla Mahina") {
                        val prevMonth = if (today.month == 1) 12 else today.month - 1
                        val prevYear = if (today.month == 1) today.year - 1 else today.year
                        val firstOfCurrent = YmdDate(today.year, today.month, 1)
                        val lastOfPrev = IndianFormatUtils.stepYmd(firstOfCurrent, -1)
                        startDate = YmdDate(prevYear, prevMonth, 1)
                        endDate = lastOfPrev
                        absentDates = emptySet()
                        errorText = null
                    }
                }

                // From & To date pickers
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    DateSelectorTile(
                        label = "Kab Se (From)",
                        date = startDate,
                        onClick = { activeDatePicker = PastDatePickerTarget.RANGE_START },
                        testTag = "past_milk_from_date",
                        modifier = Modifier.weight(1f)
                    )
                    DateSelectorTile(
                        label = "Kab Tak (To)",
                        date = endDate,
                        onClick = { activeDatePicker = PastDatePickerTarget.RANGE_END },
                        testTag = "past_milk_to_date",
                        modifier = Modifier.weight(1f)
                    )
                }

                // Qty & Rate inputs
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = {
                            qtyText = it
                            errorText = null
                        },
                        label = { Text("Rozana Qty (${customer.unitLabel})") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("past_milk_qty_input")
                    )
                    OutlinedTextField(
                        value = rateText,
                        onValueChange = {
                            rateText = it
                            errorText = null
                        },
                        label = { Text("Rate (₹/${customer.unitLabel})") },
                        prefix = { Text("₹") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("past_milk_rate_input")
                    )
                }

                // Interactive absent day chips when range <= 45 days
                if (datesInRange.isNotEmpty() && datesInRange.size <= 45) {
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = "Absent din par tap karein (Optional)",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            if (validAbsentDates.isNotEmpty()) {
                                Text(
                                    text = "${validAbsentDates.size} Absent",
                                    style = MaterialTheme.typography.labelMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = financialColors.danger
                                )
                            }
                        }

                        FlowRow(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(6.dp),
                            verticalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            datesInRange.forEach { d ->
                                val isAbs = d in validAbsentDates
                                Surface(
                                    shape = RoundedCornerShape(10.dp),
                                    color = if (isAbs) {
                                        financialColors.dangerContainer
                                    } else {
                                        financialColors.income.copy(alpha = 0.12f)
                                    },
                                    border = BorderStroke(
                                        1.dp,
                                        if (isAbs) financialColors.danger else financialColors.income.copy(alpha = 0.35f)
                                    ),
                                    modifier = Modifier
                                        .clip(RoundedCornerShape(10.dp))
                                        .clickable {
                                            absentDates = if (isAbs) absentDates - d else absentDates + d
                                        }
                                ) {
                                    Text(
                                        text = "${d.day.toString().padStart(2, '0')} ${IndianFormatUtils.monthShortName(d.month)}",
                                        style = MaterialTheme.typography.labelSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = if (isAbs) financialColors.danger else financialColors.income,
                                        textDecoration = if (isAbs) TextDecoration.LineThrough else TextDecoration.None,
                                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 6.dp)
                                    )
                                }
                            }
                        }
                    }
                } else if (datesInRange.size > 45) {
                    Text(
                        text = "${datesInRange.size} din selected (max 92 din ek baar me save honge). Kisi ek din ko baad me Absent mark kar sakte hain.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (Optional)") },
                    placeholder = { Text("e.g. Purana copy se record chadhaya") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                // Live Preview
                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$presentDaysCount din Diya${if (validAbsentDates.isNotEmpty()) " · ${validAbsentDates.size} Absent" else ""}",
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "Total Qty: ${IndianFormatUtils.formatQty(rangeTotalQty, customer.unitLabel)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Text(
                            text = IndianFormatUtils.formatInr(rangeTotalPaise),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            } else {
                // Single past date or lump-sum total
                DateSelectorTile(
                    label = "Purani Tarikh (Date)",
                    date = singleDate,
                    onClick = { activeDatePicker = PastDatePickerTarget.SINGLE_DATE },
                    testTag = "past_milk_single_date",
                    modifier = Modifier.fillMaxWidth()
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    val presentSelected = singleStatus == MilkSaleStatus.DELIVERED
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (presentSelected) financialColors.income else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                singleStatus = MilkSaleStatus.DELIVERED
                                errorText = null
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 11.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Check,
                                contentDescription = null,
                                tint = if (presentSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Doodh Diya",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (presentSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }

                    val absentSelected = singleStatus == MilkSaleStatus.ABSENT
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (absentSelected) financialColors.danger else MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(14.dp))
                            .clickable {
                                singleStatus = MilkSaleStatus.ABSENT
                                errorText = null
                            }
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 11.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = null,
                                tint = if (absentSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(5.dp))
                            Text(
                                text = "Absent",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.Bold,
                                color = if (absentSelected) Color.White else MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }

                if (singleStatus == MilkSaleStatus.DELIVERED) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = qtyText,
                            onValueChange = {
                                qtyText = it
                                errorText = null
                            },
                            label = { Text("Qty / Total (${customer.unitLabel})") },
                            placeholder = { Text("e.g. 2 ya 30") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                        OutlinedTextField(
                            value = rateText,
                            onValueChange = {
                                rateText = it
                                errorText = null
                            },
                            label = { Text("Rate (₹/${customer.unitLabel})") },
                            prefix = { Text("₹") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (Optional)") },
                    placeholder = { Text("e.g. Pichle mahine ka baki total") },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    shape = RoundedCornerShape(16.dp),
                    color = if (singleStatus == MilkSaleStatus.ABSENT) {
                        financialColors.dangerContainer
                    } else {
                        MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f)
                    },
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = if (singleStatus == MilkSaleStatus.ABSENT) "Absent Entry" else "Total Amount",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Text(
                            text = IndianFormatUtils.formatInr(singleTotalPaise),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (singleStatus == MilkSaleStatus.ABSENT) {
                                financialColors.danger
                            } else {
                                MaterialTheme.colorScheme.primary
                            }
                        )
                    }
                }
            }

            if (errorText != null) {
                Text(
                    text = errorText!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = financialColors.danger
                )
            }

            Button(
                onClick = {
                    val q = IndianFormatUtils.parseQuantityInput(qtyText)
                    val r = IndianFormatUtils.parseRupeeInputToPaise(rateText)
                    if (mode == PastMilkEntryMode.DATE_RANGE) {
                        when {
                            datesInRange.isEmpty() -> errorText = "End date, Start date se badi ya barabar honi chahiye"
                            q == null || q <= 0.0 -> errorText = "Sahi quantity (${customer.unitLabel}) daalein"
                            r == null || r <= 0L -> errorText = "Sahi ₹ rate daalein"
                            else -> onSaveRange(
                                startDate,
                                endDate,
                                validAbsentDates,
                                q,
                                r,
                                note.trim()
                            )
                        }
                    } else {
                        if (singleStatus == MilkSaleStatus.ABSENT) {
                            onSaveSingle(
                                singleDate,
                                MilkSaleStatus.ABSENT,
                                0.0,
                                r?.takeIf { it > 0L } ?: customer.defaultRatePaise,
                                note.trim()
                            )
                        } else {
                            when {
                                q == null || q <= 0.0 -> errorText = "Sahi quantity (${customer.unitLabel}) daalein"
                                r == null || r <= 0L -> errorText = "Sahi ₹ rate daalein"
                                else -> onSaveSingle(singleDate, MilkSaleStatus.DELIVERED, q, r, note.trim())
                            }
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_past_milk_record_button")
            ) {
                Text(
                    text = if (mode == PastMilkEntryMode.DATE_RANGE) {
                        "Save ${datesInRange.size} Din Record"
                    } else {
                        "Save Purana Record"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    activeDatePicker?.let { target ->
        val initialDate = when (target) {
            PastDatePickerTarget.RANGE_START -> startDate
            PastDatePickerTarget.RANGE_END -> endDate
            PastDatePickerTarget.SINGLE_DATE -> singleDate
        }
        val datePickerState = rememberDatePickerState(
            initialSelectedDateMillis = IndianFormatUtils.ymdToUtcMillis(
                initialDate.year,
                initialDate.month,
                initialDate.day
            )
        )
        DatePickerDialog(
            onDismissRequest = { activeDatePicker = null },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val picked = IndianFormatUtils.utcMillisToYmd(millis)
                            when (target) {
                                PastDatePickerTarget.RANGE_START -> {
                                    startDate = picked
                                    val sMillis = IndianFormatUtils.ymdToUtcMillis(picked.year, picked.month, picked.day)
                                    val eMillis = IndianFormatUtils.ymdToUtcMillis(endDate.year, endDate.month, endDate.day)
                                    if (sMillis > eMillis) {
                                        endDate = picked
                                    }
                                }
                                PastDatePickerTarget.RANGE_END -> {
                                    endDate = picked
                                    val sMillis = IndianFormatUtils.ymdToUtcMillis(startDate.year, startDate.month, startDate.day)
                                    val eMillis = IndianFormatUtils.ymdToUtcMillis(picked.year, picked.month, picked.day)
                                    if (eMillis < sMillis) {
                                        startDate = picked
                                    }
                                }
                                PastDatePickerTarget.SINGLE_DATE -> {
                                    singleDate = picked
                                }
                            }
                            errorText = null
                        }
                        activeDatePicker = null
                    }
                ) {
                    Text("OK")
                }
            },
            dismissButton = {
                TextButton(onClick = { activeDatePicker = null }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }
}

private fun buildDateList(start: YmdDate, end: YmdDate, maxDays: Int): List<YmdDate> {
    val startMillis = IndianFormatUtils.ymdToUtcMillis(start.year, start.month, start.day)
    val endMillis = IndianFormatUtils.ymdToUtcMillis(end.year, end.month, end.day)
    if (endMillis < startMillis) return emptyList()
    val result = mutableListOf<YmdDate>()
    var cur = start
    while (result.size < maxDays) {
        val curMillis = IndianFormatUtils.ymdToUtcMillis(cur.year, cur.month, cur.day)
        if (curMillis > endMillis) break
        result.add(cur)
        cur = IndianFormatUtils.stepYmd(cur, 1)
    }
    return result
}

@Composable
private fun ModePill(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(10.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 10.dp)
        )
    }
}

@Composable
private fun PastPresetChip(
    label: String,
    onClick: () -> Unit
) {
    val financialColors = LocalFinancialColors.current
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, financialColors.cardBorder),
        modifier = Modifier
            .clip(RoundedCornerShape(100.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            fontWeight = FontWeight.SemiBold,
            color = MaterialTheme.colorScheme.primary,
            modifier = Modifier.padding(horizontal = 11.dp, vertical = 6.dp)
        )
    }
}

@Composable
private fun DateSelectorTile(
    label: String,
    date: YmdDate,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val financialColors = LocalFinancialColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, financialColors.cardBorder),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = Icons.Rounded.CalendarMonth,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.primary,
                modifier = Modifier.size(18.dp)
            )
            Spacer(modifier = Modifier.width(8.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Text(
                    text = IndianFormatUtils.formatFullDate(date.year, date.month, date.day),
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
            }
        }
    }
}
