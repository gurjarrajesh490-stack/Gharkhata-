package com.example.util

import android.content.Context
import android.content.Intent
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.FileProvider
import com.example.model.CustomerMonthlyMilkSummary
import com.example.model.DailyMilkCustomerRow
import com.example.model.DailyMilkPurchaseRow
import com.example.model.MilkPricingMode
import com.example.model.MilkSaleStatus
import com.example.model.VendorMonthlyMilkPurchaseSummary
import java.io.File
import java.io.FileOutputStream
import java.util.Locale

data class MilkPdfReportRow(
    val col1: String,
    val col2: String,
    val col3: String,
    val col4: String,
    val col5: String,
    val isAbsent: Boolean = false,
    val isPending: Boolean = false
)

data class MilkPdfSummaryMetric(
    val label: String,
    val value: String,
    val isAccent: Boolean = false,
    val isAlert: Boolean = false
)

data class MilkPdfReportData(
    val title: String,
    val subtitle: String,
    val periodLabel: String,
    val accentHex: Int,
    val metrics: List<MilkPdfSummaryMetric>,
    val columnHeaders: List<String>,
    val rows: List<MilkPdfReportRow>,
    val totalRowLabel: String,
    val totalQtyLabel: String,
    val totalAmountLabel: String,
    val footerNote: String = ""
)

object MilkPdfShareHelper {

    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN_X = 32f
    private const val CONTENT_WIDTH = PAGE_WIDTH - (MARGIN_X * 2f)

    fun buildCustomerMonthlyReportData(
        summary: CustomerMonthlyMilkSummary,
        allTimeRemainingPaise: Long = 0L,
        monthReceivedPaise: Long = 0L
    ): MilkPdfReportData {
        val monthLabel = IndianFormatUtils.formatMonthYear(summary.year, summary.month)
        val unit = summary.customer.unitLabel
        val rows = summary.entries.sortedBy { it.day }.map { entry ->
            val dateStr = IndianFormatUtils.formatShortDate(entry.year, entry.month, entry.day)
            val isAbsent = entry.status == MilkSaleStatus.ABSENT
            val matraStr = if (isAbsent) "0 $unit" else IndianFormatUtils.formatQty(entry.quantity, entry.unitLabel)
            val rateStr = if (entry.pricingMode == MilkPricingMode.FAT && entry.fatValue > 0.0 && entry.ratePerFatPaise > 0L) {
                "${IndianFormatUtils.formatInr(entry.ratePaise)}/${entry.unitLabel} (${IndianFormatUtils.formatFat(entry.fatValue)}F)"
            } else {
                "${IndianFormatUtils.formatInr(entry.ratePaise)}/${entry.unitLabel}"
            }
            val priceStr = if (isAbsent) "₹0" else IndianFormatUtils.formatInr(entry.totalAmountPaise)
            val statusStr = buildString {
                append(if (isAbsent) "Absent" else "Diya")
                if (entry.note.isNotBlank()) append(" · ${entry.note}")
            }
            MilkPdfReportRow(
                col1 = dateStr,
                col2 = matraStr,
                col3 = rateStr,
                col4 = priceStr,
                col5 = statusStr,
                isAbsent = isAbsent
            )
        }

        val metrics = buildList {
            add(MilkPdfSummaryMetric("Kul Doodh", IndianFormatUtils.formatQty(summary.totalQuantity, unit)))
            add(MilkPdfSummaryMetric("Din", "${summary.presentDays} Diya · ${summary.absentDays} Absent"))
            add(MilkPdfSummaryMetric("Mahine Ka Bill", IndianFormatUtils.formatInr(summary.totalAmountPaise), isAccent = true))
            if (monthReceivedPaise > 0L) {
                add(MilkPdfSummaryMetric("Jama Hua", IndianFormatUtils.formatInr(monthReceivedPaise)))
            }
            if (allTimeRemainingPaise > 0L) {
                add(MilkPdfSummaryMetric("Baki Udhar (Lena)", IndianFormatUtils.formatInr(allTimeRemainingPaise), isAlert = true))
            }
        }

        val phoneInfo = if (summary.customer.customerPhone.isNotBlank()) " · ${summary.customer.customerPhone}" else ""
        return MilkPdfReportData(
            title = "GharKhata — Doodh Bech Bill",
            subtitle = "${summary.customer.customerName} · ${summary.customer.itemName}$phoneInfo",
            periodLabel = monthLabel,
            accentHex = 0xFF0F6B4E.toInt(),
            metrics = metrics,
            columnHeaders = listOf("Date", "Matra", "Rate", "Kul Price", "Status / Note"),
            rows = rows,
            totalRowLabel = "Total (${summary.presentDays} Din | ${summary.absentDays} Abs)",
            totalQtyLabel = IndianFormatUtils.formatQty(summary.totalQuantity, unit),
            totalAmountLabel = IndianFormatUtils.formatInr(summary.totalAmountPaise),
            footerNote = if (allTimeRemainingPaise > 0L) {
                "Kul Baki Udhar (Lena Hai): ${IndianFormatUtils.formatInr(allTimeRemainingPaise)}"
            } else {
                "Sab hisab barabar hai."
            }
        )
    }

    fun buildVendorMonthlyReportData(
        summary: VendorMonthlyMilkPurchaseSummary,
        allTimeRemainingPaise: Long = 0L,
        monthPaidPaise: Long = 0L
    ): MilkPdfReportData {
        val monthLabel = IndianFormatUtils.formatMonthYear(summary.year, summary.month)
        val unit = summary.plan.unitLabel
        val rows = summary.entries.sortedBy { it.day }.map { entry ->
            val dateStr = IndianFormatUtils.formatShortDate(entry.year, entry.month, entry.day)
            val isAbsent = entry.status == MilkSaleStatus.ABSENT
            val matraStr = if (isAbsent) "0 $unit" else IndianFormatUtils.formatQty(entry.quantity, entry.unitLabel)
            val rateStr = if (entry.pricingMode == MilkPricingMode.FAT && entry.fatValue > 0.0 && entry.ratePerFatPaise > 0L) {
                "${IndianFormatUtils.formatInr(entry.ratePaise)}/${entry.unitLabel} (${IndianFormatUtils.formatFat(entry.fatValue)}F)"
            } else {
                "${IndianFormatUtils.formatInr(entry.ratePaise)}/${entry.unitLabel}"
            }
            val priceStr = if (isAbsent) "₹0" else IndianFormatUtils.formatInr(entry.totalAmountPaise)
            val statusStr = buildString {
                append(if (isAbsent) "Absent" else "Liya")
                if (entry.note.isNotBlank()) append(" · ${entry.note}")
            }
            MilkPdfReportRow(
                col1 = dateStr,
                col2 = matraStr,
                col3 = rateStr,
                col4 = priceStr,
                col5 = statusStr,
                isAbsent = isAbsent
            )
        }

        val metrics = buildList {
            add(MilkPdfSummaryMetric("Kul Kharid", IndianFormatUtils.formatQty(summary.totalQuantity, unit)))
            add(MilkPdfSummaryMetric("Din", "${summary.presentDays} Liya · ${summary.absentDays} Absent"))
            add(MilkPdfSummaryMetric("Mahine Ka Bill", IndianFormatUtils.formatInr(summary.totalAmountPaise), isAccent = true))
            if (monthPaidPaise > 0L) {
                add(MilkPdfSummaryMetric("Diya (Paid)", IndianFormatUtils.formatInr(monthPaidPaise)))
            }
            if (allTimeRemainingPaise > 0L) {
                add(MilkPdfSummaryMetric("Baki Udhar (Dena)", IndianFormatUtils.formatInr(allTimeRemainingPaise), isAlert = true))
            }
        }

        return MilkPdfReportData(
            title = "GharKhata — Doodh Kharid Hisab",
            subtitle = "${summary.plan.vendorName} · ${summary.plan.itemName}",
            periodLabel = monthLabel,
            accentHex = 0xFF0E4D64.toInt(),
            metrics = metrics,
            columnHeaders = listOf("Date", "Matra", "Rate", "Kul Price", "Status / Note"),
            rows = rows,
            totalRowLabel = "Total (${summary.presentDays} Din | ${summary.absentDays} Abs)",
            totalQtyLabel = IndianFormatUtils.formatQty(summary.totalQuantity, unit),
            totalAmountLabel = IndianFormatUtils.formatInr(summary.totalAmountPaise),
            footerNote = if (allTimeRemainingPaise > 0L) {
                "Kul Baki Udhar (Dena Hai): ${IndianFormatUtils.formatInr(allTimeRemainingPaise)}"
            } else {
                "Sab hisab chukta hai."
            }
        )
    }

    fun buildDailySalesReportData(
        date: YmdDate,
        rows: List<DailyMilkCustomerRow>,
        dayTotalQty: Double,
        dayTotalAmountPaise: Long,
        deliveredCount: Int,
        absentCount: Int,
        pendingCount: Int
    ): MilkPdfReportData {
        val dateStr = IndianFormatUtils.formatFullDate(date.year, date.month, date.day)
        val tableRows = rows.map { row ->
            val entry = row.entryForDate
            val unit = entry?.unitLabel ?: row.customer.unitLabel
            val isAbsent = entry?.status == MilkSaleStatus.ABSENT
            val isPending = entry == null
            val matra = when {
                isPending -> IndianFormatUtils.formatQty(row.customer.defaultQuantity, unit)
                isAbsent -> "0 $unit"
                else -> IndianFormatUtils.formatQty(entry.quantity, unit)
            }
            val effectiveRate = entry?.ratePaise ?: row.customer.effectiveDefaultRatePaise()
            val rateStr = if (entry != null && entry.pricingMode == MilkPricingMode.FAT && entry.fatValue > 0.0 && entry.ratePerFatPaise > 0L) {
                "${IndianFormatUtils.formatInr(effectiveRate)}/$unit (${IndianFormatUtils.formatFat(entry.fatValue)}F)"
            } else {
                "${IndianFormatUtils.formatInr(effectiveRate)}/$unit"
            }
            val priceStr = when {
                isPending -> "Pending"
                isAbsent -> "₹0"
                else -> IndianFormatUtils.formatInr(entry.totalAmountPaise)
            }
            val statusStr = buildString {
                append(
                    when {
                        isPending -> "Pending"
                        isAbsent -> "Absent"
                        else -> "Diya"
                    }
                )
                if (row.udharRemainingPaise > 0L) {
                    append(" · Baki ${IndianFormatUtils.formatInr(row.udharRemainingPaise)}")
                }
            }
            MilkPdfReportRow(
                col1 = row.customer.customerName,
                col2 = matra,
                col3 = rateStr,
                col4 = priceStr,
                col5 = statusStr,
                isAbsent = isAbsent,
                isPending = isPending
            )
        }

        return MilkPdfReportData(
            title = "GharKhata — Daily Doodh Bech Register",
            subtitle = "Sabhi Customers ka Daily Hisab",
            periodLabel = dateStr,
            accentHex = 0xFF0F6B4E.toInt(),
            metrics = listOf(
                MilkPdfSummaryMetric("Kul Doodh", IndianFormatUtils.formatQty(dayTotalQty, "kg")),
                MilkPdfSummaryMetric("Status", "$deliveredCount Diya · $absentCount Abs · $pendingCount Baki"),
                MilkPdfSummaryMetric("Aaj Ka Total", IndianFormatUtils.formatInr(dayTotalAmountPaise), isAccent = true)
            ),
            columnHeaders = listOf("Customer", "Matra", "Rate", "Kul Price", "Status / Baki"),
            rows = tableRows,
            totalRowLabel = "Total ($deliveredCount Diya | $absentCount Abs)",
            totalQtyLabel = IndianFormatUtils.formatQty(dayTotalQty, "kg"),
            totalAmountLabel = IndianFormatUtils.formatInr(dayTotalAmountPaise)
        )
    }

    fun buildDailyPurchaseReportData(
        date: YmdDate,
        rows: List<DailyMilkPurchaseRow>,
        dayTotalQty: Double,
        dayTotalAmountPaise: Long,
        boughtCount: Int,
        absentCount: Int
    ): MilkPdfReportData {
        val dateStr = IndianFormatUtils.formatFullDate(date.year, date.month, date.day)
        val tableRows = rows.map { row ->
            val entry = row.entryForDate
            val unit = entry?.unitLabel ?: row.plan.unitLabel
            val isAbsent = entry?.status == MilkSaleStatus.ABSENT
            val isPending = entry == null
            val matra = when {
                isPending -> IndianFormatUtils.formatQty(row.plan.defaultQuantity, unit)
                isAbsent -> "0 $unit"
                else -> IndianFormatUtils.formatQty(entry.quantity, unit)
            }
            val effectiveRate = entry?.ratePaise ?: row.plan.effectiveDefaultRatePaise()
            val rateStr = if (entry != null && entry.pricingMode == MilkPricingMode.FAT && entry.fatValue > 0.0 && entry.ratePerFatPaise > 0L) {
                "${IndianFormatUtils.formatInr(effectiveRate)}/$unit (${IndianFormatUtils.formatFat(entry.fatValue)}F)"
            } else {
                "${IndianFormatUtils.formatInr(effectiveRate)}/$unit"
            }
            val priceStr = when {
                isPending -> "Pending"
                isAbsent -> "₹0"
                else -> IndianFormatUtils.formatInr(entry.totalAmountPaise)
            }
            val statusStr = buildString {
                append(
                    when {
                        isPending -> "Pending"
                        isAbsent -> "Absent"
                        else -> "Liya"
                    }
                )
                if (row.udharRemainingPaise > 0L) {
                    append(" · Dena ${IndianFormatUtils.formatInr(row.udharRemainingPaise)}")
                }
            }
            MilkPdfReportRow(
                col1 = row.plan.vendorName,
                col2 = matra,
                col3 = rateStr,
                col4 = priceStr,
                col5 = statusStr,
                isAbsent = isAbsent,
                isPending = isPending
            )
        }

        return MilkPdfReportData(
            title = "GharKhata — Daily Doodh Kharid Register",
            subtitle = "Sabhi Dairy / Dudhiya ka Daily Hisab",
            periodLabel = dateStr,
            accentHex = 0xFF0E4D64.toInt(),
            metrics = listOf(
                MilkPdfSummaryMetric("Kul Kharid", IndianFormatUtils.formatQty(dayTotalQty, "kg")),
                MilkPdfSummaryMetric("Status", "$boughtCount Liya · $absentCount Absent"),
                MilkPdfSummaryMetric("Aaj Ka Total", IndianFormatUtils.formatInr(dayTotalAmountPaise), isAccent = true)
            ),
            columnHeaders = listOf("Dairy / Name", "Matra", "Rate", "Kul Price", "Status / Baki"),
            rows = tableRows,
            totalRowLabel = "Total ($boughtCount Liya | $absentCount Abs)",
            totalQtyLabel = IndianFormatUtils.formatQty(dayTotalQty, "kg"),
            totalAmountLabel = IndianFormatUtils.formatInr(dayTotalAmountPaise)
        )
    }

    fun buildSafePdfFileName(prefix: String, partyName: String, year: Int, month: Int): String {
        val cleanParty = ExcelShareHelper.sanitizeFileSegment(partyName)
        val monthShort = IndianFormatUtils.monthShortName(month)
        return String.format(Locale.US, "%s_%s_%s_%04d.pdf", prefix, cleanParty, monthShort, year)
    }

    fun buildSafeDailyPdfFileName(prefix: String, date: YmdDate): String {
        val monthShort = IndianFormatUtils.monthShortName(date.month)
        return String.format(Locale.US, "%s_%02d_%s_%04d.pdf", prefix, date.day, monthShort, date.year)
    }

    fun generateAndSharePdf(
        context: Context,
        fileName: String,
        reportData: MilkPdfReportData,
        subject: String,
        caption: String
    ): Result<Unit> = runCatching {
        val exportDir = File(context.cacheDir, "exports").apply { mkdirs() }
        val targetFile = File(exportDir, fileName)
        writePdfDocument(targetFile, reportData)

        val uri = FileProvider.getUriForFile(
            context,
            "${context.packageName}.fileprovider",
            targetFile
        )
        val sendIntent = Intent(Intent.ACTION_SEND).apply {
            type = "application/pdf"
            putExtra(Intent.EXTRA_STREAM, uri)
            putExtra(Intent.EXTRA_SUBJECT, subject)
            putExtra(Intent.EXTRA_TEXT, caption)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(sendIntent, subject).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }

    private fun writePdfDocument(targetFile: File, data: MilkPdfReportData) {
        val document = PdfDocument()
        try {
            val colWidths = floatArrayOf(115f, 75f, 115f, 80f, CONTENT_WIDTH - 385f)
            val colStarts = FloatArray(5).apply {
                this[0] = MARGIN_X
                this[1] = this[0] + colWidths[0]
                this[2] = this[1] + colWidths[1]
                this[3] = this[2] + colWidths[2]
                this[4] = this[3] + colWidths[3]
            }

            val headerFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = data.accentHex }
            val softCardPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF1F5F9.toInt() }
            val tableHeaderFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFE2E8F0.toInt() }
            val zebraFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFF8FAFC.toInt() }
            val absentFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFFEF2F2.toInt() }
            val totalFillPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { color = 0xFFECFDF5.toInt() }
            val borderPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFCBD5E1.toInt()
                strokeWidth = 0.75f
                style = Paint.Style.STROKE
            }

            val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 16f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val subTitlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFFE2E8F0.toInt()
                textSize = 10.5f
            }
            val contHeaderTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 10.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val periodPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = Color.WHITE
                textSize = 11f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
                textAlign = Paint.Align.RIGHT
            }
            val metricLabelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF475569.toInt()
                textSize = 8.5f
            }
            val metricValuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF0F172A.toInt()
                textSize = 11.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val metricAccentPaint = Paint(metricValuePaint).apply { color = data.accentHex }
            val metricAlertPaint = Paint(metricValuePaint).apply { color = 0xFFB91C1C.toInt() }

            val tableHeaderTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF0F172A.toInt()
                textSize = 9.5f
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val cellTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF1E293B.toInt()
                textSize = 9.5f
            }
            val cellBoldPaint = Paint(cellTextPaint).apply {
                typeface = Typeface.create(Typeface.DEFAULT, Typeface.BOLD)
            }
            val absentTextPaint = Paint(cellTextPaint).apply {
                color = 0xFFB91C1C.toInt()
            }
            val pendingTextPaint = Paint(cellTextPaint).apply {
                color = 0xFFB45309.toInt()
            }
            val footerPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                color = 0xFF64748B.toInt()
                textSize = 8.5f
            }

            var pageNumber = 1
            var page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
            var canvas = page.canvas

            // Page 1 header card
            val headerRect = RectF(MARGIN_X, 28f, PAGE_WIDTH - MARGIN_X, 94f)
            canvas.drawRoundRect(headerRect, 10f, 10f, headerFillPaint)
            canvas.drawText(ellipsize(data.title, titlePaint, CONTENT_WIDTH - 140f), MARGIN_X + 14f, 52f, titlePaint)
            canvas.drawText(ellipsize(data.subtitle, subTitlePaint, CONTENT_WIDTH - 140f), MARGIN_X + 14f, 72f, subTitlePaint)
            canvas.drawText(data.periodLabel, PAGE_WIDTH - MARGIN_X - 14f, 54f, periodPaint)

            // Summary metrics box
            var y = 104f
            if (data.metrics.isNotEmpty()) {
                val metricsRect = RectF(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + 46f)
                canvas.drawRoundRect(metricsRect, 8f, 8f, softCardPaint)
                val slotW = CONTENT_WIDTH / data.metrics.size.coerceAtLeast(1)
                data.metrics.forEachIndexed { idx, metric ->
                    val mx = MARGIN_X + idx * slotW + 10f
                    canvas.drawText(ellipsize(metric.label, metricLabelPaint, slotW - 14f), mx, y + 17f, metricLabelPaint)
                    val vPaint = when {
                        metric.isAlert -> metricAlertPaint
                        metric.isAccent -> metricAccentPaint
                        else -> metricValuePaint
                    }
                    canvas.drawText(ellipsize(metric.value, vPaint, slotW - 14f), mx, y + 35f, vPaint)
                }
                y += 58f
            }

            fun drawTableHeader(startY: Float): Float {
                val rowH = 24f
                canvas.drawRect(MARGIN_X, startY, PAGE_WIDTH - MARGIN_X, startY + rowH, tableHeaderFillPaint)
                canvas.drawRect(MARGIN_X, startY, PAGE_WIDTH - MARGIN_X, startY + rowH, borderPaint)
                data.columnHeaders.forEachIndexed { idx, header ->
                    canvas.drawText(
                        ellipsize(header, tableHeaderTextPaint, colWidths[idx] - 10f),
                        colStarts[idx] + 6f,
                        startY + 15.5f,
                        tableHeaderTextPaint
                    )
                }
                return startY + rowH
            }

            fun finishCurrentPage(num: Int) {
                if (data.footerNote.isNotBlank()) {
                    canvas.drawText(ellipsize(data.footerNote, footerPaint, CONTENT_WIDTH - 90f), MARGIN_X, PAGE_HEIGHT - 22f, footerPaint)
                } else {
                    canvas.drawText("Generated by GharKhata", MARGIN_X, PAGE_HEIGHT - 22f, footerPaint)
                }
                val pageLabel = "Page $num"
                val pw = footerPaint.measureText(pageLabel)
                canvas.drawText(pageLabel, PAGE_WIDTH - MARGIN_X - pw, PAGE_HEIGHT - 22f, footerPaint)
                document.finishPage(page)
            }

            y = drawTableHeader(y)

            val rowHeight = 21f
            val bottomLimit = PAGE_HEIGHT - 70f

            if (data.rows.isEmpty()) {
                canvas.drawRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + 28f, borderPaint)
                canvas.drawText("Is period me koi entry nahi hai.", MARGIN_X + 10f, y + 18f, cellTextPaint)
                y += 28f
            } else {
                data.rows.forEachIndexed { idx, row ->
                    if (y + rowHeight > bottomLimit) {
                        finishCurrentPage(pageNumber)
                        pageNumber += 1
                        page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
                        canvas = page.canvas

                        val contRect = RectF(MARGIN_X, 24f, PAGE_WIDTH - MARGIN_X, 54f)
                        canvas.drawRoundRect(contRect, 8f, 8f, headerFillPaint)
                        canvas.drawText(
                            ellipsize("${data.subtitle} (${data.periodLabel})", contHeaderTextPaint, CONTENT_WIDTH - 40f),
                            MARGIN_X + 12f,
                            43f,
                            contHeaderTextPaint
                        )
                        y = drawTableHeader(64f)
                    }

                    val fillPaint = when {
                        row.isAbsent -> absentFillPaint
                        idx % 2 == 1 -> zebraFillPaint
                        else -> null
                    }
                    if (fillPaint != null) {
                        canvas.drawRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + rowHeight, fillPaint)
                    }
                    canvas.drawRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + rowHeight, borderPaint)

                    val rowPaint = when {
                        row.isAbsent -> absentTextPaint
                        row.isPending -> pendingTextPaint
                        else -> cellTextPaint
                    }
                    val values = listOf(row.col1, row.col2, row.col3, row.col4, row.col5)
                    values.forEachIndexed { cIdx, text ->
                        val p = if (cIdx == 3 && !row.isAbsent && !row.isPending) cellBoldPaint else rowPaint
                        canvas.drawText(
                            ellipsize(text, p, colWidths[cIdx] - 10f),
                            colStarts[cIdx] + 6f,
                            y + 14f,
                            p
                        )
                    }
                    y += rowHeight
                }
            }

            // Total summary row
            if (y + 26f > bottomLimit) {
                finishCurrentPage(pageNumber)
                pageNumber += 1
                page = document.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNumber).create())
                canvas = page.canvas
                y = 40f
            }
            val totalRowH = 24f
            canvas.drawRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + totalRowH, totalFillPaint)
            canvas.drawRect(MARGIN_X, y, PAGE_WIDTH - MARGIN_X, y + totalRowH, borderPaint)
            canvas.drawText(ellipsize(data.totalRowLabel, tableHeaderTextPaint, colWidths[0] - 8f), colStarts[0] + 6f, y + 16f, tableHeaderTextPaint)
            canvas.drawText(ellipsize(data.totalQtyLabel, tableHeaderTextPaint, colWidths[1] - 8f), colStarts[1] + 6f, y + 16f, tableHeaderTextPaint)
            canvas.drawText(ellipsize(data.totalAmountLabel, tableHeaderTextPaint, colWidths[3] - 8f), colStarts[3] + 6f, y + 16f, tableHeaderTextPaint)

            finishCurrentPage(pageNumber)
            FileOutputStream(targetFile).use { out ->
                document.writeTo(out)
            }
        } finally {
            document.close()
        }
    }

    private fun ellipsize(text: String, paint: Paint, maxWidth: Float): String {
        if (maxWidth <= 8f) return ""
        if (paint.measureText(text) <= maxWidth) return text
        var end = text.length
        while (end > 1 && paint.measureText(text.substring(0, end) + "…") > maxWidth) {
            end -= 1
        }
        return text.substring(0, end.coerceAtLeast(1)) + "…"
    }
}
