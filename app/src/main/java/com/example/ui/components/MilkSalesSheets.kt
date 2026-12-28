package com.example.ui.components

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
import androidx.compose.material.icons.automirrored.rounded.Send
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Phone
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
import androidx.compose.material3.minimumInteractiveComponentSize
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
import com.example.model.CustomerMonthlyMilkSummary
import com.example.model.MilkCustomer
import com.example.model.MilkPaymentDirection
import com.example.model.MilkPricingMode
import com.example.model.MilkSaleEntry
import com.example.model.MilkSaleStatus
import com.example.model.PaymentMode
import com.example.ui.theme.LocalFinancialColors
import com.example.util.IndianFormatUtils
import com.example.util.YmdDate

private val defaultMilkItems = listOf("Buffalo Milk", "Cow Milk", "Dahi", "Ghee", "Paneer")
private val defaultUnits = listOf("kg", "L", "pcs", "pkt")
private val quickQuantities = listOf(0.5, 1.0, 1.5, 2.0, 2.5, 3.0, 4.0, 5.0)
private val quickRatesInr = listOf(60, 65, 70, 75, 80, 90, 100)
internal val quickFatValues = listOf("6", "6.5", "7", "7.5", "8", "9", "10")
internal val quickRatePerFatValues = listOf("7", "8", "8.5", "9", "9.5", "10")

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditMilkCustomerSheet(
    editingCustomer: MilkCustomer?,
    knownCustomerNames: List<String>,
    onDismiss: () -> Unit,
    onSave: (
        existingId: Long,
        customerName: String,
        customerPhone: String,
        itemName: String,
        unitLabel: String,
        defaultQuantity: Double,
        defaultRatePaise: Long,
        pricingMode: MilkPricingMode,
        defaultFat: Double,
        ratePerFatPaise: Long,
        autoAddDaily: Boolean
    ) -> Unit,
    onDelete: (Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val financialColors = LocalFinancialColors.current

    var customerName by remember(editingCustomer) { mutableStateOf(editingCustomer?.customerName ?: "") }
    var customerPhone by remember(editingCustomer) { mutableStateOf(editingCustomer?.customerPhone ?: "") }
    var itemName by remember(editingCustomer) { mutableStateOf(editingCustomer?.itemName ?: "Buffalo Milk") }
    var unitLabel by remember(editingCustomer) { mutableStateOf(editingCustomer?.unitLabel ?: "kg") }
    var pricingMode by remember(editingCustomer) {
        mutableStateOf(editingCustomer?.pricingMode ?: MilkPricingMode.FIXED)
    }
    var qtyText by remember(editingCustomer) {
        mutableStateOf(
            if (editingCustomer != null) {
                IndianFormatUtils.quantityToEditableString(editingCustomer.defaultQuantity)
            } else {
                "1"
            }
        )
    }
    var rateText by remember(editingCustomer) {
        mutableStateOf(
            if (editingCustomer != null && editingCustomer.defaultRatePaise > 0L) {
                IndianFormatUtils.paiseToEditableString(editingCustomer.defaultRatePaise)
            } else {
                "70"
            }
        )
    }
    var fatText by remember(editingCustomer) {
        mutableStateOf(
            if (editingCustomer != null && editingCustomer.defaultFat > 0.0) {
                IndianFormatUtils.formatFat(editingCustomer.defaultFat)
            } else {
                "8"
            }
        )
    }
    var ratePerFatText by remember(editingCustomer) {
        mutableStateOf(
            if (editingCustomer != null && editingCustomer.ratePerFatPaise > 0L) {
                IndianFormatUtils.paiseToEditableString(editingCustomer.ratePerFatPaise)
            } else {
                "9"
            }
        )
    }
    var autoAddDaily by remember(editingCustomer) {
        mutableStateOf(editingCustomer?.autoAddDaily ?: true)
    }
    var errorText by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val parsedQty = IndianFormatUtils.parseQuantityInput(qtyText) ?: 0.0
    val parsedFat = IndianFormatUtils.parseFatInput(fatText) ?: 0.0
    val parsedRatePerFatPaise = IndianFormatUtils.parseRupeeInputToPaise(ratePerFatText) ?: 0L
    val effectiveRatePaise = if (pricingMode == MilkPricingMode.FAT) {
        IndianFormatUtils.computeFatRatePerUnitPaise(parsedFat, parsedRatePerFatPaise)
    } else {
        IndianFormatUtils.parseRupeeInputToPaise(rateText) ?: 0L
    }
    val dailyTotalPaise = IndianFormatUtils.computeSaleAmountPaise(parsedQty, effectiveRatePaise)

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
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (editingCustomer == null) "Add Milk / Item Customer" else "Edit Customer",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (editingCustomer != null) {
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.testTag("delete_milk_customer_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete customer",
                            tint = financialColors.danger
                        )
                    }
                }
            }

            OutlinedTextField(
                value = customerName,
                onValueChange = {
                    customerName = it
                    errorText = null
                },
                label = { Text("Customer Name") },
                placeholder = { Text("e.g. Ramesh Ji, Sharma Ji") },
                leadingIcon = { Icon(Icons.Rounded.PersonOutline, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("milk_customer_name_input")
            )

            if (editingCustomer == null && knownCustomerNames.isNotEmpty()) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    knownCustomerNames.take(8).forEach { suggestion ->
                        QuickSelectChip(
                            label = suggestion,
                            selected = customerName.equals(suggestion, ignoreCase = true),
                            onClick = { customerName = suggestion }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = customerPhone,
                onValueChange = { customerPhone = it },
                label = { Text("WhatsApp / Mobile Number (Optional)") },
                placeholder = { Text("e.g. 9876543210") },
                leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("milk_customer_phone_input")
            )

            // Item name + quick presets
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Item Name",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    defaultMilkItems.forEach { preset ->
                        QuickSelectChip(
                            label = preset,
                            selected = itemName.equals(preset, ignoreCase = true),
                            onClick = { itemName = preset }
                        )
                    }
                }
                OutlinedTextField(
                    value = itemName,
                    onValueChange = { itemName = it },
                    placeholder = { Text("Buffalo Milk / Item") },
                    singleLine = true,
                    keyboardOptions = KeyboardCapitalization.Words.let { KeyboardOptions(capitalization = it) },
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("milk_item_name_input")
                )
            }

            // Unit selection
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                Text(
                    text = "Unit (kg / L / pcs)",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    defaultUnits.forEach { unit ->
                        QuickSelectChip(
                            label = unit,
                            selected = unitLabel.equals(unit, ignoreCase = true),
                            onClick = { unitLabel = unit }
                        )
                    }
                }
            }

            // Rate Type Toggle: Fix Rate vs Fat Rate
            MilkPricingModeToggle(
                selectedMode = pricingMode,
                unitLabel = unitLabel,
                onModeSelected = {
                    pricingMode = it
                    errorText = null
                },
                testTagPrefix = "milk_customer_pricing"
            )

            // Regular Daily Qty + Rate (or Fat Rate inputs)
            if (pricingMode == MilkPricingMode.FIXED) {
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
                        label = { Text("Rozana Qty ($unitLabel)") },
                        placeholder = { Text("e.g. 2") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("milk_default_qty_input")
                    )

                    OutlinedTextField(
                        value = rateText,
                        onValueChange = {
                            rateText = it
                            errorText = null
                        },
                        label = { Text("Fix Rate (₹/$unitLabel)") },
                        placeholder = { Text("e.g. 70") },
                        prefix = { Text("₹") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("milk_default_rate_input")
                    )
                }

                // Quick quantity chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickQuantities.forEach { q ->
                        val qStr = IndianFormatUtils.quantityToEditableString(q)
                        QuickSelectChip(
                            label = "$qStr $unitLabel",
                            selected = qtyText.trim() == qStr,
                            onClick = {
                                qtyText = qStr
                                errorText = null
                            }
                        )
                    }
                }

                // Quick rate chips
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickRatesInr.forEach { r ->
                        val rStr = r.toString()
                        QuickSelectChip(
                            label = "₹$rStr/$unitLabel",
                            selected = rateText.trim() == rStr,
                            onClick = {
                                rateText = rStr
                                errorText = null
                            }
                        )
                    }
                }
            } else {
                OutlinedTextField(
                    value = qtyText,
                    onValueChange = {
                        qtyText = it
                        errorText = null
                    },
                    label = { Text("Rozana Qty ($unitLabel)") },
                    placeholder = { Text("e.g. 2") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("milk_default_qty_input")
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickQuantities.forEach { q ->
                        val qStr = IndianFormatUtils.quantityToEditableString(q)
                        QuickSelectChip(
                            label = "$qStr $unitLabel",
                            selected = qtyText.trim() == qStr,
                            onClick = {
                                qtyText = qStr
                                errorText = null
                            }
                        )
                    }
                }

                FatRateInputsSection(
                    fatText = fatText,
                    ratePerFatText = ratePerFatText,
                    unitLabel = unitLabel,
                    fatFieldLabel = "Default Fat (फेट)",
                    onFatChange = {
                        fatText = it
                        errorText = null
                    },
                    onRatePerFatChange = {
                        ratePerFatText = it
                        errorText = null
                    },
                    testTagPrefix = "milk_customer"
                )
            }

            // Live Rozana Total Preview
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 11.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "Rozana Same Hisab",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Text(
                        text = "${IndianFormatUtils.formatQty(parsedQty, unitLabel)} × ${IndianFormatUtils.formatInr(effectiveRatePaise)} = ${IndianFormatUtils.formatInr(dailyTotalPaise)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
                    )
                }
            }

            // Auto Daily Add Switch
            Surface(
                shape = RoundedCornerShape(16.dp),
                color = if (autoAddDaily) {
                    financialColors.incomeContainer.copy(alpha = 0.7f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.6f)
                },
                border = BorderStroke(
                    1.dp,
                    if (autoAddDaily) financialColors.income.copy(alpha = 0.35f) else financialColors.cardBorder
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
                        tint = if (autoAddDaily) financialColors.income else MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.size(20.dp)
                    )
                    Spacer(modifier = Modifier.width(10.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "Roj Auto Jode (Auto Daily)",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Text(
                            text = "Jab tak aap Absent ya Update na karein, roj same doodh apne aap judta rahega",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Switch(
                        checked = autoAddDaily,
                        onCheckedChange = { autoAddDaily = it },
                        modifier = Modifier.testTag("milk_customer_auto_switch")
                    )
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
                    val cleanName = customerName.trim()
                    val q = IndianFormatUtils.parseQuantityInput(qtyText)
                    if (cleanName.isEmpty()) {
                        errorText = "Customer ka naam likhein"
                    } else if (q == null || q <= 0.0) {
                        errorText = "Sahi quantity ($unitLabel) daalein"
                    } else if (pricingMode == MilkPricingMode.FAT) {
                        val f = IndianFormatUtils.parseFatInput(fatText)
                        val rpf = IndianFormatUtils.parseRupeeInputToPaise(ratePerFatText)
                        when {
                            f == null || f <= 0.0 -> errorText = "Sahi Fat daalein (jaise 8 ya 10)"
                            rpf == null || rpf <= 0L -> errorText = "Sahi 1 Fat ka ₹ rate daalein (jaise 9)"
                            else -> {
                                val computedRate = IndianFormatUtils.computeFatRatePerUnitPaise(f, rpf)
                                onSave(
                                    editingCustomer?.id ?: 0L,
                                    cleanName,
                                    customerPhone.trim(),
                                    itemName.trim().ifBlank { "Buffalo Milk" },
                                    unitLabel.trim().ifBlank { "kg" },
                                    q,
                                    computedRate,
                                    MilkPricingMode.FAT,
                                    f,
                                    rpf,
                                    autoAddDaily
                                )
                            }
                        }
                    } else {
                        val rate = IndianFormatUtils.parseRupeeInputToPaise(rateText)
                        if (rate == null || rate <= 0L) {
                            errorText = "Sahi ₹ rate daalein"
                        } else {
                            onSave(
                                editingCustomer?.id ?: 0L,
                                cleanName,
                                customerPhone.trim(),
                                itemName.trim().ifBlank { "Buffalo Milk" },
                                unitLabel.trim().ifBlank { "kg" },
                                q,
                                rate,
                                MilkPricingMode.FIXED,
                                0.0,
                                0L,
                                autoAddDaily
                            )
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_milk_customer_button")
            ) {
                Text(
                    text = if (editingCustomer == null) "Save Customer" else "Update Customer",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showDeleteConfirm && editingCustomer != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete ${editingCustomer.customerName}?") },
            text = { Text("Is customer aur uske sabhi purane doodh sales records delete ho jayenge.") },
            confirmButton = {
                TextButton(
                    onClick = {
                        showDeleteConfirm = false
                        onDelete(editingCustomer.id)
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditDailyMilkSaleSheet(
    customer: MilkCustomer,
    date: YmdDate,
    existingEntry: MilkSaleEntry?,
    allEntriesForCustomer: List<MilkSaleEntry> = emptyList(),
    onDismiss: () -> Unit,
    onSave: (
        savedDate: YmdDate,
        status: MilkSaleStatus,
        quantity: Double,
        ratePaise: Long,
        note: String,
        pricingMode: MilkPricingMode,
        fatValue: Double,
        ratePerFatPaise: Long
    ) -> Unit,
    onResetToPending: ((Long) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val financialColors = LocalFinancialColors.current

    var selectedDate by remember(customer.id, date) { mutableStateOf(date) }
    val currentEntry = remember(selectedDate, allEntriesForCustomer, existingEntry, date) {
        allEntriesForCustomer.firstOrNull {
            it.year == selectedDate.year && it.month == selectedDate.month && it.day == selectedDate.day
        } ?: if (selectedDate == date) existingEntry else null
    }

    var status by remember(selectedDate, currentEntry) {
        mutableStateOf(currentEntry?.status ?: MilkSaleStatus.DELIVERED)
    }
    var pricingMode by remember(selectedDate, currentEntry, customer) {
        mutableStateOf(currentEntry?.pricingMode ?: customer.pricingMode)
    }
    var qtyText by remember(selectedDate, currentEntry, customer) {
        val initQty = when {
            currentEntry != null && currentEntry.status == MilkSaleStatus.DELIVERED && currentEntry.quantity > 0.0 ->
                currentEntry.quantity
            else -> customer.defaultQuantity
        }
        mutableStateOf(IndianFormatUtils.quantityToEditableString(initQty))
    }
    var rateText by remember(selectedDate, currentEntry, customer) {
        val initRate = currentEntry?.ratePaise?.takeIf { it > 0L } ?: customer.effectiveDefaultRatePaise()
        mutableStateOf(IndianFormatUtils.paiseToEditableString(initRate))
    }
    var fatText by remember(selectedDate, currentEntry, customer) {
        val initFat = currentEntry?.fatValue?.takeIf { it > 0.0 }
            ?: customer.defaultFat.takeIf { it > 0.0 }
            ?: 8.0
        mutableStateOf(IndianFormatUtils.formatFat(initFat))
    }
    var ratePerFatText by remember(selectedDate, currentEntry, customer) {
        val initRpf = currentEntry?.ratePerFatPaise?.takeIf { it > 0L }
            ?: customer.ratePerFatPaise.takeIf { it > 0L }
            ?: 900L
        mutableStateOf(IndianFormatUtils.paiseToEditableString(initRpf))
    }
    var note by remember(selectedDate, currentEntry) { mutableStateOf(currentEntry?.note ?: "") }
    var errorText by remember(selectedDate) { mutableStateOf<String?>(null) }

    val parsedQty = IndianFormatUtils.parseQuantityInput(qtyText) ?: 0.0
    val parsedFat = IndianFormatUtils.parseFatInput(fatText) ?: 0.0
    val parsedRatePerFat = IndianFormatUtils.parseRupeeInputToPaise(ratePerFatText) ?: 0L
    val effectiveRate = if (pricingMode == MilkPricingMode.FAT) {
        IndianFormatUtils.computeFatRatePerUnitPaise(parsedFat, parsedRatePerFat)
    } else {
        IndianFormatUtils.parseRupeeInputToPaise(rateText) ?: 0L
    }
    val computedTotal = if (status == MilkSaleStatus.ABSENT) {
        0L
    } else {
        IndianFormatUtils.computeSaleAmountPaise(parsedQty, effectiveRate)
    }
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
                .navigationBarsPadding()
                .imePadding()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .padding(bottom = 24.dp),
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = customer.customerName,
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "${customer.itemName} · Regular ${IndianFormatUtils.formatQty(customer.defaultQuantity, customer.unitLabel)} @ ${IndianFormatUtils.formatInr(customer.effectiveDefaultRatePaise())}/${customer.unitLabel}",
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
                helperHint = "Sirf $shortDateLabel ka doodh badlega — roj ka regular ${IndianFormatUtils.formatQty(customer.defaultQuantity, customer.unitLabel)} same rahega.",
                onDateChange = { selectedDate = it },
                testTagPrefix = "milk_sale_edit_date"
            )

            // Delivered vs Absent toggle
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val presentSelected = status == MilkSaleStatus.DELIVERED
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (presentSelected) financialColors.income else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            status = MilkSaleStatus.DELIVERED
                            errorText = null
                        }
                        .testTag("milk_sheet_status_delivered")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Check,
                            contentDescription = null,
                            tint = if (presentSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Doodh Diya",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (presentSelected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                val absentSelected = status == MilkSaleStatus.ABSENT
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (absentSelected) financialColors.danger else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            status = MilkSaleStatus.ABSENT
                            errorText = null
                        }
                        .testTag("milk_sheet_status_absent")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Close,
                            contentDescription = null,
                            tint = if (absentSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Absent",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (absentSelected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            if (status == MilkSaleStatus.DELIVERED) {
                MilkPricingModeToggle(
                    selectedMode = pricingMode,
                    unitLabel = customer.unitLabel,
                    onModeSelected = {
                        pricingMode = it
                        errorText = null
                    },
                    testTagPrefix = "milk_sale_pricing"
                )

                if (pricingMode == MilkPricingMode.FIXED) {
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
                            label = { Text("Qty (${customer.unitLabel})") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("milk_sale_qty_input")
                        )

                        OutlinedTextField(
                            value = rateText,
                            onValueChange = {
                                rateText = it
                                errorText = null
                            },
                            label = { Text("Fix Rate (₹/${customer.unitLabel})") },
                            prefix = { Text("₹") },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier
                                .weight(1f)
                                .testTag("milk_sale_rate_input")
                        )
                    }
                } else {
                    OutlinedTextField(
                        value = qtyText,
                        onValueChange = {
                            qtyText = it
                            errorText = null
                        },
                        label = { Text("Qty (${customer.unitLabel})") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("milk_sale_qty_input")
                    )

                    FatRateInputsSection(
                        fatText = fatText,
                        ratePerFatText = ratePerFatText,
                        unitLabel = customer.unitLabel,
                        fatFieldLabel = "Aaj Fat Aaye (फेट)",
                        onFatChange = {
                            fatText = it
                            errorText = null
                        },
                        onRatePerFatChange = {
                            ratePerFatText = it
                            errorText = null
                        },
                        testTagPrefix = "milk_sale"
                    )
                }

                // Quick qty chips including "Same"
                val defaultQtyStr = IndianFormatUtils.quantityToEditableString(customer.defaultQuantity)
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    QuickSelectChip(
                        label = "Same ($defaultQtyStr ${customer.unitLabel})",
                        selected = qtyText.trim() == defaultQtyStr &&
                            effectiveRate == customer.effectiveDefaultRatePaise(),
                        onClick = {
                            qtyText = defaultQtyStr
                            pricingMode = customer.pricingMode
                            rateText = IndianFormatUtils.paiseToEditableString(customer.effectiveDefaultRatePaise())
                            if (customer.pricingMode == MilkPricingMode.FAT && customer.defaultFat > 0.0) {
                                fatText = IndianFormatUtils.formatFat(customer.defaultFat)
                                ratePerFatText = IndianFormatUtils.paiseToEditableString(customer.ratePerFatPaise)
                            }
                            errorText = null
                        }
                    )
                    quickQuantities.forEach { q ->
                        val qStr = IndianFormatUtils.quantityToEditableString(q)
                        QuickSelectChip(
                            label = "$qStr ${customer.unitLabel}",
                            selected = qtyText.trim() == qStr,
                            onClick = {
                                qtyText = qStr
                                errorText = null
                            }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note (Optional)") },
                placeholder = { Text("e.g. Subah + Shaam, Extra doodh, Gaon gaye") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("milk_sale_note_input")
            )

            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (status == MilkSaleStatus.ABSENT) {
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
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = if (status == MilkSaleStatus.ABSENT) "Absent Entry" else "Total Amount",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        if (status == MilkSaleStatus.DELIVERED && effectiveRate > 0L) {
                            Text(
                                text = "${IndianFormatUtils.formatQty(parsedQty, customer.unitLabel)} × ${IndianFormatUtils.formatInr(effectiveRate)}/${customer.unitLabel}",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                    Text(
                        text = IndianFormatUtils.formatInr(computedTotal),
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (status == MilkSaleStatus.ABSENT) {
                            financialColors.danger
                        } else {
                            MaterialTheme.colorScheme.primary
                        }
                    )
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
                    if (status == MilkSaleStatus.ABSENT) {
                        onSave(
                            selectedDate,
                            MilkSaleStatus.ABSENT,
                            0.0,
                            effectiveRate.takeIf { it > 0L } ?: customer.effectiveDefaultRatePaise(),
                            note.trim(),
                            pricingMode,
                            if (pricingMode == MilkPricingMode.FAT) parsedFat else 0.0,
                            if (pricingMode == MilkPricingMode.FAT) parsedRatePerFat else 0L
                        )
                    } else {
                        val q = IndianFormatUtils.parseQuantityInput(qtyText)
                        if (q == null || q <= 0.0) {
                            errorText = "Sahi quantity daalein"
                        } else if (pricingMode == MilkPricingMode.FAT) {
                            val f = IndianFormatUtils.parseFatInput(fatText)
                            val rpf = IndianFormatUtils.parseRupeeInputToPaise(ratePerFatText)
                            when {
                                f == null || f <= 0.0 -> errorText = "Sahi Fat daalein"
                                rpf == null || rpf <= 0L -> errorText = "Sahi 1 Fat ka ₹ rate daalein"
                                else -> onSave(
                                    selectedDate,
                                    MilkSaleStatus.DELIVERED,
                                    q,
                                    IndianFormatUtils.computeFatRatePerUnitPaise(f, rpf),
                                    note.trim(),
                                    MilkPricingMode.FAT,
                                    f,
                                    rpf
                                )
                            }
                        } else {
                            val r = IndianFormatUtils.parseRupeeInputToPaise(rateText)
                            if (r == null || r <= 0L) {
                                errorText = "Sahi rate daalein"
                            } else {
                                onSave(
                                    selectedDate,
                                    MilkSaleStatus.DELIVERED,
                                    q,
                                    r,
                                    note.trim(),
                                    MilkPricingMode.FIXED,
                                    0.0,
                                    0L
                                )
                            }
                        }
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_daily_milk_sale_button")
            ) {
                Text(
                    text = if (status == MilkSaleStatus.ABSENT) "Save Absent ($shortDateLabel)" else "Save ($shortDateLabel)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            if (currentEntry != null && onResetToPending != null) {
                TextButton(
                    onClick = { onResetToPending(currentEntry.id) },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Reset $shortDateLabel to Pending", color = MaterialTheme.colorScheme.onSurfaceVariant)
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun CustomerMonthlyMilkBillSheet(
    customer: MilkCustomer,
    initialYear: Int,
    initialMonth: Int,
    remainingUdharPaise: Long,
    totalPaidPaise: Long = 0L,
    buildSummary: (MilkCustomer, Int, Int) -> CustomerMonthlyMilkSummary,
    onDismiss: () -> Unit,
    onWhatsAppBill: (CustomerMonthlyMilkSummary) -> Unit,
    onShareBill: (CustomerMonthlyMilkSummary) -> Unit,
    onShareExcel: (CustomerMonthlyMilkSummary) -> Unit,
    onSharePdf: (CustomerMonthlyMilkSummary) -> Unit,
    onReceivePayment: (MilkCustomer, Long) -> Unit,
    onEditEntry: (MilkSaleEntry) -> Unit,
    onOpenPastRecord: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val financialColors = LocalFinancialColors.current

    var viewYear by remember(customer.id, initialYear) { mutableIntStateOf(initialYear) }
    var viewMonth by remember(customer.id, initialMonth) { mutableIntStateOf(initialMonth) }

    val summary = buildSummary(customer, viewYear, viewMonth)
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
                        text = "${customer.customerName} — Monthly Bill",
                        style = MaterialTheme.typography.titleLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    val regularRateDesc = if (customer.pricingMode == MilkPricingMode.FAT && customer.defaultFat > 0.0 && customer.ratePerFatPaise > 0L) {
                        IndianFormatUtils.formatFatRateSummary(customer.defaultFat, customer.ratePerFatPaise, customer.unitLabel)
                    } else {
                        "${IndianFormatUtils.formatInr(customer.effectiveDefaultRatePaise())}/${customer.unitLabel}"
                    }
                    Text(
                        text = "${customer.itemName} · Regular ${IndianFormatUtils.formatQty(customer.defaultQuantity, customer.unitLabel)} @ $regularRateDesc",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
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

            // Summary KPI card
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
                                text = "Total Monthly Bill",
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
                                text = IndianFormatUtils.formatQty(summary.totalQuantity, customer.unitLabel),
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${summary.presentDays} Present · ${summary.absentDays} Absent",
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
                                    text = "Kul Jama (Received)",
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
                                text = if (remainingUdharPaise > 0L) "Kul Baki Udhar (Lena Hai)" else "Udhar Status",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = financialColors.income
                            )
                            Text(
                                text = if (remainingUdharPaise > 0L) IndianFormatUtils.formatInr(remainingUdharPaise) else "Poora Chukta ✓",
                                style = MaterialTheme.typography.titleMedium,
                                fontWeight = FontWeight.Bold,
                                color = financialColors.income
                            )
                        }
                    }
                }
            }

            // PDF Share + Excel Share buttons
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
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("milk_bill_pdf_button")
                ) {
                    Icon(Icons.Rounded.PictureAsPdf, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("PDF Share", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                }

                Button(
                    onClick = { onShareExcel(summary) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = MaterialTheme.colorScheme.primary,
                        contentColor = MaterialTheme.colorScheme.onPrimary
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 11.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("milk_bill_excel_button")
                ) {
                    Icon(Icons.Rounded.TableChart, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("Excel Share", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold, maxLines = 1)
                }
            }

            // WhatsApp + Text Share buttons
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Button(
                    onClick = { onWhatsAppBill(summary) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = Color(0xFF16A34A),
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1.25f)
                        .testTag("milk_bill_whatsapp_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.Bold, maxLines = 1)
                }

                OutlinedButton(
                    onClick = { onShareBill(summary) },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("milk_bill_share_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(15.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Text Share", style = MaterialTheme.typography.labelMedium, fontWeight = FontWeight.SemiBold, maxLines = 1)
                }
            }

            // Receive Payment -> Auto Income (Kamai)
            if (remainingUdharPaise > 0L) {
                Button(
                    onClick = { onReceivePayment(customer, remainingUdharPaise) },
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = financialColors.income,
                        contentColor = Color.White
                    ),
                    contentPadding = PaddingValues(horizontal = 14.dp, vertical = 11.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("milk_bill_receive_payment_button")
                ) {
                    Icon(
                        imageVector = Icons.Rounded.AccountBalanceWallet,
                        contentDescription = null,
                        modifier = Modifier.size(17.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Paisa Aaya / Chukta (${IndianFormatUtils.formatInr(remainingUdharPaise)}) · Income me Jode",
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Date-wise Record (${summary.entries.size} days)",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold
                    )
                    Text(
                        text = "Kisi bhi date par tap karke Qty/Rate update karein",
                        style = MaterialTheme.typography.labelSmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                Spacer(modifier = Modifier.width(8.dp))
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = MaterialTheme.colorScheme.secondaryContainer,
                    modifier = Modifier
                        .clip(RoundedCornerShape(100.dp))
                        .clickable(onClick = onOpenPastRecord)
                        .testTag("milk_bill_add_past_record_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.History,
                            contentDescription = "Add past milk record",
                            tint = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.size(14.dp)
                        )
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(
                            text = "+ Purana Record",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer
                        )
                    }
                }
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
                                        color = if (isAbsent) financialColors.danger else financialColors.income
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

@OptIn(ExperimentalMaterial3Api::class)
@Composable
internal fun DailyMilkDateSelectorCard(
    selectedDate: YmdDate,
    savedSummaryText: String,
    helperHint: String,
    onDateChange: (YmdDate) -> Unit,
    testTagPrefix: String
) {
    val financialColors = LocalFinancialColors.current
    val today = remember { IndianFormatUtils.todayYmd() }
    val yesterday = remember { IndianFormatUtils.yesterdayYmd() }
    val dayBefore = remember { IndianFormatUtils.stepYmd(today, -2) }
    var showDatePicker by remember { mutableStateOf(false) }

    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f),
        border = BorderStroke(1.dp, financialColors.cardBorder),
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 10.dp),
            verticalArrangement = Arrangement.spacedBy(8.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(
                    onClick = { onDateChange(IndianFormatUtils.stepYmd(selectedDate, -1)) },
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("${testTagPrefix}_prev")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                        contentDescription = "Previous day"
                    )
                }

                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.45f)),
                    modifier = Modifier
                        .weight(1f)
                        .padding(horizontal = 6.dp)
                        .clip(RoundedCornerShape(12.dp))
                        .clickable { showDatePicker = true }
                        .testTag("${testTagPrefix}_picker")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = "Select date",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = IndianFormatUtils.formatFullDate(
                                selectedDate.year,
                                selectedDate.month,
                                selectedDate.day
                            ),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurface,
                            maxLines = 1
                        )
                    }
                }

                IconButton(
                    onClick = { onDateChange(IndianFormatUtils.stepYmd(selectedDate, 1)) },
                    modifier = Modifier
                        .size(36.dp)
                        .testTag("${testTagPrefix}_next")
                ) {
                    Icon(
                        imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                        contentDescription = "Next day"
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                QuickSelectChip(
                    label = "Aaj (${IndianFormatUtils.formatShortDate(today.year, today.month, today.day)})",
                    selected = selectedDate == today,
                    onClick = { onDateChange(today) }
                )
                QuickSelectChip(
                    label = "Kal (${IndianFormatUtils.formatShortDate(yesterday.year, yesterday.month, yesterday.day)})",
                    selected = selectedDate == yesterday,
                    onClick = { onDateChange(yesterday) }
                )
                QuickSelectChip(
                    label = IndianFormatUtils.formatShortDate(dayBefore.year, dayBefore.month, dayBefore.day),
                    selected = selectedDate == dayBefore,
                    onClick = { onDateChange(dayBefore) }
                )
            }

            Text(
                text = savedSummaryText,
                style = MaterialTheme.typography.labelMedium,
                fontWeight = FontWeight.SemiBold,
                color = MaterialTheme.colorScheme.primary
            )
            Text(
                text = helperHint,
                style = MaterialTheme.typography.labelSmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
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
                            onDateChange(IndianFormatUtils.utcMillisToYmd(millis))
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
internal fun MilkPricingModeToggle(
    selectedMode: MilkPricingMode,
    unitLabel: String,
    onModeSelected: (MilkPricingMode) -> Unit,
    testTagPrefix: String
) {
    val financialColors = LocalFinancialColors.current
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Text(
            text = "Rate Hisab (Fix ya Fat Rate)",
            style = MaterialTheme.typography.labelLarge,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
            border = BorderStroke(1.dp, financialColors.cardBorder),
            modifier = Modifier.fillMaxWidth()
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(4.dp),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                listOf(
                    MilkPricingMode.FIXED to "Fix Rate (₹/$unitLabel)",
                    MilkPricingMode.FAT to "Fat Rate (फेट × ₹)"
                ).forEach { (mode, label) ->
                    val selected = selectedMode == mode
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent,
                        modifier = Modifier
                            .weight(1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable { onModeSelected(mode) }
                            .testTag("${testTagPrefix}_${mode.id.lowercase()}")
                    ) {
                        Box(
                            modifier = Modifier.padding(vertical = 10.dp, horizontal = 6.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }
            }
        }
    }
}

@Composable
internal fun FatRateInputsSection(
    fatText: String,
    ratePerFatText: String,
    unitLabel: String,
    fatFieldLabel: String = "Fat (फेट)",
    onFatChange: (String) -> Unit,
    onRatePerFatChange: (String) -> Unit,
    testTagPrefix: String
) {
    val financialColors = LocalFinancialColors.current
    val parsedFat = IndianFormatUtils.parseFatInput(fatText) ?: 0.0
    val parsedRatePerFat = IndianFormatUtils.parseRupeeInputToPaise(ratePerFatText) ?: 0L
    val computedRatePaise = IndianFormatUtils.computeFatRatePerUnitPaise(parsedFat, parsedRatePerFat)

    Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            OutlinedTextField(
                value = fatText,
                onValueChange = { onFatChange(it.take(6)) },
                label = { Text(fatFieldLabel) },
                placeholder = { Text("e.g. 10") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("${testTagPrefix}_fat_input")
            )

            OutlinedTextField(
                value = ratePerFatText,
                onValueChange = { onRatePerFatChange(it.take(8)) },
                label = { Text("1 Fat Rate (₹)") },
                placeholder = { Text("e.g. 9") },
                prefix = { Text("₹") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .weight(1f)
                    .testTag("${testTagPrefix}_rate_per_fat_input")
            )
        }

        // Quick Fat chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            quickFatValues.forEach { f ->
                QuickSelectChip(
                    label = "$f Fat",
                    selected = fatText.trim() == f,
                    onClick = { onFatChange(f) }
                )
            }
        }

        // Quick 1-Fat Rate chips
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .horizontalScroll(rememberScrollState()),
            horizontalArrangement = Arrangement.spacedBy(6.dp)
        ) {
            quickRatePerFatValues.forEach { r ->
                QuickSelectChip(
                    label = "₹$r / Fat",
                    selected = ratePerFatText.trim() == r,
                    onClick = { onRatePerFatChange(r) }
                )
            }
        }

        // Live Auto-Calculated Rate Banner
        Surface(
            shape = RoundedCornerShape(14.dp),
            color = financialColors.incomeContainer.copy(alpha = 0.72f),
            border = BorderStroke(1.dp, financialColors.income.copy(alpha = 0.35f)),
            modifier = Modifier
                .fillMaxWidth()
                .testTag("${testTagPrefix}_fat_computed_rate")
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
                        text = "Auto Calculated Rate",
                        style = MaterialTheme.typography.labelSmall,
                        color = financialColors.onIncomeContainer.copy(alpha = 0.8f)
                    )
                    Text(
                        text = if (parsedFat > 0.0 && parsedRatePerFat > 0L) {
                            "${IndianFormatUtils.formatFat(parsedFat)} Fat × ${IndianFormatUtils.formatInr(parsedRatePerFat)}"
                        } else {
                            "Fat aur 1 Fat ka rate daalein"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.SemiBold,
                        color = financialColors.onIncomeContainer
                    )
                }
                Text(
                    text = "${IndianFormatUtils.formatInr(computedRatePaise)}/$unitLabel",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = financialColors.income
                )
            }
        }
    }
}

@Composable
internal fun QuickSelectChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit
) {
    val financialColors = LocalFinancialColors.current
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
        border = if (selected) null else BorderStroke(1.dp, financialColors.cardBorder),
        modifier = Modifier
            .clip(RoundedCornerShape(100.dp))
            .clickable(onClick = onClick)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.SemiBold,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            softWrap = false,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 7.dp)
        )
    }
}

@Composable
fun MilkSettleDialog(
    direction: MilkPaymentDirection,
    partyName: String,
    remainingPaise: Long,
    onDismiss: () -> Unit,
    onConfirm: (amountPaise: Long, paymentMode: PaymentMode, note: String) -> Unit
) {
    val financialColors = LocalFinancialColors.current
    val isSaleReceived = direction == MilkPaymentDirection.SALE_RECEIVED
    val defaultAmount = remainingPaise.coerceAtLeast(0L)
    var amountText by remember(partyName, defaultAmount) { mutableStateOf("") }
    var paymentMode by remember { mutableStateOf(PaymentMode.CASH) }
    var note by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    val enteredPaise = IndianFormatUtils.parseRupeeInputToPaise(amountText)

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = Icons.Rounded.CheckCircleOutline,
                contentDescription = null,
                tint = if (isSaleReceived) financialColors.income else financialColors.expense
            )
        },
        title = {
            Text(
                text = if (isSaleReceived) "Paisa Aaya — $partyName" else "Udhar Chukta — $partyName",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold
            )
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = if (isSaleReceived) financialColors.incomeContainer else financialColors.expenseContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = if (isSaleReceived) {
                                "Kul Baki (Lena Hai): ${IndianFormatUtils.formatInr(defaultAmount)}"
                            } else {
                                "Kul Baki (Dena Hai): ${IndianFormatUtils.formatInr(defaultAmount)}"
                            },
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (isSaleReceived) financialColors.onIncomeContainer else financialColors.onExpenseContainer
                        )
                        Text(
                            text = if (isSaleReceived) {
                                "Confirm karte hi ye paisa aapke Hisab (Income / Kamai) me auto jud jayega."
                            } else {
                                "Confirm karte hi ye paisa aapke Hisab (Kharcha) me auto jud jayega."
                            },
                            style = MaterialTheme.typography.bodySmall,
                            color = if (isSaleReceived) {
                                financialColors.onIncomeContainer.copy(alpha = 0.85f)
                            } else {
                                financialColors.onExpenseContainer.copy(alpha = 0.85f)
                            }
                        )
                    }
                }

                PartialOrFullSettleControls(
                    totalBakiPaise = defaultAmount,
                    amountText = amountText,
                    onAmountTextChange = {
                        amountText = it
                        errorText = null
                    },
                    isReceiving = isSaleReceived,
                    testTagPrefix = "milk_settle"
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PaymentMode.entries.forEach { mode ->
                        val selected = paymentMode == mode
                        Surface(
                            shape = RoundedCornerShape(10.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
                            modifier = Modifier
                                .weight(1f)
                                .minimumInteractiveComponentSize()
                                .clip(RoundedCornerShape(10.dp))
                                .clickable { paymentMode = mode }
                        ) {
                            Text(
                                text = mode.shortLabel,
                                style = MaterialTheme.typography.labelSmall,
                                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(vertical = 8.dp),
                                textAlign = androidx.compose.ui.text.style.TextAlign.Center
                            )
                        }
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it.take(120) },
                    label = { Text("Note (Optional)") },
                    placeholder = { Text(if (isSaleReceived) "e.g. Mahine ka bill mila" else "e.g. Mahine ka hisab chukta") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                if (errorText != null) {
                    Text(
                        text = errorText!!,
                        style = MaterialTheme.typography.bodySmall,
                        color = financialColors.danger
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    val paise = IndianFormatUtils.parseRupeeInputToPaise(amountText)
                    if (paise == null || paise <= 0L) {
                        errorText = "Sahi ₹ amount daalein"
                    } else {
                        onConfirm(paise, paymentMode, note.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isSaleReceived) financialColors.income else MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("milk_settle_confirm_button")
            ) {
                Text(
                    text = formatSettleConfirmLabel(isSaleReceived, defaultAmount, enteredPaise),
                    fontWeight = FontWeight.Bold
                )
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancel")
            }
        }
    )
}
