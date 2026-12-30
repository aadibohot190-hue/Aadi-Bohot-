package com.example.data.local

import androidx.room.Entity
import androidx.room.PrimaryKey

object MetalType {
    const val GOLD = "GOLD"
    const val SILVER = "SILVER"
    const val DIAMOND = "DIAMOND"
    val all = listOf(GOLD, SILVER, DIAMOND)
}

object MakingChargeType {
    const val PERCENT = "PERCENT"
    const val PER_GRAM = "PER_GRAM"
    const val FIXED = "FIXED"
    val all = listOf(PERCENT, PER_GRAM, FIXED)
}

object PaymentMode {
    const val CASH = "CASH"
    const val UPI = "UPI"
    const val CARD = "CARD"
    const val BANK = "BANK"
    val all = listOf(CASH, UPI, CARD, BANK)
}

object PartyType {
    const val CUSTOMER = "CUSTOMER"
    const val SUPPLIER = "SUPPLIER"
    const val KARIGAR = "KARIGAR"
}

object StaffRole {
    const val ADMIN = "ADMIN"
    const val MANAGER = "MANAGER"
    const val BILLING = "BILLING"
    const val VIEWER = "VIEWER"
    val all = listOf(ADMIN, MANAGER, BILLING, VIEWER)
}

object StaffPermission {
    const val BILLING = 1 shl 0
    const val CUSTOMERS = 1 shl 1
    const val INVENTORY = 1 shl 2
    const val KHATA = 1 shl 3
    const val OLD_GOLD = 1 shl 4
    const val REPORTS = 1 shl 5
    const val PAYMENTS = 1 shl 6
    const val SECURITY = 1 shl 7
    const val ALL = BILLING or CUSTOMERS or INVENTORY or KHATA or OLD_GOLD or REPORTS or PAYMENTS or SECURITY

    fun defaultMaskFor(role: String): Int = when (role) {
        StaffRole.ADMIN -> ALL
        StaffRole.MANAGER -> BILLING or CUSTOMERS or INVENTORY or KHATA or OLD_GOLD or REPORTS or PAYMENTS
        StaffRole.BILLING -> BILLING or CUSTOMERS or OLD_GOLD or PAYMENTS
        else -> REPORTS or INVENTORY
    }
}

@Entity(tableName = "customers")
data class CustomerEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String,
    val address: String = "",
    val notes: String = "",
    val openingBalance: Double = 0.0,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "inventory_items")
data class InventoryItemEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val barcode: String = "",
    val metalType: String = MetalType.GOLD,
    val purity: String = "22K",
    val weightGrams: Double = 0.0,
    val stoneWeightCarats: Double = 0.0,
    val quantity: Int = 1,
    val lowStockThreshold: Int = 2,
    val purchasePrice: Double = 0.0,
    val sellingPrice: Double = 0.0,
    val defaultMakingType: String = MakingChargeType.PERCENT,
    val defaultMakingValue: Double = 0.0,
    val updatedAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "stock_movements")
data class StockMovementEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val itemId: Long,
    val itemName: String,
    val movementType: String, // IN or OUT
    val quantityDelta: Int,
    val weightDelta: Double = 0.0,
    val reason: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "invoices")
data class InvoiceEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceNumber: String,
    val customerId: Long,
    val customerName: String,
    val customerPhone: String,
    val subtotal: Double,
    val makingChargesTotal: Double,
    val oldGoldExchangeId: Long? = null,
    val oldGoldDeduction: Double = 0.0,
    val discountAmount: Double = 0.0,
    val taxableAmount: Double,
    val gstPercent: Double = 3.0,
    val gstAmount: Double,
    val grandTotal: Double,
    val amountPaid: Double,
    val balanceDue: Double,
    val paymentMode: String = PaymentMode.CASH,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "invoice_lines")
data class InvoiceLineEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val invoiceId: Long,
    val inventoryItemId: Long? = null,
    val itemName: String,
    val metalType: String,
    val purity: String,
    val weightGrams: Double,
    val quantity: Int,
    val ratePerGram: Double,
    val makingChargeAmount: Double,
    val stoneAmount: Double = 0.0,
    val lineTotal: Double
)

@Entity(tableName = "payments")
data class PaymentEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long,
    val customerName: String,
    val invoiceId: Long? = null,
    val invoiceNumber: String = "",
    val amount: Double,
    val mode: String = PaymentMode.CASH,
    val type: String = "RECEIVED", // RECEIVED or REFUND
    val referenceNote: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "old_gold_exchanges")
data class OldGoldExchangeEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val customerId: Long? = null,
    val customerName: String,
    val customerPhone: String = "",
    val invoiceId: Long? = null,
    val grossWeightGrams: Double,
    val purityPercent: Double,
    val netPureWeightGrams: Double,
    val ratePerGram: Double,
    val deductionPercent: Double,
    val deductionAmount: Double,
    val exchangeValue: Double,
    val payableAdjustment: Double,
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "khata_entries")
data class KhataEntryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val partyType: String = PartyType.CUSTOMER,
    val partyId: Long? = null,
    val partyName: String,
    val entryType: String, // JAMA (credit/received) or UDHAR (debit/given)
    val amount: Double,
    val weightGrams: Double = 0.0,
    val metalType: String = "",
    val description: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "expenses")
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val category: String,
    val description: String,
    val amount: Double,
    val paymentMode: String = PaymentMode.CASH,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "suppliers")
data class SupplierEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String = "",
    val address: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "karigars")
data class KarigarEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val phone: String = "",
    val specialty: String = "",
    val notes: String = "",
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "staff_accounts")
data class StaffAccountEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String,
    val role: String = StaffRole.BILLING,
    val pinHash: String,
    val pinSalt: String,
    val permissionsMask: Int = StaffPermission.defaultMaskFor(StaffRole.BILLING),
    val isActive: Boolean = true,
    val createdAt: Long = System.currentTimeMillis()
)

@Entity(tableName = "daily_rates")
data class DailyRateEntity(
    @PrimaryKey val id: Int = 1,
    val gold24kPerGram: Double = 0.0,
    val gold22kPerGram: Double = 0.0,
    val gold18kPerGram: Double = 0.0,
    val silver999PerGram: Double = 0.0,
    val diamondPerCarat: Double = 0.0,
    val updatedAt: Long = System.currentTimeMillis()
)
