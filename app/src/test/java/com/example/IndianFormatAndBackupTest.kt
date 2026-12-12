package com.example

import com.example.data.export.BackupExportManager
import com.example.model.CategoryBudget
import com.example.model.FamilyTransaction
import com.example.model.HouseholdCategory
import com.example.model.PaymentMode
import com.example.model.TransactionType
import com.example.util.IndianFormatUtils
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Test

class IndianFormatAndBackupTest {

    @Test
    fun indianCurrencyFormatting_matchesLakhsAndCroresGrouping() {
        assertEquals("₹0", IndianFormatUtils.formatInr(0L))
        assertEquals("₹850", IndianFormatUtils.formatInr(850_00L))
        assertEquals("₹1,000", IndianFormatUtils.formatInr(1_000_00L))
        assertEquals("₹12,500", IndianFormatUtils.formatInr(12_500_00L))
        assertEquals("₹1,25,000", IndianFormatUtils.formatInr(1_25_000_00L))
        assertEquals("₹12,34,567.50", IndianFormatUtils.formatInr(12_34_567_50L))
        assertEquals("-₹4,250", IndianFormatUtils.formatInr(-4_250_00L))
        assertEquals("+₹50,000", IndianFormatUtils.formatInr(50_000_00L, showPlusSign = true))
    }

    @Test
    fun compactIndianCurrencyFormatting_usesKAndLakhAndCrore() {
        assertEquals("₹500", IndianFormatUtils.formatInrCompact(500_00L))
        assertEquals("₹12.5K", IndianFormatUtils.formatInrCompact(12_500_00L))
        assertEquals("₹1.3L", IndianFormatUtils.formatInrCompact(1_25_000_00L))
        assertEquals("₹1.5Cr", IndianFormatUtils.formatInrCompact(1_50_00_000_00L))
    }

    @Test
    fun backupJsonAndCsv_roundTripsCleanly() {
        val manager = BackupExportManager()
        val sampleTx = listOf(
            FamilyTransaction(
                id = 1L,
                type = TransactionType.INCOME,
                amountPaise = 1_25_000_00L,
                category = HouseholdCategory.SALARY,
                paymentMode = PaymentMode.BANK_TRANSFER,
                year = 2026,
                month = 12,
                day = 1,
                dateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 1),
                note = "Monthly Salary"
            ),
            FamilyTransaction(
                id = 2L,
                type = TransactionType.EXPENSE,
                amountPaise = 65_00L,
                category = HouseholdCategory.MILK_DAILY,
                paymentMode = PaymentMode.UPI,
                year = 2026,
                month = 12,
                day = 12,
                dateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 12),
                note = "Doodh, bread"
            )
        )
        val sampleBudgets = listOf(
            CategoryBudget(HouseholdCategory.GROCERIES, 10_000_00L)
        )

        val json = manager.exportToJson(sampleTx, sampleBudgets)
        val restored = manager.parseFromJson(json).getOrThrow()

        assertEquals(2, restored.transactions.size)
        assertEquals(1_25_000_00L, restored.transactions[0].amountPaise)
        assertEquals("Doodh, bread", restored.transactions[1].note)
        assertEquals(1, restored.budgets.size)
        assertEquals(10_000_00L, restored.budgets[0].monthlyLimitPaise)

        val csv = manager.exportToCsv(sampleTx)
        assertTrue(csv.contains("\"Doodh, bread\""))
        assertTrue(csv.contains("₹1,25,000"))
    }
}
