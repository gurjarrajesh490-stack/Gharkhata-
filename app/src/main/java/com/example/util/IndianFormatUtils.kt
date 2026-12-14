package com.example.util

import java.util.Calendar
import java.util.Locale
import java.util.TimeZone
import kotlin.math.abs
import kotlin.math.roundToLong

data class YmdDate(
    val year: Int,
    val month: Int, // 1..12
    val day: Int    // 1..31
)

object IndianFormatUtils {
    private val monthShortNames = arrayOf(
        "Jan", "Feb", "Mar", "Apr", "May", "Jun",
        "Jul", "Aug", "Sep", "Oct", "Nov", "Dec"
    )

    private val monthFullNames = arrayOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    /**
     * Formats paise into Indian Rupee notation with authentic Indian comma grouping:
     * e.g., 12500000L -> "₹1,25,000", 12500050L -> "₹1,25,000.50", -540000L -> "-₹5,400".
     */
    fun formatInr(amountPaise: Long, showPlusSign: Boolean = false): String {
        val isNegative = amountPaise < 0L
        val absPaise = abs(amountPaise)
        val rupees = absPaise / 100L
        val paise = (absPaise % 100L).toInt()

        val formattedInt = formatIndianGrouping(rupees)
        val prefix = when {
            isNegative -> "-₹"
            showPlusSign && absPaise > 0L -> "+₹"
            else -> "₹"
        }

        return if (paise == 0) {
            "$prefix$formattedInt"
        } else {
            val paiseStr = String.format(Locale.US, "%02d", paise)
            "$prefix$formattedInt.$paiseStr"
        }
    }

    /**
     * Compact Indian currency formatter for chart axes (K, L for Lakh, Cr for Crore).
     */
    fun formatInrCompact(amountPaise: Long): String {
        val isNegative = amountPaise < 0L
        val rupees = abs(amountPaise) / 100.0
        val sign = if (isNegative) "-" else ""
        return when {
            rupees >= 1_00_00_000.0 -> "${sign}₹${trimTrailingZero(rupees / 1_00_00_000.0)}Cr"
            rupees >= 1_00_000.0 -> "${sign}₹${trimTrailingZero(rupees / 1_00_000.0)}L"
            rupees >= 1_000.0 -> "${sign}₹${trimTrailingZero(rupees / 1_000.0)}K"
            else -> "${sign}₹${rupees.roundToLong()}"
        }
    }

    fun formatIndianGrouping(number: Long): String {
        val raw = abs(number).toString()
        if (raw.length <= 3) return raw
        val lastThree = raw.takeLast(3)
        val remaining = raw.dropLast(3)
        val groupedRemaining = StringBuilder()
        var index = remaining.length
        while (index > 0) {
            val start = (index - 2).coerceAtLeast(0)
            if (groupedRemaining.isNotEmpty()) {
                groupedRemaining.insert(0, ',')
            }
            groupedRemaining.insert(0, remaining.substring(start, index))
            index = start
        }
        return "$groupedRemaining,$lastThree"
    }

    fun parseRupeeInputToPaise(input: String): Long? {
        val cleaned = input.replace(",", "").replace("₹", "").trim()
        if (cleaned.isEmpty()) return null
        val value = cleaned.toDoubleOrNull() ?: return null
        if (!value.isFinite() || value <= 0.0) return null
        // Cap at ₹99,99,99,999.99 to prevent Long overflow
        if (value > 999_999_999.99) return null
        return (value * 100.0).roundToLong()
    }

    fun paiseToEditableString(amountPaise: Long): String {
        val absPaise = abs(amountPaise)
        val rupees = absPaise / 100L
        val paise = (absPaise % 100L).toInt()
        return if (paise == 0) {
            rupees.toString()
        } else {
            String.format(Locale.US, "%d.%02d", rupees, paise)
        }
    }

    private fun trimTrailingZero(value: Double): String {
        val formatted = String.format(Locale.US, "%.1f", value)
        return if (formatted.endsWith(".0")) formatted.dropLast(2) else formatted
    }

    fun todayYmd(): YmdDate {
        val cal = Calendar.getInstance()
        return YmdDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun yesterdayYmd(): YmdDate {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_MONTH, -1)
        return YmdDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun tomorrowYmd(): YmdDate {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_MONTH, 1)
        return YmdDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun ymdToUtcMillis(year: Int, month: Int, day: Int): Long {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.clear()
        cal.set(year, month - 1, day, 0, 0, 0)
        return cal.timeInMillis
    }

    fun utcMillisToYmd(millis: Long): YmdDate {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.timeInMillis = millis
        return YmdDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun daysInMonth(year: Int, month: Int): Int {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.clear()
        cal.set(year, month - 1, 1)
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun monthShortName(month: Int): String =
        monthShortNames[(month - 1).coerceIn(0, 11)]

    fun monthFullName(month: Int): String =
        monthFullNames[(month - 1).coerceIn(0, 11)]

    fun formatMonthYear(year: Int, month: Int): String =
        "${monthFullName(month)} $year"

    fun formatShortMonthYear(year: Int, month: Int): String =
        "${monthShortName(month)} $year"

    fun formatFullDate(year: Int, month: Int, day: Int): String =
        String.format(Locale.US, "%02d %s %04d", day, monthShortName(month), year)

    fun formatFriendlyDateHeader(year: Int, month: Int, day: Int): String {
        val today = todayYmd()
        val yesterday = yesterdayYmd()
        return when {
            year == today.year && month == today.month && day == today.day ->
                "Today · ${String.format(Locale.US, "%02d %s", day, monthShortName(month))}"
            year == yesterday.year && month == yesterday.month && day == yesterday.day ->
                "Yesterday · ${String.format(Locale.US, "%02d %s", day, monthShortName(month))}"
            year == today.year ->
                String.format(Locale.US, "%02d %s", day, monthShortName(month))
            else ->
                formatFullDate(year, month, day)
        }
    }

    fun daysAgoYmd(daysAgo: Int): YmdDate {
        val cal = Calendar.getInstance()
        cal.add(Calendar.DAY_OF_MONTH, -daysAgo)
        return YmdDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun formatShortDate(year: Int, month: Int, day: Int): String =
        String.format(Locale.US, "%02d %s", day, monthShortName(month))

    fun formatDateRangeLabel(startMillis: Long, endMillis: Long): String {
        val start = utcMillisToYmd(startMillis)
        val end = utcMillisToYmd(endMillis)
        return if (start == end) {
            formatFullDate(start.year, start.month, start.day)
        } else if (start.year == end.year) {
            "${formatShortDate(start.year, start.month, start.day)} – ${formatShortDate(end.year, end.month, end.day)}"
        } else {
            "${formatFullDate(start.year, start.month, start.day)} – ${formatFullDate(end.year, end.month, end.day)}"
        }
    }

    fun formatQty(qty: Double, unit: String = "kg"): String {
        val safe = if (qty.isFinite() && qty >= 0.0) qty else 0.0
        val rounded = (safe * 100.0).roundToLong() / 100.0
        val numberStr = if (rounded % 1.0 == 0.0) {
            rounded.toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", rounded).trimEnd('0').trimEnd('.')
        }
        return if (unit.isBlank()) numberStr else "$numberStr $unit"
    }

    fun parseQuantityInput(input: String): Double? {
        val cleaned = input.replace(",", "").trim()
        if (cleaned.isEmpty()) return null
        val value = cleaned.toDoubleOrNull() ?: return null
        if (!value.isFinite() || value <= 0.0 || value > 10_000.0) return null
        return (value * 100.0).roundToLong() / 100.0
    }

    fun quantityToEditableString(qty: Double): String {
        val safe = if (qty.isFinite() && qty >= 0.0) qty else 0.0
        val rounded = (safe * 100.0).roundToLong() / 100.0
        return if (rounded % 1.0 == 0.0) {
            rounded.toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", rounded).trimEnd('0').trimEnd('.')
        }
    }

    fun computeSaleAmountPaise(qty: Double, ratePaise: Long): Long {
        if (!qty.isFinite() || qty <= 0.0 || ratePaise <= 0L) return 0L
        return (qty * ratePaise.toDouble()).roundToLong().coerceAtLeast(0L)
    }

    fun parseFatInput(input: String): Double? {
        val cleaned = input.replace(",", "").trim()
        if (cleaned.isEmpty()) return null
        val value = cleaned.toDoubleOrNull() ?: return null
        if (!value.isFinite() || value <= 0.0 || value > 25.0) return null
        return (value * 100.0).roundToLong() / 100.0
    }

    fun formatFat(fatValue: Double): String {
        val safe = if (fatValue.isFinite() && fatValue >= 0.0) fatValue else 0.0
        val rounded = (safe * 100.0).roundToLong() / 100.0
        return if (rounded % 1.0 == 0.0) {
            rounded.toLong().toString()
        } else {
            String.format(Locale.US, "%.2f", rounded).trimEnd('0').trimEnd('.')
        }
    }

    /**
     * Computes per-kg/L rate in paise from Fat reading and Rate-per-1-Fat in paise.
     * Example: 10 Fat × ₹9 (900 paise) = ₹90/kg (9000 paise).
     * Example: 6.5 Fat × ₹9 (900 paise) = ₹58.50/kg (5850 paise).
     */
    fun computeFatRatePerUnitPaise(fatValue: Double, ratePerFatPaise: Long): Long {
        if (!fatValue.isFinite() || fatValue <= 0.0 || ratePerFatPaise <= 0L) return 0L
        return (fatValue * ratePerFatPaise.toDouble()).roundToLong().coerceAtLeast(0L)
    }

    fun formatFatRateSummary(
        fatValue: Double,
        ratePerFatPaise: Long,
        unitLabel: String = "kg"
    ): String {
        val computedRate = computeFatRatePerUnitPaise(fatValue, ratePerFatPaise)
        return "${formatFat(fatValue)} Fat × ${formatInr(ratePerFatPaise)} = ${formatInr(computedRate)}/$unitLabel"
    }

    fun stepYmd(ymd: YmdDate, deltaDays: Int): YmdDate {
        val cal = Calendar.getInstance(TimeZone.getTimeZone("UTC"))
        cal.clear()
        cal.set(ymd.year, ymd.month - 1, ymd.day, 0, 0, 0)
        cal.add(Calendar.DAY_OF_MONTH, deltaDays)
        return YmdDate(
            year = cal.get(Calendar.YEAR),
            month = cal.get(Calendar.MONTH) + 1,
            day = cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun fileStamp(): String {
        val today = todayYmd()
        return String.format(Locale.US, "%04d%02d%02d", today.year, today.month, today.day)
    }
}
