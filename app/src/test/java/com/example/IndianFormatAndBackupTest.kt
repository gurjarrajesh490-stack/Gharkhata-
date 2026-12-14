package com.example

import com.example.data.export.BackupExportManager
import com.example.model.CategoryBudget
import com.example.model.DateFilterPreset
import com.example.model.DateFilterRange
import com.example.model.FamilyTransaction
import com.example.model.HouseholdCategory
import com.example.model.MilkCustomer
import com.example.model.MilkSaleEntry
import com.example.model.MilkSaleStatus
import com.example.model.NextDayPlanItem
import com.example.model.PaymentMode
import com.example.model.ShopUdharEntry
import com.example.model.ShopUdharType
import com.example.model.TransactionType
import com.example.model.UdharEntry
import com.example.model.UdharType
import com.example.ui.FinanceViewModel
import com.example.util.IndianFormatUtils
import com.example.util.WhatsAppHelper
import com.example.util.YmdDate
import org.junit.Assert.assertEquals
import org.junit.Assert.assertFalse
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
    fun whatsappNumberNormalization_handlesIndianFormats() {
        assertEquals("919876543210", WhatsAppHelper.normalizeIndianWhatsAppNumber("9876543210"))
        assertEquals("919876543210", WhatsAppHelper.normalizeIndianWhatsAppNumber("09876543210"))
        assertEquals("919876543210", WhatsAppHelper.normalizeIndianWhatsAppNumber("+91 98765-43210"))
        assertEquals("", WhatsAppHelper.normalizeIndianWhatsAppNumber("12345"))
        assertEquals("", WhatsAppHelper.normalizeIndianWhatsAppNumber(""))
    }

    @Test
    fun dateWiseFilterRange_matchesExactAndBoundaryDates() {
        val dec05 = IndianFormatUtils.ymdToUtcMillis(2026, 12, 5)
        val dec10 = IndianFormatUtils.ymdToUtcMillis(2026, 12, 10)
        val dec12 = IndianFormatUtils.ymdToUtcMillis(2026, 12, 12)
        val dec13 = IndianFormatUtils.ymdToUtcMillis(2026, 12, 13)

        val range = DateFilterRange(
            startDateMillis = dec05,
            endDateMillis = dec12,
            preset = DateFilterPreset.CUSTOM_RANGE,
            label = IndianFormatUtils.formatDateRangeLabel(dec05, dec12)
        )

        assertTrue(range.contains(dec05))
        assertTrue(range.contains(dec10))
        assertTrue(range.contains(dec12))
        assertFalse(range.contains(dec13))
        assertEquals("05 Dec – 12 Dec", range.label)
        assertEquals("12 Dec 2026", IndianFormatUtils.formatDateRangeLabel(dec12, dec12))
    }

    @Test
    fun selectedKharchaReceiptFormat_matchesSingleAndMultipleItems() {
        val item1 = FamilyTransaction(
            id = 1L,
            type = TransactionType.EXPENSE,
            amountPaise = 1_000_00L,
            category = HouseholdCategory.MILK_DAILY,
            paymentMode = PaymentMode.UPI,
            year = 2026,
            month = 12,
            day = 13,
            dateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 13),
            note = ""
        )
        val item2 = FamilyTransaction(
            id = 2L,
            type = TransactionType.EXPENSE,
            amountPaise = 500_00L,
            category = HouseholdCategory.GROCERIES,
            paymentMode = PaymentMode.UPI,
            year = 2026,
            month = 12,
            day = 13,
            dateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 13),
            note = ""
        )

        val single = FinanceViewModel.formatSelectedTransactionsReceipt(listOf(item2))
        assertTrue(single.startsWith("GharKhata Kharcha Receipt\nAmount: ₹500"))
        assertTrue(single.contains("Category: Groceries & Kirana"))
        assertTrue(single.contains("Payment Mode: UPI"))
        assertTrue(single.contains("Date: 13 Dec 2026"))

        val multi = FinanceViewModel.formatSelectedTransactionsReceipt(listOf(item1, item2))
        assertTrue(multi.contains("GharKhata Kharcha Receipt (2 Items)"))
        assertTrue(multi.contains("1. Amount: ₹1,000"))
        assertTrue(multi.contains("2. Amount: ₹500"))
        assertTrue(multi.contains("Total Kharcha: ₹1,500"))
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
                amountPaise = 650_00L,
                category = HouseholdCategory.OTHER_EXPENSE,
                paymentMode = PaymentMode.UPI,
                year = 2026,
                month = 12,
                day = 12,
                dateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 12),
                note = "Saman, delivery",
                customerName = "Ramesh Ji"
            )
        )
        val sampleBudgets = listOf(
            CategoryBudget(HouseholdCategory.GROCERIES, 10_000_00L)
        )
        val sampleUdhar = listOf(
            UdharEntry(
                id = 1L,
                customerName = "Ramesh Ji",
                customerPhone = "9876543210",
                type = UdharType.GAVE,
                amountPaise = 2_500_00L,
                year = 2026,
                month = 12,
                day = 12,
                dateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 12),
                note = "Kirana udhar"
            )
        )
        val samplePlans = listOf(
            NextDayPlanItem(
                id = 5L,
                title = "Sabzi & Tamatar",
                category = HouseholdCategory.GROCERIES,
                paymentMode = PaymentMode.UPI,
                planYear = 2026,
                planMonth = 12,
                planDay = 13,
                planDateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 13),
                estimatedAmountPaise = 250_00L,
                actualAmountPaise = 0L,
                note = "2 kg",
                isPurchased = true,
                needsPaymentUpdate = true,
                linkedTransactionId = 2L
            )
        )

        val json = manager.exportToJson(sampleTx, sampleBudgets, sampleUdhar, samplePlans)
        val restored = manager.parseFromJson(json).getOrThrow()

        assertEquals(2, restored.transactions.size)
        assertEquals(1_25_000_00L, restored.transactions[0].amountPaise)
        assertEquals("Saman, delivery", restored.transactions[1].note)
        assertEquals("Ramesh Ji", restored.transactions[1].customerName)
        assertEquals(HouseholdCategory.OTHER_EXPENSE, restored.transactions[1].category)
        assertEquals(1, restored.budgets.size)
        assertEquals(10_000_00L, restored.budgets[0].monthlyLimitPaise)
        assertEquals(1, restored.udharEntries.size)
        assertEquals("Ramesh Ji", restored.udharEntries[0].customerName)
        assertEquals(2_500_00L, restored.udharEntries[0].amountPaise)
        assertEquals(1, restored.nextDayPlans.size)
        assertEquals("Sabzi & Tamatar", restored.nextDayPlans[0].title)
        assertEquals(250_00L, restored.nextDayPlans[0].estimatedAmountPaise)
        assertEquals("2 kg", restored.nextDayPlans[0].note)
        assertTrue(restored.nextDayPlans[0].isPurchased)
        assertTrue(restored.nextDayPlans[0].needsPaymentUpdate)
        assertEquals(null, restored.nextDayPlans[0].linkedTransactionId)

        val csv = manager.exportToCsv(sampleTx)
        assertTrue(csv.contains("\"Saman, delivery\""))
        assertTrue(csv.contains("Ramesh Ji"))
        assertTrue(csv.contains("₹1,25,000"))
    }

    @Test
    fun milkSalesHelpersAndBackup_roundTripCleanly() {
        assertEquals("2 kg", IndianFormatUtils.formatQty(2.0, "kg"))
        assertEquals("1.5 kg", IndianFormatUtils.formatQty(1.5, "kg"))
        assertEquals("0.75 kg", IndianFormatUtils.formatQty(0.75, "kg"))
        assertEquals(10_500L, IndianFormatUtils.computeSaleAmountPaise(1.5, 7_000L))
        assertEquals(YmdDate(2027, 1, 1), IndianFormatUtils.stepYmd(YmdDate(2026, 12, 31), 1))
        assertEquals(YmdDate(2026, 12, 31), IndianFormatUtils.stepYmd(YmdDate(2027, 1, 1), -1))

        val manager = BackupExportManager()
        val customers = listOf(
            MilkCustomer(
                id = 11L,
                customerName = "Ramesh Ji",
                customerPhone = "9876543210",
                itemName = "Buffalo Milk",
                unitLabel = "kg",
                defaultQuantity = 2.5,
                defaultRatePaise = 7_000L
            )
        )
        val sales = listOf(
            MilkSaleEntry(
                id = 1L,
                customerId = 11L,
                customerName = "Ramesh Ji",
                itemName = "Buffalo Milk",
                unitLabel = "kg",
                year = 2026,
                month = 12,
                day = 14,
                dateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 14),
                status = MilkSaleStatus.DELIVERED,
                quantity = 2.5,
                ratePaise = 7_000L,
                totalAmountPaise = 17_500L,
                note = "Subah + Shaam"
            ),
            MilkSaleEntry(
                id = 2L,
                customerId = 11L,
                customerName = "Ramesh Ji",
                itemName = "Buffalo Milk",
                unitLabel = "kg",
                year = 2026,
                month = 12,
                day = 15,
                dateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 15),
                status = MilkSaleStatus.ABSENT,
                quantity = 0.0,
                ratePaise = 7_000L,
                totalAmountPaise = 0L,
                note = "Gaon gaye"
            )
        )

        val json = manager.exportToJson(
            transactions = emptyList(),
            budgets = emptyList(),
            milkCustomers = customers,
            milkSaleEntries = sales
        )
        val restored = manager.parseFromJson(json).getOrThrow()

        assertEquals(1, restored.milkCustomers.size)
        assertEquals("Ramesh Ji", restored.milkCustomers[0].customerName)
        assertEquals("Buffalo Milk", restored.milkCustomers[0].itemName)
        assertEquals(2.5, restored.milkCustomers[0].defaultQuantity, 0.001)
        assertEquals(7_000L, restored.milkCustomers[0].defaultRatePaise)

        assertEquals(2, restored.milkSaleEntries.size)
        assertEquals(MilkSaleStatus.DELIVERED, restored.milkSaleEntries[0].status)
        assertEquals(17_500L, restored.milkSaleEntries[0].totalAmountPaise)
        assertEquals(MilkSaleStatus.ABSENT, restored.milkSaleEntries[1].status)
        assertEquals(0L, restored.milkSaleEntries[1].totalAmountPaise)
    }

    @Test
    fun shopUdharBackup_roundTripsCleanly() {
        val manager = BackupExportManager()
        val shopEntries = listOf(
            ShopUdharEntry(
                id = 1L,
                shopName = "Gupta Kirana Store",
                shopPhone = "9811223344",
                type = ShopUdharType.BOUGHT,
                itemName = "10 kg Atta + 2 L Tel",
                amountPaise = 950_00L,
                year = 2026,
                month = 12,
                day = 14,
                dateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 14),
                note = "Parchi 12"
            ),
            ShopUdharEntry(
                id = 2L,
                shopName = "Gupta Kirana Store",
                shopPhone = "9811223344",
                type = ShopUdharType.PAID,
                itemName = "UPI Payment",
                amountPaise = 500_00L,
                year = 2026,
                month = 12,
                day = 15,
                dateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 15),
                note = "Half jama"
            )
        )

        val json = manager.exportToJson(
            transactions = emptyList(),
            budgets = emptyList(),
            shopUdharEntries = shopEntries
        )
        val restored = manager.parseFromJson(json).getOrThrow()

        assertEquals(2, restored.shopUdharEntries.size)
        assertEquals("Gupta Kirana Store", restored.shopUdharEntries[0].shopName)
        assertEquals("10 kg Atta + 2 L Tel", restored.shopUdharEntries[0].itemName)
        assertEquals(ShopUdharType.BOUGHT, restored.shopUdharEntries[0].type)
        assertEquals(950_00L, restored.shopUdharEntries[0].amountPaise)
        assertEquals(ShopUdharType.PAID, restored.shopUdharEntries[1].type)
        assertEquals(500_00L, restored.shopUdharEntries[1].amountPaise)
    }

    @Test
    fun householdCategories_includeUdharShopAndMilkSalesIncome() {
        assertEquals(
            HouseholdCategory.UDHAR_SHOP,
            HouseholdCategory.fromId("UDHAR_SHOP", TransactionType.EXPENSE)
        )
        assertEquals(TransactionType.EXPENSE, HouseholdCategory.UDHAR_SHOP.type)
        assertEquals("Udhar Dukan", HouseholdCategory.UDHAR_SHOP.shortName)

        assertEquals(
            HouseholdCategory.MILK_SALES_INCOME,
            HouseholdCategory.fromId("MILK_SALES_INCOME", TransactionType.INCOME)
        )
        assertEquals(TransactionType.INCOME, HouseholdCategory.MILK_SALES_INCOME.type)
        assertEquals("Milk Bech", HouseholdCategory.MILK_SALES_INCOME.shortName)
    }
}

