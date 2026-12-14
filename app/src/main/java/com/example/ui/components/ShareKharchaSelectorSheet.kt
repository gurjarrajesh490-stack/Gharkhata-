package com.example.ui.components

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.heightIn
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.PersonOutline
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material3.Button
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.res.stringResource
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.R
import com.example.model.FamilyTransaction
import com.example.model.TransactionType
import com.example.ui.theme.LocalFinancialColors
import com.example.util.IndianFormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ShareKharchaSelectorSheet(
    transactions: List<FamilyTransaction>,
    periodSubtitle: String,
    onDismiss: () -> Unit,
    onShareSelected: (List<FamilyTransaction>) -> Unit,
    onShareFullSummary: () -> Unit
) {
    val financialColors = LocalFinancialColors.current
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)

    val expenseItems = remember(transactions) {
        transactions.filter { it.type == TransactionType.EXPENSE }
    }
    var showOnlyExpenses by remember(expenseItems) {
        mutableStateOf(expenseItems.isNotEmpty())
    }
    val visibleItems = remember(transactions, expenseItems, showOnlyExpenses) {
        if (showOnlyExpenses && expenseItems.isNotEmpty()) expenseItems else transactions
    }

    var selectedIds by remember(visibleItems) {
        mutableStateOf(visibleItems.map { it.id }.toSet())
    }

    val selectedList = remember(visibleItems, selectedIds) {
        visibleItems.filter { it.id in selectedIds }
    }
    val selectedTotalPaise = remember(selectedList) {
        selectedList.sumOf { it.amountPaise }
    }
    val allSelected = visibleItems.isNotEmpty() && selectedList.size == visibleItems.size

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface,
        shape = RoundedCornerShape(topStart = 28.dp, topEnd = 28.dp)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Select Kharcha to Share",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "$periodSubtitle · Kitne kharche bhejne hain chunein",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = onDismiss) {
                    Icon(
                        imageVector = Icons.Rounded.Close,
                        contentDescription = stringResource(R.string.cd_close)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))

            // Quick filter + Select All / Clear row
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    if (expenseItems.isNotEmpty() && expenseItems.size != transactions.size) {
                        ShareFilterChip(
                            label = "Sirf Kharcha (${expenseItems.size})",
                            selected = showOnlyExpenses,
                            onClick = { showOnlyExpenses = true },
                            testTag = "share_filter_kharcha_only"
                        )
                        ShareFilterChip(
                            label = "All (${transactions.size})",
                            selected = !showOnlyExpenses,
                            onClick = { showOnlyExpenses = false },
                            testTag = "share_filter_all"
                        )
                    } else {
                        Text(
                            text = "${selectedList.size} of ${visibleItems.size} selected",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                TextButton(
                    onClick = {
                        selectedIds = if (allSelected) {
                            emptySet()
                        } else {
                            visibleItems.map { it.id }.toSet()
                        }
                    },
                    modifier = Modifier.testTag("share_toggle_select_all")
                ) {
                    Text(if (allSelected) "Clear All" else "Select All")
                }
            }

            if (expenseItems.isNotEmpty() && expenseItems.size != transactions.size) {
                Text(
                    text = "${selectedList.size} of ${visibleItems.size} selected · Total ${IndianFormatUtils.formatInr(selectedTotalPaise)}",
                    style = MaterialTheme.typography.labelMedium,
                    color = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.padding(bottom = 6.dp)
                )
            } else {
                Spacer(modifier = Modifier.height(4.dp))
            }

            // Selectable entry list
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .heightIn(max = 360.dp),
                verticalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                items(items = visibleItems, key = { it.id }) { tx ->
                    val isChecked = tx.id in selectedIds
                    val isIncome = tx.type == TransactionType.INCOME
                    val amountColor = if (isIncome) financialColors.income else financialColors.expense

                    Surface(
                        shape = RoundedCornerShape(16.dp),
                        color = if (isChecked) {
                            MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.45f)
                        } else {
                            MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.45f)
                        },
                        border = BorderStroke(
                            width = if (isChecked) 1.5.dp else 1.dp,
                            color = if (isChecked) MaterialTheme.colorScheme.primary else financialColors.cardBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .clip(RoundedCornerShape(16.dp))
                            .clickable {
                                selectedIds = if (isChecked) {
                                    selectedIds - tx.id
                                } else {
                                    selectedIds + tx.id
                                }
                            }
                            .testTag("share_select_item_${tx.id}")
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 10.dp, vertical = 10.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Checkbox(
                                checked = isChecked,
                                onCheckedChange = { checked ->
                                    selectedIds = if (checked) {
                                        selectedIds + tx.id
                                    } else {
                                        selectedIds - tx.id
                                    }
                                },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = MaterialTheme.colorScheme.primary
                                )
                            )

                            Box(
                                modifier = Modifier
                                    .size(36.dp)
                                    .clip(RoundedCornerShape(10.dp))
                                    .background(tx.category.accentColor.copy(alpha = 0.14f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = tx.category.icon,
                                    contentDescription = null,
                                    tint = tx.category.accentColor,
                                    modifier = Modifier.size(18.dp)
                                )
                            }

                            Spacer(modifier = Modifier.width(10.dp))

                            val isShopPayment = tx.category == com.example.model.HouseholdCategory.UDHAR_SHOP
                            val displayTitle = when {
                                isShopPayment && tx.customerName.isNotBlank() &&
                                    (tx.note.isBlank() || tx.note.startsWith("Udhar Dukan:", ignoreCase = true)) ->
                                    tx.customerName
                                isShopPayment ->
                                    tx.note
                                        .removePrefix("Udhar Dukan:")
                                        .removePrefix("udhar dukan:")
                                        .trim()
                                        .ifBlank { tx.customerName.ifBlank { "Dukan Payment" } }
                                else -> tx.note.ifBlank { tx.category.displayName }
                            }
                            val showCustomer = tx.customerName.isNotBlank() &&
                                !displayTitle.contains(tx.customerName, ignoreCase = true)

                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = displayTitle,
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Row(
                                    verticalAlignment = Alignment.CenterVertically,
                                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                                ) {
                                    Text(
                                        text = "${IndianFormatUtils.formatFullDate(tx.year, tx.month, tx.day)} · ${tx.paymentMode.shortLabel}",
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    if (showCustomer) {
                                        Icon(
                                            imageVector = Icons.Rounded.PersonOutline,
                                            contentDescription = null,
                                            tint = MaterialTheme.colorScheme.primary,
                                            modifier = Modifier.size(12.dp)
                                        )
                                        Text(
                                            text = tx.customerName,
                                            style = MaterialTheme.typography.labelSmall,
                                            color = MaterialTheme.colorScheme.primary,
                                            maxLines = 1,
                                            overflow = TextOverflow.Ellipsis
                                        )
                                    }
                                }
                            }

                            Spacer(modifier = Modifier.width(8.dp))

                            Text(
                                text = IndianFormatUtils.formatInr(tx.amountPaise),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = amountColor,
                                maxLines = 1
                            )
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.height(14.dp))

            Button(
                onClick = { onShareSelected(selectedList) },
                enabled = selectedList.isNotEmpty(),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier
                    .fillMaxWidth()
                    .height(52.dp)
                    .testTag("confirm_share_selected_button")
            ) {
                Icon(
                    imageVector = Icons.Rounded.Share,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = if (selectedList.isEmpty()) {
                        "Select at least 1 entry"
                    } else {
                        "Share Selected (${selectedList.size}) · ${IndianFormatUtils.formatInr(selectedTotalPaise)}"
                    },
                    style = MaterialTheme.typography.titleSmall
                )
            }

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(top = 4.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.Center
            ) {
                TextButton(
                    onClick = onShareFullSummary,
                    modifier = Modifier.testTag("share_full_summary_button")
                ) {
                    Text(
                        text = "Ya Poora Kamai-Kharcha Summary Share Karein",
                        style = MaterialTheme.typography.labelMedium
                    )
                }
            }
        }
    }
}

@Composable
private fun ShareFilterChip(
    label: String,
    selected: Boolean,
    onClick: () -> Unit,
    testTag: String
) {
    val financialColors = LocalFinancialColors.current
    Surface(
        shape = RoundedCornerShape(100.dp),
        color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surfaceVariant,
        border = if (selected) null else BorderStroke(1.dp, financialColors.cardBorder),
        modifier = Modifier
            .clip(RoundedCornerShape(100.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant,
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
        )
    }
}
