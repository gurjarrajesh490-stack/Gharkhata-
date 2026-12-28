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
import androidx.compose.material.icons.rounded.Groups
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.MarkChatUnread
import androidx.compose.material.icons.rounded.Search
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import com.example.model.CustomerUdharSummary
import com.example.model.DateFilterRange
import com.example.model.MilkPaymentDirection
import com.example.model.MilkUdharPartySummary
import com.example.model.ShopUdharEntry
import com.example.model.ShopUdharFilter
import com.example.model.ShopUdharSummary
import com.example.model.ShopUdharType
import com.example.model.UdharEntry
import com.example.model.UdharFilter
import com.example.model.UdharSubTab
import com.example.model.UdharType
import com.example.ui.FinanceUiState
import com.example.ui.components.DateWiseFilterBar
import com.example.ui.theme.LocalFinancialColors
import com.example.util.IndianFormatUtils
import kotlin.math.abs

@Composable
fun UdharScreen(
    uiState: FinanceUiState,
    onSelectUdharSubTab: (UdharSubTab) -> Unit,
    onFilterChange: (UdharFilter) -> Unit,
    onSearchQueryChange: (String) -> Unit,
    onDateFilterChange: (DateFilterRange?) -> Unit,
    onAddUdharClick: () -> Unit,
    onQuickAddForCustomer: (CustomerUdharSummary, UdharType) -> Unit,
    onEditEntry: (UdharEntry) -> Unit,
    onSettleCustomer: (CustomerUdharSummary) -> Unit,
    onShareAllUdhar: () -> Unit,
    onShareCustomerUdhar: (CustomerUdharSummary) -> Unit,
    onSendWhatsAppReminder: (CustomerUdharSummary) -> Unit,
    onShopFilterChange: (ShopUdharFilter) -> Unit,
    onShopSearchQueryChange: (String) -> Unit,
    onShopDateFilterChange: (DateFilterRange?) -> Unit,
    onAddShopUdharClick: () -> Unit,
    onQuickAddForShop: (ShopUdharSummary, ShopUdharType) -> Unit,
    onEditShopEntry: (ShopUdharEntry) -> Unit,
    onSettleShop: (ShopUdharSummary) -> Unit,
    onShareAllShopUdhar: () -> Unit,
    onShareShopUdhar: (ShopUdharSummary) -> Unit,
    onOpenMilkSales: () -> Unit,
    onOpenMilkPurchase: () -> Unit,
    onSettleMilkParty: (MilkUdharPartySummary) -> Unit,
    modifier: Modifier = Modifier
) {
    var expandedCustomerKey by remember { mutableStateOf<String?>(null) }

    Column(modifier = modifier.fillMaxSize()) {
        UdharSubTabToggleBar(
            selectedSubTab = uiState.udharSubTab,
            pendingShopCount = uiState.pendingShopCount,
            onSelect = onSelectUdharSubTab
        )

        if (uiState.udharSubTab == UdharSubTab.SHOP) {
            ShopUdharView(
                uiState = uiState,
                onFilterChange = onShopFilterChange,
                onSearchQueryChange = onShopSearchQueryChange,
                onDateFilterChange = onShopDateFilterChange,
                onAddShopUdharClick = onAddShopUdharClick,
                onQuickAddForShop = onQuickAddForShop,
                onEditEntry = onEditShopEntry,
                onSettleShop = onSettleShop,
                onShareAllShopUdhar = onShareAllShopUdhar,
                onShareShopUdhar = onShareShopUdhar,
                modifier = Modifier.weight(1f)
            )
        } else {
            LazyColumn(
                modifier = Modifier
                    .fillMaxWidth()
                    .weight(1f),
                contentPadding = PaddingValues(
                    start = 16.dp,
                    end = 16.dp,
                    top = 4.dp,
                    bottom = 104.dp
                ),
                verticalArrangement = Arrangement.spacedBy(14.dp)
            ) {
        item(key = "udhar_header") {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = "Udhar Khata",
                        style = MaterialTheme.typography.headlineSmall,
                        color = MaterialTheme.colorScheme.onBackground
                    )
                    Text(
                        text = "Customer len-den, baki & vasooli tracker",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }

                if (uiState.allCustomerUdharSummaries.isNotEmpty() ||
                    uiState.allShopUdharSummaries.isNotEmpty() ||
                    uiState.syncedMilkSaleUdharForCustomerTab.isNotEmpty() ||
                    uiState.syncedMilkPurchaseUdharForCustomerTab.isNotEmpty()
                ) {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = MaterialTheme.colorScheme.primaryContainer,
                        modifier = Modifier
                            .clip(RoundedCornerShape(12.dp))
                            .clickable(onClick = onShareAllUdhar)
                            .testTag("share_all_udhar_button")
                    ) {
                        Row(
                            modifier = Modifier.padding(horizontal = 12.dp, vertical = 9.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Share,
                                contentDescription = "Share Udhar Summary",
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

        item(key = "udhar_summary_hero") {
            UdharSummaryHeroCard(
                toReceivePaise = uiState.totalUdharToReceivePaise,
                toGivePaise = uiState.totalUdharToGivePaise,
                netBalancePaise = uiState.netUdharBalancePaise,
                customerCount = uiState.allCustomerUdharSummaries.size +
                    uiState.allShopUdharSummaries.size +
                    uiState.syncedMilkSaleUdharForCustomerTab.size +
                    uiState.syncedMilkPurchaseUdharForCustomerTab.size,
                activeDateFilterLabel = uiState.udharDateFilter?.label
            )
        }

        item(key = "udhar_search_and_filters") {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = uiState.udharSearchQuery,
                    onValueChange = onSearchQueryChange,
                    placeholder = { Text("Search customer name, phone or note...") },
                    leadingIcon = { Icon(Icons.Rounded.Search, contentDescription = null) },
                    trailingIcon = {
                        if (uiState.udharSearchQuery.isNotEmpty()) {
                            IconButton(onClick = { onSearchQueryChange("") }) {
                                Icon(Icons.Rounded.Close, contentDescription = "Clear search")
                            }
                        }
                    },
                    singleLine = true,
                    shape = RoundedCornerShape(14.dp),
                    modifier = Modifier
                        .fillMaxWidth()
                        .testTag("udhar_search_input")
                )

                LazyRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    val chips = listOf(
                        UdharFilter.ALL to "All",
                        UdharFilter.TO_RECEIVE to "Lena Hai",
                        UdharFilter.TO_GIVE to "Dena Hai",
                        UdharFilter.SETTLED to "Chukta"
                    )
                    items(chips) { (filter, label) ->
                        val selected = uiState.udharFilter == filter
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.surface,
                            border = if (selected) null else BorderStroke(1.dp, LocalFinancialColors.current.cardBorder),
                            modifier = Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .clickable { onFilterChange(filter) }
                                .testTag("udhar_filter_${filter.name.lowercase()}")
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
                    activeFilter = uiState.udharDateFilter,
                    allDatesLabel = "All Dates",
                    testTagPrefix = "udhar",
                    onFilterChange = onDateFilterChange
                )
            }
        }

        val noUdharMatches = uiState.filteredCustomerUdharSummaries.isEmpty() &&
            uiState.syncedShopUdharForCustomerTab.isEmpty() &&
            uiState.syncedMilkSaleUdharForCustomerTab.isEmpty() &&
            uiState.syncedMilkPurchaseUdharForCustomerTab.isEmpty()

        if (noUdharMatches) {
            item(key = "udhar_empty") {
                EmptyUdharCard(
                    hasFilter = uiState.udharFilter != UdharFilter.ALL ||
                        uiState.udharSearchQuery.isNotBlank() ||
                        uiState.udharDateFilter != null,
                    onResetFilter = {
                        onFilterChange(UdharFilter.ALL)
                        onSearchQueryChange("")
                        onDateFilterChange(null)
                    },
                    onAddClick = onAddUdharClick
                )
            }
        } else {
            if (uiState.syncedMilkSaleUdharForCustomerTab.isNotEmpty()) {
                item(key = "synced_milk_sale_section_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Doodh Bech Total (Auto Lena Hai)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${uiState.syncedMilkSaleUdharForCustomerTab.size} ${if (uiState.syncedMilkSaleUdharForCustomerTab.size == 1) "Customer" else "Customers"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                items(
                    items = uiState.syncedMilkSaleUdharForCustomerTab,
                    key = { "synced_milk_sale_${it.partyId}" }
                ) { party ->
                    SyncedMilkUdharCard(
                        summary = party,
                        onOpenDetails = onOpenMilkSales,
                        onSettle = { onSettleMilkParty(party) }
                    )
                }
            }

            if (uiState.syncedMilkPurchaseUdharForCustomerTab.isNotEmpty()) {
                item(key = "synced_milk_purchase_section_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Doodh Kharid Total (Auto Dena Hai)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${uiState.syncedMilkPurchaseUdharForCustomerTab.size} ${if (uiState.syncedMilkPurchaseUdharForCustomerTab.size == 1) "Vendor" else "Vendors"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                items(
                    items = uiState.syncedMilkPurchaseUdharForCustomerTab,
                    key = { "synced_milk_purchase_${it.partyId}" }
                ) { party ->
                    SyncedMilkUdharCard(
                        summary = party,
                        onOpenDetails = onOpenMilkPurchase,
                        onSettle = { onSettleMilkParty(party) }
                    )
                }
            }

            if (uiState.syncedShopUdharForCustomerTab.isNotEmpty()) {
                item(key = "synced_shop_section_header") {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 2.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = "Udhar Shop Total (Auto Dena Hai)",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        Text(
                            text = "${uiState.syncedShopUdharForCustomerTab.size} ${if (uiState.syncedShopUdharForCustomerTab.size == 1) "Shop" else "Shops"}",
                            style = MaterialTheme.typography.labelSmall,
                            color = MaterialTheme.colorScheme.primary
                        )
                    }
                }

                items(
                    items = uiState.syncedShopUdharForCustomerTab,
                    key = { "synced_shop_${it.shopName.lowercase()}" }
                ) { shop ->
                    SyncedShopTotalCard(
                        summary = shop,
                        onOpenShopDetails = { onSelectUdharSubTab(UdharSubTab.SHOP) },
                        onChukta = { onSettleShop(shop) }
                    )
                }
            }

            if (uiState.filteredCustomerUdharSummaries.isNotEmpty()) {
                val hasSyncedSections = uiState.syncedShopUdharForCustomerTab.isNotEmpty() ||
                    uiState.syncedMilkSaleUdharForCustomerTab.isNotEmpty() ||
                    uiState.syncedMilkPurchaseUdharForCustomerTab.isNotEmpty()
                if (hasSyncedSections) {
                    item(key = "customer_udhar_section_header") {
                        Text(
                            text = "Customers",
                            style = MaterialTheme.typography.labelLarge,
                            fontWeight = FontWeight.Bold,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            modifier = Modifier.padding(horizontal = 2.dp, vertical = 2.dp)
                        )
                    }
                }

                items(
                    items = uiState.filteredCustomerUdharSummaries,
                    key = { it.customerName.lowercase() }
                ) { customer ->
                    val key = customer.customerName.lowercase()
                    val expanded = expandedCustomerKey == key
                    CustomerUdharCard(
                        summary = customer,
                        expanded = expanded,
                        onToggleExpand = {
                            expandedCustomerKey = if (expanded) null else key
                        },
                        onQuickAdd = { type -> onQuickAddForCustomer(customer, type) },
                        onEditEntry = onEditEntry,
                        onSettle = { onSettleCustomer(customer) },
                        onShare = { onShareCustomerUdhar(customer) },
                        onWhatsAppReminder = { onSendWhatsAppReminder(customer) }
                    )
                }
            }
        }
            }
        }
    }
}

@Composable
private fun UdharSubTabToggleBar(
    selectedSubTab: UdharSubTab,
    pendingShopCount: Int,
    onSelect: (UdharSubTab) -> Unit
) {
    val financialColors = LocalFinancialColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, financialColors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 16.dp, vertical = 8.dp)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(4.dp),
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            UdharSubTabChip(
                label = "Customer Udhar",
                icon = Icons.Rounded.Groups,
                selected = selectedSubTab == UdharSubTab.CUSTOMER,
                badgeCount = 0,
                onClick = { onSelect(UdharSubTab.CUSTOMER) },
                testTag = "subtab_udhar_customer",
                modifier = Modifier.weight(1f)
            )
            UdharSubTabChip(
                label = "Udhar Shop",
                icon = Icons.Rounded.Storefront,
                selected = selectedSubTab == UdharSubTab.SHOP,
                badgeCount = pendingShopCount,
                onClick = { onSelect(UdharSubTab.SHOP) },
                testTag = "subtab_udhar_shop",
                modifier = Modifier.weight(1f)
            )
        }
    }
}

@Composable
private fun UdharSubTabChip(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    selected: Boolean,
    badgeCount: Int,
    onClick: () -> Unit,
    testTag: String,
    modifier: Modifier = Modifier
) {
    val bgColor = if (selected) MaterialTheme.colorScheme.primary else Color.Transparent
    val contentColor = if (selected) MaterialTheme.colorScheme.onPrimary else MaterialTheme.colorScheme.onSurfaceVariant

    Surface(
        shape = RoundedCornerShape(12.dp),
        color = bgColor,
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 10.dp, horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = contentColor,
                modifier = Modifier.size(16.dp)
            )
            Spacer(modifier = Modifier.width(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = contentColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            if (badgeCount > 0) {
                Spacer(modifier = Modifier.width(5.dp))
                Surface(
                    shape = RoundedCornerShape(100.dp),
                    color = if (selected) Color.White.copy(alpha = 0.22f) else MaterialTheme.colorScheme.primaryContainer
                ) {
                    Text(
                        text = badgeCount.toString(),
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.Bold,
                        color = if (selected) Color.White else MaterialTheme.colorScheme.primary,
                        modifier = Modifier.padding(horizontal = 6.dp, vertical = 1.dp)
                    )
                }
            }
        }
    }
}

@Composable
private fun UdharSummaryHeroCard(
    toReceivePaise: Long,
    toGivePaise: Long,
    netBalancePaise: Long,
    customerCount: Int,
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
            .testTag("udhar_hero_card")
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
                        append(
                            when {
                                netBalancePaise > 0L -> "Net Lena Hai"
                                netBalancePaise < 0L -> "Net Dena Hai"
                                else -> "Net Udhar Balance"
                            }
                        )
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
                        text = "$customerCount ${if (customerCount == 1) "Customer" else "Customers"}",
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Text(
                text = IndianFormatUtils.formatInr(abs(netBalancePaise)),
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
                UdharHeroTile(
                    label = "Lena Hai (Get)",
                    amountText = IndianFormatUtils.formatInr(toReceivePaise),
                    icon = Icons.Rounded.ArrowDownward,
                    iconTint = Color(0xFF6EE7B7),
                    iconBg = Color(0xFF065F46).copy(alpha = 0.7f),
                    modifier = Modifier.weight(1f)
                )
                UdharHeroTile(
                    label = "Dena Hai (Pay)",
                    amountText = IndianFormatUtils.formatInr(toGivePaise),
                    icon = Icons.Rounded.ArrowUpward,
                    iconTint = Color(0xFFFCA5A5),
                    iconBg = Color(0xFF7F1D1D).copy(alpha = 0.55f),
                    modifier = Modifier.weight(1f)
                )
            }
        }
    }
}

@Composable
private fun UdharHeroTile(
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
private fun CustomerUdharCard(
    summary: CustomerUdharSummary,
    expanded: Boolean,
    onToggleExpand: () -> Unit,
    onQuickAdd: (UdharType) -> Unit,
    onEditEntry: (UdharEntry) -> Unit,
    onSettle: () -> Unit,
    onShare: () -> Unit,
    onWhatsAppReminder: () -> Unit
) {
    val financialColors = LocalFinancialColors.current
    val balanceColor = when {
        summary.netBalancePaise > 0L -> financialColors.income
        summary.netBalancePaise < 0L -> financialColors.expense
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val statusBadge = when {
        summary.netBalancePaise > 0L -> "Lena Hai"
        summary.netBalancePaise < 0L -> "Dena Hai"
        else -> "Chukta"
    }
    val initials = summary.customerName
        .split(" ")
        .filter { it.isNotBlank() }
        .take(2)
        .joinToString("") { it.first().uppercase() }
        .ifEmpty { "U" }

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, financialColors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .testTag("udhar_customer_card_${summary.customerName.lowercase().replace(' ', '_')}")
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
                    Text(
                        text = initials,
                        style = MaterialTheme.typography.titleSmall,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onPrimaryContainer
                    )
                }

                Spacer(modifier = Modifier.width(12.dp))

                Column(modifier = Modifier.weight(1f)) {
                    Text(
                        text = summary.customerName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Text(
                        text = buildString {
                            if (summary.totalGavePaise > 0L && summary.totalGotPaise > 0L) {
                                append("Diya ${IndianFormatUtils.formatInr(summary.totalGavePaise)} · Aaya ${IndianFormatUtils.formatInr(summary.totalGotPaise)}")
                            } else {
                                append("${summary.entryCount} ${if (summary.entryCount == 1) "entry" else "entries"}")
                                if (summary.customerPhone.isNotBlank()) {
                                    append(" · ${summary.customerPhone}")
                                }
                            }
                        },
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                }

                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = IndianFormatUtils.formatInr(abs(summary.netBalancePaise)),
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = balanceColor
                    )
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        Text(
                            text = statusBadge,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = balanceColor
                        )
                        if (summary.netBalancePaise != 0L) {
                            Surface(
                                shape = RoundedCornerShape(100.dp),
                                color = financialColors.income.copy(alpha = 0.14f),
                                border = BorderStroke(1.dp, financialColors.income.copy(alpha = 0.45f)),
                                modifier = Modifier
                                    .clip(RoundedCornerShape(100.dp))
                                    .clickable(onClick = onSettle)
                                    .testTag("customer_quick_chukta_${summary.customerName.lowercase().replace(' ', '_')}")
                            ) {
                                Text(
                                    text = "Chukta",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = financialColors.income,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                                )
                            }
                        }
                    }
                }

                Spacer(modifier = Modifier.width(4.dp))

                Icon(
                    imageVector = if (expanded) Icons.Rounded.ExpandLess else Icons.Rounded.ExpandMore,
                    contentDescription = if (expanded) "Collapse" else "Expand",
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(start = 14.dp, end = 14.dp, bottom = 14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    HorizontalDivider(color = financialColors.cardBorder)

                    // Quick Action Strip: + Diya, + Liya, Settle, Share
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = financialColors.incomeContainer,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onQuickAdd(UdharType.GAVE) }
                        ) {
                            Text(
                                text = "+ Diya",
                                style = MaterialTheme.typography.labelLarge,
                                color = financialColors.onIncomeContainer,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = financialColors.expenseContainer,
                            modifier = Modifier
                                .weight(1f)
                                .clip(RoundedCornerShape(12.dp))
                                .clickable { onQuickAdd(UdharType.GOT) }
                        ) {
                            Text(
                                text = "+ Liya",
                                style = MaterialTheme.typography.labelLarge,
                                color = financialColors.onExpenseContainer,
                                textAlign = TextAlign.Center,
                                modifier = Modifier.padding(vertical = 10.dp)
                            )
                        }
                        Surface(
                            shape = RoundedCornerShape(12.dp),
                            color = MaterialTheme.colorScheme.primaryContainer,
                            modifier = Modifier
                                .clip(RoundedCornerShape(12.dp))
                                .clickable(onClick = onShare)
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Share,
                                    contentDescription = "Share customer udhar",
                                    tint = MaterialTheme.colorScheme.primary,
                                    modifier = Modifier.size(16.dp)
                                )
                                Spacer(modifier = Modifier.width(4.dp))
                                Text(
                                    text = "Share",
                                    style = MaterialTheme.typography.labelLarge,
                                    color = MaterialTheme.colorScheme.onPrimaryContainer
                                )
                            }
                        }
                    }

                    // WhatsApp Payment Reminder button (direct to customer's WhatsApp)
                    Button(
                        onClick = onWhatsAppReminder,
                        shape = RoundedCornerShape(12.dp),
                        colors = ButtonDefaults.buttonColors(
                            containerColor = Color(0xFF1F8E49),
                            contentColor = Color.White
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("whatsapp_reminder_${summary.customerName.lowercase().replace(' ', '_')}")
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.MarkChatUnread,
                            contentDescription = "Send WhatsApp Reminder",
                            modifier = Modifier.size(18.dp)
                        )
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(
                            text = if (summary.customerPhone.isNotBlank()) {
                                "WhatsApp Reminder (${summary.customerPhone})"
                            } else {
                                "Send WhatsApp Reminder"
                            },
                            style = MaterialTheme.typography.labelLarge
                        )
                    }

                    if (summary.netBalancePaise != 0L) {
                        OutlinedButton(
                            onClick = onSettle,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.fillMaxWidth()
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.CheckCircleOutline,
                                contentDescription = null,
                                modifier = Modifier.size(18.dp)
                            )
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = "Mark Chukta (Settle ${IndianFormatUtils.formatInr(abs(summary.netBalancePaise))})"
                            )
                        }
                    }

                    // Customer Entry History
                    summary.entries.forEach { entry ->
                        val isGave = entry.type == UdharType.GAVE
                        val entryColor = if (isGave) financialColors.income else financialColors.expense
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
                            Column(modifier = Modifier.weight(1f)) {
                                Text(
                                    text = entry.note.ifBlank { if (isGave) "Udhar Diya" else "Udhar Liya / Vasooli" },
                                    style = MaterialTheme.typography.titleSmall,
                                    color = MaterialTheme.colorScheme.onSurface,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = IndianFormatUtils.formatFullDate(entry.year, entry.month, entry.day),
                                    style = MaterialTheme.typography.bodySmall,
                                    color = MaterialTheme.colorScheme.onSurfaceVariant
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(
                                    text = IndianFormatUtils.formatInr(entry.amountPaise),
                                    style = MaterialTheme.typography.titleSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = entryColor
                                )
                                Text(
                                    text = if (isGave) "Diya" else "Liya",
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
private fun EmptyUdharCard(
    hasFilter: Boolean,
    onResetFilter: () -> Unit,
    onAddClick: () -> Unit
) {
    Surface(
        shape = RoundedCornerShape(22.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, LocalFinancialColors.current.cardBorder),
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
                    imageVector = Icons.Rounded.Groups,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.primary,
                    modifier = Modifier.size(30.dp)
                )
            }
            Spacer(modifier = Modifier.height(14.dp))
            Text(
                text = if (hasFilter) "No matching customers" else "No Udhar entries yet",
                style = MaterialTheme.typography.titleMedium,
                color = MaterialTheme.colorScheme.onSurface,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = if (hasFilter) {
                    "Try clearing search or filter chips to view all customers."
                } else {
                    "Add customers to track Udhar Diya (Lena Hai), Vasooli (Liya), and share hisab on WhatsApp."
                },
                style = MaterialTheme.typography.bodyMedium,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(16.dp))
            Button(
                onClick = if (hasFilter) onResetFilter else onAddClick,
                shape = RoundedCornerShape(14.dp)
            ) {
                if (!hasFilter) {
                    Icon(Icons.Rounded.Add, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                }
                Text(if (hasFilter) "Clear Filters" else "Add First Udhar")
            }
        }
    }
}

@Composable
private fun SyncedShopTotalCard(
    summary: ShopUdharSummary,
    onOpenShopDetails: () -> Unit,
    onChukta: () -> Unit
) {
    val financialColors = LocalFinancialColors.current
    val remaining = summary.remainingToPayPaise
    val balanceColor = when {
        remaining > 0L -> financialColors.expense
        remaining < 0L -> financialColors.income
        else -> MaterialTheme.colorScheme.onSurfaceVariant
    }
    val statusLabel = when {
        remaining > 0L -> "Dena Hai"
        remaining < 0L -> "Advance"
        else -> "Chukta"
    }
    val safeTag = summary.shopName.lowercase().replace(' ', '_')

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, financialColors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenShopDetails)
            .testTag("synced_shop_total_card_$safeTag")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(financialColors.expenseContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.Storefront,
                    contentDescription = "Udhar Shop",
                    tint = financialColors.expense,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = summary.shopName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = "Shop",
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (summary.totalPaidPaise > 0L) {
                        "Kul ${IndianFormatUtils.formatInr(summary.totalBoughtPaise)} · Diya ${IndianFormatUtils.formatInr(summary.totalPaidPaise)}"
                    } else {
                        "Total ${summary.entryCount} ${if (summary.entryCount == 1) "entry" else "entries"} · Saman ke liye tap karein"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = IndianFormatUtils.formatInr(abs(remaining)),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = balanceColor
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = balanceColor
                    )
                    if (remaining > 0L) {
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = financialColors.income,
                            modifier = Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .clickable(onClick = onChukta)
                                .testTag("synced_shop_chukta_$safeTag")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircleOutline,
                                    contentDescription = "Chukta",
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = "Chukta",
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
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
private fun SyncedMilkUdharCard(
    summary: MilkUdharPartySummary,
    onOpenDetails: () -> Unit,
    onSettle: () -> Unit
) {
    val financialColors = LocalFinancialColors.current
    val isSale = summary.direction == MilkPaymentDirection.SALE_RECEIVED
    val remaining = summary.remainingPaise
    val balanceColor = when {
        remaining == 0L -> MaterialTheme.colorScheme.onSurfaceVariant
        isSale && remaining > 0L -> financialColors.income
        isSale && remaining < 0L -> financialColors.expense
        !isSale && remaining > 0L -> financialColors.expense
        else -> financialColors.income
    }
    val statusLabel = when {
        remaining == 0L -> "Chukta"
        isSale && remaining > 0L -> "Lena Hai"
        isSale && remaining < 0L -> "Advance"
        !isSale && remaining > 0L -> "Dena Hai"
        else -> "Advance"
    }
    val badgeText = if (isSale) "Doodh Bech" else "Doodh Kharid"
    val actionLabel = if (isSale) "Paisa Aaya" else "Chukta"
    val safeTag = "${if (isSale) "sale" else "purchase"}_${summary.partyId}"

    Surface(
        shape = RoundedCornerShape(20.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, financialColors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(20.dp))
            .clickable(onClick = onOpenDetails)
            .testTag("synced_milk_udhar_card_$safeTag")
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 14.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(CircleShape)
                    .background(if (isSale) financialColors.incomeContainer else financialColors.expenseContainer),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = Icons.Rounded.LocalDrink,
                    contentDescription = badgeText,
                    tint = if (isSale) financialColors.income else financialColors.expense,
                    modifier = Modifier.size(22.dp)
                )
            }

            Spacer(modifier = Modifier.width(12.dp))

            Column(modifier = Modifier.weight(1f)) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = summary.partyName,
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.weight(1f, fill = false)
                    )
                    Surface(
                        shape = RoundedCornerShape(6.dp),
                        color = if (isSale) financialColors.incomeContainer else MaterialTheme.colorScheme.secondaryContainer
                    ) {
                        Text(
                            text = badgeText,
                            style = MaterialTheme.typography.labelSmall,
                            fontWeight = FontWeight.SemiBold,
                            color = if (isSale) financialColors.onIncomeContainer else MaterialTheme.colorScheme.onSecondaryContainer,
                            modifier = Modifier.padding(horizontal = 6.dp, vertical = 2.dp)
                        )
                    }
                }
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = if (summary.totalSettledPaise > 0L) {
                        "Kul ${IndianFormatUtils.formatInr(summary.totalBilledPaise)} · ${if (isSale) "Jama" else "Diya"} ${IndianFormatUtils.formatInr(summary.totalSettledPaise)}"
                    } else {
                        "Total ${summary.entryCount} ${if (summary.entryCount == 1) "entry" else "entries"} · Bill ke liye tap karein"
                    },
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }

            Spacer(modifier = Modifier.width(8.dp))

            Column(horizontalAlignment = Alignment.End) {
                Text(
                    text = IndianFormatUtils.formatInr(abs(remaining)),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.Bold,
                    color = balanceColor
                )
                Spacer(modifier = Modifier.height(4.dp))
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Text(
                        text = statusLabel,
                        style = MaterialTheme.typography.labelSmall,
                        fontWeight = FontWeight.SemiBold,
                        color = balanceColor
                    )
                    if (remaining > 0L) {
                        Surface(
                            shape = RoundedCornerShape(100.dp),
                            color = financialColors.income,
                            modifier = Modifier
                                .clip(RoundedCornerShape(100.dp))
                                .clickable(onClick = onSettle)
                                .testTag("synced_milk_settle_$safeTag")
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp),
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.CheckCircleOutline,
                                    contentDescription = actionLabel,
                                    tint = Color.White,
                                    modifier = Modifier.size(13.dp)
                                )
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = actionLabel,
                                    style = MaterialTheme.typography.labelSmall,
                                    fontWeight = FontWeight.Bold,
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }
    }
}


