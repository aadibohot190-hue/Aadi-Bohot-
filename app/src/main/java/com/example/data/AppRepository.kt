package com.example.data

import com.example.data.local.*
import com.example.domain.BackupManager
import kotlinx.coroutines.flow.Flow

class AppRepository(
    val dao: AppDao,
    val settingsStore: SettingsStore,
    val backupManager: BackupManager
) {
    val customers: Flow<List<CustomerEntity>> = dao.observeCustomers()
    val inventory: Flow<List<InventoryItemEntity>> = dao.observeInventory()
    val stockMovements: Flow<List<StockMovementEntity>> = dao.observeStockMovements()
    val invoices: Flow<List<InvoiceEntity>> = dao.observeInvoices()
    val invoiceLines: Flow<List<InvoiceLineEntity>> = dao.observeAllInvoiceLines()
    val payments: Flow<List<PaymentEntity>> = dao.observePayments()
    val oldGoldExchanges: Flow<List<OldGoldExchangeEntity>> = dao.observeOldGoldExchanges()
    val khataEntries: Flow<List<KhataEntryEntity>> = dao.observeKhataEntries()
    val expenses: Flow<List<ExpenseEntity>> = dao.observeExpenses()
    val suppliers: Flow<List<SupplierEntity>> = dao.observeSuppliers()
    val karigars: Flow<List<KarigarEntity>> = dao.observeKarigars()
    val staffAccounts: Flow<List<StaffAccountEntity>> = dao.observeStaffAccounts()
    val dailyRates: Flow<DailyRateEntity?> = dao.observeDailyRates()
    val settings: Flow<ShopSettings> = settingsStore.settingsFlow
}
