package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.ImeAction
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.UdharEntry
import com.example.model.UdharType
import com.example.ui.theme.LocalFinancialColors
import com.example.util.IndianFormatUtils

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditUdharSheet(
    editingEntry: UdharEntry?,
    prefillCustomerName: String = "",
    prefillCustomerPhone: String = "",
    prefillType: UdharType = UdharType.GAVE,
    knownCustomerNames: List<String>,
    onDismiss: () -> Unit,
    onSave: (
        existingId: Long,
        customerName: String,
        customerPhone: String,
        type: UdharType,
        amountPaise: Long,
        year: Int,
        month: Int,
        day: Int,
        note: String
    ) -> Unit,
    onDelete: (Long) -> Unit
) {
    val financialColors = LocalFinancialColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val today = remember { IndianFormatUtils.todayYmd() }
    val yesterday = remember { IndianFormatUtils.yesterdayYmd() }

    var selectedType by remember {
        mutableStateOf(editingEntry?.type ?: prefillType)
    }
    var customerName by remember {
        mutableStateOf(editingEntry?.customerName ?: prefillCustomerName)
    }
    var customerPhone by remember {
        mutableStateOf(editingEntry?.customerPhone ?: prefillCustomerPhone)
    }
    var amountText by remember {
        mutableStateOf(
            editingEntry?.let { IndianFormatUtils.paiseToEditableString(it.amountPaise) } ?: ""
        )
    }
    var pickedYear by remember { mutableIntStateOf(editingEntry?.year ?: today.year) }
    var pickedMonth by remember { mutableIntStateOf(editingEntry?.month ?: today.month) }
    var pickedDay by remember { mutableIntStateOf(editingEntry?.day ?: today.day) }
    var noteText by remember { mutableStateOf(editingEntry?.note ?: "") }

    var customerError by remember { mutableStateOf<String?>(null) }
    var amountError by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val parsedAmountPaise = remember(amountText) {
        IndianFormatUtils.parseRupeeInputToPaise(amountText)
    }
    val activeAccent = if (selectedType == UdharType.GAVE) {
        financialColors.income
    } else {
        financialColors.expense
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (editingEntry == null) "Add Udhar Entry" else "Edit Udhar Entry",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = selectedType.hinglishLabel,
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (editingEntry != null) {
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.testTag("delete_udhar_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.DeleteOutline,
                                contentDescription = stringResource(R.string.cd_delete_entry),
                                tint = financialColors.danger
                            )
                        }
                    }
                    IconButton(onClick = onDismiss) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = stringResource(R.string.cd_close)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Udhar Diya (Lena Hai) vs Udhar Liya / Vasooli
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                UdharTypeSwitch(
                    label = "Diya (Lena Hai)",
                    selected = selectedType == UdharType.GAVE,
                    activeColor = financialColors.income,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("udhar_type_gave"),
                    onClick = { selectedType = UdharType.GAVE }
                )
                UdharTypeSwitch(
                    label = "Liya / Vasooli",
                    selected = selectedType == UdharType.GOT,
                    activeColor = financialColors.expense,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("udhar_type_got"),
                    onClick = { selectedType = UdharType.GOT }
                )
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Customer Name Input + Quick-pick chips
            OutlinedTextField(
                value = customerName,
                onValueChange = {
                    customerName = it.take(80)
                    customerError = null
                },
                label = { Text("Customer / Person Name") },
                placeholder = { Text("e.g., Ramesh Kirana, Sharma Ji") },
                leadingIcon = {
                    Icon(imageVector = Icons.Rounded.PersonOutline, contentDescription = null)
                },
                singleLine = true,
                isError = customerError != null,
                supportingText = {
                    if (customerError != null) {
                        Text(customerError!!, color = MaterialTheme.colorScheme.error)
                    }
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Words,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("udhar_customer_input")
            )

            if (knownCustomerNames.isNotEmpty()) {
                Spacer(modifier = Modifier.height(6.dp))
                FlowRow(
                    horizontalArrangement = Arrangement.spacedBy(6.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    knownCustomerNames.forEach { name ->
                        val isSelected = name.equals(customerName.trim(), ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .clickable {
                                    customerName = name
                                    customerError = null
                                }
                        ) {
                            Text(
                                text = name,
                                style = MaterialTheme.typography.labelSmall,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Amount Input in ₹
            OutlinedTextField(
                value = amountText,
                onValueChange = { incoming ->
                    amountText = filterUdharDecimal(incoming)
                    amountError = null
                },
                label = { Text("Amount in ₹ (INR)") },
                placeholder = { Text("0") },
                prefix = {
                    Text(
                        text = "₹ ",
                        style = MaterialTheme.typography.headlineMedium,
                        color = activeAccent
                    )
                },
                textStyle = MaterialTheme.typography.headlineMedium.copy(
                    color = MaterialTheme.colorScheme.onSurface
                ),
                singleLine = true,
                isError = amountError != null,
                supportingText = {
                    if (amountError != null) {
                        Text(amountError!!, color = MaterialTheme.colorScheme.error)
                    } else if (parsedAmountPaise != null) {
                        Text(
                            text = "Formatted: ${IndianFormatUtils.formatInr(parsedAmountPaise)}",
                            color = activeAccent,
                            fontWeight = FontWeight.Medium
                        )
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = activeAccent,
                    focusedLabelColor = activeAccent
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("udhar_amount_input")
            )

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                listOf(100L, 500L, 1000L, 5000L).forEach { addRupees ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                val current = parsedAmountPaise ?: 0L
                                amountText = IndianFormatUtils.paiseToEditableString(current + addRupees * 100L)
                                amountError = null
                            }
                    ) {
                        Text(
                            text = "+₹${IndianFormatUtils.formatIndianGrouping(addRupees)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center,
                            modifier = Modifier.padding(vertical = 8.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Date selector
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant,
                    border = BorderStroke(1.dp, financialColors.cardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showDatePicker = true }
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = "Choose date",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = IndianFormatUtils.formatFullDate(pickedYear, pickedMonth, pickedDay),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                val isToday = pickedYear == today.year && pickedMonth == today.month && pickedDay == today.day
                UdharQuickDateChip("Today", isToday) {
                    pickedYear = today.year
                    pickedMonth = today.month
                    pickedDay = today.day
                }
                val isYesterday = pickedYear == yesterday.year && pickedMonth == yesterday.month && pickedDay == yesterday.day
                UdharQuickDateChip("Yesterday", isYesterday) {
                    pickedYear = yesterday.year
                    pickedMonth = yesterday.month
                    pickedDay = yesterday.day
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Optional Phone Number
            OutlinedTextField(
                value = customerPhone,
                onValueChange = { customerPhone = it.filter { ch -> ch.isDigit() || ch == '+' || ch == ' ' }.take(18) },
                label = { Text("Phone Number (Optional)") },
                placeholder = { Text("e.g., 9876543210") },
                leadingIcon = {
                    Icon(imageVector = Icons.Rounded.Phone, contentDescription = null)
                },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Phone,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            // Optional Note
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it.take(120) },
                label = { Text("Note (Optional)") },
                placeholder = { Text("e.g., Kirana saman, Cash udhar, Vasooli") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf("Kirana udhar", "Cash diya", "Doodh hisab", "Vasooli / Paid", "Advance").forEach { tip ->
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .clickable { noteText = tip }
                    ) {
                        Text(
                            text = tip,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    val cleanName = customerName.trim()
                    if (cleanName.isEmpty()) {
                        customerError = "Please enter customer or person name"
                        return@Button
                    }
                    val paise = IndianFormatUtils.parseRupeeInputToPaise(amountText)
                    if (paise == null || paise <= 0L) {
                        amountError = "Please enter a valid amount in ₹"
                        return@Button
                    }
                    onSave(
                        editingEntry?.id ?: 0L,
                        cleanName,
                        customerPhone.trim(),
                        selectedType,
                        paise,
                        pickedYear,
                        pickedMonth,
                        pickedDay,
                        noteText
                    )
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = activeAccent,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_udhar_button")
            ) {
                Icon(imageVector = Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (editingEntry == null) "Save Udhar" else "Update Udhar",
                    style = MaterialTheme.typography.titleMedium
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }

    if (showDatePicker) {
        val initialMillis = remember(pickedYear, pickedMonth, pickedDay) {
            IndianFormatUtils.ymdToUtcMillis(pickedYear, pickedMonth, pickedDay)
        }
        val datePickerState = rememberDatePickerState(initialSelectedDateMillis = initialMillis)
        DatePickerDialog(
            onDismissRequest = { showDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        datePickerState.selectedDateMillis?.let { millis ->
                            val ymd = IndianFormatUtils.utcMillisToYmd(millis)
                            pickedYear = ymd.year
                            pickedMonth = ymd.month
                            pickedDay = ymd.day
                        }
                        showDatePicker = false
                    }
                ) { Text("Select") }
            },
            dismissButton = {
                TextButton(onClick = { showDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = datePickerState)
        }
    }

    if (showDeleteConfirm && editingEntry != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Udhar entry?") },
            text = {
                Text("Delete ${IndianFormatUtils.formatInr(editingEntry.amountPaise)} for ${editingEntry.customerName}?")
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(editingEntry.id)
                    }
                ) {
                    Text("Delete", color = financialColors.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@Composable
private fun UdharTypeSwitch(
    label: String,
    selected: Boolean,
    activeColor: Color,
    modifier: Modifier = Modifier,
    onClick: () -> Unit
) {
    Box(
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .background(if (selected) activeColor else Color.Transparent)
            .clickable(onClick = onClick)
            .padding(vertical = 12.dp),
        contentAlignment = Alignment.Center
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
        )
    }
}

@Composable
private fun UdharQuickDateChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
        )
    }
}

private fun filterUdharDecimal(raw: String): String {
    val builder = StringBuilder()
    var hasDot = false
    var decimals = 0
    for (ch in raw) {
        when {
            ch.isDigit() -> {
                if (hasDot) {
                    if (decimals < 2) {
                        builder.append(ch)
                        decimals++
                    }
                } else if (builder.length < 9) {
                    builder.append(ch)
                }
            }
            ch == '.' && !hasDot -> {
                hasDot = true
                if (builder.isEmpty()) builder.append('0')
                builder.append('.')
            }
        }
    }
    return builder.toString()
}
