package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DateRange
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.DateRangePicker
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberDateRangePickerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.model.DateFilterPreset
import com.example.model.DateFilterRange
import com.example.ui.theme.LocalFinancialColors
import com.example.util.IndianFormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateWiseFilterBar(
    activeFilter: DateFilterRange?,
    allDatesLabel: String,
    testTagPrefix: String,
    onFilterChange: (DateFilterRange?) -> Unit,
    modifier: Modifier = Modifier
) {
    val financialColors = LocalFinancialColors.current
    var showSingleDatePicker by remember { mutableStateOf(false) }
    var showRangePicker by remember { mutableStateOf(false) }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        LazyRow(
            horizontalArrangement = Arrangement.spacedBy(7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            item(key = "all_dates") {
                DateFilterChip(
                    label = allDatesLabel,
                    icon = null,
                    selected = activeFilter == null,
                    onClick = { onFilterChange(null) },
                    testTag = "${testTagPrefix}_date_all"
                )
            }

            item(key = "today") {
                DateFilterChip(
                    label = "Aaj",
                    icon = null,
                    selected = activeFilter?.preset == DateFilterPreset.TODAY,
                    onClick = {
                        val today = IndianFormatUtils.todayYmd()
                        val millis = IndianFormatUtils.ymdToUtcMillis(today.year, today.month, today.day)
                        onFilterChange(
                            DateFilterRange(
                                startDateMillis = millis,
                                endDateMillis = millis,
                                preset = DateFilterPreset.TODAY,
                                label = "Aaj (${IndianFormatUtils.formatShortDate(today.year, today.month, today.day)})"
                            )
                        )
                    },
                    testTag = "${testTagPrefix}_date_today"
                )
            }

            item(key = "yesterday") {
                DateFilterChip(
                    label = "Kal",
                    icon = null,
                    selected = activeFilter?.preset == DateFilterPreset.YESTERDAY,
                    onClick = {
                        val yest = IndianFormatUtils.yesterdayYmd()
                        val millis = IndianFormatUtils.ymdToUtcMillis(yest.year, yest.month, yest.day)
                        onFilterChange(
                            DateFilterRange(
                                startDateMillis = millis,
                                endDateMillis = millis,
                                preset = DateFilterPreset.YESTERDAY,
                                label = "Kal (${IndianFormatUtils.formatShortDate(yest.year, yest.month, yest.day)})"
                            )
                        )
                    },
                    testTag = "${testTagPrefix}_date_yesterday"
                )
            }

            item(key = "last_7_days") {
                DateFilterChip(
                    label = "7 Din",
                    icon = null,
                    selected = activeFilter?.preset == DateFilterPreset.LAST_7_DAYS,
                    onClick = {
                        val start = IndianFormatUtils.daysAgoYmd(6)
                        val end = IndianFormatUtils.todayYmd()
                        val startMillis = IndianFormatUtils.ymdToUtcMillis(start.year, start.month, start.day)
                        val endMillis = IndianFormatUtils.ymdToUtcMillis(end.year, end.month, end.day)
                        onFilterChange(
                            DateFilterRange(
                                startDateMillis = startMillis,
                                endDateMillis = endMillis,
                                preset = DateFilterPreset.LAST_7_DAYS,
                                label = "Last 7 Days (${IndianFormatUtils.formatDateRangeLabel(startMillis, endMillis)})"
                            )
                        )
                    },
                    testTag = "${testTagPrefix}_date_7days"
                )
            }

            item(key = "pick_single_date") {
                val isSingle = activeFilter?.preset == DateFilterPreset.SINGLE_DATE
                DateFilterChip(
                    label = if (isSingle) activeFilter!!.label else "Date Chunein",
                    icon = Icons.Rounded.CalendarMonth,
                    selected = isSingle,
                    onClick = { showSingleDatePicker = true },
                    testTag = "${testTagPrefix}_date_single"
                )
            }

            item(key = "pick_date_range") {
                val isRange = activeFilter?.preset == DateFilterPreset.CUSTOM_RANGE
                DateFilterChip(
                    label = if (isRange) activeFilter!!.label else "From – To",
                    icon = Icons.Rounded.DateRange,
                    selected = isRange,
                    onClick = { showRangePicker = true },
                    testTag = "${testTagPrefix}_date_range"
                )
            }
        }

        if (activeFilter != null) {
            Surface(
                shape = RoundedCornerShape(12.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.72f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.3f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        modifier = Modifier.weight(1f)
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Date Filter: ${activeFilter.label}",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }

                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, financialColors.cardBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .clickable { onFilterChange(null) }
                            .testTag("${testTagPrefix}_clear_date_filter")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Close,
                                contentDescription = "Clear date filter",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(13.dp)
                            )
                            Spacer(modifier = Modifier.width(3.dp))
                            Text(
                                text = "Clear",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                        }
                    }
                }
            }
        }
    }

    if (showSingleDatePicker) {
        val initialMillis = activeFilter?.startDateMillis ?: run {
            val today = IndianFormatUtils.todayYmd()
            IndianFormatUtils.ymdToUtcMillis(today.year, today.month, today.day)
        }
        val pickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showSingleDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            val ymd = IndianFormatUtils.utcMillisToYmd(millis)
                            val normalized = IndianFormatUtils.ymdToUtcMillis(ymd.year, ymd.month, ymd.day)
                            onFilterChange(
                                DateFilterRange(
                                    startDateMillis = normalized,
                                    endDateMillis = normalized,
                                    preset = DateFilterPreset.SINGLE_DATE,
                                    label = IndianFormatUtils.formatFullDate(ymd.year, ymd.month, ymd.day)
                                )
                            )
                        }
                        showSingleDatePicker = false
                    }
                ) {
                    Text("Apply Date")
                }
            },
            dismissButton = {
                TextButton(onClick = { showSingleDatePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showRangePicker) {
        val rangeState = rememberDateRangePickerState(
            initialSelectedStartDateMillis = activeFilter?.startDateMillis,
            initialSelectedEndDateMillis = activeFilter?.endDateMillis
        )
        DatePickerDialog(
            onDismissRequest = { showRangePicker = false },
            confirmButton = {
                TextButton(
                    enabled = rangeState.selectedStartDateMillis != null,
                    onClick = {
                        val rawStart = rangeState.selectedStartDateMillis
                        val rawEnd = rangeState.selectedEndDateMillis ?: rawStart
                        if (rawStart != null && rawEnd != null) {
                            val startYmd = IndianFormatUtils.utcMillisToYmd(minOf(rawStart, rawEnd))
                            val endYmd = IndianFormatUtils.utcMillisToYmd(maxOf(rawStart, rawEnd))
                            val startNorm = IndianFormatUtils.ymdToUtcMillis(startYmd.year, startYmd.month, startYmd.day)
                            val endNorm = IndianFormatUtils.ymdToUtcMillis(endYmd.year, endYmd.month, endYmd.day)
                            onFilterChange(
                                DateFilterRange(
                                    startDateMillis = startNorm,
                                    endDateMillis = endNorm,
                                    preset = DateFilterPreset.CUSTOM_RANGE,
                                    label = IndianFormatUtils.formatDateRangeLabel(startNorm, endNorm)
                                )
                            )
                        }
                        showRangePicker = false
                    }
                ) {
                    Text("Apply Range")
                }
            },
            dismissButton = {
                TextButton(onClick = { showRangePicker = false }) {
                    Text("Cancel")
                }
            }
        ) {
            DateRangePicker(
                state = rangeState,
                title = {
                    Text(
                        text = "From Date – To Date Chunein",
                        style = MaterialTheme.typography.titleMedium,
                        modifier = Modifier.padding(start = 24.dp, top = 16.dp, end = 24.dp)
                    )
                },
                modifier = Modifier.height(480.dp)
            )
        }
    }
}

@Composable
private fun DateFilterChip(
    label: String,
    icon: ImageVector?,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val financialColors = LocalFinancialColors.current
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = if (selected) MaterialTheme.colorScheme.secondary else MaterialTheme.colorScheme.surface,
        border = if (selected) null else BorderStroke(1.dp, financialColors.cardBorder),
        modifier = Modifier
            .clip(RoundedCornerShape(100.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            if (icon != null) {
                Icon(
                    imageVector = icon,
                    contentDescription = null,
                    tint = if (selected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(15.dp)
                )
                Spacer(modifier = Modifier.width(5.dp))
            }
            Text(
                text = label,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onSecondary else MaterialTheme.colorScheme.onSurface
            )
        }
    }
}
