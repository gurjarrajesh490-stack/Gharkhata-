package com.example.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.model.CustomerMonthlyMilkSummary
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

    fun buildSafeExcelFileName(prefix: String, partyName: String, year: Int, month: Int): String {
        val cleanParty = partyName.trim()
            .replace(Regex("[^A-Za-z0-9]+"), "_")
            .trim('_')
            .ifBlank { "Milk" }
            .take(28)
        val monthShort = IndianFormatUtils.monthShortName(month)
        return String.format(Locale.US, "%s_%s_%s_%04d.csv", prefix, cleanParty, monthShort, year)
    }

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
