package com.example.data.local

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface AppDao {
    // Customers
    @Query("SELECT * FROM customers ORDER BY name COLLATE NOCASE ASC")
    fun observeCustomers(): Flow<List<CustomerEntity>>

    @Query("SELECT * FROM customers")
    suspend fun getAllCustomers(): List<CustomerEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertCustomer(customer: CustomerEntity): Long

    @Update
    suspend fun updateCustomer(customer: CustomerEntity)

    @Delete
    suspend fun deleteCustomer(customer: CustomerEntity)

    // Inventory
    @Query("SELECT * FROM inventory_items ORDER BY updatedAt DESC")
    fun observeInventory(): Flow<List<InventoryItemEntity>>

    @Query("SELECT * FROM inventory_items")
    suspend fun getAllInventory(): List<InventoryItemEntity>

    @Query("SELECT * FROM inventory_items WHERE id = :id LIMIT 1")
    suspend fun getInventoryById(id: Long): InventoryItemEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInventoryItem(item: InventoryItemEntity): Long

    @Update
    suspend fun updateInventoryItem(item: InventoryItemEntity)

    @Delete
    suspend fun deleteInventoryItem(item: InventoryItemEntity)

    @Query("SELECT * FROM stock_movements ORDER BY createdAt DESC LIMIT 200")
    fun observeStockMovements(): Flow<List<StockMovementEntity>>

    @Query("SELECT * FROM stock_movements")
    suspend fun getAllStockMovements(): List<StockMovementEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStockMovement(movement: StockMovementEntity): Long

    // Invoices & Lines
    @Query("SELECT * FROM invoices ORDER BY createdAt DESC")
    fun observeInvoices(): Flow<List<InvoiceEntity>>

    @Query("SELECT * FROM invoices")
    suspend fun getAllInvoices(): List<InvoiceEntity>

    @Query("SELECT * FROM invoice_lines ORDER BY id ASC")
    fun observeAllInvoiceLines(): Flow<List<InvoiceLineEntity>>

    @Query("SELECT * FROM invoice_lines")
    suspend fun getAllInvoiceLines(): List<InvoiceLineEntity>

    @Query("SELECT * FROM invoice_lines WHERE invoiceId = :invoiceId")
    suspend fun getLinesForInvoice(invoiceId: Long): List<InvoiceLineEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoice(invoice: InvoiceEntity): Long

    @Update
    suspend fun updateInvoice(invoice: InvoiceEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertInvoiceLines(lines: List<InvoiceLineEntity>)

    // Payments
    @Query("SELECT * FROM payments ORDER BY createdAt DESC")
    fun observePayments(): Flow<List<PaymentEntity>>

    @Query("SELECT * FROM payments")
    suspend fun getAllPayments(): List<PaymentEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertPayment(payment: PaymentEntity): Long

    @Delete
    suspend fun deletePayment(payment: PaymentEntity)

    // Old Gold Exchanges
    @Query("SELECT * FROM old_gold_exchanges ORDER BY createdAt DESC")
    fun observeOldGoldExchanges(): Flow<List<OldGoldExchangeEntity>>

    @Query("SELECT * FROM old_gold_exchanges")
    suspend fun getAllOldGoldExchanges(): List<OldGoldExchangeEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOldGoldExchange(exchange: OldGoldExchangeEntity): Long

    @Update
    suspend fun updateOldGoldExchange(exchange: OldGoldExchangeEntity)

    @Delete
    suspend fun deleteOldGoldExchange(exchange: OldGoldExchangeEntity)

    // Khata Entries
    @Query("SELECT * FROM khata_entries ORDER BY createdAt DESC")
    fun observeKhataEntries(): Flow<List<KhataEntryEntity>>

    @Query("SELECT * FROM khata_entries")
    suspend fun getAllKhataEntries(): List<KhataEntryEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKhataEntry(entry: KhataEntryEntity): Long

    @Delete
    suspend fun deleteKhataEntry(entry: KhataEntryEntity)

    // Expenses
    @Query("SELECT * FROM expenses ORDER BY createdAt DESC")
    fun observeExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expenses")
    suspend fun getAllExpenses(): List<ExpenseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Delete
    suspend fun deleteExpense(expense: ExpenseEntity)

    // Suppliers
    @Query("SELECT * FROM suppliers ORDER BY name COLLATE NOCASE ASC")
    fun observeSuppliers(): Flow<List<SupplierEntity>>

    @Query("SELECT * FROM suppliers")
    suspend fun getAllSuppliers(): List<SupplierEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSupplier(supplier: SupplierEntity): Long

    @Delete
    suspend fun deleteSupplier(supplier: SupplierEntity)

    // Karigars
    @Query("SELECT * FROM karigars ORDER BY name COLLATE NOCASE ASC")
    fun observeKarigars(): Flow<List<KarigarEntity>>

    @Query("SELECT * FROM karigars")
    suspend fun getAllKarigars(): List<KarigarEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertKarigar(karigar: KarigarEntity): Long

    @Delete
    suspend fun deleteKarigar(karigar: KarigarEntity)

    // Staff Accounts
    @Query("SELECT * FROM staff_accounts ORDER BY id ASC")
    fun observeStaffAccounts(): Flow<List<StaffAccountEntity>>

    @Query("SELECT * FROM staff_accounts")
    suspend fun getAllStaffAccounts(): List<StaffAccountEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertStaffAccount(staff: StaffAccountEntity): Long

    @Update
    suspend fun updateStaffAccount(staff: StaffAccountEntity)

    @Delete
    suspend fun deleteStaffAccount(staff: StaffAccountEntity)

    // Daily Rates
    @Query("SELECT * FROM daily_rates WHERE id = 1 LIMIT 1")
    fun observeDailyRates(): Flow<DailyRateEntity?>

    @Query("SELECT * FROM daily_rates WHERE id = 1 LIMIT 1")
    suspend fun getDailyRates(): DailyRateEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertDailyRates(rates: DailyRateEntity)

    // Clear helpers for full atomic backup restore
    @Query("DELETE FROM customers") suspend fun clearCustomers()
    @Query("DELETE FROM inventory_items") suspend fun clearInventory()
    @Query("DELETE FROM stock_movements") suspend fun clearStockMovements()
    @Query("DELETE FROM invoices") suspend fun clearInvoices()
    @Query("DELETE FROM invoice_lines") suspend fun clearInvoiceLines()
    @Query("DELETE FROM payments") suspend fun clearPayments()
    @Query("DELETE FROM old_gold_exchanges") suspend fun clearOldGoldExchanges()
    @Query("DELETE FROM khata_entries") suspend fun clearKhataEntries()
    @Query("DELETE FROM expenses") suspend fun clearExpenses()
    @Query("DELETE FROM suppliers") suspend fun clearSuppliers()
    @Query("DELETE FROM karigars") suspend fun clearKarigars()
    @Query("DELETE FROM staff_accounts") suspend fun clearStaffAccounts()
    @Query("DELETE FROM daily_rates") suspend fun clearDailyRates()

    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAllCustomers(items: List<CustomerEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAllInventory(items: List<InventoryItemEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAllStockMovements(items: List<StockMovementEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAllInvoices(items: List<InvoiceEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAllInvoiceLines(items: List<InvoiceLineEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAllPayments(items: List<PaymentEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAllOldGoldExchanges(items: List<OldGoldExchangeEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAllKhataEntries(items: List<KhataEntryEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAllExpenses(items: List<ExpenseEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAllSuppliers(items: List<SupplierEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAllKarigars(items: List<KarigarEntity>)
    @Insert(onConflict = OnConflictStrategy.REPLACE) suspend fun insertAllStaffAccounts(items: List<StaffAccountEntity>)

    @Transaction
    suspend fun createInvoiceAtomically(
        invoice: InvoiceEntity,
        lines: List<InvoiceLineEntity>,
        oldGoldExchange: OldGoldExchangeEntity? = null
    ): Long {
        val exchangeId = oldGoldExchange?.let { insertOldGoldExchange(it) }
        val finalInvoice = if (exchangeId != null) invoice.copy(oldGoldExchangeId = exchangeId) else invoice
        val invoiceId = insertInvoice(finalInvoice)
        if (exchangeId != null && oldGoldExchange != null) {
            updateOldGoldExchange(oldGoldExchange.copy(id = exchangeId, invoiceId = invoiceId))
        }
        val linesWithId = lines.map { it.copy(invoiceId = invoiceId) }
        insertInvoiceLines(linesWithId)

        // Update inventory stock atomically for linked items
        for (line in linesWithId) {
            val invId = line.inventoryItemId ?: continue
            val existing = getInventoryById(invId) ?: continue
            val newQty = (existing.quantity - line.quantity).coerceAtLeast(0)
            val newWeight = (existing.weightGrams - line.weightGrams).coerceAtLeast(0.0)
            updateInventoryItem(existing.copy(quantity = newQty, weightGrams = newWeight, updatedAt = System.currentTimeMillis()))
            insertStockMovement(
                StockMovementEntity(
                    itemId = existing.id,
                    itemName = existing.name,
                    movementType = "OUT",
                    quantityDelta = line.quantity,
                    weightDelta = line.weightGrams,
                    reason = "Sold via ${finalInvoice.invoiceNumber}"
                )
            )
        }

        // Record initial payment receipt if paid > 0
        if (finalInvoice.amountPaid > 0.0) {
            insertPayment(
                PaymentEntity(
                    customerId = finalInvoice.customerId,
                    customerName = finalInvoice.customerName,
                    invoiceId = invoiceId,
                    invoiceNumber = finalInvoice.invoiceNumber,
                    amount = finalInvoice.amountPaid,
                    mode = finalInvoice.paymentMode,
                    type = "RECEIVED",
                    referenceNote = "Payment against ${finalInvoice.invoiceNumber}"
                )
            )
        }

        // Add Udhar entry if there's an unpaid balance
        if (finalInvoice.balanceDue > 0.0) {
            insertKhataEntry(
                KhataEntryEntity(
                    partyType = PartyType.CUSTOMER,
                    partyId = finalInvoice.customerId,
                    partyName = finalInvoice.customerName,
                    entryType = "UDHAR",
                    amount = finalInvoice.balanceDue,
                    description = "Balance due on ${finalInvoice.invoiceNumber}"
                )
            )
        }
        return invoiceId
    }

    @Transaction
    suspend fun recordPaymentAtomically(payment: PaymentEntity, invoice: InvoiceEntity?): Long {
        val payId = insertPayment(payment)
        if (invoice != null && payment.type == "RECEIVED") {
            val newPaid = (invoice.amountPaid + payment.amount).coerceAtLeast(0.0)
            val newBalance = (invoice.grandTotal - newPaid).coerceAtLeast(0.0)
            updateInvoice(invoice.copy(amountPaid = newPaid, balanceDue = newBalance))
        }
        if (payment.type == "RECEIVED") {
            insertKhataEntry(
                KhataEntryEntity(
                    partyType = PartyType.CUSTOMER,
                    partyId = payment.customerId,
                    partyName = payment.customerName,
                    entryType = "JAMA",
                    amount = payment.amount,
                    description = if (payment.invoiceNumber.isNotBlank()) "Payment (${payment.mode}) for ${payment.invoiceNumber}" else "Payment (${payment.mode}) ${payment.referenceNote}"
                )
            )
        }
        return payId
    }

    @Transaction
    suspend fun adjustStockAtomically(
        item: InventoryItemEntity,
        movementType: String,
        qtyDelta: Int,
        weightDelta: Double,
        reason: String
    ) {
        val newQty = if (movementType == "IN") item.quantity + qtyDelta else (item.quantity - qtyDelta).coerceAtLeast(0)
        val newWeight = if (movementType == "IN") item.weightGrams + weightDelta else (item.weightGrams - weightDelta).coerceAtLeast(0.0)
        updateInventoryItem(item.copy(quantity = newQty, weightGrams = newWeight, updatedAt = System.currentTimeMillis()))
        insertStockMovement(
            StockMovementEntity(
                itemId = item.id,
                itemName = item.name,
                movementType = movementType,
                quantityDelta = qtyDelta,
                weightDelta = weightDelta,
                reason = reason.ifBlank { if (movementType == "IN") "Stock added" else "Stock removed" }
            )
        )
    }

    @Query("DELETE FROM invoices WHERE id = :id")
    suspend fun deleteInvoiceById(id: Long)

    @Query("DELETE FROM invoice_lines WHERE invoiceId = :invoiceId")
    suspend fun deleteLinesForInvoice(invoiceId: Long)
}
