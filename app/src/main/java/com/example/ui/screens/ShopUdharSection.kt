package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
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
import androidx.compose.foundation.lazy.LazyRow
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.ArrowDownward
import androidx.compose.material.icons.rounded.ArrowUpward
import androidx.compose.material.icons.rounded.CheckCircleOutline
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material.icons.rounded.ExpandLess
import androidx.compose.material.icons.rounded.ExpandMore
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.ShoppingBag
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.drawBehind
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.model.DateFilterRange
import com.example.model.ShopUdharEntry
import com.example.model.ShopUdharFilter
import com.example.model.ShopUdharSummary
import com.example.model.ShopUdharType
import com.example.ui.FinanceUiState
import com.example.ui.components.DateWiseFilterBar
import com.example.ui.theme.LocalFinancialColors
import com.example.util.IndianFormatUtils
import kotlin.math.abs

@Composable
fun ShopUdharView(
    uiState: FinanceUiState,
    onFilterChange: (ShopUdharFilter) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onDateFilterChange: (DateFilterRange?) -> Unit,
    onAddShopUdharClick: () -> Unit,
    onQuickAddForShop: (ShopUdharSummary, ShopUdharType) -> Unit,
    onEditEntry: (ShopUdharEntry) -> Unit,
    onSettleShop: (ShopUdharSummary) -> Unit,
    onShareAllShopUdhar: () -> Unit,
    onShareShopUdhar: (ShopUdharSummary) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedShopKey by remember { mutableStateOf<String?>(null) }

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
        item(key = "shop_udhar_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Udhar Shop Khata",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Dukan se udhar laya saman, rate aur payment hisab",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (uiState.allShopUdharSummaries.isNotEmpty()) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onShareAllShopUdhar)
                            .testTag("share_all_shop_udhar_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Share Udhar Shop Summary",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(16.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Share",
                                style = MaterialTheme.typography.labelLarge,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }
        }

        item(key = "shop_udhar_hero") {
            ShopUdharHeroCard(
                remainingToPayPaise = uiState.totalShopRemainingPaise,
                totalBoughtPaise = uiState.totalShopBoughtPaise,
                totalPaidPaise = uiState.totalShopPaidPaise,
                shopCount = uiState.allShopUdharSummaries.size,
                activeDateFilterLabel = uiState.shopUdharDateFilter?.label
            )
        }

        item(key = "shop_udhar_search_and_filters") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = uiState.shopUdharSearchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search dukan ya saman (Atta, Khal, Kirana)...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (uiState.shopUdharSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("shop_udhar_search_input")
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val chips = listOf(
                        ShopUdharFilter.ALL to "All",
                        ShopUdharFilter.PENDING to "Baki Hai",
                        ShopUdharFilter.SETTLED to "Clear"
                    )
                    items(chips) { (filter, label) ->
                        val selected = uiState.shopUdharFilter == filter
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = if (selected) null else BorderStroke(1.dp, LocalFinancialColors.current.cardBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .clickable { onFilterChange(filter) }
                                .testTag("shop_udhar_filter_${filter.name.lowercase()}")
                        ) {
                            Text(
                                text = label,
                                style = MaterialTheme.typography.labelLarge,
                                color = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurface,
                                modifier = Modifier.padding(horizontal = 15.dp, vertical = 8.dp)
                            )
                        }
                    }
                }

                DateWiseFilterBar(
                    activeFilter = uiState.shopUdharDateFilter,
                    allDatesLabel = "All Dates",
                    testTagPrefix = "shop_udhar",
                    onFilterChange = onDateFilterChange
                )
            }
        }

        if (uiState.filteredShopUdharSummaries.isEmpty()) {
            item(key = "shop_udhar_empty") {
                EmptyShopUdharCard(
                    hasFilter = uiState.shopUdharFilter != ShopUdharFilter.ALL ||
                        uiState.shopUdharSearchQuery.isNotBlank() ||
                        uiState.shopUdharDateFilter != null,
                    onResetFilter = {
                        onFilterChange(ShopUdharFilter.ALL)
                        onSearchQueryChange("")
                        onDateFilterChange(null)
                    },
                    onAddClick = onAddShopUdharClick
                )
            }
        } else {
            items(
                items = uiState.filteredShopUdharSummaries,
                key = { it.shopName.lowercase() }
            ) { shop ->
                val key = shop.shopName.lowercase()
                val expanded = expandedShopKey == key
                ShopUdharCard(
                    summary = shop,
                    expanded = expanded,
                    onToggleExpand = {
                        expandedShopKey = if (expanded) null else key
                    },
                    onQuickAdd = { type -> onQuickAddForShop(shop, type) },
                    onEditEntry = onEditEntry,
                    onSettle = { onSettleShop(shop) },
                    onShare = { onShareShopUdhar(shop) }
                )
            }
        }
    }
}

@Composable
private fun ShopUdharHeroCard(
    remainingToPayPaise: Long,
    totalBoughtPaise: Long,
    totalPaidPaise: Long,
    shopCount: Int,
    activeDateFilterLabel: String?
) {
    val financialColors = LocalFinancialColors.current
    val brush = Brush.linearGradient(
        colors = listOf(financialColors.heroStart, financialColors.heroEnd)
    )

    Box(
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(24.dp))
            .background(brush)
            .drawBehind {
                drawCircle(
                    color = Color.White.copy(alpha = 0.06f),
                    radius = size.height * 0.6f,
                    center = Offset(size.width * 0.92f, size.height * 0.14f)
                )
            }
            .padding(20.dp)
            .testTag("shop_udhar_hero_card")
    ) {
        Column(modifier = Modifier.fillMaxWidth()) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = buildString {
                        if (activeDateFilterLabel != null) {
                            append("$activeDateFilterLabel · ")
                        }
                        append("Total Dukan Baki (Dena Hai)")
                    },
                    style = MaterialTheme.typography.labelLarge,
                    color = Color.White.copy(alpha = 0.85f),
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis,
                    modifier = Modifier.weight(1f)
                )

                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = Color.White.copy(alpha = 0.16f)
                ) {
                    Text(
                        text = "$shopCount ${if (shopCount == 1) "Shop" else "Shops"}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = IndianFormatUtils.formatInr(remainingToPayPaise),
                style = MaterialTheme.typography.displayMedium,
                color = Color.White,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )

            Spacer(modifier = Modifier.height(16.dp))

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                ShopHeroTile(
                    label = "Saman Laya",
                    amountText = IndianFormatUtils.formatInr(totalBoughtPaise),
                    icon = Icons.Rounded.ArrowUpward,
                    iconTint = Color(0xFFFCA5A5),
                    iconBg = Color(0xFF7F1D1D).copy(alpha = 0.55f),
                    modifier = Modifier.weight(1f)
                )
                ShopHeroTile(
                    label = "Payment Diya",
                    amountText = IndianFormatUtils.formatInr(totalPaidPaise),
                    icon = Icons.Rounded.ArrowDownward,
                    iconTint = Color(0xFF6EE7B7),
                    iconBg = Color(0xFF065F46).copy(alpha = 0.7f),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun ShopHeroTile(
    label: String,
    amountText: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    iconTint: Color,
    iconBg: Color,
    modifier: Modifier = Modifier
) {
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = Color.White.copy(alpha = 0.11f),
        modifier = modifier
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 12.dp, vertical = 11.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(30.dp)
                    .clip(CircleShape)
                    .background(iconBg),
                contentAlignment = Alignment.Center
            ) {
                Icon(imageVector = icon, contentDescription = null, tint = iconTint, modifier = Modifier.size(16.dp))
            }
            Spacer(modifier = Modifier.width(10.dp))
            Column {
                Text(
                    text = label,
                    style = MaterialTheme.typography.labelSmall,
                    color = Color.White.copy(alpha = 0.8f),
                    maxLines = 1
                )
                Text(
                    text = amountText,
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = Color.White,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
private fun ShopUdharCard(
    summary: ShopUdharSummary,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onQuickAdd: (ShopUdharType) -> Unit,
    onEditEntry: (ShopUdharEntry) -> Unit,
    onSettle: () -> Unit,
    onShare: () -> Unit
) {
    val financialColors = LocalFinancialColors.current
    val balanceColor = when {
        summary.remainingToPayPaise > 0L -> financialColors.expense
        summary.remainingToPayPaise < 0L -> financialColors.income
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val statusBadge = when {
        summary.remainingToPayPaise > 0L -> "Baki (Dena Hai)"
        summary.remainingToPayPaise < 0L -> "Advance Jama"
        else -> "Clear"
    }

    val latestItemsPreview = remember(summary.entries) {
        summary.entries
            .filter { it.type == ShopUdharType.BOUGHT }
            .take(2)
            .joinToString(", ") { it.itemName }
    }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, financialColors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shop_udhar_card_${summary.shopName.lowercase().replace(' ', '_')}")
    ) {
        Column {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable(onClick = onToggleExpand)
                    .padding(horizontal = 14.dp, vertical = 14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Box(
                    modifier = Modifier
                        .size(44.dp)
                        .clip(CircleShape)
                        .background(MaterialTheme.colorScheme.primaryContainer),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = Icons.Rounded.Storefront,
                        contentDescription = null,
                        tint = MaterialTheme.colorScheme.primary,
                        modifier = Modifier.size(22.dp)
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = summary.shopName,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            if (summary.totalPaidPaise > 0L) {
                                append("Kul ${IndianFormatUtils.formatInr(summary.totalBoughtPaise)} · Diya ${IndianFormatUtils.formatInr(summary.totalPaidPaise)}")
                                if (summary.remainingToPayPaise == 0L) {
                                    append(" · Chukta ✓")
                                }
                            } else {
                                append("${summary.entryCount} ${if (summary.entryCount == 1) "entry" else "entries"}")
                                if (latestItemsPreview.isNotBlank()) {
                                    append(" · $latestItemsPreview")
                                }
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Spacer(modifier = Modifier.width(6.dp))

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = IndianFormatUtils.formatInr(abs(summary.remainingToPayPaise)),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = balanceColor
                    )
                    Text(
                        text = statusBadge,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = balanceColor
                    )
                }

                Spacer(modifier = Modifier.width(4.dp))

                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            // Always-visible 1-tap bar right next to/under Total Amount: + Saman | + Pay | Chukta
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(start = 14.dp, end = 14.dp, bottom = 12.dp),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = financialColors.expenseContainer,
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onQuickAdd(ShopUdharType.BOUGHT) }
                        .testTag("shop_quick_add_saman_${summary.shopName.lowercase().replace(' ', '_')}")
                ) {
                    Text(
                        text = "+ Saman",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.Bold,
                        color = financialColors.onExpenseContainer,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.75f),
                    modifier = Modifier
                        .weight(0.9f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable { onQuickAdd(ShopUdharType.PAID) }
                        .testTag("shop_quick_pay_${summary.shopName.lowercase().replace(' ', '_')}")
                ) {
                    Text(
                        text = "+ Pay",
                        style = MaterialTheme.typography.labelMedium,
                        fontWeight = FontWeight.SemiBold,
                        color = MaterialTheme.colorScheme.onSurface,
                        textAlign = TextAlign.Center,
                        modifier = Modifier.padding(vertical = 8.dp, horizontal = 6.dp)
                    )
                }

                if (summary.remainingToPayPaise > 0L) {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = financialColors.income,
                        modifier = Modifier
                            .weight(1.1f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onSettle)
                            .testTag("shop_chukta_btn_${summary.shopName.lowercase().replace(' ', '_')}")
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircleOutline,
                                contentDescription = "Udhar Chukta",
                                tint = Color.White,
                                modifier = Modifier.size(15.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Chukta",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.Bold,
                                color = Color.White,
                                maxLines = 1
                            )
                        }
                    }
                } else {
                    Surface(
                        shape = RoundedCornerShape(10.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .weight(0.95f)
                            .clip(RoundedCornerShape(10.dp))
                            .clickable(onClick = onShare)
                    ) {
                        Row(
                            modifier = Modifier.padding(vertical = 8.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.Center,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Share shop hisab",
                                tint = MaterialTheme.colorScheme.primary,
                                modifier = Modifier.size(14.dp)
                            )
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(
                                text = "Share",
                                style = MaterialTheme.typography.labelMedium,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onPrimaryContainer
                            )
                        }
                    }
                }
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = financialColors.cardBorder)

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Saman: ${IndianFormatUtils.formatInr(summary.totalBoughtPaise)} · Paid: ${IndianFormatUtils.formatInr(summary.totalPaidPaise)}",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.weight(1f)
                        )
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .clickable(onClick = onShare)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "Share shop hisab",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(14.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Share",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    // Item-wise Shop Entry History
                    summary.entries.forEach { entry ->
                        val isBought = entry.type == ShopUdharType.BOUGHT
                        val entryColor = if (isBought) financialColors.expense else financialColors.income
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(12.dp))
                                .background(MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f))
                                .clickable { onEditEntry(entry) }
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                modifier = Modifier.weight(1f),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.ShoppingBag,
                                    contentDescription = null,
                                    tint = entryColor,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(8.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(
                                        text = entry.itemName,
                                        style = MaterialTheme.typography.titleSmall,
                                        fontWeight = FontWeight.SemiBold,
                                        color = MaterialTheme.colorScheme.onSurface,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                    Text(
                                        text = buildString {
                                            append(IndianFormatUtils.formatFullDate(entry.year, entry.month, entry.day))
                                            if (entry.note.isNotBlank()) {
                                                append(" · ${entry.note}")
                                            }
                                        },
                                        style = MaterialTheme.typography.bodySmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                                        maxLines = 1,
                                        overflow = TextOverflow.Ellipsis
                                    )
                                }
                            }
                            Spacer(modifier = Modifier.width(8.dp))
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = IndianFormatUtils.formatInr(entry.amountPaise),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = entryColor
                                )
                                Text(
                                    text = if (isBought) "Saman" else "Paid",
                                    style = MaterialTheme.typography.labelSmall,
                                    color = entryColor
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
private fun EmptyShopUdharCard(
    hasFilter: Boolean,
    onResetFilter: () -> Unit,
    onAddClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, LocalFinancialColors.current.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("shop_udhar_empty_card")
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
                    imageVector = Icons.Rounded.Storefront,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = if (hasFilter) "Koi matching dukan nahi mili" else "Udhar Shop Khata Khali Hai",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (hasFilter) {
                    "Search ya filter clear karke sabhi dukan dekhein."
                } else {
                    "Jis dukan se udhar saman late hain uska naam, kya saman laya aur kitne ka laya — sab yahan save karein."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = if (hasFilter) onResetFilter else onAddClick,
                shape = RoundedCornerShape(14.dp),
                modifier = Modifier.testTag("add_first_shop_udhar_button")
            ) {
                if (!hasFilter) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(if (hasFilter) "Clear Filters" else "Add First Shop Saman")
            }
        }
    }
}
