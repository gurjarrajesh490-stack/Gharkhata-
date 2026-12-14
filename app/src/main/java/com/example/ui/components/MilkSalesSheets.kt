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
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.History
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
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
import com.example.model.MilkSaleEntry
import com.example.model.MilkSaleStatus
import com.example.ui.theme.LocalFinancialColors
import com.example.util.IndianFormatUtils
import com.example.util.YmdDate

private val defaultMilkItems = listOf("Buffalo Milk", "Cow Milk", "Dahi", "Ghee", "Paneer")
private val defaultUnits = listOf("kg", "L", "pcs", "pkt")
private val quickQuantities = listOf(0.5, 1.0, 1.5, 2.0, 2.5, 3.0, 4.0, 5.0)
private val quickRatesInr = listOf(60, 65, 70, 75, 80, 90, 100)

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
        defaultRatePaise: Long
    ) -> Unit,
    onDelete: (Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val financialColors = LocalFinancialColors.current

    var customerName by remember(editingCustomer) { mutableStateOf(editingCustomer?.customerName ?: "") }
    var customerPhone by remember(editingCustomer) { mutableStateOf(editingCustomer?.customerPhone ?: "") }
    var itemName by remember(editingCustomer) { mutableStateOf(editingCustomer?.itemName ?: "Buffalo Milk") }
    var unitLabel by remember(editingCustomer) { mutableStateOf(editingCustomer?.unitLabel ?: "kg") }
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
    var errorText by remember { mutableStateOf<String?>(null) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

    val parsedQty = IndianFormatUtils.parseQuantityInput(qtyText) ?: 0.0
    val parsedRatePaise = IndianFormatUtils.parseRupeeInputToPaise(rateText) ?: 0L
    val dailyTotalPaise = IndianFormatUtils.computeSaleAmountPaise(parsedQty, parsedRatePaise)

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

            // Regular Daily Qty + Rate side by side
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
                    label = { Text("Rate (₹/$unitLabel)") },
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
                        text = "${IndianFormatUtils.formatQty(parsedQty, unitLabel)} × ${IndianFormatUtils.formatInr(parsedRatePaise)} = ${IndianFormatUtils.formatInr(dailyTotalPaise)}",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.primary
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
                    val rate = IndianFormatUtils.parseRupeeInputToPaise(rateText)
                    when {
                        cleanName.isEmpty() -> errorText = "Customer ka naam likhein"
                        q == null || q <= 0.0 -> errorText = "Sahi quantity ($unitLabel) daalein"
                        rate == null || rate <= 0L -> errorText = "Sahi ₹ rate daalein"
                        else -> onSave(
                            editingCustomer?.id ?: 0L,
                            cleanName,
                            customerPhone.trim(),
                            itemName.trim().ifBlank { "Buffalo Milk" },
                            unitLabel.trim().ifBlank { "kg" },
                            q,
                            rate
                        )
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
    onDismiss: () -> Unit,
    onSave: (
        status: MilkSaleStatus,
        quantity: Double,
        ratePaise: Long,
        note: String
    ) -> Unit,
    onResetToPending: ((Long) -> Unit)? = null
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val financialColors = LocalFinancialColors.current

    var status by remember(existingEntry) {
        mutableStateOf(existingEntry?.status ?: MilkSaleStatus.DELIVERED)
    }
    var qtyText by remember(existingEntry, customer) {
        val initQty = when {
            existingEntry != null && existingEntry.status == MilkSaleStatus.DELIVERED && existingEntry.quantity > 0.0 ->
                existingEntry.quantity
            else -> customer.defaultQuantity
        }
        mutableStateOf(IndianFormatUtils.quantityToEditableString(initQty))
    }
    var rateText by remember(existingEntry, customer) {
        val initRate = existingEntry?.ratePaise?.takeIf { it > 0L } ?: customer.defaultRatePaise
        mutableStateOf(IndianFormatUtils.paiseToEditableString(initRate))
    }
    var note by remember(existingEntry) { mutableStateOf(existingEntry?.note ?: "") }
    var errorText by remember { mutableStateOf<String?>(null) }

    val parsedQty = IndianFormatUtils.parseQuantityInput(qtyText) ?: 0.0
    val parsedRate = IndianFormatUtils.parseRupeeInputToPaise(rateText) ?: 0L
    val computedTotal = if (status == MilkSaleStatus.ABSENT) {
        0L
    } else {
        IndianFormatUtils.computeSaleAmountPaise(parsedQty, parsedRate)
    }
    val dateLabel = IndianFormatUtils.formatFullDate(date.year, date.month, date.day)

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
            Column {
                Text(
                    text = customer.customerName,
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                Text(
                    text = "${customer.itemName} · $dateLabel",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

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
                        label = { Text("Rate (₹/${customer.unitLabel})") },
                        prefix = { Text("₹") },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("milk_sale_rate_input")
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
                            rateText.trim() == IndianFormatUtils.paiseToEditableString(customer.defaultRatePaise),
                        onClick = {
                            qtyText = defaultQtyStr
                            rateText = IndianFormatUtils.paiseToEditableString(customer.defaultRatePaise)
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
                    Text(
                        text = if (status == MilkSaleStatus.ABSENT) "Absent Entry" else "Total Amount",
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold
                    )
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
                        onSave(MilkSaleStatus.ABSENT, 0.0, parsedRate.takeIf { it > 0L } ?: customer.defaultRatePaise, note.trim())
                    } else {
                        val q = IndianFormatUtils.parseQuantityInput(qtyText)
                        val r = IndianFormatUtils.parseRupeeInputToPaise(rateText)
                        when {
                            q == null || q <= 0.0 -> errorText = "Sahi quantity daalein"
                            r == null || r <= 0L -> errorText = "Sahi rate daalein"
                            else -> onSave(MilkSaleStatus.DELIVERED, q, r, note.trim())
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
                    text = if (status == MilkSaleStatus.ABSENT) "Save Absent" else "Save Entry",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }

            if (existingEntry != null && onResetToPending != null) {
                TextButton(
                    onClick = { onResetToPending(existingEntry.id) },
                    modifier = Modifier.align(Alignment.CenterHorizontally)
                ) {
                    Text("Reset to Pending", color = MaterialTheme.colorScheme.onSurfaceVariant)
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
    buildSummary: (MilkCustomer, Int, Int) -> CustomerMonthlyMilkSummary,
    onDismiss: () -> Unit,
    onWhatsAppBill: (CustomerMonthlyMilkSummary) -> Unit,
    onShareBill: (CustomerMonthlyMilkSummary) -> Unit,
    onAddBillToKamai: (CustomerMonthlyMilkSummary) -> Unit,
    onAddBillToUdhar: (CustomerMonthlyMilkSummary) -> Unit,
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
                    Text(
                        text = "${customer.itemName} · Regular ${IndianFormatUtils.formatQty(customer.defaultQuantity, customer.unitLabel)} @ ${IndianFormatUtils.formatInr(customer.defaultRatePaise)}",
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
                }
            }

            // WhatsApp + Share buttons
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
                        .weight(1.2f)
                        .testTag("milk_bill_whatsapp_button")
                ) {
                    Icon(Icons.AutoMirrored.Rounded.Send, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text("WhatsApp Bill", style = MaterialTheme.typography.labelLarge, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { onShareBill(summary) },
                    shape = RoundedCornerShape(12.dp),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 10.dp),
                    modifier = Modifier
                        .weight(0.8f)
                        .testTag("milk_bill_share_button")
                ) {
                    Icon(Icons.Rounded.Share, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(5.dp))
                    Text("Share", style = MaterialTheme.typography.labelLarge)
                }
            }

            // Record into Kamai or Udhar Khata
            if (summary.totalAmountPaise > 0L) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { onAddBillToKamai(summary) },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("milk_bill_to_kamai_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.AccountBalanceWallet,
                            contentDescription = null,
                            tint = financialColors.income,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Kamai Me Jodein",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            color = financialColors.income,
                            maxLines = 1
                        )
                    }

                    OutlinedButton(
                        onClick = { onAddBillToUdhar(summary) },
                        shape = RoundedCornerShape(12.dp),
                        contentPadding = PaddingValues(horizontal = 10.dp, vertical = 9.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("milk_bill_to_udhar_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Groups,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(15.dp)
                        )
                        Spacer(modifier = Modifier.width(5.dp))
                        Text(
                            text = "Udhar Me Jodein",
                            style = MaterialTheme.typography.labelMedium,
                            fontWeight = FontWeight.SemiBold,
                            maxLines = 1
                        )
                    }
                }
            }

            HorizontalDivider()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Date-wise Record (${summary.entries.size} days)",
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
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
                                            "${IndianFormatUtils.formatQty(entry.quantity, entry.unitLabel)} × ${IndianFormatUtils.formatInr(entry.ratePaise)}${if (entry.note.isNotBlank()) " · ${entry.note}" else ""}"
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = if (isAbsent) financialColors.danger else MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Text(
                                    text = if (isAbsent) "Absent" else IndianFormatUtils.formatInr(entry.totalAmountPaise),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = if (isAbsent) financialColors.danger else financialColors.income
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
private fun QuickSelectChip(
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
