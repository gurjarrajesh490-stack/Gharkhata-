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
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.Share
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.ui.theme.LocalFinancialColors
import com.example.util.IndianFormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MilkShareFormatSheet(
    title: String,
    subtitle: String,
    onDismiss: () -> Unit,
    onSharePdf: () -> Unit,
    onShareExcel: () -> Unit,
    onShareText: () -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val financialColors = LocalFinancialColors.current

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(10.dp)
        ) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface
            )
            Text(
                text = subtitle,
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )

            ShareFormatOptionCard(
                icon = Icons.Rounded.PictureAsPdf,
                iconTint = Color(0xFFDC2626),
                containerTint = Color(0xFFDC2626).copy(alpha = 0.11f),
                title = "PDF Bill Share (.pdf)",
                description = "Print-ready saaf PDF table — Date, Matra, Rate aur Kul Price",
                testTag = "milk_share_format_pdf",
                onClick = {
                    onDismiss()
                    onSharePdf()
                }
            )

            ShareFormatOptionCard(
                icon = Icons.Rounded.TableChart,
                iconTint = financialColors.income,
                containerTint = financialColors.income.copy(alpha = 0.11f),
                title = "Excel Sheet Share (.csv)",
                description = "Excel ya Google Sheets me kholne ke liye table file",
                testTag = "milk_share_format_excel",
                onClick = {
                    onDismiss()
                    onShareExcel()
                }
            )

            ShareFormatOptionCard(
                icon = Icons.Rounded.Share,
                iconTint = MaterialTheme.colorScheme.primary,
                containerTint = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.7f),
                title = "Text Message Share",
                description = "WhatsApp ya SMS me seedha hisab message bhejein",
                testTag = "milk_share_format_text",
                onClick = {
                    onDismiss()
                    onShareText()
                }
            )
        }
    }
}

@Composable
private fun ShareFormatOptionCard(
    icon: ImageVector,
    iconTint: Color,
    containerTint: Color,
    title: String,
    description: String,
    testTag: String,
    onClick: () -> Unit
) {
    val financialColors = LocalFinancialColors.current
    Surface(
        shape = RoundedCornerShape(16.dp),
        color = MaterialTheme.colorScheme.surface,
        border = BorderStroke(1.dp, financialColors.cardBorder),
        modifier = Modifier
            .fillMaxWidth()
            .clip(RoundedCornerShape(16.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Row(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 14.dp, vertical = 12.dp),
            verticalAlignment = Alignment.CenterVertically
        ) {
            Box(
                modifier = Modifier
                    .size(44.dp)
                    .clip(RoundedCornerShape(12.dp))
                    .background(containerTint),
                contentAlignment = Alignment.Center
            ) {
                Icon(
                    imageVector = icon,
                    contentDescription = title,
                    tint = iconTint,
                    modifier = Modifier.size(22.dp)
                )
            }
            Spacer(modifier = Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleSmall,
                    fontWeight = FontWeight.Bold,
                    color = MaterialTheme.colorScheme.onSurface
                )
                Text(
                    text = description,
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Icon(
                imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                contentDescription = null,
                tint = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

enum class MilkShareFileFormat {
    PDF,
    EXCEL
}

internal fun stepMonth(year: Int, month: Int, delta: Int): Pair<Int, Int> {
    var totalMonths = (year * 12) + (month - 1) + delta
    if (totalMonths < 0) totalMonths = 0
    return Pair(totalMonths / 12, (totalMonths % 12) + 1)
}

internal fun previousMonthOf(year: Int, month: Int): Pair<Int, Int> =
    stepMonth(year, month, -1)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun MilkMonthShareSheet(
    partyName: String,
    unitLabel: String,
    format: MilkShareFileFormat,
    baseYear: Int,
    baseMonth: Int,
    loadMonthStats: (year: Int, month: Int) -> MilkMonthShareStats,
    onDismiss: () -> Unit,
    onConfirmShare: (year: Int, month: Int) -> Unit
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    val financialColors = LocalFinancialColors.current
    val isPdf = format == MilkShareFileFormat.PDF
    val accentColor = if (isPdf) Color(0xFFB91C1C) else financialColors.income
    val prevPair = remember(baseYear, baseMonth) {
        previousMonthOf(baseYear, baseMonth)
    }

    var selectedYear by remember(partyName, baseYear, baseMonth) {
        mutableIntStateOf(baseYear)
    }
    var selectedMonth by remember(partyName, baseYear, baseMonth) {
        mutableIntStateOf(baseMonth)
    }

    val isCurrentSelected = selectedYear == baseYear && selectedMonth == baseMonth
    val isPreviousSelected = selectedYear == prevPair.first && selectedMonth == prevPair.second
    val selectedLabel = IndianFormatUtils.formatMonthYear(selectedYear, selectedMonth)
    val currentShort = IndianFormatUtils.monthShortName(baseMonth)
    val prevShort = IndianFormatUtils.monthShortName(prevPair.second)
    val stats = loadMonthStats(selectedYear, selectedMonth)

    ModalBottomSheet(
        onDismissRequest = onDismiss,
        sheetState = sheetState,
        containerColor = MaterialTheme.colorScheme.surface
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .navigationBarsPadding()
                .padding(horizontal = 20.dp)
                .padding(bottom = 26.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Text(
                text = "$partyName — ${if (isPdf) "PDF" else "Excel"} Share",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold,
                color = MaterialTheme.colorScheme.onSurface,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Text(
                text = "Kaunsa mahina bhejna hai? Is mahine ya pichle mahine chunein.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )

            // Quick pills: Is Mahine | Pichla Mahina
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                MonthQuickPill(
                    label = "Is Mahine ($currentShort)",
                    selected = isCurrentSelected,
                    accentColor = accentColor,
                    testTag = "milk_share_month_current",
                    onClick = {
                        selectedYear = baseYear
                        selectedMonth = baseMonth
                    },
                    modifier = Modifier.weight(1f)
                )
                MonthQuickPill(
                    label = "Pichla Mahina ($prevShort)",
                    selected = isPreviousSelected,
                    accentColor = accentColor,
                    testTag = "milk_share_month_previous",
                    onClick = {
                        selectedYear = prevPair.first
                        selectedMonth = prevPair.second
                    },
                    modifier = Modifier.weight(1f)
                )
            }

            // Month stepper for any older month
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.55f),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 4.dp, vertical = 2.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    androidx.compose.material3.IconButton(
                        onClick = {
                            val prev = stepMonth(selectedYear, selectedMonth, -1)
                            selectedYear = prev.first
                            selectedMonth = prev.second
                        },
                        modifier = Modifier.testTag("milk_share_month_prev_arrow")
                    ) {
                        Icon(
                            imageVector = androidx.compose.material.icons.Icons.AutoMirrored.Rounded.KeyboardArrowLeft,
                            contentDescription = "Pichla mahina"
                        )
                    }
                    Text(
                        text = selectedLabel,
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.Bold,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    androidx.compose.material3.IconButton(
                        onClick = {
                            val next = stepMonth(selectedYear, selectedMonth, 1)
                            selectedYear = next.first
                            selectedMonth = next.second
                        },
                        modifier = Modifier.testTag("milk_share_month_next_arrow")
                    ) {
                        Icon(
                            imageVector = Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                            contentDescription = "Agla mahina"
                        )
                    }
                }
            }

            // Selected month summary preview
            Surface(
                shape = RoundedCornerShape(14.dp),
                color = if (stats.totalEntries > 0) {
                    accentColor.copy(alpha = 0.08f)
                } else {
                    MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.4f)
                },
                border = BorderStroke(
                    1.dp,
                    if (stats.totalEntries > 0) accentColor.copy(alpha = 0.28f) else financialColors.cardBorder
                ),
                modifier = Modifier.fillMaxWidth()
            ) {
                if (stats.totalEntries > 0) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 12.dp),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = "$selectedLabel Total",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Text(
                                text = com.example.util.IndianFormatUtils.formatInr(stats.totalAmountPaise),
                                style = MaterialTheme.typography.titleLarge,
                                fontWeight = FontWeight.Bold,
                                color = accentColor
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = com.example.util.IndianFormatUtils.formatQty(stats.totalQuantity, unitLabel),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.Bold,
                                color = MaterialTheme.colorScheme.onSurface
                            )
                            Text(
                                text = "${stats.presentDays}d Present · ${stats.absentDays} Abs",
                                style = MaterialTheme.typography.labelSmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                } else {
                    Text(
                        text = "$selectedLabel me koi doodh entry nahi hai.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant,
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)
                    )
                }
            }

            androidx.compose.material3.Button(
                onClick = {
                    onDismiss()
                    onConfirmShare(selectedYear, selectedMonth)
                },
                shape = RoundedCornerShape(14.dp),
                colors = androidx.compose.material3.ButtonDefaults.buttonColors(
                    containerColor = accentColor,
                    contentColor = Color.White
                ),
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("milk_share_month_confirm_button")
            ) {
                Icon(
                    imageVector = if (isPdf) Icons.Rounded.PictureAsPdf else Icons.Rounded.TableChart,
                    contentDescription = null,
                    modifier = Modifier.size(18.dp)
                )
                Spacer(modifier = Modifier.width(8.dp))
                Text(
                    text = "${if (isPdf) "PDF" else "Excel"} Share · $selectedLabel",
                    style = MaterialTheme.typography.labelLarge,
                    fontWeight = FontWeight.Bold
                )
            }
        }
    }
}

data class MilkMonthShareStats(
    val totalEntries: Int,
    val presentDays: Int,
    val absentDays: Int,
    val totalQuantity: Double,
    val totalAmountPaise: Long
)

@Composable
private fun MonthQuickPill(
    label: String,
    selected: Boolean,
    accentColor: Color,
    testTag: String,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val financialColors = LocalFinancialColors.current
    Surface(
        shape = RoundedCornerShape(12.dp),
        color = if (selected) accentColor else MaterialTheme.colorScheme.surface,
        border = if (selected) null else BorderStroke(1.dp, financialColors.cardBorder),
        modifier = modifier
            .clip(RoundedCornerShape(12.dp))
            .clickable(onClick = onClick)
            .testTag(testTag)
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelMedium,
            fontWeight = FontWeight.Bold,
            color = if (selected) Color.White else MaterialTheme.colorScheme.onSurface,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis,
            textAlign = androidx.compose.ui.text.style.TextAlign.Center,
            modifier = Modifier.padding(horizontal = 10.dp, vertical = 12.dp)
        )
    }
}

