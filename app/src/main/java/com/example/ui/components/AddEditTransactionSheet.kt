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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Share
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.FamilyTransaction
import com.example.model.HouseholdCategory
import com.example.model.PaymentMode
import com.example.model.TransactionType
import com.example.ui.theme.LocalFinancialColors
import com.example.util.IndianFormatUtils

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditTransactionSheet(
    editingTransaction: FamilyTransaction?,
    defaultYear: Int,
    defaultMonth: Int,
    knownCustomerNames: List<String> = emptyList(),
    knownShopNames: List<String> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (
        existingId: Long,
        type: TransactionType,
        amountPaise: Long,
        category: HouseholdCategory,
        paymentMode: PaymentMode,
        year: Int,
        month: Int,
        day: Int,
        note: String,
        customerName: String
    ) -> Unit,
    onDelete: (Long) -> Unit,
    onShareEntry: (FamilyTransaction) -> Unit = {}
) {
    val financialColors = LocalFinancialColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val today = remember { IndianFormatUtils.todayYmd() }
    val yesterday = remember { IndianFormatUtils.yesterdayYmd() }

    val initialDate = remember(editingTransaction, defaultYear, defaultMonth) {
        if (editingTransaction != null) {
            Triple(editingTransaction.year, editingTransaction.month, editingTransaction.day)
        } else if (defaultYear == today.year && defaultMonth == today.month) {
            Triple(today.year, today.month, today.day)
        } else {
            val clampedDay = today.day.coerceAtMost(IndianFormatUtils.daysInMonth(defaultYear, defaultMonth))
            Triple(defaultYear, defaultMonth, clampedDay)
        }
    }

    var selectedType by remember {
        mutableStateOf(editingTransaction?.type ?: TransactionType.EXPENSE)
    }
    var amountText by remember {
        mutableStateOf(
            editingTransaction?.let { IndianFormatUtils.paiseToEditableString(it.amountPaise) } ?: ""
        )
    }
    var selectedCategory by remember {
        mutableStateOf(editingTransaction?.category ?: HouseholdCategory.GROCERIES)
    }
    var selectedPaymentMode by remember {
        mutableStateOf(editingTransaction?.paymentMode ?: PaymentMode.UPI)
    }
    var pickedYear by remember { mutableIntStateOf(initialDate.first) }
    var pickedMonth by remember { mutableIntStateOf(initialDate.second) }
    var pickedDay by remember { mutableIntStateOf(initialDate.third) }
    var noteText by remember { mutableStateOf(editingTransaction?.note ?: "") }
    var customerNameText by remember { mutableStateOf(editingTransaction?.customerName ?: "") }
    var amountError by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val availableCategories = remember(selectedType) {
        if (selectedType == TransactionType.INCOME) {
            HouseholdCategory.incomeCategories
        } else {
            HouseholdCategory.expenseCategories
        }
    }

    val parsedAmountPaise = remember(amountText) {
        IndianFormatUtils.parseRupeeInputToPaise(amountText)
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
            // Header row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = if (editingTransaction == null) "Add New Entry" else "Edit Entry",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = if (selectedType == TransactionType.EXPENSE) {
                            "Record Kharcha (Expense)"
                        } else {
                            "Record Kamai (Income)"
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (editingTransaction != null) {
                        IconButton(
                            onClick = { onShareEntry(editingTransaction) },
                            modifier = Modifier.testTag("share_entry_button")
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = stringResource(R.string.cd_share_kharcha),
                                tint = MaterialTheme.colorScheme.primary
                            )
                        }
                        IconButton(
                            onClick = { showDeleteConfirm = true },
                            modifier = Modifier.testTag("delete_entry_button")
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

            Spacer(modifier = Modifier.height(16.dp))

            // Type Selector: Expense (Kharcha) vs Income (Kamai)
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(16.dp))
                    .background(MaterialTheme.colorScheme.surfaceVariant)
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                TypeSwitchButton(
                    label = "Expense (Kharcha)",
                    selected = selectedType == TransactionType.EXPENSE,
                    activeColor = financialColors.expense,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("entry_type_expense"),
                    onClick = {
                        selectedType = TransactionType.EXPENSE
                        if (selectedCategory.type != TransactionType.EXPENSE) {
                            selectedCategory = HouseholdCategory.GROCERIES
                        }
                    }
                )
                TypeSwitchButton(
                    label = "Income (Kamai)",
                    selected = selectedType == TransactionType.INCOME,
                    activeColor = financialColors.income,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("entry_type_income"),
                    onClick = {
                        selectedType = TransactionType.INCOME
                        if (selectedCategory.type != TransactionType.INCOME) {
                            selectedCategory = HouseholdCategory.SALARY
                        }
                    }
                )
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Amount Input in ₹ INR
            val activeAccent = if (selectedType == TransactionType.INCOME) {
                financialColors.income
            } else {
                financialColors.expense
            }

            OutlinedTextField(
                value = amountText,
                onValueChange = { incoming ->
                    val filtered = sanitizeDecimalInput(incoming)
                    amountText = filtered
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
                        Text(text = amountError!!, color = MaterialTheme.colorScheme.error)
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
                    .testTag("entry_amount_input")
            )

            // Quick add chips for fast entry
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val quickAmounts = if (selectedType == TransactionType.INCOME) {
                    listOf(1000L, 5000L, 10000L, 50000L)
                } else {
                    listOf(100L, 500L, 1000L, 5000L)
                }
                quickAmounts.forEach { addRupees ->
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable {
                                val currentPaise = parsedAmountPaise ?: 0L
                                val updatedPaise = currentPaise + (addRupees * 100L)
                                amountText = IndianFormatUtils.paiseToEditableString(updatedPaise)
                                amountError = null
                            }
                    ) {
                        Text(
                            text = "+₹${IndianFormatUtils.formatIndianGrouping(addRupees)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(vertical = 8.dp),
                            textAlign = androidx.compose.ui.text.style.TextAlign.Center
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            // Date selector
            Text(
                text = "Date",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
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
                        .testTag("entry_date_button")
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
                QuickDateChip(
                    label = "Today",
                    selected = isToday,
                    onClick = {
                        pickedYear = today.year
                        pickedMonth = today.month
                        pickedDay = today.day
                    }
                )
                val isYesterday = pickedYear == yesterday.year && pickedMonth == yesterday.month && pickedDay == yesterday.day
                QuickDateChip(
                    label = "Yesterday",
                    selected = isYesterday,
                    onClick = {
                        pickedYear = yesterday.year
                        pickedMonth = yesterday.month
                        pickedDay = yesterday.day
                    }
                )
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Category selector
            Text(
                text = "Category",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(10.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                availableCategories.forEach { category ->
                    val isSelected = category == selectedCategory
                    Surface(
                        shape = RoundedCornerShape(14.dp),
                        color = if (isSelected) {
                            category.accentColor.copy(alpha = 0.16f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        },
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) category.accentColor else financialColors.cardBorder
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(14.dp))
                            .clickable { selectedCategory = category }
                            .testTag("category_chip_${category.id.lowercase()}")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = category.icon,
                                contentDescription = null,
                                tint = category.accentColor,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = category.shortName,
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
            Text(
                text = "${selectedCategory.displayName} (${selectedCategory.hinglishHint})",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(top = 6.dp)
            )

            // Customer / Shop link when Other Expense, Udhar Dukan, Milk Sales Income, or already attached
            val showLinkedPartyInput = selectedCategory == HouseholdCategory.OTHER_EXPENSE ||
                selectedCategory == HouseholdCategory.UDHAR_SHOP ||
                selectedCategory == HouseholdCategory.MILK_SALES_INCOME ||
                customerNameText.isNotBlank()
            if (showLinkedPartyInput) {
                val isShopCategory = selectedCategory == HouseholdCategory.UDHAR_SHOP
                val isMilkCategory = selectedCategory == HouseholdCategory.MILK_SALES_INCOME
                val suggestionList = if (isShopCategory && knownShopNames.isNotEmpty()) {
                    knownShopNames
                } else {
                    knownCustomerNames
                }
                Spacer(modifier = Modifier.height(14.dp))
                OutlinedTextField(
                    value = customerNameText,
                    onValueChange = { customerNameText = it.take(80) },
                    label = {
                        Text(
                            when {
                                isShopCategory -> "Dukan / Shop Name (Optional)"
                                isMilkCategory -> "Milk Customer Name (Optional)"
                                else -> "Customer / Person Name (Optional)"
                            }
                        )
                    },
                    placeholder = {
                        Text(
                            when {
                                isShopCategory -> "e.g., Gupta Kirana, Yadav Pashu Aahar"
                                isMilkCategory -> "e.g., Ramesh Ji, Sharma Ji"
                                else -> "e.g., Ramesh Ji, Shop Customer"
                            }
                        )
                    },
                    leadingIcon = {
                        Icon(
                            imageVector = Icons.Rounded.PersonOutline,
                            contentDescription = null
                        )
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(
                        capitalization = KeyboardCapitalization.Words,
                        imeAction = ImeAction.Next
                    ),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("entry_customer_input")
                )

                if (suggestionList.isNotEmpty()) {
                    Spacer(modifier = Modifier.height(6.dp))
                    FlowRow(
                        horizontalArrangement = Arrangement.spacedBy(6.dp),
                        verticalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        suggestionList.forEach { name ->
                            val isSelected = name.equals(customerNameText.trim(), ignoreCase = true)
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
                                modifier = Modifier
                                    .clip(RoundedCornerShape(100.dp))
                                    .clickable { customerNameText = name }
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
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Payment Mode selector
            Text(
                text = "Payment Mode",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                PaymentMode.entries.forEach { mode ->
                    val isSelected = mode == selectedPaymentMode
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) {
                            MaterialTheme.colorScheme.primaryContainer
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f)
                        },
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else financialColors.cardBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedPaymentMode = mode }
                            .testTag("payment_mode_${mode.id.lowercase()}")
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = mode.icon,
                                contentDescription = mode.label,
                                tint = if (isSelected) {
                                    MaterialTheme.colorScheme.primary
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = mode.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) {
                                    MaterialTheme.colorScheme.onPrimaryContainer
                                } else {
                                    MaterialTheme.colorScheme.onSurfaceVariant
                                },
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(18.dp))

            // Optional Note with quick Hinglish suggestions
            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it.take(120) },
                label = { Text("Note (Optional)") },
                placeholder = { Text("e.g., Doodh, Bijli bill, Monthly Salary") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("entry_note_input")
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                selectedCategory.suggestedNotes.forEach { suggestion ->
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .clickable { noteText = suggestion }
                    ) {
                        Text(
                            text = suggestion,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(22.dp))

            // Primary Save Button
            Button(
                onClick = {
                    val paise = IndianFormatUtils.parseRupeeInputToPaise(amountText)
                    if (paise == null || paise <= 0L) {
                        amountError = "Please enter a valid amount in ₹"
                        return@Button
                    }
                    onSave(
                        editingTransaction?.id ?: 0L,
                        selectedType,
                        paise,
                        selectedCategory,
                        selectedPaymentMode,
                        pickedYear,
                        pickedMonth,
                        pickedDay,
                        noteText,
                        customerNameText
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
                    .testTag("save_entry_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Check,
                    contentDescription = null,
                    modifier = Modifier.size(20.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (editingTransaction == null) {
                        "Save ${selectedType.hinglishLabel}"
                    } else {
                        "Update Entry"
                    },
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
            DatePicker(state = datePickerState)
        }
    }

    if (showDeleteConfirm && editingTransaction != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete this entry?") },
            text = {
                Text(
                    "Remove ${IndianFormatUtils.formatInr(editingTransaction.amountPaise)} " +
                        "(${editingTransaction.category.shortName}) from your ledger?"
                )
            },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(editingTransaction.id)
                    }
                ) {
                    Text("Delete", color = financialColors.danger)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun TypeSwitchButton(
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
private fun QuickDateChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) {
            MaterialTheme.colorScheme.primaryContainer
        } else {
            MaterialTheme.colorScheme.surfaceVariant
        },
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) {
                MaterialTheme.colorScheme.onPrimaryContainer
            } else {
                MaterialTheme.colorScheme.onSurfaceVariant
            },
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 12.dp)
        )
    }
}

private fun sanitizeDecimalInput(raw: String): String {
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
