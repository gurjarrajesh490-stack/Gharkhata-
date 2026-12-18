package com.example.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.model.CustomerMonthlyMilkSummary
import com.example.model.DailyMilkCustomerRow
import com.example.model.DailyMilkPurchaseRow
import com.example.model.MilkPricingMode
import com.example.model.MilkSaleStatus
import com.example.model.VendorMonthlyMilkPurchaseSummary
import java.io.File
import java.util.Locale

object ExcelShareHelper {

    /**
     * Generates an Excel-compatible UTF-8 (with BOM) CSV sheet for a Milk Sales customer
     * containing Date, Matra (मात्रा), Rate (दर), Kul Price (कुल कीमत), and Status/Note.
     */
    fun buildMilkCustomerExcelCsv(
        summary: CustomerMonthlyMilkSummary,
        allTimeRemainingPaise: Long = 0L,
        monthReceivedPaise: Long = 0L
    ): String {
        val monthLabel = IndianFormatUtils.formatMonthYear(summary.year, summary.month)
        val unit = summary.customer.unitLabel
        val sb = StringBuilder()
        sb.append('\uFEFF')
        sb.appendLine(csvRow("GharKhata — Doodh Bech Hisab", summary.customer.customerName, summary.customer.itemName, monthLabel, ""))
        sb.appendLine(csvRow("Date (तारीख)", "Matra (मात्रा)", "Rate (दर)", "Kul Price (कुल कीमत)", "Status / Note"))

        summary.entries.sortedBy { it.day }.forEach { entry ->
            val dateStr = IndianFormatUtils.formatFullDate(entry.year, entry.month, entry.day)
            val isAbsent = entry.status == MilkSaleStatus.ABSENT
            val matraStr = if (isAbsent) "0 $unit" else IndianFormatUtils.formatQty(entry.quantity, entry.unitLabel)
            val rateStr = if (entry.pricingMode == MilkPricingMode.FAT && entry.fatValue > 0.0 && entry.ratePerFatPaise > 0L) {
                "${IndianFormatUtils.formatInr(entry.ratePaise)}/${entry.unitLabel} (${IndianFormatUtils.formatFat(entry.fatValue)} Fat x ${IndianFormatUtils.formatInr(entry.ratePerFatPaise)})"
            } else {
                "${IndianFormatUtils.formatInr(entry.ratePaise)}/${entry.unitLabel}"
            }
            val priceStr = if (isAbsent) "₹0" else IndianFormatUtils.formatInr(entry.totalAmountPaise)
            val statusNote = buildString {
                append(if (isAbsent) "Absent" else "Diya")
                if (entry.note.isNotBlank()) append(" - ${entry.note}")
            }
            sb.appendLine(csvRow(dateStr, matraStr, rateStr, priceStr, statusNote))
        }

        sb.appendLine(
            csvRow(
                "Total (${summary.presentDays} Din | ${summary.absentDays} Absent)",
                IndianFormatUtils.formatQty(summary.totalQuantity, unit),
                "",
                IndianFormatUtils.formatInr(summary.totalAmountPaise),
                ""
            )
        )
        if (monthReceivedPaise > 0L) {
            sb.appendLine(csvRow("Is Mahine Jama (Received)", "", "", IndianFormatUtils.formatInr(monthReceivedPaise), ""))
        }
        if (allTimeRemainingPaise > 0L) {
            sb.appendLine(csvRow("Kul Baki Udhar (Lena Hai)", "", "", IndianFormatUtils.formatInr(allTimeRemainingPaise), ""))
        }
        return sb.toString()
    }

    /**
     * Generates an Excel-compatible UTF-8 (with BOM) CSV sheet for a Milk Purchase vendor
     * containing Date, Matra (मात्रा), Rate (दर), Kul Price (कुल कीमत), and Status/Note.
     */
    fun buildMilkVendorExcelCsv(
        summary: VendorMonthlyMilkPurchaseSummary,
        allTimeRemainingPaise: Long = 0L,
        monthPaidPaise: Long = 0L
    ): String {
        val monthLabel = IndianFormatUtils.formatMonthYear(summary.year, summary.month)
        val unit = summary.plan.unitLabel
        val sb = StringBuilder()
        sb.append('\uFEFF')
        sb.appendLine(csvRow("GharKhata — Doodh Kharid Hisab", summary.plan.vendorName, summary.plan.itemName, monthLabel, ""))
        sb.appendLine(csvRow("Date (तारीख)", "Matra (मात्रा)", "Rate (दर)", "Kul Price (कुल कीमत)", "Status / Note"))

        summary.entries.sortedBy { it.day }.forEach { entry ->
            val dateStr = IndianFormatUtils.formatFullDate(entry.year, entry.month, entry.day)
            val isAbsent = entry.status == MilkSaleStatus.ABSENT
            val matraStr = if (isAbsent) "0 $unit" else IndianFormatUtils.formatQty(entry.quantity, entry.unitLabel)
            val rateStr = if (entry.pricingMode == MilkPricingMode.FAT && entry.fatValue > 0.0 && entry.ratePerFatPaise > 0L) {
                "${IndianFormatUtils.formatInr(entry.ratePaise)}/${entry.unitLabel} (${IndianFormatUtils.formatFat(entry.fatValue)} Fat x ${IndianFormatUtils.formatInr(entry.ratePerFatPaise)})"
            } else {
                "${IndianFormatUtils.formatInr(entry.ratePaise)}/${entry.unitLabel}"
            }
            val priceStr = if (isAbsent) "₹0" else IndianFormatUtils.formatInr(entry.totalAmountPaise)
            val statusNote = buildString {
                append(if (isAbsent) "Absent" else "Liya")
                if (entry.note.isNotBlank()) append(" - ${entry.note}")
            }
            sb.appendLine(csvRow(dateStr, matraStr, rateStr, priceStr, statusNote))
        }

        sb.appendLine(
            csvRow(
                "Total (${summary.presentDays} Din | ${summary.absentDays} Absent)",
                IndianFormatUtils.formatQty(summary.totalQuantity, unit),
                "",
                IndianFormatUtils.formatInr(summary.totalAmountPaise),
                ""
            )
        )
        if (monthPaidPaise > 0L) {
            sb.appendLine(csvRow("Is Mahine Diya (Paid)", "", "", IndianFormatUtils.formatInr(monthPaidPaise), ""))
        }
        if (allTimeRemainingPaise > 0L) {
            sb.appendLine(csvRow("Kul Baki Udhar (Dena Hai)", "", "", IndianFormatUtils.formatInr(allTimeRemainingPaise), ""))
        }
        return sb.toString()
    }

    fun buildDailyMilkSalesExcelCsv(
        date: YmdDate,
        rows: List<DailyMilkCustomerRow>,
        dayTotalQty: Double,
        dayTotalAmountPaise: Long,
        deliveredCount: Int,
        absentCount: Int,
        pendingCount: Int
    ): String {
        val dateStr = IndianFormatUtils.formatFullDate(date.year, date.month, date.day)
        val sb = StringBuilder()
        sb.append('\uFEFF')
        sb.appendLine(csvRow("GharKhata — Daily Doodh Bech Register", dateStr, "Diya: $deliveredCount", "Absent: $absentCount", "Pending: $pendingCount"))
        sb.appendLine(csvRow("Customer / Item", "Matra (मात्रा)", "Rate (दर)", "Kul Price (कुल कीमत)", "Status / Baki Udhar"))

        rows.forEach { row ->
            val entry = row.entryForDate
            val customerLabel = "${row.customer.customerName} (${row.customer.itemName})"
            val unit = entry?.unitLabel ?: row.customer.unitLabel
            val matra = when {
                entry == null -> "Pending (${IndianFormatUtils.formatQty(row.customer.defaultQuantity, unit)})"
                entry.status == MilkSaleStatus.ABSENT -> "0 $unit"
                else -> IndianFormatUtils.formatQty(entry.quantity, unit)
            }
            val effectiveRate = entry?.ratePaise ?: row.customer.effectiveDefaultRatePaise()
            val rateStr = if (entry != null && entry.pricingMode == MilkPricingMode.FAT && entry.fatValue > 0.0 && entry.ratePerFatPaise > 0L) {
                "${IndianFormatUtils.formatInr(effectiveRate)}/$unit (${IndianFormatUtils.formatFat(entry.fatValue)} Fat)"
            } else {
                "${IndianFormatUtils.formatInr(effectiveRate)}/$unit"
            }
            val priceStr = when {
                entry == null -> "Pending"
                entry.status == MilkSaleStatus.ABSENT -> "₹0"
                else -> IndianFormatUtils.formatInr(entry.totalAmountPaise)
            }
            val statusStr = buildString {
                append(
                    when {
                        entry == null -> "Pending"
                        entry.status == MilkSaleStatus.ABSENT -> "Absent"
                        else -> "Diya"
                    }
                )
                if (row.udharRemainingPaise > 0L) {
                    append(" | Udhar Baki: ${IndianFormatUtils.formatInr(row.udharRemainingPaise)}")
                }
            }
            sb.appendLine(csvRow(customerLabel, matra, rateStr, priceStr, statusStr))
        }

        sb.appendLine(
            csvRow(
                "Total ($deliveredCount Diya | $absentCount Absent)",
                IndianFormatUtils.formatQty(dayTotalQty, "kg"),
                "",
                IndianFormatUtils.formatInr(dayTotalAmountPaise),
                ""
            )
        )
        return sb.toString()
    }

    fun buildDailyMilkPurchaseExcelCsv(
        date: YmdDate,
        rows: List<DailyMilkPurchaseRow>,
        dayTotalQty: Double,
        dayTotalAmountPaise: Long,
        boughtCount: Int,
        absentCount: Int
    ): String {
        val dateStr = IndianFormatUtils.formatFullDate(date.year, date.month, date.day)
        val sb = StringBuilder()
        sb.append('\uFEFF')
        sb.appendLine(csvRow("GharKhata — Daily Doodh Kharid Register", dateStr, "Liya: $boughtCount", "Absent: $absentCount", ""))
        sb.appendLine(csvRow("Dairy / Dudhiya", "Matra (मात्रा)", "Rate (दर)", "Kul Price (कुल कीमत)", "Status / Baki Udhar"))

        rows.forEach { row ->
            val entry = row.entryForDate
            val vendorLabel = "${row.plan.vendorName} (${row.plan.itemName})"
            val unit = entry?.unitLabel ?: row.plan.unitLabel
            val matra = when {
                entry == null -> "Pending (${IndianFormatUtils.formatQty(row.plan.defaultQuantity, unit)})"
                entry.status == MilkSaleStatus.ABSENT -> "0 $unit"
                else -> IndianFormatUtils.formatQty(entry.quantity, unit)
            }
            val effectiveRate = entry?.ratePaise ?: row.plan.effectiveDefaultRatePaise()
            val rateStr = if (entry != null && entry.pricingMode == MilkPricingMode.FAT && entry.fatValue > 0.0 && entry.ratePerFatPaise > 0L) {
                "${IndianFormatUtils.formatInr(effectiveRate)}/$unit (${IndianFormatUtils.formatFat(entry.fatValue)} Fat)"
            } else {
                "${IndianFormatUtils.formatInr(effectiveRate)}/$unit"
            }
            val priceStr = when {
                entry == null -> "Pending"
                entry.status == MilkSaleStatus.ABSENT -> "₹0"
                else -> IndianFormatUtils.formatInr(entry.totalAmountPaise)
            }
            val statusStr = buildString {
                append(
                    when {
                        entry == null -> "Pending"
                        entry.status == MilkSaleStatus.ABSENT -> "Absent"
                        else -> "Liya"
                    }
                )
                if (row.udharRemainingPaise > 0L) {
                    append(" | Udhar Dena: ${IndianFormatUtils.formatInr(row.udharRemainingPaise)}")
                }
            }
            sb.appendLine(csvRow(vendorLabel, matra, rateStr, priceStr, statusStr))
        }

        sb.appendLine(
            csvRow(
                "Total ($boughtCount Liya | $absentCount Absent)",
                IndianFormatUtils.formatQty(dayTotalQty, "kg"),
                "",
                IndianFormatUtils.formatInr(dayTotalAmountPaise),
                ""
            )
        )
        return sb.toString()
    }

    fun buildSafeExcelFileName(prefix: String, partyName: String, year: Int, month: Int): String {
        val cleanParty = sanitizeFileSegment(partyName)
        val monthShort = IndianFormatUtils.monthShortName(month)
        return String.format(Locale.US, "%s_%s_%s_%04d.csv", prefix, cleanParty, monthShort, year)
    }

    fun buildSafeDailyExcelFileName(prefix: String, date: YmdDate): String {
        val monthShort = IndianFormatUtils.monthShortName(date.month)
        return String.format(Locale.US, "%s_%02d_%s_%04d.csv", prefix, date.day, monthShort, date.year)
    }

    internal fun sanitizeFileSegment(raw: String): String =
        raw.trim()
            .replace(Regex("[^A-Za-z0-9]+"), "_")
            .trim('_')
            .ifBlank { "Milk" }
            .take(28)

    fun shareExcelCsvFile(
        context: Context,
        fileName: String,
        csvContent: String,
        subject: String,
        summaryCaption: String
    ): Result<Unit> = runCatching {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val targetFile = File(exportDir, fileName)
        targetFile.writeText(csvContent, Charsets.UTF_8)

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            targetFile
        )
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "text/csv"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, summaryCaption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(sendIntent, subject).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun csvRow(vararg cols: String): String =
        cols.joinToString(",") { escapeCsv(it) }

    private fun escapeCsv(value: String): String {
        val needsQuoting = value.contains(',') || value.contains('"') || value.contains('\n') || value.contains('\r')
        if (!needsQuoting) return value
        return "\"${value.replace("\"", "\"\"")}\""
    }
}
