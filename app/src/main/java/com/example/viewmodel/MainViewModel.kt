package com.example.viewmodel

import android.app.Application
import android.content.Context
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppRepository
import com.example.data.local.*
import com.example.domain.BackupManager
import com.example.domain.BillingCalculator
import com.example.domain.DraftInvoiceLine
import com.example.domain.SecurityHelper
import kotlinx.coroutines.flow.*
import kotlinx.coroutines.launch
import java.util.Calendar

data class DashboardMetrics(
    val totalSales: Double = 0.0,
    val totalPaymentsReceived: Double = 0.0,
    val totalOutstanding: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val todaysSales: Double = 0.0,
    val monthlySales: Double = 0.0,
    val netProfit: Double = 0.0,
    val lowStockCount: Int = 0,
    val stockValuation: Double = 0.0,
    val totalJama: Double = 0.0,
    val totalUdhar: Double = 0.0
)

sealed interface AuthState {
    data object Loading : AuthState
    data object NeedsAdminSetup : AuthState
    data object Locked : AuthState
    data class Unlocked(val staff: StaffAccountEntity) : AuthState
}

class MainViewModel(application: Application) : AndroidViewModel(application) {
    private val db = AppDatabase.getInstance(application)
    private val settingsStore = SettingsStore(application)
    private val backupManager = BackupManager(application, db)
    val repo = AppRepository(db.appDao(), settingsStore, backupManager)

    val customers: StateFlow<List<CustomerEntity>> = repo.customers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val inventory: StateFlow<List<InventoryItemEntity>> = repo.inventory
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val stockMovements: StateFlow<List<StockMovementEntity>> = repo.stockMovements
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val invoices: StateFlow<List<InvoiceEntity>> = repo.invoices
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val invoiceLines: StateFlow<List<InvoiceLineEntity>> = repo.invoiceLines
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val payments: StateFlow<List<PaymentEntity>> = repo.payments
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val oldGoldExchanges: StateFlow<List<OldGoldExchangeEntity>> = repo.oldGoldExchanges
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val khataEntries: StateFlow<List<KhataEntryEntity>> = repo.khataEntries
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val expenses: StateFlow<List<ExpenseEntity>> = repo.expenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val suppliers: StateFlow<List<SupplierEntity>> = repo.suppliers
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val karigars: StateFlow<List<KarigarEntity>> = repo.karigars
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val staffAccounts: StateFlow<List<StaffAccountEntity>> = repo.staffAccounts
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())
    val dailyRates: StateFlow<DailyRateEntity> = repo.dailyRates
        .map { it ?: DailyRateEntity() }
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DailyRateEntity())
    val settings: StateFlow<ShopSettings> = repo.settings
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), ShopSettings())

    private val _authState = MutableStateFlow<AuthState>(AuthState.Loading)
    val authState: StateFlow<AuthState> = _authState.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 4)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    private val _activeOldGoldDraftValue = MutableStateFlow<Double?>(null)
    val activeOldGoldDraftValue: StateFlow<Double?> = _activeOldGoldDraftValue.asStateFlow()

    val metrics: StateFlow<DashboardMetrics> = combine(
        invoices,
        payments,
        expenses,
        inventory,
        khataEntries
    ) { invList, payList, expList, stockList, khataList ->
        val startOfToday = Calendar.getInstance().apply {
            set(Calendar.HOUR_OF_DAY, 0); set(Calendar.MINUTE, 0)
            set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis
        val startOfMonth = Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0); set(Calendar.MILLISECOND, 0)
        }.timeInMillis

        val totalSales = invList.sumOf { it.grandTotal }
        val totalReceived = payList.filter { it.type == "RECEIVED" }.sumOf { it.amount }
        val totalOutstanding = invList.sumOf { it.balanceDue }
        val totalExpenses = expList.sumOf { it.amount }
        val todaysSales = invList.filter { it.createdAt >= startOfToday }.sumOf { it.grandTotal }
        val monthlySales = invList.filter { it.createdAt >= startOfMonth }.sumOf { it.grandTotal }
        val totalCostOfSales = invList.sumOf { inv -> (inv.taxableAmount - inv.makingChargesTotal) * 0.90 }.coerceAtLeast(0.0)
        // Conservative real profit calculation: making charges + estimated margin minus expenses
        val makingEarned = invList.sumOf { it.makingChargesTotal }
        val netProfit = BillingCalculator.round2((makingEarned + (totalSales * 0.04).coerceAtMost(totalCostOfSales * 0.05)) - totalExpenses)
        val lowStock = stockList.count { it.quantity <= it.lowStockThreshold }
        val stockVal = stockList.sumOf { item ->
            val unitVal = if (item.sellingPrice > 0) item.sellingPrice else item.purchasePrice
            unitVal * item.quantity.coerceAtLeast(0)
        }
        val jama = khataList.filter { it.entryType == "JAMA" }.sumOf { it.amount }
        val udhar = khataList.filter { it.entryType == "UDHAR" }.sumOf { it.amount }

        DashboardMetrics(
            totalSales = BillingCalculator.round2(totalSales),
            totalPaymentsReceived = BillingCalculator.round2(totalReceived),
            totalOutstanding = BillingCalculator.round2(totalOutstanding),
            totalExpenses = BillingCalculator.round2(totalExpenses),
            todaysSales = BillingCalculator.round2(todaysSales),
            monthlySales = BillingCalculator.round2(monthlySales),
            netProfit = netProfit,
            lowStockCount = lowStock,
            stockValuation = BillingCalculator.round2(stockVal),
            totalJama = BillingCalculator.round2(jama),
            totalUdhar = BillingCalculator.round2(udhar)
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardMetrics())

    init {
        viewModelScope.launch {
            val existingStaff = repo.dao.getAllStaffAccounts()
            val curSettings = repo.settingsStore.settingsFlow.first()
            _authState.value = when {
                existingStaff.isEmpty() -> AuthState.NeedsAdminSetup
                !curSettings.pinLockEnabled -> AuthState.Unlocked(existingStaff.first())
                else -> AuthState.Locked
            }
        }
    }

    fun hasPermission(permission: Int): Boolean {
        val state = _authState.value
        return state is AuthState.Unlocked && SecurityHelper.hasPermission(state.staff.permissionsMask, permission)
    }

    fun currentStaff(): StaffAccountEntity? = (_authState.value as? AuthState.Unlocked)?.staff

    fun setupAdminAccount(name: String, pin: String) {
        if (name.isBlank() || pin.length < 4) {
            emitToast("Enter admin name and a 4–6 digit PIN")
            return
        }
        viewModelScope.launch {
            val salt = SecurityHelper.generateSalt()
            val hash = SecurityHelper.hashPin(pin, salt)
            val admin = StaffAccountEntity(
                name = name.trim(),
                role = StaffRole.ADMIN,
                pinHash = hash,
                pinSalt = salt,
                permissionsMask = StaffPermission.ALL,
                isActive = true
            )
            val id = repo.dao.insertStaffAccount(admin)
            _authState.value = AuthState.Unlocked(admin.copy(id = id))
            emitToast("Admin account created securely")
        }
    }

    fun loginWithPin(pin: String): Boolean {
        val activeStaff = staffAccounts.value.filter { it.isActive }
        val matched = activeStaff.firstOrNull { staff ->
            SecurityHelper.verifyPin(pin, staff.pinSalt, staff.pinHash)
        }
        return if (matched != null) {
            _authState.value = AuthState.Unlocked(matched)
            true
        } else {
            false
        }
    }

    fun lockApp() {
        if (staffAccounts.value.isNotEmpty()) {
            _authState.value = AuthState.Locked
        }
    }

    fun addOrUpdateStaff(existingId: Long, name: String, role: String, pin: String, permissionsMask: Int, isActive: Boolean) {
        viewModelScope.launch {
            val existing = staffAccounts.value.firstOrNull { it.id == existingId }
            val (salt, hash) = if (pin.length >= 4) {
                val s = SecurityHelper.generateSalt()
                s to SecurityHelper.hashPin(pin, s)
            } else if (existing != null) {
                existing.pinSalt to existing.pinHash
            } else {
                emitToast("PIN must be at least 4 digits")
                return@launch
            }
            val entity = StaffAccountEntity(
                id = existingId,
                name = name.trim(),
                role = role,
                pinHash = hash,
                pinSalt = salt,
                permissionsMask = permissionsMask,
                isActive = isActive
            )
            repo.dao.insertStaffAccount(entity)
            emitToast("Staff account saved")
        }
    }

    fun deleteStaff(staff: StaffAccountEntity) {
        viewModelScope.launch {
            if (staff.role == StaffRole.ADMIN && staffAccounts.value.count { it.role == StaffRole.ADMIN } <= 1) {
                emitToast("Cannot delete the last Admin account")
                return@launch
            }
            repo.dao.deleteStaffAccount(staff)
            emitToast("Staff removed")
        }
    }

    fun toggleLanguage() {
        viewModelScope.launch {
            val next = if (settings.value.language == "hi") "en" else "hi"
            repo.settingsStore.setLanguage(next)
        }
    }

    fun updateShopProfile(name: String, address: String, phone: String, gstin: String, prefix: String, gst: Double, terms: String) {
        viewModelScope.launch {
            repo.settingsStore.updateShopProfile(name, address, phone, gstin, prefix, gst, terms)
            emitToast("Shop settings saved")
        }
    }

    fun setPinLockEnabled(enabled: Boolean) {
        viewModelScope.launch { repo.settingsStore.setPinLockEnabled(enabled) }
    }

    fun setAutoBackupEnabled(enabled: Boolean) {
        viewModelScope.launch { repo.settingsStore.setAutoBackupEnabled(enabled) }
    }

    fun updateRates(g24: Double, g22: Double, g18: Double, silver: Double, diamond: Double) {
        viewModelScope.launch {
            repo.dao.upsertDailyRates(
                DailyRateEntity(
                    id = 1,
                    gold24kPerGram = g24,
                    gold22kPerGram = g22,
                    gold18kPerGram = g18,
                    silver999PerGram = silver,
                    diamondPerCarat = diamond,
                    updatedAt = System.currentTimeMillis()
                )
            )
            emitToast("Live rates updated")
        }
    }

    // Customers
    fun saveCustomer(customer: CustomerEntity) {
        viewModelScope.launch {
            repo.dao.insertCustomer(customer)
            emitToast("Customer saved")
            maybeAutoBackup()
        }
    }

    fun deleteCustomer(customer: CustomerEntity) {
        viewModelScope.launch {
            repo.dao.deleteCustomer(customer)
            emitToast("Customer deleted")
        }
    }

    // Inventory
    fun saveInventoryItem(item: InventoryItemEntity) {
        viewModelScope.launch {
            val finalCode = item.barcode.ifBlank { "GJ-${System.currentTimeMillis().toString().takeLast(6)}" }
            repo.dao.insertInventoryItem(item.copy(barcode = finalCode, updatedAt = System.currentTimeMillis()))
            emitToast("Inventory item saved")
            maybeAutoBackup()
        }
    }

    fun deleteInventoryItem(item: InventoryItemEntity) {
        viewModelScope.launch {
            repo.dao.deleteInventoryItem(item)
            emitToast("Item removed")
        }
    }

    fun adjustStock(item: InventoryItemEntity, movementType: String, qty: Int, weight: Double, reason: String) {
        if (qty <= 0 && weight <= 0.0) return
        viewModelScope.launch {
            repo.dao.adjustStockAtomically(item, movementType, qty, weight, reason)
            emitToast("Stock updated ($movementType)")
            maybeAutoBackup()
        }
    }

    // Billing / Invoices
    fun setOldGoldDraftForBilling(value: Double?) {
        _activeOldGoldDraftValue.value = value
    }

    fun createInvoice(
        customer: CustomerEntity,
        lines: List<DraftInvoiceLine>,
        discount: Double,
        oldGoldDeduction: Double,
        oldGoldRecord: OldGoldExchangeEntity?,
        gstPercent: Double,
        amountPaid: Double,
        paymentMode: String,
        notes: String,
        onCreated: (InvoiceEntity, List<InvoiceLineEntity>) -> Unit
    ) {
        if (lines.isEmpty()) {
            emitToast("Add at least one jewellery item")
            return
        }
        viewModelScope.launch {
            val seq = repo.settingsStore.incrementInvoiceSeq()
            val prefix = settings.value.invoicePrefix.ifBlank { "GJ" }
            val invNo = "$prefix-${String.format(java.util.Locale.US, "%04d", seq)}"
            val totals = BillingCalculator.calculateInvoiceTotals(lines, discount, oldGoldDeduction, gstPercent, amountPaid)
            val invoice = InvoiceEntity(
                invoiceNumber = invNo,
                customerId = customer.id,
                customerName = customer.name,
                customerPhone = customer.phone,
                subtotal = BillingCalculator.round2(totals.metalSubtotal + totals.stoneTotal),
                makingChargesTotal = totals.makingTotal,
                oldGoldDeduction = totals.oldGoldDeduction,
                discountAmount = totals.discountAmount,
                taxableAmount = totals.taxableAmount,
                gstPercent = totals.gstPercent,
                gstAmount = totals.gstTotal,
                grandTotal = totals.grandTotal,
                amountPaid = totals.amountPaid,
                balanceDue = totals.balanceDue,
                paymentMode = paymentMode,
                notes = notes
            )
            val lineEntities = lines.map { d ->
                InvoiceLineEntity(
                    invoiceId = 0L,
                    inventoryItemId = d.inventoryItemId,
                    itemName = d.itemName,
                    metalType = d.metalType,
                    purity = d.purity,
                    weightGrams = d.weightGrams,
                    quantity = d.quantity,
                    ratePerGram = d.ratePerGram,
                    makingChargeAmount = d.makingChargeAmount,
                    stoneAmount = d.stoneAmount,
                    lineTotal = d.lineTotal
                )
            }
            val id = repo.dao.createInvoiceAtomically(invoice, lineEntities, oldGoldRecord)
            _activeOldGoldDraftValue.value = null
            val savedInvoice = invoice.copy(id = id)
            val savedLines = lineEntities.map { it.copy(invoiceId = id) }
            emitToast("Invoice $invNo created")
            maybeAutoBackup()
            onCreated(savedInvoice, savedLines)
        }
    }

    fun deleteInvoice(invoice: InvoiceEntity) {
        viewModelScope.launch {
            repo.dao.deleteLinesForInvoice(invoice.id)
            repo.dao.deleteInvoiceById(invoice.id)
            emitToast("Invoice deleted")
        }
    }

    // Payments
    fun recordPayment(customerId: Long, customerName: String, invoice: InvoiceEntity?, amount: Double, mode: String, note: String) {
        if (amount <= 0.0) {
            emitToast("Enter a valid payment amount")
            return
        }
        viewModelScope.launch {
            val payment = PaymentEntity(
                customerId = customerId,
                customerName = customerName,
                invoiceId = invoice?.id,
                invoiceNumber = invoice?.invoiceNumber ?: "",
                amount = BillingCalculator.round2(amount),
                mode = mode,
                type = "RECEIVED",
                referenceNote = note
            )
            repo.dao.recordPaymentAtomically(payment, invoice)
            emitToast("Payment recorded")
            maybeAutoBackup()
        }
    }

    // Old Gold Exchange
    fun saveOldGoldExchange(exchange: OldGoldExchangeEntity) {
        viewModelScope.launch {
            repo.dao.insertOldGoldExchange(exchange)
            emitToast("Old gold exchange saved")
            maybeAutoBackup()
        }
    }

    fun deleteOldGoldExchange(exchange: OldGoldExchangeEntity) {
        viewModelScope.launch {
            repo.dao.deleteOldGoldExchange(exchange)
        }
    }

    // Khata, Expenses, Suppliers, Karigars
    fun addKhataEntry(entry: KhataEntryEntity) {
        viewModelScope.launch {
            repo.dao.insertKhataEntry(entry)
            emitToast("${entry.entryType} entry recorded")
            maybeAutoBackup()
        }
    }

    fun deleteKhataEntry(entry: KhataEntryEntity) {
        viewModelScope.launch { repo.dao.deleteKhataEntry(entry) }
    }

    fun addExpense(expense: ExpenseEntity) {
        viewModelScope.launch {
            repo.dao.insertExpense(expense)
            emitToast("Expense recorded")
            maybeAutoBackup()
        }
    }

    fun deleteExpense(expense: ExpenseEntity) {
        viewModelScope.launch { repo.dao.deleteExpense(expense) }
    }

    fun addSupplier(supplier: SupplierEntity) {
        viewModelScope.launch {
            repo.dao.insertSupplier(supplier)
            emitToast("Supplier added")
        }
    }

    fun deleteSupplier(supplier: SupplierEntity) {
        viewModelScope.launch { repo.dao.deleteSupplier(supplier) }
    }

    fun addKarigar(karigar: KarigarEntity) {
        viewModelScope.launch {
            repo.dao.insertKarigar(karigar)
            emitToast("Karigar added")
        }
    }

    fun deleteKarigar(karigar: KarigarEntity) {
        viewModelScope.launch { repo.dao.deleteKarigar(karigar) }
    }

    // Backups
    fun exportBackupJson(onReady: (String) -> Unit) {
        viewModelScope.launch {
            try {
                val json = repo.backupManager.exportToJsonString()
                repo.settingsStore.setLastBackupTimestamp(System.currentTimeMillis())
                onReady(json)
            } catch (e: Exception) {
                emitToast("Backup export failed: ${e.message}")
            }
        }
    }

    fun restoreBackupJson(json: String) {
        viewModelScope.launch {
            val result = repo.backupManager.restoreFromJsonString(json)
            result.onSuccess {
                repo.settingsStore.setLastBackupTimestamp(System.currentTimeMillis())
                emitToast("Database restored successfully!")
            }.onFailure { err ->
                emitToast("Restore failed: ${err.message}")
            }
        }
    }

    fun runLocalBackupNow() {
        viewModelScope.launch {
            try {
                repo.backupManager.saveLocalAutoBackup()
                repo.settingsStore.setLastBackupTimestamp(System.currentTimeMillis())
                emitToast("Local backup saved securely")
            } catch (e: Exception) {
                emitToast("Backup failed: ${e.message}")
            }
        }
    }

    private fun maybeAutoBackup() {
        if (!settings.value.autoBackupEnabled) return
        viewModelScope.launch {
            try {
                repo.backupManager.saveLocalAutoBackup()
                repo.settingsStore.setLastBackupTimestamp(System.currentTimeMillis())
            } catch (_: Exception) {
                // Non-blocking background safeguard
            }
        }
    }

    fun getCustomerBalance(customer: CustomerEntity): Double {
        val custKhata = khataEntries.value.filter { it.partyType == PartyType.CUSTOMER && it.partyId == customer.id }
        val udhar = custKhata.filter { it.entryType == "UDHAR" }.sumOf { it.amount }
        val jama = custKhata.filter { it.entryType == "JAMA" }.sumOf { it.amount }
        return BillingCalculator.round2(customer.openingBalance + udhar - jama)
    }

    fun emitToast(msg: String) {
        _toastMessage.tryEmit(msg)
    }
}
