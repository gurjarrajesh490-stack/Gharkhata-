package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.rounded.CalendarToday
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.ShoppingBag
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
import androidx.compose.material3.OutlinedButton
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
import com.example.model.HouseholdCategory
import com.example.model.NextDayPlanItem
import com.example.model.PaymentMode
import com.example.ui.theme.LocalFinancialColors
import com.example.util.IndianFormatUtils

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun AddEditNextDayPlanSheet(
    editingItem: NextDayPlanItem?,
    onDismiss: () -> Unit,
    onSave: (
        existingId: Long,
        title: String,
        category: HouseholdCategory,
        paymentMode: PaymentMode,
        planYear: Int,
        planMonth: Int,
        planDay: Int,
        estimatedAmountPaise: Long,
        note: String
    ) -> Unit,
    onDelete: (Long) -> Unit
) {
    val financialColors = LocalFinancialColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val today = remember { IndianFormatUtils.todayYmd() }
    val tomorrow = remember { IndianFormatUtils.tomorrowYmd() }

    var titleText by remember { mutableStateOf(editingItem?.title ?: "") }
    var selectedCategory by remember { mutableStateOf(editingItem?.category ?: HouseholdCategory.GROCERIES) }
    var selectedPaymentMode by remember { mutableStateOf(editingItem?.paymentMode ?: PaymentMode.UPI) }
    var pickedYear by remember { mutableIntStateOf(editingItem?.planYear ?: tomorrow.year) }
    var pickedMonth by remember { mutableIntStateOf(editingItem?.planMonth ?: tomorrow.month) }
    var pickedDay by remember { mutableIntStateOf(editingItem?.planDay ?: tomorrow.day) }
    var estimateText by remember {
        mutableStateOf(
            editingItem?.takeIf { it.estimatedAmountPaise > 0L }
                ?.let { IndianFormatUtils.paiseToEditableString(it.estimatedAmountPaise) } ?: ""
        )
    }
    var noteText by remember { mutableStateOf(editingItem?.note ?: "") }
    var titleError by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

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
                        text = if (editingItem == null) "Next Day Plan" else "Edit Plan Item",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Ghar ke liye kya lana hai — laane par kharcha auto-add hoga",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    if (editingItem != null) {
                        IconButton(onClick = { showDeleteConfirm = true }) {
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

            OutlinedTextField(
                value = titleText,
                onValueChange = {
                    titleText = it.take(100)
                    titleError = null
                },
                label = { Text("Kya lana hai? (Item Name)") },
                placeholder = { Text("e.g., Sabzi, Doodh 2L, Atta, Gas Cylinder") },
                leadingIcon = { Icon(Icons.Rounded.ShoppingBag, contentDescription = null) },
                singleLine = true,
                isError = titleError != null,
                supportingText = {
                    if (titleError != null) {
                        Text(titleError!!, color = MaterialTheme.colorScheme.error)
                    }
                },
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("plan_title_input")
            )

            Spacer(modifier = Modifier.height(6.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    "Sabzi" to HouseholdCategory.GROCERIES,
                    "Doodh" to HouseholdCategory.MILK_DAILY,
                    "Atta / Rashan" to HouseholdCategory.GROCERIES,
                    "Fruits" to HouseholdCategory.GROCERIES,
                    "Gas Cylinder" to HouseholdCategory.UTILITIES,
                    "Dawai" to HouseholdCategory.MEDICAL,
                    "Petrol" to HouseholdCategory.TRANSPORT
                ).forEach { (itemLabel, suggestedCat) ->
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .clickable {
                                titleText = itemLabel
                                selectedCategory = suggestedCat
                                titleError = null
                            }
                    ) {
                        Text(
                            text = itemLabel,
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Plan Date: Kal (Tomorrow) default or Aaj (Today)
            Text(
                text = "Plan Date",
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
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarToday,
                            contentDescription = "Choose plan date",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = IndianFormatUtils.formatFullDate(pickedYear, pickedMonth, pickedDay),
                            style = MaterialTheme.typography.titleSmall,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                val isTomorrow = pickedYear == tomorrow.year && pickedMonth == tomorrow.month && pickedDay == tomorrow.day
                PlanDateChip("Kal", isTomorrow) {
                    pickedYear = tomorrow.year
                    pickedMonth = tomorrow.month
                    pickedDay = tomorrow.day
                }
                val isToday = pickedYear == today.year && pickedMonth == today.month && pickedDay == today.day
                PlanDateChip("Aaj", isToday) {
                    pickedYear = today.year
                    pickedMonth = today.month
                    pickedDay = today.day
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Text(
                text = "Kharcha Category",
                style = MaterialTheme.typography.labelLarge,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(8.dp))
            FlowRow(
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                HouseholdCategory.expenseCategories.forEach { category ->
                    val isSelected = category == selectedCategory
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = if (isSelected) category.accentColor.copy(alpha = 0.16f) else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) category.accentColor else financialColors.cardBorder
                        ),
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedCategory = category }
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = category.icon,
                                contentDescription = null,
                                tint = category.accentColor,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = category.shortName,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = MaterialTheme.colorScheme.onSurface,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            // Optional Estimate (since exact price isn't known before buying!)
            OutlinedTextField(
                value = estimateText,
                onValueChange = { estimateText = filterPlanDecimal(it) },
                label = { Text("Andaza Price in ₹ (Optional)") },
                placeholder = { Text("Khali chhod sakte hain — laane ke baad update karein") },
                prefix = { Text("₹ ") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it.take(120) },
                label = { Text("Quantity / Note (Optional)") },
                placeholder = { Text("e.g., 2 kg, Amul Gold, Subah lana hai") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(
                    capitalization = KeyboardCapitalization.Sentences,
                    imeAction = ImeAction.Done
                ),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(20.dp))

            Button(
                onClick = {
                    if (titleText.trim().isEmpty()) {
                        titleError = "Kripya saman ka naam likhein"
                        return@Button
                    }
                    val estPaise = IndianFormatUtils.parseRupeeInputToPaise(estimateText) ?: 0L
                    onSave(
                        editingItem?.id ?: 0L,
                        titleText.trim(),
                        selectedCategory,
                        selectedPaymentMode,
                        pickedYear,
                        pickedMonth,
                        pickedDay,
                        estPaise,
                        noteText
                    )
                },
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(54.dp)
                    .testTag("save_plan_button")
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (editingItem == null) "Save Next Day Plan" else "Update Plan",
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

    if (showDeleteConfirm && editingItem != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Remove from plan?") },
            text = { Text("Remove \"${editingItem.title}\" from Next Day Plan? Existing Kharcha records will stay safe.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(editingItem.id)
                    }
                ) { Text("Remove", color = financialColors.danger) }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

/**
 * Sheet shown when marking a planned item as Purchased ("Le Aaye") or updating its final ₹ payment.
 * Always updates the linked Kharcha entry IN PLACE without deleting it.
 */
@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ConfirmPurchasePaymentSheet(
    planItem: NextDayPlanItem,
    onDismiss: () -> Unit,
    onConfirmFinalPrice: (amountPaise: Long, paymentMode: PaymentMode, note: String) -> Unit,
    onMarkBoughtPricePending: (estimatePaise: Long, paymentMode: PaymentMode, note: String) -> Unit
) {
    val financialColors = LocalFinancialColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val initialPaise = when {
        planItem.actualAmountPaise > 0L -> planItem.actualAmountPaise
        planItem.estimatedAmountPaise > 0L -> planItem.estimatedAmountPaise
        else -> 0L
    }
    var amountText by remember(planItem.id) {
        mutableStateOf(
            if (initialPaise > 0L) IndianFormatUtils.paiseToEditableString(initialPaise) else ""
        )
    }
    var selectedPaymentMode by remember(planItem.id) { mutableStateOf(planItem.paymentMode) }
    var noteText by remember(planItem.id) { mutableStateOf(planItem.note) }
    var amountError by remember { mutableStateOf<String?>(null) }

    val parsedPaise = remember(amountText) { IndianFormatUtils.parseRupeeInputToPaise(amountText) }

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
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (planItem.isPurchased) "Update Payment (Auto-Sync)" else "Le Aaye! Kharcha Me Jodein",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "${planItem.title} · ${planItem.category.shortName} (Bina delete kiye auto-update)",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = stringResource(R.string.cd_close))
                }
            }

            Spacer(modifier = Modifier.height(16.dp))

            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = filterPlanDecimal(it)
                    amountError = null
                },
                label = { Text("Kitne ₹ ka aaya? (Final Price)") },
                placeholder = { Text("0") },
                prefix = {
                    Text(
                        text = "₹ ",
                        style = MaterialTheme.typography.headlineMedium,
                        color = financialColors.expense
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
                    } else if (parsedPaise != null) {
                        Text(
                            text = "Kharcha me update hoga: ${IndianFormatUtils.formatInr(parsedPaise)}",
                            color = financialColors.income,
                            fontWeight = FontWeight.Medium
                        )
                    } else {
                        Text("Price abhi nahi pata ho toh neeche 'Remind Later' dabakar notification chalu karein.")
                    }
                },
                keyboardOptions = KeyboardOptions(
                    keyboardType = KeyboardType.Decimal,
                    imeAction = ImeAction.Next
                ),
                shape = RoundedCornerShape(16.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = financialColors.expense,
                    focusedLabelColor = financialColors.expense
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("plan_payment_amount_input")
            )

            Spacer(modifier = Modifier.height(14.dp))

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
                        color = if (isSelected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
                        border = BorderStroke(
                            width = if (isSelected) 1.5.dp else 1.dp,
                            color = if (isSelected) MaterialTheme.colorScheme.primary else financialColors.cardBorder
                        ),
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(12.dp))
                            .clickable { selectedPaymentMode = mode }
                    ) {
                        Column(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 4.dp),
                            horizontalAlignment = Alignment.CenterHorizontally
                        ) {
                            Icon(
                                imageVector = mode.icon,
                                contentDescription = mode.label,
                                tint = if (isSelected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.height(4.dp))
                            Text(
                                text = mode.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (isSelected) FontWeight.Bold else FontWeight.Medium,
                                color = if (isSelected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            OutlinedTextField(
                value = noteText,
                onValueChange = { noteText = it.take(120) },
                label = { Text("Note (Optional)") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Spacer(modifier = Modifier.height(18.dp))

            Button(
                onClick = {
                    val paise = IndianFormatUtils.parseRupeeInputToPaise(amountText)
                    if (paise == null || paise <= 0L) {
                        amountError = "Sahi ₹ price daalein, ya neeche Notification option chunein"
                        return@Button
                    }
                    onConfirmFinalPrice(paise, selectedPaymentMode, noteText)
                },
                shape = RoundedCornerShape(16.dp),
                colors = ButtonDefaults.buttonColors(
                    containerColor = financialColors.income,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("confirm_plan_payment_button")
            ) {
                Icon(Icons.Rounded.Check, contentDescription = null, modifier = Modifier.size(20.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (planItem.isPurchased) "Auto-Update Kharcha Price" else "Save & Auto-Add to Kharcha",
                    style = MaterialTheme.typography.titleSmall
                )
            }

            Spacer(modifier = Modifier.height(10.dp))

            OutlinedButton(
                onClick = {
                    val estOrZero = parsedPaise ?: planItem.estimatedAmountPaise
                    onMarkBoughtPricePending(estOrZero, selectedPaymentMode, noteText)
                },
                shape = RoundedCornerShape(16.dp),
                border = BorderStroke(1.dp, financialColors.warning),
                colors = ButtonDefaults.outlinedButtonColors(contentColor = financialColors.warning),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("plan_notify_later_button")
            ) {
                Icon(Icons.Rounded.NotificationsActive, contentDescription = null, modifier = Modifier.size(18.dp))
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Price Baad Me Daalenge (Notification Chalao)",
                    style = MaterialTheme.typography.labelLarge
                )
            }

            Spacer(modifier = Modifier.height(16.dp))
        }
    }
}

@Composable
private fun PlanDateChip(label: String, selected: Boolean, onClick: () -> Unit) {
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant,
        modifier = Modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelLarge,
            color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
        )
    }
}

private fun filterPlanDecimal(raw: String): String {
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
