package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.MilkPricingMode
import com.example.model.MilkPurchaseEntry
import com.example.model.MilkPurchasePlan
import com.example.model.MilkSaleStatus
import com.example.model.PaymentMode
import com.example.model.VendorMonthlyMilkPurchaseSummary
import com.example.ui.theme.LocalFinancialColors
import com.example.util.IndianFormatUtils
import com.example.util.YmdDate

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditMilkPurchasePlanSheet(
    editingPlan: MilkPurchasePlan?,
    onDismiss: () -> Unit,
    onSave: (
        existingId: Long,
        vendorName: String,
        itemName: String,
        unitLabel: String,
        defaultQuantity: Double,
        defaultRatePaise: Long,
        paymentMode: PaymentMode,
        autoAddToExpense: Boolean,
        startDate: YmdDate,
        pricingMode: MilkPricingMode,
        defaultFat: Double,
        ratePerFatPaise: Long
    ) -> Unit,
    onDelete: (Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val financialColors = LocalFinancialColors.current
    val today = IndianFormatUtils.todayYmd()

    var vendorName by remember(editingPlan) { mutableStateOf(editingPlan?.vendorName ?: "") }
    var itemName by remember(editingPlan) { mutableStateOf(editingPlan?.itemName ?: "Buffalo Milk") }
    var unitLabel by remember(editingPlan) { mutableStateOf(editingPlan?.unitLabel ?: "kg") }
    var pricingMode by remember(editingPlan) {
        mutableStateOf(editingPlan?.pricingMode ?: MilkPricingMode.FIXED)
    }
    var qtyText by remember(editingPlan) {
        mutableStateOf(
            if (editingPlan != null) IndianFormatUtils.quantityToEditableString(editingPlan.defaultQuantity) else "1"
        )
    }
    var rateText by remember(editingPlan) {
        mutableStateOf(
            if (editingPlan != null) IndianFormatUtils.paiseToEditableString(editingPlan.effectiveDefaultRatePaise()) else "70"
        )
    }
    var fatText by remember(editingPlan) {
        mutableStateOf(
            if (editingPlan != null && editingPlan.defaultFat > 0.0) {
                IndianFormatUtils.formatFat(editingPlan.defaultFat)
            } else {
                "8"
            }
        )
    }
    var ratePerFatText by remember(editingPlan) {
        mutableStateOf(
            if (editingPlan != null && editingPlan.ratePerFatPaise > 0L) {
                IndianFormatUtils.paiseToEditableString(editingPlan.ratePerFatPaise)
            } else {
                "9"
            }
        )
    }
    var paymentMode by remember(editingPlan) { mutableStateOf(editingPlan?.paymentMode ?: PaymentMode.CASH) }
    var autoAddToExpense by remember(editingPlan) { mutableStateOf(editingPlan?.autoAddToExpense ?: true) }
    var startDate by remember(editingPlan) {
        mutableStateOf(
            if (editingPlan != null) YmdDate(editingPlan.startYear, editingPlan.startMonth, editingPlan.startDay)
            else today
        )
    }
    var showStartDatePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val parsedQty = IndianFormatUtils.parseQuantityInput(qtyText)
    val parsedFat = IndianFormatUtils.parseFatInput(fatText)
    val parsedRatePerFat = IndianFormatUtils.parseRupeeInputToPaise(ratePerFatText)
    val effectiveRatePaise = if (pricingMode == MilkPricingMode.FAT) {
        if (parsedFat != null && parsedRatePerFat != null) {
            IndianFormatUtils.computeFatRatePerUnitPaise(parsedFat, parsedRatePerFat)
        } else null
    } else {
        IndianFormatUtils.parseRupeeInputToPaise(rateText)
    }
    val previewDailyPaise = if (parsedQty != null && effectiveRatePaise != null) {
        IndianFormatUtils.computeSaleAmountPaise(parsedQty, effectiveRatePaise)
    } else 0L

    val canSave = parsedQty != null && effectiveRatePaise != null && effectiveRatePaise > 0L

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = if (editingPlan == null) "Regular Doodh Kharid" else "Edit Doodh Plan",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Roj kitna doodh kharidte hain set karein",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close")
                }
            }

            OutlinedTextField(
                value = vendorName,
                onValueChange = { vendorName = it.take(80) },
                label = { Text("Doodhwala / Dairy ka Naam") },
                placeholder = { Text("e.g. Ramesh Doodhwala, Mother Dairy") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("milk_purchase_vendor_input")
            )

            // Item presets
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Item",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf("Buffalo Milk", "Cow Milk", "Packet Milk", "Dahi", "Paneer").forEach { preset ->
                        val selected = itemName.equals(preset, ignoreCase = true)
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .clickable { itemName = preset }
                        ) {
                            Text(
                                text = preset,
                                style = MaterialTheme.typography.labelMedium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }
            }

            // Fix Rate vs Fat Rate toggle
            MilkPricingModeToggle(
                selectedMode = pricingMode,
                unitLabel = unitLabel,
                onModeSelected = { pricingMode = it },
                testTagPrefix = "milk_purchase_plan_pricing"
            )

            // Unit & Daily Quantity + Rate (or Fat Rate)
            if (pricingMode == MilkPricingMode.FIXED) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it.take(8) },
                        label = { Text("Roj Qty ($unitLabel)") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("milk_purchase_qty_input")
                    )
                    OutlinedTextField(
                        value = rateText,
                        onValueChange = { rateText = it.take(8) },
                        label = { Text("Fix Rate ₹ / $unitLabel") },
                        prefix = { Text("₹") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("milk_purchase_rate_input")
                    )
                }
            } else {
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = { qtyText = it.take(8) },
                    label = { Text("Roj Qty ($unitLabel)") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("milk_purchase_qty_input")
                )

                FatRateInputsSection(
                    fatText = fatText,
                    ratePerFatText = ratePerFatText,
                    unitLabel = unitLabel,
                    fatFieldLabel = "Default Fat (फेट)",
                    onFatChange = { fatText = it },
                    onRatePerFatChange = { ratePerFatText = it },
                    testTagPrefix = "milk_purchase_plan"
                )
            }

            // Quick quantity & unit chips
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                listOf("0.5", "1", "1.5", "2", "2.5", "3").forEach { q ->
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = MaterialTheme.colorScheme.surfaceVariant,
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .clickable { qtyText = q }
                    ) {
                        Text(
                            text = "$q $unitLabel",
                            style = MaterialTheme.typography.labelMedium,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.width(4.dp))
                listOf("kg", "L", "pkt").forEach { u ->
                    val selected = unitLabel == u
                    Surface(
                        shape = RoundedCornerShape(100.dp),
                        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surface,
                        border = BorderStroke(1.dp, if (selected) MaterialTheme.colorScheme.primary else financialColors.cardBorder),
                        modifier = Modifier
                            .clip(RoundedCornerShape(100.dp))
                            .clickable { unitLabel = u }
                    ) {
                        Text(
                            text = u,
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.Bold,
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp)
                        )
                    }
                }
            }

            if (previewDailyPaise > 0L) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Roj ka Doodh Hisab",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                        Text(
                            text = "${IndianFormatUtils.formatInr(previewDailyPaise)} / din",
                            style = MaterialTheme.typography.titleMedium,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }
            }

            // Payment mode
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Payment Mode",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PaymentMode.entries.forEach { mode ->
                        val selected = paymentMode == mode
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { paymentMode = mode }
                        ) {
                            Text(
                                text = mode.shortLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 9.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }
            }

            // Auto Daily Kharcha Toggle
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (autoAddToExpense) {
                    financialColors.incomeContainer.copy(alpha = 0.7f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                },
                border = BorderStroke(
                    1.dp,
                    if (autoAddToExpense) financialColors.income.copy(alpha = 0.35f) else financialColors.cardBorder
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Sync,
                        contentDescription = null,
                        tint = if (autoAddToExpense) financialColors.income else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Roj Auto Udhar Update",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Har din apne aap Doodh Udhar (Dena Hai) me judta rahega — Hisab Kharcha me paisa dene par jayega",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = autoAddToExpense,
                        onCheckedChange = { autoAddToExpense = it },
                        modifier = Modifier.testTag("milk_purchase_auto_switch")
                    )
                }
            }

            // Start date selector
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, financialColors.cardBorder),
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(14.dp))
                    .clickable { showStartDatePicker = true }
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = "Shuru Tarikh (Start Date)",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Text(
                        text = IndianFormatUtils.formatFullDate(startDate.year, startDate.month, startDate.day),
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                if (editingPlan != null) {
                    OutlinedButton(
                        onClick = { showDeleteConfirm = true },
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.outlinedButtonColors(contentColor = MaterialTheme.colorScheme.error),
                        modifier = Modifier.testTag("delete_milk_purchase_plan_button")
                    ) {
                        Icon(Icons.Rounded.DeleteOutline, contentDescription = "Delete plan", modifier = Modifier.size(18.dp))
                    }
                }

                Button(
                    onClick = {
                        val qty = parsedQty ?: return@Button
                        val rate = effectiveRatePaise ?: return@Button
                        onSave(
                            editingPlan?.id ?: 0L,
                            vendorName.trim().ifBlank { "Regular Doodhwala" },
                            itemName.trim().ifBlank { "Buffalo Milk" },
                            unitLabel,
                            qty,
                            rate,
                            paymentMode,
                            autoAddToExpense,
                            startDate,
                            pricingMode,
                            if (pricingMode == MilkPricingMode.FAT) (parsedFat ?: 0.0) else 0.0,
                            if (pricingMode == MilkPricingMode.FAT) (parsedRatePerFat ?: 0L) else 0L
                        )
                    },
                    enabled = canSave,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .weight(1f)
                        .height(50.dp)
                        .testTag("save_milk_purchase_plan_button")
                ) {
                    Text(
                        text = if (editingPlan == null) "Save & Start Auto Udhar" else "Update Plan",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }

    if (showStartDatePicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = IndianFormatUtils.ymdToUtcMillis(startDate.year, startDate.month, startDate.day)
        )
        DatePickerDialog(
            onDismissRequest = { showStartDatePicker = false },
            confirmButton = {
                TextButton(
                    onClick = {
                        pickerState.selectedDateMillis?.let { millis ->
                            startDate = IndianFormatUtils.utcMillisToYmd(millis)
                        }
                        showStartDatePicker = false
                    }
                ) { Text("Select") }
            },
            dismissButton = {
                TextButton(onClick = { showStartDatePicker = false }) { Text("Cancel") }
            }
        ) {
            DatePicker(state = pickerState)
        }
    }

    if (showDeleteConfirm && editingPlan != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Regular Doodh Plan?") },
            text = { Text("${editingPlan.vendorName} ka auto daily doodh plan delete ho jayega. Purane Hisab entries safe rahenge.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(editingPlan.id)
                    }
                ) {
                    Text("Delete", color = MaterialTheme.colorScheme.error)
                }
            },
            dismissButton = {
                TextButton(onClick = { showDeleteConfirm = false }) { Text("Cancel") }
            }
        )
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditDailyMilkPurchaseSheet(
    plan: MilkPurchasePlan,
    date: YmdDate,
    existingEntry: MilkPurchaseEntry?,
    allEntriesForPlan: List<MilkPurchaseEntry> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (
        savedDate: YmdDate,
        status: MilkSaleStatus,
        quantity: Double,
        ratePaise: Long,
        paymentMode: PaymentMode,
        note: String,
        pricingMode: MilkPricingMode,
        fatValue: Double,
        ratePerFatPaise: Long
    ) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val financialColors = LocalFinancialColors.current

    var selectedDate by remember(plan.id, date) { mutableStateOf(date) }
    val currentEntry = remember(selectedDate, allEntriesForPlan, existingEntry, date) {
        allEntriesForPlan.firstOrNull {
            it.year == selectedDate.year && it.month == selectedDate.month && it.day == selectedDate.day
        } ?: if (selectedDate == date) existingEntry else null
    }

    var status by remember(selectedDate, currentEntry) {
        mutableStateOf(currentEntry?.status ?: MilkSaleStatus.DELIVERED)
    }
    var pricingMode by remember(selectedDate, currentEntry, plan) {
        mutableStateOf(currentEntry?.pricingMode ?: plan.pricingMode)
    }
    var qtyText by remember(selectedDate, currentEntry, plan) {
        val initialQty = if (currentEntry != null && currentEntry.status == MilkSaleStatus.DELIVERED && currentEntry.quantity > 0.0) {
            currentEntry.quantity
        } else {
            plan.defaultQuantity
        }
        mutableStateOf(IndianFormatUtils.quantityToEditableString(initialQty))
    }
    var rateText by remember(selectedDate, currentEntry, plan) {
        val initialRate = if (currentEntry != null && currentEntry.ratePaise > 0L) {
            currentEntry.ratePaise
        } else {
            plan.effectiveDefaultRatePaise()
        }
        mutableStateOf(IndianFormatUtils.paiseToEditableString(initialRate))
    }
    var fatText by remember(selectedDate, currentEntry, plan) {
        val initialFat = currentEntry?.fatValue?.takeIf { it > 0.0 }
            ?: plan.defaultFat.takeIf { it > 0.0 }
            ?: 8.0
        mutableStateOf(IndianFormatUtils.formatFat(initialFat))
    }
    var ratePerFatText by remember(selectedDate, currentEntry, plan) {
        val initialRpf = currentEntry?.ratePerFatPaise?.takeIf { it > 0L }
            ?: plan.ratePerFatPaise.takeIf { it > 0L }
            ?: 900L
        mutableStateOf(IndianFormatUtils.paiseToEditableString(initialRpf))
    }
    var paymentMode by remember(selectedDate, currentEntry, plan) {
        mutableStateOf(currentEntry?.paymentMode ?: plan.paymentMode)
    }
    var note by remember(selectedDate, currentEntry) {
        mutableStateOf(currentEntry?.note ?: "")
    }

    val parsedQty = IndianFormatUtils.parseQuantityInput(qtyText)
    val parsedFat = IndianFormatUtils.parseFatInput(fatText)
    val parsedRatePerFat = IndianFormatUtils.parseRupeeInputToPaise(ratePerFatText)
    val effectiveRate = if (pricingMode == MilkPricingMode.FAT) {
        if (parsedFat != null && parsedRatePerFat != null) {
            IndianFormatUtils.computeFatRatePerUnitPaise(parsedFat, parsedRatePerFat)
        } else null
    } else {
        IndianFormatUtils.parseRupeeInputToPaise(rateText)
    }
    val previewTotalPaise = if (status == MilkSaleStatus.DELIVERED && parsedQty != null && effectiveRate != null) {
        IndianFormatUtils.computeSaleAmountPaise(parsedQty, effectiveRate)
    } else 0L

    val canSave = status == MilkSaleStatus.ABSENT || (parsedQty != null && effectiveRate != null && effectiveRate > 0L)
    val shortDateLabel = IndianFormatUtils.formatShortDate(selectedDate.year, selectedDate.month, selectedDate.day)
    val savedSummaryForDate = when {
        currentEntry == null -> "Is date par koi entry nahi hai"
        currentEntry.status == MilkSaleStatus.ABSENT -> "Abhi save: Absent (₹0)"
        else -> "Abhi save: ${IndianFormatUtils.formatQty(currentEntry.quantity, currentEntry.unitLabel)} × ${IndianFormatUtils.formatInr(currentEntry.ratePaise)} (${IndianFormatUtils.formatInr(currentEntry.totalAmountPaise)})"
    }

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding(),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = plan.vendorName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${plan.itemName} · Regular ${IndianFormatUtils.formatQty(plan.defaultQuantity, plan.unitLabel)} @ ${IndianFormatUtils.formatInr(plan.effectiveDefaultRatePaise())}/${plan.unitLabel}",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close")
                }
            }

            DailyMilkDateSelectorCard(
                selectedDate = selectedDate,
                savedSummaryText = savedSummaryForDate,
                helperHint = "Sirf $shortDateLabel ka doodh badlega — roj ka regular ${IndianFormatUtils.formatQty(plan.defaultQuantity, plan.unitLabel)} same rahega.",
                onDateChange = { selectedDate = it },
                testTagPrefix = "milk_purchase_edit_date"
            )

            // Present vs Absent toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val isPresent = status == MilkSaleStatus.DELIVERED
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isPresent) financialColors.income else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { status = MilkSaleStatus.DELIVERED }
                        .testTag("edit_purchase_status_present")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = if (isPresent) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Liya (Present)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (isPresent) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }

                val isAbsent = status == MilkSaleStatus.ABSENT
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (isAbsent) financialColors.expense else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { status = MilkSaleStatus.ABSENT }
                        .testTag("edit_purchase_status_absent")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = if (isAbsent) Color.White else MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Absent (Nahi Liya)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (isAbsent) Color.White else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            if (status == MilkSaleStatus.DELIVERED) {
                MilkPricingModeToggle(
                    selectedMode = pricingMode,
                    unitLabel = plan.unitLabel,
                    onModeSelected = { pricingMode = it },
                    testTagPrefix = "edit_purchase_pricing"
                )

                if (pricingMode == MilkPricingMode.FIXED) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        OutlinedTextField(
                            value = qtyText,
                            onValueChange = { qtyText = it.take(8) },
                            label = { Text("Qty (${plan.unitLabel})") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("edit_purchase_qty_input")
                        )
                        OutlinedTextField(
                            value = rateText,
                            onValueChange = { rateText = it.take(8) },
                            label = { Text("Fix Rate ₹ / ${plan.unitLabel}") },
                            prefix = { Text("₹") },
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("edit_purchase_rate_input")
                        )
                    }
                } else {
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = { qtyText = it.take(8) },
                        label = { Text("Qty (${plan.unitLabel})") },
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        singleLine = true,
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("edit_purchase_qty_input")
                    )

                    FatRateInputsSection(
                        fatText = fatText,
                        ratePerFatText = ratePerFatText,
                        unitLabel = plan.unitLabel,
                        fatFieldLabel = "Aaj Fat Aaye (फेट)",
                        onFatChange = { fatText = it },
                        onRatePerFatChange = { ratePerFatText = it },
                        testTagPrefix = "edit_purchase"
                    )
                }

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    listOf(0.5, 1.0, 1.5, 2.0, 2.5, 3.0, 4.0, 5.0).forEach { q ->
                        val label = IndianFormatUtils.formatQty(q, plan.unitLabel)
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .clickable { qtyText = IndianFormatUtils.quantityToEditableString(q) }
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
                            )
                        }
                    }
                }

                // Payment Mode
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    PaymentMode.entries.forEach { mode ->
                        val selected = paymentMode == mode
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { paymentMode = mode }
                        ) {
                            Text(
                                text = mode.shortLabel,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 9.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = financialColors.incomeContainer.copy(alpha = 0.72f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Is Din ka Doodh Udhar",
                                style = MaterialTheme.typography.labelLarge,
                                color = financialColors.onIncomeContainer
                            )
                            Text(
                                text = "Doodh Udhar (Dena Hai) me save hoga — Chukta par Kharcha me jayega",
                                style = MaterialTheme.typography.bodySmall,
                                color = financialColors.onIncomeContainer.copy(alpha = 0.8f)
                            )
                        }
                        Text(
                            text = IndianFormatUtils.formatInr(previewTotalPaise),
                            style = MaterialTheme.typography.titleLarge,
                            fontWeight = FontWeight.Bold,
                            color = financialColors.income
                        )
                    }
                }
            } else {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = financialColors.expenseContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Absent mark karne par is din ka doodh Udhar me nahi judega (₹0).",
                        style = MaterialTheme.typography.bodySmall,
                        color = financialColors.onExpenseContainer,
                        modifier = Modifier.padding(14.dp)
                    )
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it.take(160) },
                label = { Text("Note (Optional)") },
                placeholder = { Text(if (status == MilkSaleStatus.ABSENT) "e.g. Ghar par nahi the" else "e.g. Sirf subah liya") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.fillMaxWidth()
            )

            Button(
                onClick = {
                    if (status == MilkSaleStatus.ABSENT) {
                        onSave(
                            selectedDate,
                            MilkSaleStatus.ABSENT,
                            0.0,
                            effectiveRate ?: plan.effectiveDefaultRatePaise(),
                            paymentMode,
                            note,
                            pricingMode,
                            if (pricingMode == MilkPricingMode.FAT) (parsedFat ?: 0.0) else 0.0,
                            if (pricingMode == MilkPricingMode.FAT) (parsedRatePerFat ?: 0L) else 0L
                        )
                    } else {
                        val q = parsedQty ?: return@Button
                        val r = effectiveRate ?: return@Button
                        onSave(
                            selectedDate,
                            MilkSaleStatus.DELIVERED,
                            q,
                            r,
                            paymentMode,
                            note,
                            pricingMode,
                            if (pricingMode == MilkPricingMode.FAT) (parsedFat ?: 0.0) else 0.0,
                            if (pricingMode == MilkPricingMode.FAT) (parsedRatePerFat ?: 0L) else 0L
                        )
                    }
                },
                enabled = canSave,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_daily_milk_purchase_button")
            ) {
                Text(
                    text = if (status == MilkSaleStatus.ABSENT) "Mark Absent ($shortDateLabel)" else "Save ($shortDateLabel) & Update Udhar",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            Spacer(modifier = Modifier.height(12.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun VendorMonthlyMilkPurchaseBillSheet(
    plan: MilkPurchasePlan,
    initialYear: Int,
    initialMonth: Int,
    remainingUdharPaise: Long,
    totalPaidPaise: Long = 0L,
    buildSummary: (MilkPurchasePlan, Int, Int) -> VendorMonthlyMilkPurchaseSummary,
    onDismiss: () -> Unit,
    onShareExcel: (VendorMonthlyMilkPurchaseSummary) -> Unit,
    onSharePdf: (VendorMonthlyMilkPurchaseSummary) -> Unit,
    onShareBill: (VendorMonthlyMilkPurchaseSummary) -> Unit,
    onPayUdhar: (MilkPurchasePlan, Long) -> Unit,
    onEditEntry: (MilkPurchaseEntry) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val financialColors = LocalFinancialColors.current

    var viewYear by remember(plan.id, initialYear) { mutableIntStateOf(initialYear) }
    var viewMonth by remember(plan.id, initialMonth) { mutableIntStateOf(initialMonth) }

    val summary = buildSummary(plan, viewYear, viewMonth)
    val monthLabel = IndianFormatUtils.formatMonthYear(viewYear, viewMonth)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 28.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "${plan.vendorName} — Monthly Hisab",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val regularRateDesc = if (plan.pricingMode == MilkPricingMode.FAT && plan.defaultFat > 0.0 && plan.ratePerFatPaise > 0L) {
                        IndianFormatUtils.formatFatRateSummary(plan.defaultFat, plan.ratePerFatPaise, plan.unitLabel)
                    } else {
                        "${IndianFormatUtils.formatInr(plan.effectiveDefaultRatePaise())}/${plan.unitLabel}"
                    }
                    Text(
                        text = "${plan.itemName} · Regular ${IndianFormatUtils.formatQty(plan.defaultQuantity, plan.unitLabel)} @ $regularRateDesc",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(Icons.Rounded.Close, contentDescription = "Close")
                }
            }

            // Month switcher
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 4.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    IconButton(
                        onClick = {
                            if (viewMonth == 1) {
                                viewMonth = 12
                                viewYear -= 1
                            } else {
                                viewMonth -= 1
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous month")
                    }
                    Text(
                        text = monthLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold
                    )
                    IconButton(
                        onClick = {
                            if (viewMonth == 12) {
                                viewMonth = 1
                                viewYear += 1
                            } else {
                                viewMonth += 1
                            }
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next month")
                    }
                }
            }

            // Monthly KPI + Kul Baki Udhar (Dena Hai)
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column {
                            Text(
                                text = "Month Total Kharid",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = IndianFormatUtils.formatInr(summary.totalAmountPaise),
                                style = MaterialTheme.typography.headlineMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.primary
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = IndianFormatUtils.formatQty(summary.totalQuantity, plan.unitLabel),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${summary.presentDays} Liya · ${summary.absentDays} Absent",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }

                    if (remainingUdharPaise > 0L || totalPaidPaise > 0L) {
                        HorizontalDivider(color = MaterialTheme.colorScheme.primary.copy(alpha = 0.2f))
                        if (totalPaidPaise > 0L) {
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text(
                                    text = "Kul Diya (Paid)",
                                    style = MaterialTheme.typography.labelMedium,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = IndianFormatUtils.formatInr(totalPaidPaise),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = financialColors.income
                                )
                            }
                        }
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = if (remainingUdharPaise > 0L) "Kul Baki Udhar (Dena Hai)" else "Udhar Status",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = if (remainingUdharPaise > 0L) financialColors.expense else financialColors.income
                            )
                            Text(
                                text = if (remainingUdharPaise > 0L) IndianFormatUtils.formatInr(remainingUdharPaise) else "Poora Chukta ✓",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = if (remainingUdharPaise > 0L) financialColors.expense else financialColors.income
                            )
                        }
                    }
                }
            }

            // PDF Share + Excel Share + Text Share
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onSharePdf(summary) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFFB91C1C),
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("vendor_bill_pdf_button")
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("PDF Share", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                }

                Button(
                    onClick = { onShareExcel(summary) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("vendor_bill_excel_button")
                ) {
                    Icon(Icons.Rounded.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Excel Share", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                }

                OutlinedButton(
                    onClick = { onShareBill(summary) },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 10.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(0.62f)
                        .testTag("vendor_bill_share_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = "Share bill text", modifier = Modifier.size(16.dp))
                }
            }

            // Pay Udhar (Chukta) -> Auto Kharcha in Hisab
            if (remainingUdharPaise > 0L) {
                Button(
                    onClick = { onPayUdhar(plan, remainingUdharPaise) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = financialColors.income,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("vendor_bill_chukta_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalanceWallet,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Chukta Karein (${IndianFormatUtils.formatInr(remainingUdharPaise)}) · Kharcha me Jode",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            HorizontalDivider()

            Column {
                Text(
                    text = "Date-wise Kharid (${summary.entries.size} days)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "Kisi bhi date par tap karke Qty/Rate update karein",
                    style = MaterialTheme.typography.labelSmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            if (summary.entries.isEmpty()) {
                Text(
                    text = "$monthLabel me abhi koi entry save nahi hui hai.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(vertical = 12.dp)
                )
            } else {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    summary.entries.sortedByDescending { it.day }.forEach { entry ->
                        val isAbsent = entry.status == MilkSaleStatus.ABSENT
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = if (isAbsent) {
                                financialColors.dangerContainer.copy(alpha = 0.65f)
                            } else {
                                MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                            },
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onEditEntry(entry) }
                        ) {
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = IndianFormatUtils.formatFullDate(entry.year, entry.month, entry.day),
                                        style = MaterialTheme.typography.labelLarge,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                    Text(
                                        text = if (isAbsent) {
                                            "Absent${if (entry.note.isNotBlank()) " · ${entry.note}" else ""}"
                                        } else {
                                            val fatTag = if (entry.pricingMode == MilkPricingMode.FAT && entry.fatValue > 0.0 && entry.ratePerFatPaise > 0L) {
                                                " (${IndianFormatUtils.formatFat(entry.fatValue)} Fat × ${IndianFormatUtils.formatInr(entry.ratePerFatPaise)})"
                                            } else ""
                                            "${IndianFormatUtils.formatQty(entry.quantity, entry.unitLabel)} × ${IndianFormatUtils.formatInr(entry.ratePaise)}$fatTag${if (entry.note.isNotBlank()) " · ${entry.note}" else ""}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isAbsent) financialColors.danger else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                                ) {
                                    Text(
                                        text = if (isAbsent) "Absent" else IndianFormatUtils.formatInr(entry.totalAmountPaise),
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.Bold,
                                        color = if (isAbsent) financialColors.danger else financialColors.expense
                                    )
                                    Icon(
                                        imageVector = Icons.Rounded.Edit,
                                        contentDescription = "Edit date entry",
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant,
                                        modifier = Modifier.size(16.dp)
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}
