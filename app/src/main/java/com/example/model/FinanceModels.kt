package com.example.model

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccountBalance
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Bolt
import androidx.compose.material.icons.rounded.Checkroom
import androidx.compose.material.icons.rounded.CreditCard
import androidx.compose.material.icons.rounded.DirectionsCar
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.LaptopMac
import androidx.compose.material.icons.rounded.LocalCafe
import androidx.compose.material.icons.rounded.LocalDrink
import androidx.compose.material.icons.rounded.MedicalServices
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.QrCode2
import androidx.compose.material.icons.rounded.Restaurant
import androidx.compose.material.icons.rounded.Savings
import androidx.compose.material.icons.rounded.School
import androidx.compose.material.icons.rounded.ShoppingBasket
import androidx.compose.material.icons.rounded.Storefront
import androidx.compose.material.icons.rounded.Work
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector

enum class TransactionType(val id: String, val label: String, val hinglishLabel: String) {
    INCOME("INCOME", "Income", "Kamai"),
    EXPENSE("EXPENSE", "Expense", "Kharcha");

    companion object {
        fun fromId(id: String): TransactionType =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: EXPENSE
    }
}

enum class PaymentMode(
    val id: String,
    val label: String,
    val shortLabel: String,
    val icon: ImageVector
) {
    UPI("UPI", "UPI", "UPI", Icons.Rounded.QrCode2),
    CASH("CASH", "Cash", "Cash", Icons.Rounded.Payments),
    BANK_TRANSFER("BANK_TRANSFER", "Bank Transfer", "Bank", Icons.Rounded.AccountBalance),
    CREDIT_CARD("CREDIT_CARD", "Credit Card", "Card", Icons.Rounded.CreditCard);

    companion object {
        fun fromId(id: String): PaymentMode =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: UPI
    }
}

enum class HouseholdCategory(
    val id: String,
    val type: TransactionType,
    val displayName: String,
    val shortName: String,
    val hinglishHint: String,
    val icon: ImageVector,
    val accentColor: Color,
    val suggestedNotes: List<String>
) {
    // Income categories (Kamai)
    SALARY(
        id = "SALARY",
        type = TransactionType.INCOME,
        displayName = "Salary",
        shortName = "Salary",
        hinglishHint = "Tankhwah",
        icon = Icons.Rounded.Work,
        accentColor = Color(0xFF0E7C5B),
        suggestedNotes = listOf("Monthly Salary", "Bonus", "Reimbursement")
    ),
    MILK_SALES_INCOME(
        id = "MILK_SALES_INCOME",
        type = TransactionType.INCOME,
        displayName = "Milk / Doodh Sales",
        shortName = "Milk Bech",
        hinglishHint = "Doodh Bikri Kamai",
        icon = Icons.Rounded.LocalDrink,
        accentColor = Color(0xFF0D9488),
        suggestedNotes = listOf("Buffalo milk bill", "Daily doodh kamai", "Monthly milk vasooli")
    ),
    BUSINESS(
        id = "BUSINESS",
        type = TransactionType.INCOME,
        displayName = "Business / Shop Income",
        shortName = "Business",
        hinglishHint = "Dukaan / Vyapar",
        icon = Icons.Rounded.Storefront,
        accentColor = Color(0xFF15803D),
        suggestedNotes = listOf("Dukaan galla", "Client payment", "Shop sales")
    ),
    RENTAL(
        id = "RENTAL",
        type = TransactionType.INCOME,
        displayName = "Rental Income",
        shortName = "Rental",
        hinglishHint = "Kiraya Aamdani",
        icon = Icons.Rounded.Home,
        accentColor = Color(0xFF0F766E),
        suggestedNotes = listOf("Flat rent", "Shop rent", "Tenant kiraya")
    ),
    FREELANCE(
        id = "FREELANCE",
        type = TransactionType.INCOME,
        displayName = "Freelance / Side Income",
        shortName = "Freelance",
        hinglishHint = "Side Income",
        icon = Icons.Rounded.LaptopMac,
        accentColor = Color(0xFF0369A1),
        suggestedNotes = listOf("Freelance project", "Tuition fees", "Consulting")
    ),
    OTHER_INCOME(
        id = "OTHER_INCOME",
        type = TransactionType.INCOME,
        displayName = "Other Income",
        shortName = "Other",
        hinglishHint = "Anya Aamdani",
        icon = Icons.Rounded.AccountBalanceWallet,
        accentColor = Color(0xFF4D7C0F),
        suggestedNotes = listOf("FD Interest", "Cashback", "Shagun / Gift")
    ),

    // Expense categories (Kharcha)
    GROCERIES(
        id = "GROCERIES",
        type = TransactionType.EXPENSE,
        displayName = "Groceries & Kirana",
        shortName = "Kirana",
        hinglishHint = "Rashan & Sabzi",
        icon = Icons.Rounded.ShoppingBasket,
        accentColor = Color(0xFFD97706),
        suggestedNotes = listOf("Monthly Rashan", "Sabzi mandi", "Atta & Dal", "Kirana store")
    ),
    MILK_DAILY(
        id = "MILK_DAILY",
        type = TransactionType.EXPENSE,
        displayName = "Milk & Daily Needs",
        shortName = "Daily Needs",
        hinglishHint = "Doodh & Rozana",
        icon = Icons.Rounded.LocalCafe,
        accentColor = Color(0xFF0284C7),
        suggestedNotes = listOf("Doodh", "Dahi & Paneer", "Bread & Eggs", "Fruits")
    ),
    UDHAR_SHOP(
        id = "UDHAR_SHOP",
        type = TransactionType.EXPENSE,
        displayName = "Udhar Dukan Payment",
        shortName = "Udhar Dukan",
        hinglishHint = "Dukan Udhar Chukta",
        icon = Icons.Rounded.Storefront,
        accentColor = Color(0xFFB45309),
        suggestedNotes = listOf("Kirana udhar payment", "Pashu aahar payment", "Dukan hisab clear")
    ),
    RENT_EMI(
        id = "RENT_EMI",
        type = TransactionType.EXPENSE,
        displayName = "Rent / Home Loan EMI",
        shortName = "Rent / EMI",
        hinglishHint = "Kiraya / EMI",
        icon = Icons.Rounded.Home,
        accentColor = Color(0xFFC94A2F),
        suggestedNotes = listOf("House Rent", "Home Loan EMI", "Society Maintenance")
    ),
    UTILITIES(
        id = "UTILITIES",
        type = TransactionType.EXPENSE,
        displayName = "Electricity / Water / Gas / Wi-Fi Bills",
        shortName = "Bills & Wi-Fi",
        hinglishHint = "Bijli, Gas, Wi-Fi",
        icon = Icons.Rounded.Bolt,
        accentColor = Color(0xFFE11D48),
        suggestedNotes = listOf("Bijli bill", "LPG Gas cylinder", "Wi-Fi recharge", "Paani bill")
    ),
    TRANSPORT(
        id = "TRANSPORT",
        type = TransactionType.EXPENSE,
        displayName = "Transport & Fuel",
        shortName = "Fuel & Travel",
        hinglishHint = "Petrol / Auto",
        icon = Icons.Rounded.DirectionsCar,
        accentColor = Color(0xFF7C3AED),
        suggestedNotes = listOf("Petrol", "Auto / Cab", "Metro card", "Car service")
    ),
    MEDICAL(
        id = "MEDICAL",
        type = TransactionType.EXPENSE,
        displayName = "Medical & Health",
        shortName = "Medical",
        hinglishHint = "Dawai & Doctor",
        icon = Icons.Rounded.MedicalServices,
        accentColor = Color(0xFFDC2626),
        suggestedNotes = listOf("Dawai / Pharmacy", "Doctor checkup", "Lab test", "Health insurance")
    ),
    SCHOOL_KIDS(
        id = "SCHOOL_KIDS",
        type = TransactionType.EXPENSE,
        displayName = "School & Kids",
        shortName = "School & Kids",
        hinglishHint = "Fees & Bachche",
        icon = Icons.Rounded.School,
        accentColor = Color(0xFF2563EB),
        suggestedNotes = listOf("School fees", "Tuition", "Books & Stationery", "Uniform")
    ),
    SHOPPING(
        id = "SHOPPING",
        type = TransactionType.EXPENSE,
        displayName = "Shopping & Clothing",
        shortName = "Shopping",
        hinglishHint = "Kapde & Ghar",
        icon = Icons.Rounded.Checkroom,
        accentColor = Color(0xFFDB2777),
        suggestedNotes = listOf("Kapde", "Footwear", "Festival shopping", "Home essentials")
    ),
    DINING(
        id = "DINING",
        type = TransactionType.EXPENSE,
        displayName = "Dining & Family Outings",
        shortName = "Dining & Fun",
        hinglishHint = "Bahar Khana",
        icon = Icons.Rounded.Restaurant,
        accentColor = Color(0xFFEA580C),
        suggestedNotes = listOf("Family dinner", "Sweets / Mithai", "Movie & snacks", "Weekend outing")
    ),
    INVESTMENTS(
        id = "INVESTMENTS",
        type = TransactionType.EXPENSE,
        displayName = "Savings & Investments (SIP / FD / RD)",
        shortName = "SIP / FD / RD",
        hinglishHint = "Nivesh & Bachat",
        icon = Icons.Rounded.Savings,
        accentColor = Color(0xFF0F6B5E),
        suggestedNotes = listOf("Mutual Fund SIP", "RD installment", "PPF deposit", "Gold / FD")
    ),
    OTHER_EXPENSE(
        id = "OTHER_EXPENSE",
        type = TransactionType.EXPENSE,
        displayName = "Other Expense",
        shortName = "Other",
        hinglishHint = "Anya Kharcha / Customer",
        icon = Icons.Rounded.AccountBalanceWallet,
        accentColor = Color(0xFF4F46E5),
        suggestedNotes = listOf("Customer payment", "Misc kharcha", "Labour / Delivery", "Advance")
    );

    companion object {
        val incomeCategories: List<HouseholdCategory> =
            entries.filter { it.type == TransactionType.INCOME }

        val expenseCategories: List<HouseholdCategory> =
            entries.filter { it.type == TransactionType.EXPENSE }

        fun fromId(id: String, fallbackType: TransactionType = TransactionType.EXPENSE): HouseholdCategory {
            return entries.firstOrNull { it.id.equals(id, ignoreCase = true) }
                ?: if (fallbackType == TransactionType.INCOME) OTHER_INCOME else OTHER_EXPENSE
        }
    }
}

enum class PeriodMode {
    MONTHLY,
    YEARLY
}

enum class DateFilterPreset {
    TODAY,
    YESTERDAY,
    LAST_7_DAYS,
    SINGLE_DATE,
    CUSTOM_RANGE
}

data class DateFilterRange(
    val startDateMillis: Long,
    val endDateMillis: Long,
    val preset: DateFilterPreset,
    val label: String
) {
    fun contains(dateMillis: Long): Boolean =
        dateMillis in startDateMillis..endDateMillis
}

enum class ThemePreference(val id: String, val label: String) {
    LIGHT("LIGHT", "Light"),
    DARK("DARK", "Dark"),
    SYSTEM("SYSTEM", "System");

    companion object {
        fun fromId(id: String?): ThemePreference =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: LIGHT
    }
}

enum class AppTab {
    HOME,
    UDHAR,
    INSIGHTS,
    BUDGETS,
    DATA
}

enum class HomeSubTab {
    HISAB,
    MILK_SALES,
    NEXT_DAY_PLAN
}

data class NextDayPlanItem(
    val id: Long = 0L,
    val title: String,
    val category: HouseholdCategory = HouseholdCategory.GROCERIES,
    val paymentMode: PaymentMode = PaymentMode.UPI,
    val planYear: Int,
    val planMonth: Int,
    val planDay: Int,
    val planDateMillis: Long,
    val estimatedAmountPaise: Long = 0L,
    val actualAmountPaise: Long = 0L,
    val isPurchased: Boolean = false,
    val needsPaymentUpdate: Boolean = false,
    val linkedTransactionId: Long? = null,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class FamilyTransaction(
    val id: Long = 0L,
    val type: TransactionType,
    val amountPaise: Long,
    val category: HouseholdCategory,
    val paymentMode: PaymentMode,
    val year: Int,
    val month: Int, // 1..12
    val day: Int,   // 1..31
    val dateMillis: Long,
    val note: String,
    val customerName: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

enum class UdharType(val id: String, val label: String, val hinglishLabel: String) {
    GAVE("GAVE", "You Gave", "Udhar Diya (Lena Hai)"),
    GOT("GOT", "You Got", "Udhar Liya / Vasooli");

    companion object {
        fun fromId(id: String): UdharType =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: GAVE
    }
}

enum class UdharFilter {
    ALL,
    TO_RECEIVE,
    TO_GIVE,
    SETTLED
}

data class UdharEntry(
    val id: Long = 0L,
    val customerName: String,
    val customerPhone: String = "",
    val type: UdharType,
    val amountPaise: Long,
    val year: Int,
    val month: Int,
    val day: Int,
    val dateMillis: Long,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class CustomerUdharSummary(
    val customerName: String,
    val customerPhone: String,
    val totalGavePaise: Long,
    val totalGotPaise: Long,
    val netBalancePaise: Long, // > 0 means Lena Hai (To Receive), < 0 means Dena Hai (To Give)
    val entryCount: Int,
    val lastDateMillis: Long,
    val entries: List<UdharEntry>
)

data class CategoryBudget(
    val category: HouseholdCategory,
    val monthlyLimitPaise: Long
)

data class CategorySpendingSummary(
    val category: HouseholdCategory,
    val totalPaise: Long,
    val transactionCount: Int,
    val sharePercent: Float
)

data class CategoryBudgetStatus(
    val category: HouseholdCategory,
    val spentPaise: Long,
    val limitPaise: Long?,
    val progressRatio: Float, // 0f..infinity
    val alertLevel: BudgetAlertLevel
)

enum class BudgetAlertLevel {
    NO_BUDGET,
    SAFE,
    WARNING_80,
    EXCEEDED_100
}

data class MonthlyComparisonPoint(
    val year: Int,
    val month: Int, // 1..12
    val label: String,
    val incomePaise: Long,
    val expensePaise: Long
)

enum class MilkPricingMode(val id: String, val label: String, val hinglishLabel: String) {
    FIXED("FIXED", "Fix Rate", "Fix Rate (₹/kg)"),
    FAT("FAT", "Fat Rate", "Fat Rate (फेट × ₹)");

    companion object {
        fun fromId(id: String?): MilkPricingMode =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: FIXED
    }
}

enum class MilkSaleStatus(val id: String, val label: String) {
    DELIVERED("DELIVERED", "Diya"),
    ABSENT("ABSENT", "Absent");

    companion object {
        fun fromId(id: String): MilkSaleStatus =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: DELIVERED
    }
}

enum class MilkDailyFilter {
    ALL,
    PENDING,
    DELIVERED,
    ABSENT
}

data class MilkCustomer(
    val id: Long = 0L,
    val customerName: String,
    val customerPhone: String = "",
    val itemName: String = "Buffalo Milk",
    val unitLabel: String = "kg",
    val defaultQuantity: Double = 1.0,
    val defaultRatePaise: Long = 7000L,
    val pricingMode: MilkPricingMode = MilkPricingMode.FIXED,
    val defaultFat: Double = 0.0,
    val ratePerFatPaise: Long = 0L,
    val autoAddDaily: Boolean = true,
    val autoStartDateMillis: Long = 0L,
    val isActive: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    fun effectiveDefaultRatePaise(): Long =
        if (pricingMode == MilkPricingMode.FAT && defaultFat > 0.0 && ratePerFatPaise > 0L) {
            com.example.util.IndianFormatUtils.computeFatRatePerUnitPaise(defaultFat, ratePerFatPaise)
        } else {
            defaultRatePaise
        }
}

data class MilkSaleEntry(
    val id: Long = 0L,
    val customerId: Long,
    val customerName: String,
    val itemName: String = "Buffalo Milk",
    val unitLabel: String = "kg",
    val year: Int,
    val month: Int,
    val day: Int,
    val dateMillis: Long,
    val status: MilkSaleStatus = MilkSaleStatus.DELIVERED,
    val quantity: Double = 0.0,
    val ratePaise: Long = 0L,
    val totalAmountPaise: Long = 0L,
    val pricingMode: MilkPricingMode = MilkPricingMode.FIXED,
    val fatValue: Double = 0.0,
    val ratePerFatPaise: Long = 0L,
    val isAutoAdded: Boolean = false,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class DailyMilkCustomerRow(
    val customer: MilkCustomer,
    val entryForDate: MilkSaleEntry?,
    val isSameAsDefault: Boolean,
    val monthTotalQty: Double,
    val monthTotalAmountPaise: Long,
    val monthPresentDays: Int,
    val monthAbsentDays: Int,
    val udharRemainingPaise: Long = 0L,
    val udharBilledPaise: Long = 0L,
    val udharPaidPaise: Long = 0L
)

data class CustomerMonthlyMilkSummary(
    val customer: MilkCustomer,
    val year: Int,
    val month: Int,
    val entries: List<MilkSaleEntry>,
    val presentDays: Int,
    val absentDays: Int,
    val totalQuantity: Double,
    val totalAmountPaise: Long
)

enum class MilkSubTab {
    SALES,
    PURCHASE
}

data class MilkPurchasePlan(
    val id: Long = 0L,
    val vendorName: String,
    val itemName: String = "Buffalo Milk",
    val unitLabel: String = "kg",
    val defaultQuantity: Double = 1.0,
    val defaultRatePaise: Long = 7000L,
    val pricingMode: MilkPricingMode = MilkPricingMode.FIXED,
    val defaultFat: Double = 0.0,
    val ratePerFatPaise: Long = 0L,
    val paymentMode: PaymentMode = PaymentMode.CASH,
    val autoAddToExpense: Boolean = true,
    val startYear: Int,
    val startMonth: Int,
    val startDay: Int,
    val startDateMillis: Long,
    val isActive: Boolean = true,
    val createdAtMillis: Long = System.currentTimeMillis()
) {
    fun effectiveDefaultRatePaise(): Long =
        if (pricingMode == MilkPricingMode.FAT && defaultFat > 0.0 && ratePerFatPaise > 0L) {
            com.example.util.IndianFormatUtils.computeFatRatePerUnitPaise(defaultFat, ratePerFatPaise)
        } else {
            defaultRatePaise
        }
}

data class MilkPurchaseEntry(
    val id: Long = 0L,
    val planId: Long,
    val vendorName: String,
    val itemName: String = "Buffalo Milk",
    val unitLabel: String = "kg",
    val year: Int,
    val month: Int,
    val day: Int,
    val dateMillis: Long,
    val status: MilkSaleStatus = MilkSaleStatus.DELIVERED,
    val quantity: Double = 0.0,
    val ratePaise: Long = 0L,
    val totalAmountPaise: Long = 0L,
    val pricingMode: MilkPricingMode = MilkPricingMode.FIXED,
    val fatValue: Double = 0.0,
    val ratePerFatPaise: Long = 0L,
    val paymentMode: PaymentMode = PaymentMode.CASH,
    val linkedTransactionId: Long? = null,
    val isAutoAdded: Boolean = false,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class DailyMilkPurchaseRow(
    val plan: MilkPurchasePlan,
    val entryForDate: MilkPurchaseEntry?,
    val isSameAsDefault: Boolean,
    val monthTotalQty: Double,
    val monthTotalAmountPaise: Long,
    val monthPresentDays: Int,
    val monthAbsentDays: Int,
    val udharRemainingPaise: Long = 0L,
    val udharBilledPaise: Long = 0L,
    val udharPaidPaise: Long = 0L
)

data class VendorMonthlyMilkPurchaseSummary(
    val plan: MilkPurchasePlan,
    val year: Int,
    val month: Int,
    val entries: List<MilkPurchaseEntry>,
    val presentDays: Int,
    val absentDays: Int,
    val totalQuantity: Double,
    val totalAmountPaise: Long
)

enum class MilkPaymentDirection(val id: String) {
    SALE_RECEIVED("SALE_RECEIVED"),
    PURCHASE_PAID("PURCHASE_PAID");

    companion object {
        fun fromId(id: String?): MilkPaymentDirection =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: SALE_RECEIVED
    }
}

data class MilkPayment(
    val id: Long = 0L,
    val direction: MilkPaymentDirection,
    val partyId: Long,
    val partyName: String,
    val amountPaise: Long,
    val paymentMode: PaymentMode = PaymentMode.CASH,
    val year: Int,
    val month: Int,
    val day: Int,
    val dateMillis: Long,
    val linkedTransactionId: Long? = null,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class MilkUdharPartySummary(
    val direction: MilkPaymentDirection,
    val partyId: Long,
    val partyName: String,
    val partyPhone: String = "",
    val itemName: String = "Buffalo Milk",
    val totalBilledPaise: Long,
    val totalSettledPaise: Long,
    val remainingPaise: Long,
    val entryCount: Int,
    val lastDateMillis: Long
)

enum class UdharSubTab {
    CUSTOMER,
    SHOP
}

enum class ShopUdharType(val id: String, val label: String, val hinglishLabel: String) {
    BOUGHT("BOUGHT", "Item Bought", "Saman Laya (Udhar)"),
    PAID("PAID", "Payment Given", "Payment Diya (Jama)");

    companion object {
        fun fromId(id: String): ShopUdharType =
            entries.firstOrNull { it.id.equals(id, ignoreCase = true) } ?: BOUGHT
    }
}

enum class ShopUdharFilter {
    ALL,
    PENDING,
    SETTLED
}

data class ShopUdharEntry(
    val id: Long = 0L,
    val shopName: String,
    val shopPhone: String = "",
    val type: ShopUdharType = ShopUdharType.BOUGHT,
    val itemName: String = "",
    val amountPaise: Long,
    val year: Int,
    val month: Int,
    val day: Int,
    val dateMillis: Long,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis()
)

data class ShopUdharSummary(
    val shopName: String,
    val shopPhone: String,
    val totalBoughtPaise: Long,
    val totalPaidPaise: Long,
    val remainingToPayPaise: Long, // > 0 means Dukan ko dena baki hai
    val entryCount: Int,
    val lastDateMillis: Long,
    val entries: List<ShopUdharEntry>
)
