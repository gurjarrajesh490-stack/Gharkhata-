package com.example.ui.components

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.compose.ui.focus.FocusRequester
import androidx.compose.ui.focus.focusRequester
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.model.CustomerUdharSummary
import com.example.ui.theme.LocalFinancialColors
import com.example.util.IndianFormatUtils
import kotlin.math.abs

internal fun computeRemainingAfterPayment(totalBakiPaise: Long, enteredPaise: Long?): Long {
    val safeTotal = totalBakiPaise.coerceAtLeast(0L)
    val safeEntered = (enteredPaise ?: 0L).coerceAtLeast(0L)
    return safeTotal - safeEntered
}

internal fun formatSettleConfirmLabel(
    isReceiving: Boolean,
    totalBakiPaise: Long,
    enteredPaise: Long?
): String {
    if (enteredPaise == null || enteredPaise <= 0L) {
        return if (isReceiving) "Save Income" else "Chukta Karein"
    }
    val remaining = computeRemainingAfterPayment(totalBakiPaise, enteredPaise)
    return when {
        remaining == 0L -> "Poora Chukta"
        remaining > 0L -> "Save ${IndianFormatUtils.formatInr(enteredPaise)}"
        else -> "Save Advance"
    }
}

@Composable
fun PartialOrFullSettleControls(
    totalBakiPaise: Long,
    amountText: String,
    onAmountTextChange: (String) -> Unit,
    isReceiving: Boolean,
    testTagPrefix: String,
    modifier: Modifier = Modifier
) {
    val financialColors = LocalFinancialColors.current
    val safeTotal = totalBakiPaise.coerceAtLeast(0L)
    val enteredPaise = IndianFormatUtils.parseRupeeInputToPaise(amountText)
    val remainingAfter = computeRemainingAfterPayment(safeTotal, enteredPaise)
    val focusRequester = remember { FocusRequester() }

    LaunchedEffect(Unit) {
        runCatching { focusRequester.requestFocus() }
    }

    Column(
        modifier = modifier.fillMaxWidth(),
        verticalArrangement = Arrangement.spacedBy(6.dp)
    ) {
        OutlinedTextField(
            value = amountText,
            onValueChange = onAmountTextChange,
            label = {
                Text(
                    if (isReceiving) "Kitna Paisa Aaya (₹)" else "Kitna Paisa Diya (₹)"
                )
            },
            placeholder = { Text("Amount daalein") },
            prefix = { Text("₹") },
            singleLine = true,
            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
            shape = RoundedCornerShape(12.dp),
            modifier = Modifier
                .fillMaxWidth()
                .focusRequester(focusRequester)
                .testTag("${testTagPrefix}_amount_input")
        )

        if (safeTotal > 0L && enteredPaise != null && enteredPaise > 0L) {
            val remainingColor = when {
                remainingAfter > 0L -> financialColors.expense
                else -> financialColors.income
            }
            val remainingText = when {
                remainingAfter == 0L -> "Poora Chukta ✓ (₹0 baki)"
                remainingAfter > 0L -> "Baki rahega: ${IndianFormatUtils.formatInr(remainingAfter)}"
                else -> "Advance jama: ${IndianFormatUtils.formatInr(abs(remainingAfter))}"
            }
            Text(
                text = remainingText,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = FontWeight.Bold,
                color = remainingColor,
                modifier = Modifier
                    .padding(horizontal = 4.dp)
                    .testTag("${testTagPrefix}_remaining_preview")
            )
        }
    }
}

@Composable
fun CustomerUdharSettleDialog(
    summary: CustomerUdharSummary,
    onDismiss: () -> Unit,
    onConfirm: (amountPaise: Long, note: String) -> Unit
) {
    val financialColors = LocalFinancialColors.current
    val isReceiving = summary.netBalancePaise > 0L
    val totalBaki = abs(summary.netBalancePaise)
    var amountText by remember(summary.customerName, totalBaki) { mutableStateOf("") }
    var errorText by remember { mutableStateOf<String?>(null) }
    val enteredPaise = IndianFormatUtils.parseRupeeInputToPaise(amountText)

    AlertDialog(
        onDismissRequest = onDismiss,
        icon = {
            Icon(
                imageVector = if (isReceiving) Icons.Rounded.CheckCircleOutline else Icons.Rounded.CheckCircle,
                contentDescription = null,
                tint = if (isReceiving) financialColors.income else financialColors.expense
            )
        },
        title = {
            Text(
                text = if (isReceiving) "Paisa Aaya — ${summary.customerName}" else "Udhar Chukta — ${summary.customerName}",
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
                    color = if (isReceiving) financialColors.incomeContainer else financialColors.expenseContainer,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Text(
                        text = if (isReceiving) {
                            "Kul Baki (Lena Hai): ${IndianFormatUtils.formatInr(totalBaki)}"
                        } else {
                            "Kul Baki (Dena Hai): ${IndianFormatUtils.formatInr(totalBaki)}"
                        },
                        style = MaterialTheme.typography.labelLarge,
                        fontWeight = FontWeight.Bold,
                        color = if (isReceiving) financialColors.onIncomeContainer else financialColors.onExpenseContainer,
                        modifier = Modifier.padding(12.dp)
                    )
                }

                PartialOrFullSettleControls(
                    totalBakiPaise = totalBaki,
                    amountText = amountText,
                    onAmountTextChange = {
                        amountText = it
                        errorText = null
                    },
                    isReceiving = isReceiving,
                    testTagPrefix = "customer_settle"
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
                        onConfirm(paise, "")
                    }
                },
                colors = ButtonDefaults.buttonColors(
                    containerColor = if (isReceiving) financialColors.income else MaterialTheme.colorScheme.primary,
                    contentColor = Color.White
                ),
                modifier = Modifier.testTag("customer_settle_confirm_button")
            ) {
                Text(
                    text = formatSettleConfirmLabel(isReceiving, totalBaki, enteredPaise),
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
