package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.Edit
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.ShoppingCartCheckout
import androidx.compose.material.icons.rounded.Sync
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.NextDayPlanItem
import com.example.ui.FinanceUiState
import com.example.ui.theme.LocalFinancialColors
import com.example.util.IndianFormatUtils

@Composable
fun NextDayPlanView(
    uiState: FinanceUiState,
    onAddPlanClick: () -> Unit,
    onEditPlanItem: (NextDayPlanItem) -> Unit,
    onMarkBoughtOrUpdatePayment: (NextDayPlanItem) -> Unit,
    onSharePlanList: () -> Unit,
    modifier: Modifier = Modifier
) {
    val financialColors = LocalFinancialColors.current
    val needsPriceUpdate = remember(uiState.nextDayPlans) {
        uiState.nextDayPlans.filter { it.isPurchased && it.needsPaymentUpdate }
    }
    val toBuyItems = remember(uiState.nextDayPlans) {
        uiState.nextDayPlans.filter { !it.isPurchased }
    }
    val completedItems = remember(uiState.nextDayPlans) {
        uiState.nextDayPlans.filter { it.isPurchased && !it.needsPaymentUpdate }
    }
    val totalSyncedSpend = remember(uiState.nextDayPlans) {
        uiState.nextDayPlans.filter { it.isPurchased }.sumOf { it.actualAmountPaise }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 4.dp,
            bottom = 104.dp
        ),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item(key = "plan_hero") {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(22.dp))
                    .background(
                        Brush.linearGradient(
                            colors = listOf(financialColors.heroStart, financialColors.heroEnd)
                        )
                    )
                    .padding(18.dp)
                    .testTag("next_day_plan_hero")
            ) {
                Column(modifier = Modifier.fillMaxWidth()) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "Kal Kya Lana Hai (Next Day Plan)",
                                style = MaterialTheme.typography.titleMedium,
                                color = Color.White
                            )
                            Text(
                                text = "Le aane par auto-kharcha me judega · bina delete kiye update",
                                style = MaterialTheme.typography.bodySmall,
                                color = Color.White.copy(alpha = 0.8f)
                            )
                        }
                        if (toBuyItems.isNotEmpty()) {
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = Color.White.copy(alpha = 0.16f),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(100.dp))
                                    .clickable(onClick = onSharePlanList)
                                    .testTag("share_plan_list_button")
                            ) {
                                Row(
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 7.dp),
                                    verticalAlignment = Alignment.CenterVertically
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Share,
                                        contentDescription = "Share plan list",
                                        tint = Color.White,
                                        modifier = Modifier.size(14.dp)
                                    )
                                    Spacer(modifier = Modifier.width(4.dp))
                                    Text(
                                        text = "Share",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color.White,
                                        fontWeight = FontWeight.SemiBold
                                    )
                                }
                            }
                        }
                    }

                    Spacer(modifier = Modifier.height(14.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        PlanStatPill(
                            label = "Lana Baki",
                            value = toBuyItems.size.toString(),
                            modifier = Modifier.weight(1f)
                        )
                        PlanStatPill(
                            label = "Price Pending",
                            value = needsPriceUpdate.size.toString(),
                            highlightColor = if (needsPriceUpdate.isNotEmpty()) Color(0xFFFDE68A) else Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        PlanStatPill(
                            label = "Auto Kharcha",
                            value = IndianFormatUtils.formatInrCompact(totalSyncedSpend),
                            modifier = Modifier.weight(1f)
                        )
                    }
                }
            }
        }

        if (needsPriceUpdate.isNotEmpty()) {
            item(key = "header_pending_payment") {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.NotificationsActive,
                        contentDescription = null,
                        tint = financialColors.warning,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(
                        text = "Payment Update Pending (${needsPriceUpdate.size})",
                        style = MaterialTheme.typography.labelLarge,
                        color = financialColors.warning
                    )
                }
            }
            items(items = needsPriceUpdate, key = { "pending_${it.id}" }) { item ->
                NextDayPlanItemCard(
                    item = item,
                    onEdit = { onEditPlanItem(item) },
                    onPrimaryAction = { onMarkBoughtOrUpdatePayment(item) }
                )
            }
        }

        if (toBuyItems.isNotEmpty()) {
            item(key = "header_to_buy") {
                Text(
                    text = "Ghar Ke Liye Lana Hai (${toBuyItems.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            items(items = toBuyItems, key = { "buy_${it.id}" }) { item ->
                NextDayPlanItemCard(
                    item = item,
                    onEdit = { onEditPlanItem(item) },
                    onPrimaryAction = { onMarkBoughtOrUpdatePayment(item) }
                )
            }
        }

        if (completedItems.isNotEmpty()) {
            item(key = "header_completed") {
                Text(
                    text = "Le Aaye · Kharcha Me Auto-Updated (${completedItems.size})",
                    style = MaterialTheme.typography.labelLarge,
                    color = financialColors.income
                )
            }
            items(items = completedItems, key = { "done_${it.id}" }) { item ->
                NextDayPlanItemCard(
                    item = item,
                    onEdit = { onEditPlanItem(item) },
                    onPrimaryAction = { onMarkBoughtOrUpdatePayment(item) }
                )
            }
        }

        if (uiState.nextDayPlans.isEmpty()) {
            item(key = "empty_plan") {
                Surface(
                    shape = RoundedCornerShape(22.dp),
                    color = MaterialTheme.colorScheme.surface,
                    border = BorderStroke(1.dp, financialColors.cardBorder),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(24.dp),
                        horizontalAlignment = Alignment.CenterHorizontally
                    ) {
                        Box(
                            modifier = Modifier
                                .size(56.dp)
                                .clip(CircleShape)
                                .background(MaterialTheme.colorScheme.primaryContainer),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ShoppingBag,
                                contentDescription = null,
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(28.dp)
                            )
                        }
                        Spacer(modifier = Modifier.height(14.dp))
                        Text(
                            text = "Kal ke liye koi plan nahi hai",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(6.dp))
                        Text(
                            text = "Ghar ka saman (Sabzi, Doodh, Rashan) pehle se likh lein. Saman laate hi 'Le Aaye' dabayein—kharcha auto jud jayega aur price baad me bina delete kiye update ho jayega.",
                            style = MaterialTheme.typography.bodyMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.Center
                        )
                        Spacer(modifier = Modifier.height(16.dp))
                        Button(
                            onClick = onAddPlanClick,
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.testTag("add_first_plan_button")
                        ) {
                            Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text("Add Next Day Plan")
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun PlanStatPill(
    label: String,
    value: String,
    highlightColor: Color = Color.White,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = Color.White.copy(alpha = 0.12f),
        modifier = modifier
    ) {
        Column(modifier = Modifier.padding(horizontal = 10.dp, vertical = 9.dp)) {
            Text(
                text = label,
                style = MaterialTheme.typography.labelSmall,
                color = Color.White.copy(alpha = 0.78f),
                maxLines = 1
            )
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.Bold,
                color = highlightColor,
                maxLines = 1
            )
        }
    }
}

@Composable
private fun NextDayPlanItemCard(
    item: NextDayPlanItem,
    onEdit: () -> Unit,
    onPrimaryAction: () -> Unit
) {
    val financialColors = LocalFinancialColors.current
    val tomorrow = remember { IndianFormatUtils.tomorrowYmd() }
    val today = remember { IndianFormatUtils.todayYmd() }

    val dateBadge = when {
        item.planYear == tomorrow.year && item.planMonth == tomorrow.month && item.planDay == tomorrow.day ->
            "Kal · ${IndianFormatUtils.formatFullDate(item.planYear, item.planMonth, item.planDay)}"
        item.planYear == today.year && item.planMonth == today.month && item.planDay == today.day ->
            "Aaj · ${IndianFormatUtils.formatFullDate(item.planYear, item.planMonth, item.planDay)}"
        else -> IndianFormatUtils.formatFullDate(item.planYear, item.planMonth, item.planDay)
    }

    val borderColor = when {
        item.isPurchased && item.needsPaymentUpdate -> financialColors.warning.copy(alpha = 0.65f)
        item.isPurchased -> financialColors.income.copy(alpha = 0.35f)
        else -> financialColors.cardBorder
    }

    Surface(
        shape = RoundedCornerShape(18.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(if (item.needsPaymentUpdate) 1.5.dp else 1.dp, borderColor),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(18.dp))
            .clickable(onClick = onEdit)
            .testTag("plan_card_${item.id}")
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(item.category.accentColor.copy(alpha = 0.14f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = item.category.icon,
                        contentDescription = item.category.displayName,
                        tint = item.category.accentColor,
                        modifier = Modifier.size(21.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = item.title,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Spacer(modifier = Modifier.height(2.dp))
                    Text(
                        text = buildString {
                            append(dateBadge)
                            if (item.note.isNotBlank()) append(" · ${item.note}")
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(8.dp))

                Column(horizontalAlignment = Alignment.End) {
                    if (item.isPurchased) {
                        Text(
                            text = if (item.actualAmountPaise > 0L) {
                                IndianFormatUtils.formatInr(item.actualAmountPaise)
                            } else {
                                "₹ Pending"
                            },
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.Bold,
                            color = if (item.needsPaymentUpdate) financialColors.warning else financialColors.income
                        )
                    } else if (item.estimatedAmountPaise > 0L) {
                        Text(
                            text = "~${IndianFormatUtils.formatInr(item.estimatedAmountPaise)}",
                            style = MaterialTheme.typography.labelLarge,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    } else {
                        Text(
                            text = "Price TBD",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(10.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    if (item.isPurchased && item.needsPaymentUpdate) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = financialColors.warningContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.NotificationsActive,
                                    contentDescription = null,
                                    tint = financialColors.warning,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Kharcha me juda · Price update karein",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = financialColors.onWarningContainer
                                )
                            }
                        }
                    } else if (item.isPurchased) {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = financialColors.incomeContainer
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircle,
                                    contentDescription = null,
                                    tint = financialColors.income,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Auto-synced in Kharcha (${item.paymentMode.shortLabel})",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.SemiBold,
                                    color = financialColors.onIncomeContainer
                                )
                            }
                        }
                    } else {
                        Surface(
                            shape = RoundedCornerShape(8.dp),
                            color = MaterialTheme.colorScheme.surfaceVariant
                        ) {
                            Text(
                                text = item.category.shortName,
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant,
                                modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                            )
                        }
                    }
                }

                // Primary action button: "Le Aaye" / "Update ₹"
                val actionBg = when {
                    !item.isPurchased -> MaterialTheme.colorScheme.primary
                    item.needsPaymentUpdate -> financialColors.warning
                    else -> MaterialTheme.colorScheme.surfaceVariant
                }
                val actionContent = when {
                    !item.isPurchased -> MaterialTheme.colorScheme.onPrimary
                    item.needsPaymentUpdate -> Color.White
                    else -> MaterialTheme.colorScheme.onSurface
                }

                Button(
                    onClick = onPrimaryAction,
                    shape = RoundedCornerShape(10.dp),
                    colors = ButtonDefaults.buttonColors(
                        containerColor = actionBg,
                        contentColor = actionContent
                    ),
                    contentPadding = PaddingValues(horizontal = 12.dp, vertical = 6.dp),
                    modifier = Modifier.testTag("plan_action_${item.id}")
                ) {
                    Icon(
                        imageVector = when {
                            !item.isPurchased -> Icons.Rounded.ShoppingCartCheckout
                            item.needsPaymentUpdate -> Icons.Rounded.Sync
                            else -> Icons.Rounded.Edit
                        },
                        contentDescription = null,
                        modifier = Modifier.size(15.dp)
                    )
                    Spacer(modifier = Modifier.width(5.dp))
                    Text(
                        text = when {
                            !item.isPurchased -> "Le Aaye"
                            item.needsPaymentUpdate -> "Update ₹"
                            else -> "Edit ₹"
                        },
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold
                    )
                }
            }
        }
    }
}
