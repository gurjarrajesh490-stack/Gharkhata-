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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.BrightnessAuto
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.DeleteForever
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.LightMode
import androidx.compose.material.icons.rounded.Shield
import androidx.compose.material.icons.rounded.TableChart
import androidx.compose.material.icons.rounded.UploadFile
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.BuildConfig
import com.example.model.ThemePreference
import com.example.ui.FinanceUiState
import com.example.ui.theme.LocalFinancialColors

@Composable
fun DataSettingsScreen(
    uiState: FinanceUiState,
    onThemePreferenceChange: (ThemePreference) -> Unit,
    onExportJsonClick: () -> Unit,
    onRestoreJsonClick: () -> Unit,
    onExportCsvClick: () -> Unit,
    onConfirmRestore: (replaceExisting: Boolean) -> Unit,
    onDismissPendingRestore: () -> Unit,
    onClearAllData: () -> Unit,
    modifier: Modifier = Modifier
) {
    val financialColors = LocalFinancialColors.current
    var showClearDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(
            start = 16.dp,
            end = 16.dp,
            top = 12.dp,
            bottom = 104.dp
        ),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item(key = "data_header") {
            Column {
                Text(
                    text = "Backup & Settings",
                    style = MaterialTheme.typography.headlineSmall,
                    color = MaterialTheme.colorScheme.onBackground
                )
                Text(
                    text = "Private on-device ledger · v${BuildConfig.VERSION_NAME} (data safe across updates)",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }

        // Local Vault Card
        item(key = "vault_summary") {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.primaryContainer.copy(alpha = 0.55f),
                border = BorderStroke(1.dp, MaterialTheme.colorScheme.primary.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(18.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(48.dp)
                            .clip(RoundedCornerShape(14.dp))
                            .background(MaterialTheme.colorScheme.primary),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = Icons.Rounded.Shield,
                            contentDescription = "Local private storage",
                            tint = MaterialTheme.colorScheme.onPrimary,
                            modifier = Modifier.size(26.dp)
                        )
                    }
                    Spacer(modifier = Modifier.width(14.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "100% Local On-Device Storage",
                            style = MaterialTheme.typography.titleMedium,
                            color = MaterialTheme.colorScheme.onSurface
                        )
                        Spacer(modifier = Modifier.height(3.dp))
                        Text(
                            text = "${uiState.totalAllTimeTransactions} entries · ${uiState.totalAllTimeUdharEntries} udhar · ${uiState.totalAllTimeShopUdharEntries} shop udhar · ${uiState.totalAllTimeMilkCustomers} milk customers (${uiState.totalAllTimeMilkSales} sales) · ${uiState.totalAllTimePlans} plans · ${uiState.totalConfiguredBudgets} budgets saved locally.",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }

        // Appearance (Light Mode Default + Optional Dark Mode)
        item(key = "theme_card") {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, financialColors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(18.dp)) {
                    Text(
                        text = "Appearance",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface
                    )
                    Text(
                        text = "Clean light paper ledger by default, or switch to dark mode",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(14.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ThemeOptionTile(
                            label = "Light",
                            icon = Icons.Rounded.LightMode,
                            selected = uiState.themePreference == ThemePreference.LIGHT,
                            onClick = { onThemePreferenceChange(ThemePreference.LIGHT) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_light")
                        )
                        ThemeOptionTile(
                            label = "Dark",
                            icon = Icons.Rounded.DarkMode,
                            selected = uiState.themePreference == ThemePreference.DARK,
                            onClick = { onThemePreferenceChange(ThemePreference.DARK) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_dark")
                        )
                        ThemeOptionTile(
                            label = "System",
                            icon = Icons.Rounded.BrightnessAuto,
                            selected = uiState.themePreference == ThemePreference.SYSTEM,
                            onClick = { onThemePreferenceChange(ThemePreference.SYSTEM) },
                            modifier = Modifier
                                .weight(1f)
                                .testTag("theme_system")
                        )
                    }
                }
            }
        }

        // Data Portability: JSON Backup, JSON Restore, CSV Export
        item(key = "export_backup_card") {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, financialColors.cardBorder),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(vertical = 8.dp)) {
                    Text(
                        text = "Backup & Export",
                        style = MaterialTheme.typography.titleMedium,
                        color = MaterialTheme.colorScheme.onSurface,
                        modifier = Modifier.padding(horizontal = 18.dp, vertical = 10.dp)
                    )

                    DataActionRow(
                        icon = Icons.Rounded.Download,
                        iconTint = MaterialTheme.colorScheme.primary,
                        title = "Backup Data (JSON)",
                        subtitle = "Save complete family records & monthly budgets as a portable .json file",
                        onClick = onExportJsonClick,
                        testTag = "export_json_button"
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        color = financialColors.cardBorder
                    )
                    DataActionRow(
                        icon = Icons.Rounded.UploadFile,
                        iconTint = financialColors.income,
                        title = "Restore from JSON Backup",
                        subtitle = "Import a saved GharKhata .json backup (merge or replace)",
                        onClick = onRestoreJsonClick,
                        testTag = "restore_json_button"
                    )
                    HorizontalDivider(
                        modifier = Modifier.padding(horizontal = 18.dp),
                        color = financialColors.cardBorder
                    )
                    DataActionRow(
                        icon = Icons.Rounded.TableChart,
                        iconTint = financialColors.warning,
                        title = "Export Spreadsheet (CSV)",
                        subtitle = "Download UTF-8 CSV for Excel or Google Sheets with ₹ amounts",
                        onClick = onExportCsvClick,
                        testTag = "export_csv_button"
                    )
                }
            }
        }

        // Danger zone: Clear all local data
        item(key = "clear_data_card") {
            Surface(
                shape = RoundedCornerShape(22.dp),
                color = MaterialTheme.colorScheme.surface,
                border = BorderStroke(1.dp, financialColors.danger.copy(alpha = 0.25f)),
                modifier = Modifier.fillMaxWidth()
            ) {
                DataActionRow(
                    icon = Icons.Rounded.DeleteForever,
                    iconTint = financialColors.danger,
                    title = "Reset Local Data",
                    subtitle = "Permanently erase all entries and budgets from this device",
                    onClick = { showClearDialog = true },
                    testTag = "clear_all_data_button"
                )
            }
        }
    }

    // Restore Mode Confirmation Dialog
    uiState.pendingRestoreData?.let { pending ->
        AlertDialog(
            onDismissRequest = onDismissPendingRestore,
            title = { Text("Restore Backup?") },
            text = {
                Text(
                    text = "Found ${pending.transactions.size} entries, ${pending.udharEntries.size} udhar records, ${pending.shopUdharEntries.size} shop udhar entries, ${pending.milkCustomers.size} milk customers (${pending.milkSaleEntries.size} daily sales), ${pending.nextDayPlans.size} plans, and ${pending.budgets.size} category budgets.\n\n" +
                        "Choose Merge to keep existing records and add backup entries, or Replace All to overwrite current data."
                )
            },
            confirmButton = {
                Button(
                    onClick = { onConfirmRestore(false) },
                    modifier = Modifier.testTag("restore_merge_button")
                ) {
                    Text("Merge")
                }
            },
            dismissButton = {
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    TextButton(onClick = onDismissPendingRestore) {
                        Text("Cancel")
                    }
                    OutlinedButton(
                        onClick = { onConfirmRestore(true) },
                        colors = ButtonDefaults.outlinedButtonColors(
                            contentColor = financialColors.danger
                        ),
                        modifier = Modifier.testTag("restore_replace_button")
                    ) {
                        Text("Replace All")
                    }
                }
            }
        )
    }

    if (showClearDialog) {
        AlertDialog(
            onDismissRequest = { showClearDialog = false },
            title = { Text("Erase all family records?") },
            text = {
                Text("This will delete all ${uiState.totalAllTimeTransactions} entries and ${uiState.totalConfiguredBudgets} budgets on this device. Consider saving a JSON backup first.")
            },
            confirmButton = {
                Button(
                    onClick = {
                        showClearDialog = false
                        onClearAllData()
                    },
                    colors = ButtonDefaults.buttonColors(
                        containerColor = financialColors.danger,
                        contentColor = Color.White
                    )
                ) {
                    Text("Erase Everything")
                }
            },
            dismissButton = {
                TextButton(onClick = { showClearDialog = false }) {
                    Text("Cancel")
                }
            }
        )
    }
}

@Composable
private fun ThemeOptionTile(
    label: String,
    icon: ImageVector,
    selected: Boolean,
    onClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val financialColors = LocalFinancialColors.current
    Surface(
        shape = RoundedCornerShape(14.dp),
        color = if (selected) MaterialTheme.colorScheme.primaryContainer else MaterialTheme.colorScheme.surfaceVariant.copy(alpha = 0.65f),
        border = BorderStroke(
            width = if (selected) 1.5.dp else 1.dp,
            color = if (selected) MaterialTheme.colorScheme.primary else financialColors.cardBorder
        ),
        modifier = modifier
            .clip(RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
    ) {
        Column(
            modifier = Modifier.padding(vertical = 12.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = if (selected) MaterialTheme.colorScheme.primary else MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.size(20.dp)
            )
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = label,
                style = MaterialTheme.typography.labelLarge,
                fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium,
                color = if (selected) MaterialTheme.colorScheme.onPrimaryContainer else MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }
}

@Composable
private fun DataActionRow(
    icon: ImageVector,
    iconTint: Color,
    title: String,
    subtitle: String,
    onClick: () -> Unit,
    testTag: String
) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clickable(onClick = onClick)
            .padding(horizontal = 18.dp, vertical = 14.dp)
            .testTag(testTag),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            modifier = Modifier
                .size(42.dp)
                .clip(RoundedCornerShape(12.dp))
                .background(iconTint.copy(alpha = 0.14f)),
            contentAlignment = Alignment.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = null,
                tint = iconTint,
                modifier = Modifier.size(22.dp)
            )
        }
        Spacer(modifier = Modifier.width(14.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(
                text = title,
                style = MaterialTheme.typography.titleSmall,
                color = MaterialTheme.colorScheme.onSurface
            )
            Spacer(modifier = Modifier.height(2.dp))
            Text(
                text = subtitle,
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
