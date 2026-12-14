package com.example.data.local

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface TransactionDao {
    @Query("SELECT * FROM transactions ORDER BY dateMillis DESC, id DESC")
    fun observeAllTransactions(): Flow<List<TransactionEntity>>

    @Query("SELECT * FROM transactions ORDER BY dateMillis DESC, id DESC")
    suspend fun getAllTransactionsSnapshot(): List<TransactionEntity>

    @Query("SELECT * FROM transactions WHERE id = :id LIMIT 1")
    suspend fun getTransactionById(id: Long): TransactionEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(entity: TransactionEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<TransactionEntity>)

    @Update
    suspend fun updateTransaction(entity: TransactionEntity)

    @Query("DELETE FROM transactions WHERE id = :id")
    suspend fun deleteTransactionById(id: Long)

    @Query("DELETE FROM transactions")
    suspend fun deleteAllTransactions()
}

@Dao
interface BudgetDao {
    @Query("SELECT * FROM category_budgets")
    fun observeAllBudgets(): Flow<List<CategoryBudgetEntity>>

    @Query("SELECT * FROM category_budgets")
    suspend fun getAllBudgetsSnapshot(): List<CategoryBudgetEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudget(entity: CategoryBudgetEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertAll(entities: List<CategoryBudgetEntity>)

    @Query("DELETE FROM category_budgets WHERE categoryId = :categoryId")
    suspend fun deleteBudget(categoryId: String)

    @Query("DELETE FROM category_budgets")
    suspend fun deleteAllBudgets()
}

@Dao
interface UdharDao {
    @Query("SELECT * FROM udhar_entries ORDER BY dateMillis DESC, id DESC")
    fun observeAllUdhar(): Flow<List<UdharEntryEntity>>

    @Query("SELECT * FROM udhar_entries ORDER BY dateMillis DESC, id DESC")
    suspend fun getAllUdharSnapshot(): List<UdharEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertUdhar(entity: UdharEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<UdharEntryEntity>)

    @Update
    suspend fun updateUdhar(entity: UdharEntryEntity)

    @Query("DELETE FROM udhar_entries WHERE id = :id")
    suspend fun deleteUdharById(id: Long)

    @Query("DELETE FROM udhar_entries")
    suspend fun deleteAllUdhar()
}

@Dao
interface NextDayPlanDao {
    @Query("SELECT * FROM next_day_plans ORDER BY isPurchased ASC, needsPaymentUpdate DESC, planDateMillis ASC, id DESC")
    fun observeAllPlans(): Flow<List<NextDayPlanEntity>>

    @Query("SELECT * FROM next_day_plans ORDER BY planDateMillis DESC, id DESC")
    suspend fun getAllPlansSnapshot(): List<NextDayPlanEntity>

    @Query("SELECT * FROM next_day_plans WHERE id = :id LIMIT 1")
    suspend fun getPlanById(id: Long): NextDayPlanEntity?

    @Query("SELECT * FROM next_day_plans WHERE linkedTransactionId = :txId LIMIT 1")
    suspend fun getPlanByLinkedTransactionId(txId: Long): NextDayPlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(entity: NextDayPlanEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<NextDayPlanEntity>)

    @Update
    suspend fun updatePlan(entity: NextDayPlanEntity)

    @Query("DELETE FROM next_day_plans WHERE id = :id")
    suspend fun deletePlanById(id: Long)

    @Query("DELETE FROM next_day_plans")
    suspend fun deleteAllPlans()
}

@Dao
interface MilkSalesDao {
    @Query("SELECT * FROM milk_customers ORDER BY isActive DESC, customerName COLLATE NOCASE ASC, id ASC")
    fun observeAllCustomers(): Flow<List<MilkCustomerEntity>>

    @Query("SELECT * FROM milk_customers ORDER BY id ASC")
    suspend fun getAllCustomersSnapshot(): List<MilkCustomerEntity>

    @Query("SELECT * FROM milk_customers WHERE id = :id LIMIT 1")
    suspend fun getCustomerById(id: Long): MilkCustomerEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(entity: MilkCustomerEntity): Long

    @Update
    suspend fun updateCustomer(entity: MilkCustomerEntity)

    @Query("DELETE FROM milk_customers WHERE id = :id")
    suspend fun deleteCustomerById(id: Long)

    @Query("DELETE FROM milk_customers")
    suspend fun deleteAllCustomers()

    @Query("SELECT * FROM milk_sale_entries ORDER BY dateMillis DESC, id DESC")
    fun observeAllSaleEntries(): Flow<List<MilkSaleEntryEntity>>

    @Query("SELECT * FROM milk_sale_entries ORDER BY dateMillis DESC, id DESC")
    suspend fun getAllSaleEntriesSnapshot(): List<MilkSaleEntryEntity>

    @Query("SELECT * FROM milk_sale_entries WHERE customerId = :customerId AND year = :year AND month = :month AND day = :day LIMIT 1")
    suspend fun getSaleEntryForCustomerAndDate(
        customerId: Long,
        year: Int,
        month: Int,
        day: Int
    ): MilkSaleEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSaleEntry(entity: MilkSaleEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAllSaleEntries(entities: List<MilkSaleEntryEntity>)

    @Update
    suspend fun updateSaleEntry(entity: MilkSaleEntryEntity)

    @Query("DELETE FROM milk_sale_entries WHERE id = :id")
    suspend fun deleteSaleEntryById(id: Long)

    @Query("DELETE FROM milk_sale_entries WHERE customerId = :customerId")
    suspend fun deleteSaleEntriesByCustomerId(customerId: Long)

    @Query("DELETE FROM milk_sale_entries")
    suspend fun deleteAllSaleEntries()
}

@Dao
interface ShopUdharDao {
    @Query("SELECT * FROM shop_udhar_entries ORDER BY dateMillis DESC, id DESC")
    fun observeAllShopUdhar(): Flow<List<ShopUdharEntryEntity>>

    @Query("SELECT * FROM shop_udhar_entries ORDER BY dateMillis DESC, id DESC")
    suspend fun getAllShopUdharSnapshot(): List<ShopUdharEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertShopUdhar(entity: ShopUdharEntryEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<ShopUdharEntryEntity>)

    @Update
    suspend fun updateShopUdhar(entity: ShopUdharEntryEntity)

    @Query("DELETE FROM shop_udhar_entries WHERE id = :id")
    suspend fun deleteShopUdharById(id: Long)

    @Query("DELETE FROM shop_udhar_entries")
    suspend fun deleteAllShopUdhar()
}

@Dao
interface MilkPurchaseDao {
    @Query("SELECT * FROM milk_purchase_plans ORDER BY isActive DESC, vendorName COLLATE NOCASE ASC, id ASC")
    fun observeAllPlans(): Flow<List<MilkPurchasePlanEntity>>

    @Query("SELECT * FROM milk_purchase_plans ORDER BY id ASC")
    suspend fun getAllPlansSnapshot(): List<MilkPurchasePlanEntity>

    @Query("SELECT * FROM milk_purchase_plans WHERE id = :id LIMIT 1")
    suspend fun getPlanById(id: Long): MilkPurchasePlanEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPlan(entity: MilkPurchasePlanEntity): Long

    @Update
    suspend fun updatePlan(entity: MilkPurchasePlanEntity)

    @Query("DELETE FROM milk_purchase_plans WHERE id = :id")
    suspend fun deletePlanById(id: Long)

    @Query("DELETE FROM milk_purchase_plans")
    suspend fun deleteAllPlans()

    @Query("SELECT * FROM milk_purchase_entries ORDER BY dateMillis DESC, id DESC")
    fun observeAllEntries(): Flow<List<MilkPurchaseEntryEntity>>

    @Query("SELECT * FROM milk_purchase_entries ORDER BY dateMillis DESC, id DESC")
    suspend fun getAllEntriesSnapshot(): List<MilkPurchaseEntryEntity>

    @Query("SELECT * FROM milk_purchase_entries WHERE planId = :planId AND year = :year AND month = :month AND day = :day LIMIT 1")
    suspend fun getEntryForPlanAndDate(
        planId: Long,
        year: Int,
        month: Int,
        day: Int
    ): MilkPurchaseEntryEntity?

    @Query("SELECT * FROM milk_purchase_entries WHERE linkedTransactionId = :txId LIMIT 1")
    suspend fun getEntryByLinkedTransactionId(txId: Long): MilkPurchaseEntryEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertEntry(entity: MilkPurchaseEntryEntity): Long

    @Update
    suspend fun updateEntry(entity: MilkPurchaseEntryEntity)

    @Query("UPDATE milk_purchase_entries SET linkedTransactionId = NULL WHERE linkedTransactionId = :txId")
    suspend fun clearLinkedTransaction(txId: Long)

    @Query("DELETE FROM milk_purchase_entries WHERE planId = :planId")
    suspend fun deleteEntriesByPlanId(planId: Long)

    @Query("DELETE FROM milk_purchase_entries WHERE id = :id")
    suspend fun deleteEntryById(id: Long)

    @Query("DELETE FROM milk_purchase_entries")
    suspend fun deleteAllEntries()
}

@Dao
interface MilkPaymentDao {
    @Query("SELECT * FROM milk_payments ORDER BY dateMillis DESC, id DESC")
    fun observeAllPayments(): Flow<List<MilkPaymentEntity>>

    @Query("SELECT * FROM milk_payments ORDER BY dateMillis DESC, id DESC")
    suspend fun getAllPaymentsSnapshot(): List<MilkPaymentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(entity: MilkPaymentEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAll(entities: List<MilkPaymentEntity>)

    @Query("UPDATE milk_payments SET linkedTransactionId = NULL WHERE linkedTransactionId = :txId")
    suspend fun clearLinkedTransaction(txId: Long)

    @Query("DELETE FROM milk_payments WHERE id = :id")
    suspend fun deletePaymentById(id: Long)

    @Query("DELETE FROM milk_payments WHERE direction = :direction AND partyId = :partyId")
    suspend fun deletePaymentsByParty(direction: String, partyId: Long)

    @Query("DELETE FROM milk_payments")
    suspend fun deleteAllPayments()
}

