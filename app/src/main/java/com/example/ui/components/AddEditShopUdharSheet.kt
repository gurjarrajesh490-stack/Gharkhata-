package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.clickable
import androidx.compose.foundation.horizontalScroll
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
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
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.DeleteOutline
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.Phone
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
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
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.PaymentMode
import com.example.model.ShopUdharEntry
import com.example.model.ShopUdharSummary
import com.example.model.ShopUdharType
import com.example.ui.theme.LocalFinancialColors
import com.example.util.IndianFormatUtils
import com.example.util.YmdDate

private val quickShopItems = listOf(
    "Kirana / Rashan",
    "Khal & Choker",
    "Atta / Chawal",
    "Tel / Ghee",
    "Chai / Cheeni",
    "Sabzi / Fal",
    "Dawai / Medical",
    "Hardware / Bijli"
)

private val quickShopAmounts = listOf(100, 200, 500, 1000, 2000, 5000)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddEditShopUdharSheet(
    editingEntry: ShopUdharEntry?,
    prefillShopName: String,
    prefillShopPhone: String,
    prefillType: ShopUdharType,
    knownShopNames: List<String>,
    onDismiss: () -> Unit,
    onSave: (
        existingId: Long,
        shopName: String,
        shopPhone: String,
        type: ShopUdharType,
        itemName: String,
        amountPaise: Long,
        year: Int,
        month: Int,
        day: Int,
        note: String,
        paymentMode: PaymentMode
    ) -> Unit,
    onDelete: (Long) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val financialColors = LocalFinancialColors.current
    val today = remember { IndianFormatUtils.todayYmd() }

    var entryType by remember(editingEntry, prefillType) {
        mutableStateOf(editingEntry?.type ?: prefillType)
    }
    var shopName by remember(editingEntry, prefillShopName) {
        mutableStateOf(editingEntry?.shopName ?: prefillShopName)
    }
    var shopLocked by remember(editingEntry, prefillShopName) {
        mutableStateOf(editingEntry == null && prefillShopName.isNotBlank())
    }
    var shopPhone by remember(editingEntry, prefillShopPhone) {
        mutableStateOf(editingEntry?.shopPhone ?: prefillShopPhone)
    }
    var itemName by remember(editingEntry) {
        mutableStateOf(editingEntry?.itemName ?: "")
    }
    var amountText by remember(editingEntry) {
        mutableStateOf(
            if (editingEntry != null) {
                IndianFormatUtils.paiseToEditableString(editingEntry.amountPaise)
            } else {
                ""
            }
        )
    }
    var selectedDate by remember(editingEntry) {
        mutableStateOf(
            if (editingEntry != null) {
                YmdDate(editingEntry.year, editingEntry.month, editingEntry.day)
            } else {
                today
            }
        )
    }
    var selectedPaymentMode by remember { mutableStateOf(PaymentMode.UPI) }
    var note by remember(editingEntry) { mutableStateOf(editingEntry?.note ?: "") }
    var errorText by remember { mutableStateOf<String?>(null) }
    var showDatePicker by remember { mutableStateOf(false) }
    var showDeleteConfirm by remember { mutableStateOf(false) }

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
            verticalArrangement = Arrangement.spacedBy(14.dp)
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = if (editingEntry == null) "Udhar Shop Entry" else "Edit Shop Entry",
                    style = MaterialTheme.typography.titleLarge,
                    fontWeight = FontWeight.Bold
                )
                if (editingEntry != null) {
                    IconButton(
                        onClick = { showDeleteConfirm = true },
                        modifier = Modifier.testTag("delete_shop_udhar_button")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.DeleteOutline,
                            contentDescription = "Delete shop udhar entry",
                            tint = financialColors.danger
                        )
                    }
                }
            }

            // Toggle: Saman Laya (Udhar) vs Payment Diya (Jama)
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                val boughtSelected = entryType == ShopUdharType.BOUGHT
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (boughtSelected) financialColors.expense else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            entryType = ShopUdharType.BOUGHT
                            errorText = null
                        }
                        .testTag("shop_udhar_type_bought")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.ShoppingBag,
                            contentDescription = null,
                            tint = if (boughtSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Saman Laya",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (boughtSelected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }

                val paidSelected = entryType == ShopUdharType.PAID
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = if (paidSelected) financialColors.income else MaterialTheme.colorScheme.surfaceVariant,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable {
                            entryType = ShopUdharType.PAID
                            errorText = null
                        }
                        .testTag("shop_udhar_type_paid")
                ) {
                    Row(
                        modifier = Modifier.padding(vertical = 12.dp, horizontal = 8.dp),
                        horizontalArrangement = Arrangement.Center,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Payments,
                            contentDescription = null,
                            tint = if (paidSelected) Color.White else MaterialTheme.colorScheme.onSurface,
                            modifier = Modifier.size(16.dp)
                        )
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = "Payment Diya",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = if (paidSelected) Color.White else MaterialTheme.colorScheme.onSurface
                        )
                    }
                }
            }

            // Shop Name: Locked banner if already selected from existing shop card, else editable + quick chips
            if (shopLocked && shopName.isNotBlank()) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                    border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.35f)),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 11.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            modifier = Modifier.weight(1f)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Storefront,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(20.dp)
                            )
                            Spacer(modifier = Modifier.width(10.dp))
                            Column {
                                Text(
                                    text = "Saved Dukan",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                                Text(
                                    text = shopName,
                                    style = MaterialTheme.typography.titleMedium,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onSurface
                                )
                            }
                        }
                        TextButton(onClick = { shopLocked = false }) {
                            Text("Change")
                        }
                    }
                }
            } else {
                OutlinedTextField(
                    value = shopName,
                    onValueChange = {
                        shopName = it
                        errorText = null
                    },
                    label = { Text("Dukan / Shop Ka Naam") },
                    placeholder = { Text("e.g. Gupta Kirana, Yadav Pashu Aahar") },
                    leadingIcon = { Icon(Icons.Rounded.Storefront, contentDescription = null) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shop_udhar_name_input")
                )

                if (knownShopNames.isNotEmpty()) {
                    Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(
                            text = "Pehle se added dukan (1-tap chunein):",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .horizontalScroll(rememberScrollState()),
                            horizontalArrangement = Arrangement.spacedBy(6.dp)
                        ) {
                            knownShopNames.take(10).forEach { suggestion ->
                                ShopQuickChip(
                                    label = suggestion,
                                    selected = shopName.equals(suggestion, ignoreCase = true),
                                    onClick = {
                                        shopName = suggestion
                                        errorText = null
                                    }
                                )
                            }
                        }
                    }
                }
            }

            // Item Name (Kya Saman Laya / Payment Details)
            OutlinedTextField(
                value = itemName,
                onValueChange = {
                    itemName = it
                    errorText = null
                },
                label = {
                    Text(
                        if (entryType == ShopUdharType.BOUGHT) {
                            "Kya Saman Laya (Item Name)"
                        } else {
                            "Payment Details (Optional)"
                        }
                    )
                },
                placeholder = {
                    Text(
                        if (entryType == ShopUdharType.BOUGHT) {
                            "e.g. 10 kg Atta, 2 bori Khal, Sarso Tel"
                        } else {
                            "e.g. Cash / UPI se jama kiya"
                        }
                    )
                },
                leadingIcon = { Icon(Icons.Rounded.ShoppingBag, contentDescription = null) },
                singleLine = true,
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Sentences),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shop_udhar_item_input")
            )

            if (entryType == ShopUdharType.BOUGHT) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    quickShopItems.forEach { preset ->
                        ShopQuickChip(
                            label = preset,
                            selected = itemName.equals(preset, ignoreCase = true),
                            onClick = {
                                itemName = preset
                                errorText = null
                            }
                        )
                    }
                }
            }

            // Amount input + quick amount chips
            OutlinedTextField(
                value = amountText,
                onValueChange = {
                    amountText = it
                    errorText = null
                },
                label = {
                    Text(
                        if (entryType == ShopUdharType.BOUGHT) {
                            "Kitne Ka Laya (₹ Amount)"
                        } else {
                            "Kitna Payment Diya (₹ Amount)"
                        }
                    )
                },
                placeholder = { Text("e.g. 500") },
                prefix = { Text("₹") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shop_udhar_amount_input")
            )

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                quickShopAmounts.forEach { amt ->
                    val str = amt.toString()
                    ShopQuickChip(
                        label = "₹$str",
                        selected = amountText.trim() == str,
                        onClick = {
                            amountText = str
                            errorText = null
                        }
                    )
                }
            }

            // Payment mode & auto-expense info when recording a new PAID entry
            if (entryType == ShopUdharType.PAID && editingEntry == null) {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(
                        text = "Payment Mode (Kharcha me auto-save hoga)",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        PaymentMode.entries.forEach { mode ->
                            ShopQuickChip(
                                label = mode.shortLabel,
                                selected = selectedPaymentMode == mode,
                                onClick = { selectedPaymentMode = mode }
                            )
                        }
                    }
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = financialColors.incomeContainer.copy(alpha = 0.65f),
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Text(
                            text = "Auto-Kharcha: Ye payment save hote hi apne aap Expense (Udhar Dukan) me add ho jayega.",
                            style = MaterialTheme.typography.labelSmall,
                            color = financialColors.onIncomeContainer,
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                        )
                    }
                }
            }

            // Date selector + Optional Phone
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(14.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, financialColors.cardBorder),
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(14.dp))
                        .clickable { showDatePicker = true }
                        .testTag("shop_udhar_date_button")
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.CalendarMonth,
                            contentDescription = "Choose date",
                            tint = MaterialTheme.colorScheme.primary,
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = IndianFormatUtils.formatFullDate(
                                selectedDate.year,
                                selectedDate.month,
                                selectedDate.day
                            ),
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                if (!shopLocked) {
                    OutlinedTextField(
                        value = shopPhone,
                        onValueChange = { shopPhone = it },
                        label = { Text("Phone (Opt)") },
                        leadingIcon = { Icon(Icons.Rounded.Phone, contentDescription = null, modifier = Modifier.size(18.dp)) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone),
                        shape = RoundedCornerShape(14.dp),
                        modifier = Modifier
                            .weight(1f)
                            .testTag("shop_udhar_phone_input")
                    )
                }
            }

            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Note / Quantity (Optional)") },
                placeholder = { Text("e.g. 2 packet, bill parchi no. 14") },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("shop_udhar_note_input")
            )

            if (errorText != null) {
                Text(
                    text = errorText!!,
                    style = MaterialTheme.typography.bodySmall,
                    color = financialColors.danger
                )
            }

            Button(
                onClick = {
                    val cleanShop = shopName.trim()
                    val cleanItem = itemName.trim()
                    val paise = IndianFormatUtils.parseRupeeInputToPaise(amountText)
                    when {
                        cleanShop.isEmpty() -> errorText = "Dukan / Shop ka naam likhein"
                        entryType == ShopUdharType.BOUGHT && cleanItem.isEmpty() ->
                            errorText = "Kya saman laya, uska naam likhein"
                        paise == null || paise <= 0L -> errorText = "Sahi ₹ amount daalein"
                        else -> onSave(
                            editingEntry?.id ?: 0L,
                            cleanShop,
                            shopPhone.trim(),
                            entryType,
                            cleanItem.ifBlank { "Payment Diya" },
                            paise,
                            selectedDate.year,
                            selectedDate.month,
                            selectedDate.day,
                            note.trim(),
                            selectedPaymentMode
                        )
                    }
                },
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(50.dp)
                    .testTag("save_shop_udhar_button")
            ) {
                Text(
                    text = when {
                        editingEntry != null -> "Update Shop Entry"
                        entryType == ShopUdharType.BOUGHT -> "Save Udhar Saman"
                        else -> "Save Payment & Add to Expense"
                    },
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }

    if (showDatePicker) {
        val datePickerState = rememberDatePickerState(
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
                        datePickerState.selectedDateMillis?.let { millis ->
                            selectedDate = IndianFormatUtils.utcMillisToYmd(millis)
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

    if (showDeleteConfirm && editingEntry != null) {
        AlertDialog(
            onDismissRequest = { showDeleteConfirm = false },
            title = { Text("Delete Shop Entry?") },
            text = { Text("${editingEntry.itemName} (${IndianFormatUtils.formatInr(editingEntry.amountPaise)}) delete ho jayega.") },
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
                TextButton(onClick = { showDeleteConfirm = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
fun ShopChuktaDialog(
    summary: ShopUdharSummary,
    onDismiss: () -> Unit,
    onConfirmChukta: (paidAmountPaise: Long, paymentMode: PaymentMode, note: String) -> Unit
) {
    val financialColors = LocalFinancialColors.current
    val totalBaki = summary.remainingToPayPaise.coerceAtLeast(0L)
    var amountText by remember(summary.shopName, totalBaki) { mutableStateOf("") }
    var paymentMode by remember { mutableStateOf(PaymentMode.UPI) }
    var note by remember { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    val enteredPaise = IndianFormatUtils.parseRupeeInputToPaise(amountText)

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Icon(
                    imageVector = Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = financialColors.income,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "Udhar Chukta — ${summary.shopName}",
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold
                )
            }
        },
        text = {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Surface(
                    shape = RoundedCornerShape(12.dp),
                    color = financialColors.expenseContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(10.dp)) {
                        Text(
                            text = "Kul Baki: ${IndianFormatUtils.formatInr(totalBaki)}",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = financialColors.onExpenseContainer
                        )
                        if (summary.totalPaidPaise > 0L) {
                            Text(
                                text = "Total Saman ${IndianFormatUtils.formatInr(summary.totalBoughtPaise)} · Pehle Diya ${IndianFormatUtils.formatInr(summary.totalPaidPaise)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = financialColors.onExpenseContainer.copy(alpha = 0.85f)
                            )
                        }
                    }
                }

                PartialOrFullSettleControls(
                    totalBakiPaise = totalBaki,
                    amountText = amountText,
                    onAmountTextChange = {
                        amountText = it
                        errorText = null
                    },
                    isReceiving = false,
                    testTagPrefix = "shop_chukta"
                )

                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .horizontalScroll(rememberScrollState()),
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    PaymentMode.entries.forEach { mode ->
                        ShopQuickChip(
                            label = mode.shortLabel,
                            selected = paymentMode == mode,
                            onClick = { paymentMode = mode }
                        )
                    }
                }

                OutlinedTextField(
                    value = note,
                    onValueChange = { note = it },
                    label = { Text("Note (Optional)") },
                    placeholder = { Text("e.g. Partial ya full payment") },
                    singleLine = true,
                    shape = RoundedCornerShape(12.dp),
                    modifier = Modifier.fillMaxWidth()
                )

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = financialColors.incomeContainer.copy(alpha = 0.65f),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = "Paisa dene ke baad ye apne aap Kharcha (Expense → Udhar Dukan) me save ho jayega.",
                        style = MaterialTheme.typography.labelSmall,
                        color = financialColors.onIncomeContainer,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 8.dp)
                    )
                }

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
                        onConfirmChukta(paise, paymentMode, note.trim())
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = financialColors.income,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("confirm_shop_chukta_button")
            ) {
                Text(
                    text = formatSettleConfirmLabel(false, totalBaki, enteredPaise),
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

@Composable
private fun ShopQuickChip(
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
