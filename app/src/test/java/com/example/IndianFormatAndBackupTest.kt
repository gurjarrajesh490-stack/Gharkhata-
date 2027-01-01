package com.example

import com.example.data.export.BackupExportManager
import com.example.model.CategoryBudget
import com.example.model.CustomerMonthlyMilkSummary
import com.example.model.DailyMilkCustomerRow
import com.example.model.DailyMilkPurchaseRow
import com.example.model.DateFilterPreset
import com.example.model.DateFilterRange
import com.example.model.FamilyTransaction
import com.example.model.HouseholdCategory
import com.example.model.MilkCustomer
import com.example.model.MilkPayment
import com.example.model.MilkPaymentDirection
import com.example.model.MilkPricingMode
import com.example.model.MilkPurchaseEntry
import com.example.model.MilkPurchasePlan
import com.example.model.MilkSaleEntry
import com.example.model.MilkSaleStatus
import com.example.model.NextDayPlanItem
import com.example.model.PaymentMode
import com.example.model.ShopUdharEntry
import com.example.model.ShopUdharType
import com.example.model.TransactionType
import com.example.model.UdharEntry
import com.example.model.UdharType
import com.example.model.VendorMonthlyMilkPurchaseSummary
import com.example.ui.FinanceViewModel
import com.example.util.ExcelShareHelper
import com.example.util.IndianFormatUtils
import com.example.util.MilkPdfShareHelper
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

    @Test
    fun milkPurchaseBackup_roundTripsCleanly() {
        val manager = BackupExportManager()
        val plans = listOf(
            MilkPurchasePlan(
                id = 7L,
                vendorName = "Ramesh Doodhwala",
                itemName = "Buffalo Milk",
                unitLabel = "kg",
                defaultQuantity = 2.0,
                defaultRatePaise = 7_000L,
                paymentMode = PaymentMode.CASH,
                autoAddToExpense = true,
                startYear = 2026,
                startMonth = 12,
                startDay = 1,
                startDateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 1)
            )
        )
        val entries = listOf(
            MilkPurchaseEntry(
                id = 1L,
                planId = 7L,
                vendorName = "Ramesh Doodhwala",
                itemName = "Buffalo Milk",
                unitLabel = "kg",
                year = 2026,
                month = 12,
                day = 14,
                dateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 14),
                status = MilkSaleStatus.DELIVERED,
                quantity = 1.5,
                ratePaise = 7_000L,
                totalAmountPaise = 10_500L,
                paymentMode = PaymentMode.UPI,
                isAutoAdded = false,
                note = "Kam liya"
            ),
            MilkPurchaseEntry(
                id = 2L,
                planId = 7L,
                vendorName = "Ramesh Doodhwala",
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
                paymentMode = PaymentMode.CASH,
                isAutoAdded = false,
                note = "Gaon gaye"
            )
        )

        val json = manager.exportToJson(
            transactions = emptyList(),
            budgets = emptyList(),
            milkPurchasePlans = plans,
            milkPurchaseEntries = entries
        )
        val restored = manager.parseFromJson(json).getOrThrow()

        assertEquals(1, restored.milkPurchasePlans.size)
        assertEquals("Ramesh Doodhwala", restored.milkPurchasePlans[0].vendorName)
        assertTrue(restored.milkPurchasePlans[0].autoAddToExpense)
        assertEquals(2.0, restored.milkPurchasePlans[0].defaultQuantity, 0.001)
        assertEquals(2, restored.milkPurchaseEntries.size)
        assertEquals(10_500L, restored.milkPurchaseEntries[0].totalAmountPaise)
        assertEquals(MilkSaleStatus.ABSENT, restored.milkPurchaseEntries[1].status)
        assertEquals(0L, restored.milkPurchaseEntries[1].totalAmountPaise)
    }

    @Test
    fun fatRateAutoCalculationAndBackupV7_roundTripsCleanly() {
        // 1 Fat = ₹9 (900 paise), 10 Fat => ₹90/kg (9000 paise)
        assertEquals(9_000L, IndianFormatUtils.computeFatRatePerUnitPaise(10.0, 900L))
        // 6.5 Fat × ₹9 => ₹58.50/kg (5850 paise)
        assertEquals(5_850L, IndianFormatUtils.computeFatRatePerUnitPaise(6.5, 900L))
        // 2 kg × ₹90/kg => ₹180 (18000 paise)
        assertEquals(18_000L, IndianFormatUtils.computeSaleAmountPaise(2.0, 9_000L))
        assertEquals("10 Fat × ₹9 = ₹90/kg", IndianFormatUtils.formatFatRateSummary(10.0, 900L, "kg"))
        assertEquals("6.5", IndianFormatUtils.formatFat(6.5))
        assertEquals(8.5, IndianFormatUtils.parseFatInput("8.5") ?: 0.0, 0.001)

        val manager = BackupExportManager()
        val fatCustomers = listOf(
            MilkCustomer(
                id = 21L,
                customerName = "Suresh Dairy",
                itemName = "Buffalo Milk",
                unitLabel = "kg",
                defaultQuantity = 2.0,
                defaultRatePaise = 9_000L,
                pricingMode = MilkPricingMode.FAT,
                defaultFat = 10.0,
                ratePerFatPaise = 900L,
                autoAddDaily = true,
                autoStartDateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 10)
            )
        )
        assertEquals(9_000L, fatCustomers[0].effectiveDefaultRatePaise())

        val fatSales = listOf(
            MilkSaleEntry(
                id = 101L,
                customerId = 21L,
                customerName = "Suresh Dairy",
                itemName = "Buffalo Milk",
                unitLabel = "kg",
                year = 2026,
                month = 12,
                day = 14,
                dateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 14),
                status = MilkSaleStatus.DELIVERED,
                quantity = 2.0,
                ratePaise = 9_000L,
                pricingMode = MilkPricingMode.FAT,
                fatValue = 10.0,
                ratePerFatPaise = 900L,
                isAutoAdded = true,
                totalAmountPaise = 18_000L,
                note = "Auto"
            )
        )
        val fatPlans = listOf(
            MilkPurchasePlan(
                id = 31L,
                vendorName = "Kisan Dairy",
                itemName = "Buffalo Milk",
                unitLabel = "kg",
                defaultQuantity = 1.5,
                defaultRatePaise = 5_850L,
                pricingMode = MilkPricingMode.FAT,
                defaultFat = 6.5,
                ratePerFatPaise = 900L,
                paymentMode = PaymentMode.CASH,
                autoAddToExpense = true,
                startYear = 2026,
                startMonth = 12,
                startDay = 10,
                startDateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 10)
            )
        )
        assertEquals(5_850L, fatPlans[0].effectiveDefaultRatePaise())

        val fatPurchaseEntries = listOf(
            MilkPurchaseEntry(
                id = 201L,
                planId = 31L,
                vendorName = "Kisan Dairy",
                itemName = "Buffalo Milk",
                unitLabel = "kg",
                year = 2026,
                month = 12,
                day = 14,
                dateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 14),
                status = MilkSaleStatus.DELIVERED,
                quantity = 1.5,
                ratePaise = 5_850L,
                pricingMode = MilkPricingMode.FAT,
                fatValue = 6.5,
                ratePerFatPaise = 900L,
                totalAmountPaise = 8_775L,
                paymentMode = PaymentMode.CASH,
                isAutoAdded = true
            )
        )

        val json = manager.exportToJson(
            transactions = emptyList(),
            budgets = emptyList(),
            milkCustomers = fatCustomers,
            milkSaleEntries = fatSales,
            milkPurchasePlans = fatPlans,
            milkPurchaseEntries = fatPurchaseEntries
        )
        val restored = manager.parseFromJson(json).getOrThrow()

        val rCustomer = restored.milkCustomers[0]
        assertEquals(MilkPricingMode.FAT, rCustomer.pricingMode)
        assertEquals(10.0, rCustomer.defaultFat, 0.001)
        assertEquals(900L, rCustomer.ratePerFatPaise)
        assertTrue(rCustomer.autoAddDaily)

        val rSale = restored.milkSaleEntries[0]
        assertEquals(MilkPricingMode.FAT, rSale.pricingMode)
        assertEquals(10.0, rSale.fatValue, 0.001)
        assertEquals(900L, rSale.ratePerFatPaise)
        assertTrue(rSale.isAutoAdded)
        assertEquals(18_000L, rSale.totalAmountPaise)

        val rPlan = restored.milkPurchasePlans[0]
        assertEquals(MilkPricingMode.FAT, rPlan.pricingMode)
        assertEquals(6.5, rPlan.defaultFat, 0.001)
        assertEquals(900L, rPlan.ratePerFatPaise)

        val rPurchase = restored.milkPurchaseEntries[0]
        assertEquals(MilkPricingMode.FAT, rPurchase.pricingMode)
        assertEquals(6.5, rPurchase.fatValue, 0.001)
        assertEquals(900L, rPurchase.ratePerFatPaise)
        assertTrue(rPurchase.isAutoAdded)
        assertEquals(8_775L, rPurchase.totalAmountPaise)
    }

    @Test
    fun excelShareHelper_buildsCustomerAndVendorCsvWithDateMatraRateKulPrice() {
        val customer = MilkCustomer(
            id = 10L,
            customerName = "Ramesh Ji",
            itemName = "Buffalo Milk",
            unitLabel = "kg",
            defaultQuantity = 2.0,
            defaultRatePaise = 9_000L,
            pricingMode = MilkPricingMode.FAT,
            defaultFat = 10.0,
            ratePerFatPaise = 900L
        )
        val customerSummary = CustomerMonthlyMilkSummary(
            customer = customer,
            year = 2026,
            month = 12,
            entries = listOf(
                MilkSaleEntry(
                    id = 1L,
                    customerId = 10L,
                    customerName = "Ramesh Ji",
                    itemName = "Buffalo Milk",
                    unitLabel = "kg",
                    year = 2026,
                    month = 12,
                    day = 14,
                    dateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 14),
                    status = MilkSaleStatus.DELIVERED,
                    quantity = 2.0,
                    ratePaise = 9_000L,
                    pricingMode = MilkPricingMode.FAT,
                    fatValue = 10.0,
                    ratePerFatPaise = 900L,
                    totalAmountPaise = 18_000L,
                    note = "Subah"
                ),
                MilkSaleEntry(
                    id = 2L,
                    customerId = 10L,
                    customerName = "Ramesh Ji",
                    itemName = "Buffalo Milk",
                    unitLabel = "kg",
                    year = 2026,
                    month = 12,
                    day = 15,
                    dateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 15),
                    status = MilkSaleStatus.ABSENT,
                    quantity = 0.0,
                    ratePaise = 9_000L,
                    totalAmountPaise = 0L,
                    note = "Gaon gaye"
                )
            ),
            presentDays = 1,
            absentDays = 1,
            totalQuantity = 2.0,
            totalAmountPaise = 18_000L
        )

        val saleCsv = ExcelShareHelper.buildMilkCustomerExcelCsv(
            summary = customerSummary,
            allTimeRemainingPaise = 18_000L,
            monthReceivedPaise = 5_000L
        )
        assertTrue(saleCsv.startsWith("\uFEFF"))
        assertTrue(saleCsv.contains("Date (तारीख),Matra (मात्रा),Rate (दर),Kul Price (कुल कीमत),Status / Note"))
        assertTrue(saleCsv.contains("14 Dec 2026"))
        assertTrue(saleCsv.contains("2 kg"))
        assertTrue(saleCsv.contains("10 Fat x ₹9"))
        assertTrue(saleCsv.contains("₹180"))
        assertTrue(saleCsv.contains("Absent - Gaon gaye"))
        assertTrue(saleCsv.contains("₹0"))
        assertTrue(saleCsv.contains("Is Mahine Jama (Received)"))
        assertTrue(saleCsv.contains("Kul Baki Udhar (Lena Hai)"))

        val plan = MilkPurchasePlan(
            id = 20L,
            vendorName = "Kisan Dairy",
            itemName = "Buffalo Milk",
            unitLabel = "kg",
            defaultQuantity = 1.5,
            defaultRatePaise = 7_000L,
            paymentMode = PaymentMode.CASH,
            autoAddToExpense = true,
            startYear = 2026,
            startMonth = 12,
            startDay = 1,
            startDateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 1)
        )
        val vendorSummary = VendorMonthlyMilkPurchaseSummary(
            plan = plan,
            year = 2026,
            month = 12,
            entries = listOf(
                MilkPurchaseEntry(
                    id = 5L,
                    planId = 20L,
                    vendorName = "Kisan Dairy",
                    itemName = "Buffalo Milk",
                    unitLabel = "kg",
                    year = 2026,
                    month = 12,
                    day = 14,
                    dateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 14),
                    status = MilkSaleStatus.DELIVERED,
                    quantity = 1.5,
                    ratePaise = 7_000L,
                    totalAmountPaise = 10_500L,
                    paymentMode = PaymentMode.CASH
                )
            ),
            presentDays = 1,
            absentDays = 0,
            totalQuantity = 1.5,
            totalAmountPaise = 10_500L
        )

        val purchaseCsv = ExcelShareHelper.buildMilkVendorExcelCsv(
            summary = vendorSummary,
            allTimeRemainingPaise = 10_500L,
            monthPaidPaise = 0L
        )
        assertTrue(purchaseCsv.startsWith("\uFEFF"))
        assertTrue(purchaseCsv.contains("GharKhata — Doodh Kharid Hisab"))
        assertTrue(purchaseCsv.contains("Date (तारीख),Matra (मात्रा),Rate (दर),Kul Price (कुल कीमत),Status / Note"))
        assertTrue(purchaseCsv.contains("1.5 kg"))
        assertTrue(purchaseCsv.contains("₹70/kg"))
        assertTrue(purchaseCsv.contains("₹105"))
        assertTrue(purchaseCsv.contains("Kul Baki Udhar (Dena Hai)"))

        assertEquals(
            "DoodhBech_Ramesh_Ji_Dec_2026.csv",
            ExcelShareHelper.buildSafeExcelFileName("DoodhBech", "Ramesh Ji", 2026, 12)
        )
    }

    @Test
    fun backupV8_roundTripsMilkPaymentsCleanly() {
        val manager = BackupExportManager()
        val payments = listOf(
            MilkPayment(
                id = 1L,
                direction = MilkPaymentDirection.SALE_RECEIVED,
                partyId = 10L,
                partyName = "Ramesh Ji",
                amountPaise = 500_00L,
                paymentMode = PaymentMode.UPI,
                year = 2026,
                month = 12,
                day = 14,
                dateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 14),
                note = "Mahine ka bill mila",
                linkedTransactionId = 99L
            ),
            MilkPayment(
                id = 2L,
                direction = MilkPaymentDirection.PURCHASE_PAID,
                partyId = 20L,
                partyName = "Kisan Dairy",
                amountPaise = 1_200_00L,
                paymentMode = PaymentMode.CASH,
                year = 2026,
                month = 12,
                day = 15,
                dateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 15),
                note = "Chukta",
                linkedTransactionId = 100L
            )
        )

        val json = manager.exportToJson(
            transactions = emptyList(),
            budgets = emptyList(),
            milkPayments = payments
        )
        val restored = manager.parseFromJson(json).getOrThrow()

        assertEquals(2, restored.milkPayments.size)
        assertEquals(MilkPaymentDirection.SALE_RECEIVED, restored.milkPayments[0].direction)
        assertEquals("Ramesh Ji", restored.milkPayments[0].partyName)
        assertEquals(500_00L, restored.milkPayments[0].amountPaise)
        assertEquals(PaymentMode.UPI, restored.milkPayments[0].paymentMode)
        assertEquals(null, restored.milkPayments[0].linkedTransactionId)

        assertEquals(MilkPaymentDirection.PURCHASE_PAID, restored.milkPayments[1].direction)
        assertEquals("Kisan Dairy", restored.milkPayments[1].partyName)
        assertEquals(1_200_00L, restored.milkPayments[1].amountPaise)
        assertEquals(PaymentMode.CASH, restored.milkPayments[1].paymentMode)
    }

    @Test
    fun milkPdfAndDailyExcelReports_buildCleanly() {
        val customer = MilkCustomer(
            id = 5L,
            customerName = "Naye",
            customerPhone = "9876500000",
            itemName = "Buffalo Milk",
            unitLabel = "kg",
            defaultQuantity = 5.0,
            defaultRatePaise = 7_000L
        )
        val dec13 = MilkSaleEntry(
            id = 11L,
            customerId = 5L,
            customerName = "Naye",
            itemName = "Buffalo Milk",
            unitLabel = "kg",
            year = 2026,
            month = 12,
            day = 13,
            dateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 13),
            status = MilkSaleStatus.DELIVERED,
            quantity = 4.0,
            ratePaise = 7_000L,
            totalAmountPaise = 28_000L
        )
        val dec14Absent = MilkSaleEntry(
            id = 12L,
            customerId = 5L,
            customerName = "Naye",
            itemName = "Buffalo Milk",
            unitLabel = "kg",
            year = 2026,
            month = 12,
            day = 14,
            dateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 14),
            status = MilkSaleStatus.ABSENT,
            quantity = 0.0,
            ratePaise = 7_000L,
            totalAmountPaise = 0L
        )
        val custSummary = CustomerMonthlyMilkSummary(
            customer = customer,
            year = 2026,
            month = 12,
            entries = listOf(dec13, dec14Absent),
            presentDays = 1,
            absentDays = 1,
            totalQuantity = 4.0,
            totalAmountPaise = 28_000L
        )

        val pdfReport = MilkPdfShareHelper.buildCustomerMonthlyReportData(
            summary = custSummary,
            allTimeRemainingPaise = 28_000L,
            monthReceivedPaise = 0L
        )
        assertEquals("GharKhata — Doodh Bech Bill", pdfReport.title)
        assertEquals(2, pdfReport.rows.size)
        assertEquals("4 kg", pdfReport.rows[0].col2)
        assertEquals("₹280", pdfReport.rows[0].col4)
        assertTrue(pdfReport.rows[1].isAbsent)
        assertEquals("₹0", pdfReport.rows[1].col4)
        assertEquals("DoodhBech_Naye_Dec_2026.pdf", MilkPdfShareHelper.buildSafePdfFileName("DoodhBech", "Naye", 2026, 12))

        val dayRows = listOf(
            DailyMilkCustomerRow(
                customer = customer,
                entryForDate = dec13,
                isSameAsDefault = false,
                monthTotalQty = 4.0,
                monthTotalAmountPaise = 28_000L,
                monthPresentDays = 1,
                monthAbsentDays = 1,
                udharRemainingPaise = 28_000L
            )
        )
        val dailySalesCsv = ExcelShareHelper.buildDailyMilkSalesExcelCsv(
            date = YmdDate(2026, 12, 13),
            rows = dayRows,
            dayTotalQty = 4.0,
            dayTotalAmountPaise = 28_000L,
            deliveredCount = 1,
            absentCount = 0,
            pendingCount = 0
        )
        assertTrue(dailySalesCsv.startsWith("\uFEFF"))
        assertTrue(dailySalesCsv.contains("Daily Doodh Bech Register"))
        assertTrue(dailySalesCsv.contains("Naye (Buffalo Milk)"))
        assertTrue(dailySalesCsv.contains("4 kg"))
        assertTrue(dailySalesCsv.contains("₹280"))

        val dailySalesPdf = MilkPdfShareHelper.buildDailySalesReportData(
            date = YmdDate(2026, 12, 13),
            rows = dayRows,
            dayTotalQty = 4.0,
            dayTotalAmountPaise = 28_000L,
            deliveredCount = 1,
            absentCount = 0,
            pendingCount = 0
        )
        assertEquals("GharKhata — Daily Doodh Bech Register", dailySalesPdf.title)
        assertEquals(1, dailySalesPdf.rows.size)

        val dec1StartMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 1)
        val plan = MilkPurchasePlan(
            id = 21L,
            vendorName = "Kisan Dairy",
            itemName = "Buffalo Milk",
            unitLabel = "kg",
            defaultQuantity = 2.0,
            defaultRatePaise = 6_500L,
            paymentMode = PaymentMode.CASH,
            startYear = 2026,
            startMonth = 12,
            startDay = 1,
            startDateMillis = dec1StartMillis
        )
        val pEntry = MilkPurchaseEntry(
            id = 31L,
            planId = 21L,
            vendorName = "Kisan Dairy",
            itemName = "Buffalo Milk",
            unitLabel = "kg",
            year = 2026,
            month = 12,
            day = 13,
            dateMillis = IndianFormatUtils.ymdToUtcMillis(2026, 12, 13),
            status = MilkSaleStatus.DELIVERED,
            quantity = 2.0,
            ratePaise = 6_500L,
            totalAmountPaise = 13_000L,
            paymentMode = PaymentMode.CASH
        )
        val purchaseRows = listOf(
            DailyMilkPurchaseRow(
                plan = plan,
                entryForDate = pEntry,
                isSameAsDefault = true,
                monthTotalQty = 2.0,
                monthTotalAmountPaise = 13_000L,
                monthPresentDays = 1,
                monthAbsentDays = 0,
                udharRemainingPaise = 13_000L
            )
        )
        val dailyPurchaseCsv = ExcelShareHelper.buildDailyMilkPurchaseExcelCsv(
            date = YmdDate(2026, 12, 13),
            rows = purchaseRows,
            dayTotalQty = 2.0,
            dayTotalAmountPaise = 13_000L,
            boughtCount = 1,
            absentCount = 0
        )
        assertTrue(dailyPurchaseCsv.contains("Daily Doodh Kharid Register"))
        assertTrue(dailyPurchaseCsv.contains("Kisan Dairy (Buffalo Milk)"))
        assertTrue(dailyPurchaseCsv.contains("₹130"))
    }

    @Test
    fun partialSettlementMath_handlesPartialFullAndAdvance() {
        // 2400 total baki, 1200 paid => 1200 remaining
        assertEquals(
            120_000L,
            com.example.ui.components.computeRemainingAfterPayment(240_000L, 120_000L)
        )
        // 2400 total baki, 2400 paid => 0 remaining (poora chukta)
        assertEquals(
            0L,
            com.example.ui.components.computeRemainingAfterPayment(240_000L, 240_000L)
        )
        // 2400 total baki, 2600 paid => -200 (advance jama)
        assertEquals(
            -20_000L,
            com.example.ui.components.computeRemainingAfterPayment(240_000L, 260_000L)
        )
        // Confirm labels adapt cleanly
        assertEquals(
            "Poora Chukta",
            com.example.ui.components.formatSettleConfirmLabel(true, 240_000L, 240_000L)
        )
        assertEquals(
            "Save ₹1,200",
            com.example.ui.components.formatSettleConfirmLabel(true, 240_000L, 120_000L)
        )
        assertEquals(
            "Save Advance",
            com.example.ui.components.formatSettleConfirmLabel(false, 240_000L, 260_000L)
        )
        assertEquals(
            "Save Income",
            com.example.ui.components.formatSettleConfirmLabel(true, 240_000L, null)
        )
        assertEquals(
            "Chukta Karein",
            com.example.ui.components.formatSettleConfirmLabel(false, 240_000L, 0L)
        )
    }

    @Test
    fun monthShareStepping_handlesYearRollover() {
        assertEquals(Pair(2026, 12), com.example.ui.components.previousMonthOf(2027, 1))
        assertEquals(Pair(2026, 11), com.example.ui.components.previousMonthOf(2026, 12))
        assertEquals(Pair(2027, 1), com.example.ui.components.stepMonth(2026, 12, 1))
        assertEquals(Pair(2026, 1), com.example.ui.components.stepMonth(2026, 12, -11))
    }
}
