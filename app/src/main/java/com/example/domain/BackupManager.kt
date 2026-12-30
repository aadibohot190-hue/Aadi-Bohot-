package com.example.domain

import android.content.Context
import androidx.room.withTransaction
import com.example.data.local.*
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONArray
import org.json.JSONObject
import java.io.File

class BackupManager(
    private val context: Context,
    private val database: AppDatabase
) {
    private val dao = database.appDao()

    suspend fun exportToJsonString(): String = withContext(Dispatchers.IO) {
        val root = JSONObject().apply {
            put("app", "GanpatiJewellers")
            put("version", 1)
            put("exportedAt", System.currentTimeMillis())

            put("customers", JSONArray().apply {
                dao.getAllCustomers().forEach { c ->
                    put(JSONObject().apply {
                        put("id", c.id); put("name", c.name); put("phone", c.phone)
                        put("address", c.address); put("notes", c.notes)
                        put("openingBalance", c.openingBalance); put("createdAt", c.createdAt)
                    })
                }
            })
            put("inventory", JSONArray().apply {
                dao.getAllInventory().forEach { i ->
                    put(JSONObject().apply {
                        put("id", i.id); put("name", i.name); put("barcode", i.barcode)
                        put("metalType", i.metalType); put("purity", i.purity)
                        put("weightGrams", i.weightGrams); put("stoneWeightCarats", i.stoneWeightCarats)
                        put("quantity", i.quantity); put("lowStockThreshold", i.lowStockThreshold)
                        put("purchasePrice", i.purchasePrice); put("sellingPrice", i.sellingPrice)
                        put("defaultMakingType", i.defaultMakingType); put("defaultMakingValue", i.defaultMakingValue)
                        put("updatedAt", i.updatedAt)
                    })
                }
            })
            put("stockMovements", JSONArray().apply {
                dao.getAllStockMovements().forEach { m ->
                    put(JSONObject().apply {
                        put("id", m.id); put("itemId", m.itemId); put("itemName", m.itemName)
                        put("movementType", m.movementType); put("quantityDelta", m.quantityDelta)
                        put("weightDelta", m.weightDelta); put("reason", m.reason); put("createdAt", m.createdAt)
                    })
                }
            })
            put("invoices", JSONArray().apply {
                dao.getAllInvoices().forEach { inv ->
                    put(JSONObject().apply {
                        put("id", inv.id); put("invoiceNumber", inv.invoiceNumber)
                        put("customerId", inv.customerId); put("customerName", inv.customerName)
                        put("customerPhone", inv.customerPhone); put("subtotal", inv.subtotal)
                        put("makingChargesTotal", inv.makingChargesTotal)
                        if (inv.oldGoldExchangeId != null) put("oldGoldExchangeId", inv.oldGoldExchangeId)
                        put("oldGoldDeduction", inv.oldGoldDeduction); put("discountAmount", inv.discountAmount)
                        put("taxableAmount", inv.taxableAmount); put("gstPercent", inv.gstPercent)
                        put("gstAmount", inv.gstAmount); put("grandTotal", inv.grandTotal)
                        put("amountPaid", inv.amountPaid); put("balanceDue", inv.balanceDue)
                        put("paymentMode", inv.paymentMode); put("notes", inv.notes); put("createdAt", inv.createdAt)
                    })
                }
            })
            put("invoiceLines", JSONArray().apply {
                dao.getAllInvoiceLines().forEach { l ->
                    put(JSONObject().apply {
                        put("id", l.id); put("invoiceId", l.invoiceId)
                        if (l.inventoryItemId != null) put("inventoryItemId", l.inventoryItemId)
                        put("itemName", l.itemName); put("metalType", l.metalType); put("purity", l.purity)
                        put("weightGrams", l.weightGrams); put("quantity", l.quantity)
                        put("ratePerGram", l.ratePerGram); put("makingChargeAmount", l.makingChargeAmount)
                        put("stoneAmount", l.stoneAmount); put("lineTotal", l.lineTotal)
                    })
                }
            })
            put("payments", JSONArray().apply {
                dao.getAllPayments().forEach { p ->
                    put(JSONObject().apply {
                        put("id", p.id); put("customerId", p.customerId); put("customerName", p.customerName)
                        if (p.invoiceId != null) put("invoiceId", p.invoiceId)
                        put("invoiceNumber", p.invoiceNumber); put("amount", p.amount)
                        put("mode", p.mode); put("type", p.type); put("referenceNote", p.referenceNote)
                        put("createdAt", p.createdAt)
                    })
                }
            })
            put("oldGoldExchanges", JSONArray().apply {
                dao.getAllOldGoldExchanges().forEach { e ->
                    put(JSONObject().apply {
                        put("id", e.id)
                        if (e.customerId != null) put("customerId", e.customerId)
                        put("customerName", e.customerName); put("customerPhone", e.customerPhone)
                        if (e.invoiceId != null) put("invoiceId", e.invoiceId)
                        put("grossWeightGrams", e.grossWeightGrams); put("purityPercent", e.purityPercent)
                        put("netPureWeightGrams", e.netPureWeightGrams); put("ratePerGram", e.ratePerGram)
                        put("deductionPercent", e.deductionPercent); put("deductionAmount", e.deductionAmount)
                        put("exchangeValue", e.exchangeValue); put("payableAdjustment", e.payableAdjustment)
                        put("notes", e.notes); put("createdAt", e.createdAt)
                    })
                }
            })
            put("khataEntries", JSONArray().apply {
                dao.getAllKhataEntries().forEach { k ->
                    put(JSONObject().apply {
                        put("id", k.id); put("partyType", k.partyType)
                        if (k.partyId != null) put("partyId", k.partyId)
                        put("partyName", k.partyName); put("entryType", k.entryType)
                        put("amount", k.amount); put("weightGrams", k.weightGrams)
                        put("metalType", k.metalType); put("description", k.description); put("createdAt", k.createdAt)
                    })
                }
            })
            put("expenses", JSONArray().apply {
                dao.getAllExpenses().forEach { ex ->
                    put(JSONObject().apply {
                        put("id", ex.id); put("category", ex.category); put("description", ex.description)
                        put("amount", ex.amount); put("paymentMode", ex.paymentMode); put("createdAt", ex.createdAt)
                    })
                }
            })
            put("suppliers", JSONArray().apply {
                dao.getAllSuppliers().forEach { s ->
                    put(JSONObject().apply {
                        put("id", s.id); put("name", s.name); put("phone", s.phone)
                        put("address", s.address); put("notes", s.notes); put("createdAt", s.createdAt)
                    })
                }
            })
            put("karigars", JSONArray().apply {
                dao.getAllKarigars().forEach { k ->
                    put(JSONObject().apply {
                        put("id", k.id); put("name", k.name); put("phone", k.phone)
                        put("specialty", k.specialty); put("notes", k.notes); put("createdAt", k.createdAt)
                    })
                }
            })
            put("staffAccounts", JSONArray().apply {
                dao.getAllStaffAccounts().forEach { st ->
                    put(JSONObject().apply {
                        put("id", st.id); put("name", st.name); put("role", st.role)
                        put("pinHash", st.pinHash); put("pinSalt", st.pinSalt)
                        put("permissionsMask", st.permissionsMask); put("isActive", st.isActive)
                        put("createdAt", st.createdAt)
                    })
                }
            })
            dao.getDailyRates()?.let { r ->
                put("dailyRates", JSONObject().apply {
                    put("gold24kPerGram", r.gold24kPerGram); put("gold22kPerGram", r.gold22kPerGram)
                    put("gold18kPerGram", r.gold18kPerGram); put("silver999PerGram", r.silver999PerGram)
                    put("diamondPerCarat", r.diamondPerCarat); put("updatedAt", r.updatedAt)
                })
            }
        }
        root.toString(2)
    }

    suspend fun restoreFromJsonString(json: String): Result<Unit> = withContext(Dispatchers.IO) {
        try {
            val root = JSONObject(json)
            if (root.optString("app") != "GanpatiJewellers") {
                return@withContext Result.failure(IllegalArgumentException("Invalid backup file format"))
            }

            val customers = root.optJSONArray("customers").mapObjects { o ->
                CustomerEntity(
                    id = o.optLong("id"), name = o.getString("name"), phone = o.optString("phone"),
                    address = o.optString("address"), notes = o.optString("notes"),
                    openingBalance = o.optDouble("openingBalance", 0.0), createdAt = o.optLong("createdAt")
                )
            }
            val inventory = root.optJSONArray("inventory").mapObjects { o ->
                InventoryItemEntity(
                    id = o.optLong("id"), name = o.getString("name"), barcode = o.optString("barcode"),
                    metalType = o.optString("metalType", MetalType.GOLD), purity = o.optString("purity", "22K"),
                    weightGrams = o.optDouble("weightGrams", 0.0), stoneWeightCarats = o.optDouble("stoneWeightCarats", 0.0),
                    quantity = o.optInt("quantity", 0), lowStockThreshold = o.optInt("lowStockThreshold", 2),
                    purchasePrice = o.optDouble("purchasePrice", 0.0), sellingPrice = o.optDouble("sellingPrice", 0.0),
                    defaultMakingType = o.optString("defaultMakingType", MakingChargeType.PERCENT),
                    defaultMakingValue = o.optDouble("defaultMakingValue", 0.0), updatedAt = o.optLong("updatedAt")
                )
            }
            val movements = root.optJSONArray("stockMovements").mapObjects { o ->
                StockMovementEntity(
                    id = o.optLong("id"), itemId = o.optLong("itemId"), itemName = o.optString("itemName"),
                    movementType = o.optString("movementType", "IN"), quantityDelta = o.optInt("quantityDelta"),
                    weightDelta = o.optDouble("weightDelta", 0.0), reason = o.optString("reason"), createdAt = o.optLong("createdAt")
                )
            }
            val invoices = root.optJSONArray("invoices").mapObjects { o ->
                InvoiceEntity(
                    id = o.optLong("id"), invoiceNumber = o.optString("invoiceNumber"),
                    customerId = o.optLong("customerId"), customerName = o.optString("customerName"),
                    customerPhone = o.optString("customerPhone"), subtotal = o.optDouble("subtotal"),
                    makingChargesTotal = o.optDouble("makingChargesTotal"),
                    oldGoldExchangeId = if (o.has("oldGoldExchangeId")) o.optLong("oldGoldExchangeId") else null,
                    oldGoldDeduction = o.optDouble("oldGoldDeduction"), discountAmount = o.optDouble("discountAmount"),
                    taxableAmount = o.optDouble("taxableAmount"), gstPercent = o.optDouble("gstPercent", 3.0),
                    gstAmount = o.optDouble("gstAmount"), grandTotal = o.optDouble("grandTotal"),
                    amountPaid = o.optDouble("amountPaid"), balanceDue = o.optDouble("balanceDue"),
                    paymentMode = o.optString("paymentMode", PaymentMode.CASH), notes = o.optString("notes"),
                    createdAt = o.optLong("createdAt")
                )
            }
            val invoiceLines = root.optJSONArray("invoiceLines").mapObjects { o ->
                InvoiceLineEntity(
                    id = o.optLong("id"), invoiceId = o.optLong("invoiceId"),
                    inventoryItemId = if (o.has("inventoryItemId")) o.optLong("inventoryItemId") else null,
                    itemName = o.optString("itemName"), metalType = o.optString("metalType"),
                    purity = o.optString("purity"), weightGrams = o.optDouble("weightGrams"),
                    quantity = o.optInt("quantity", 1), ratePerGram = o.optDouble("ratePerGram"),
                    makingChargeAmount = o.optDouble("makingChargeAmount"), stoneAmount = o.optDouble("stoneAmount"),
                    lineTotal = o.optDouble("lineTotal")
                )
            }
            val payments = root.optJSONArray("payments").mapObjects { o ->
                PaymentEntity(
                    id = o.optLong("id"), customerId = o.optLong("customerId"),
                    customerName = o.optString("customerName"),
                    invoiceId = if (o.has("invoiceId")) o.optLong("invoiceId") else null,
                    invoiceNumber = o.optString("invoiceNumber"), amount = o.optDouble("amount"),
                    mode = o.optString("mode", PaymentMode.CASH), type = o.optString("type", "RECEIVED"),
                    referenceNote = o.optString("referenceNote"), createdAt = o.optLong("createdAt")
                )
            }
            val exchanges = root.optJSONArray("oldGoldExchanges").mapObjects { o ->
                OldGoldExchangeEntity(
                    id = o.optLong("id"), customerId = if (o.has("customerId")) o.optLong("customerId") else null,
                    customerName = o.optString("customerName"), customerPhone = o.optString("customerPhone"),
                    invoiceId = if (o.has("invoiceId")) o.optLong("invoiceId") else null,
                    grossWeightGrams = o.optDouble("grossWeightGrams"), purityPercent = o.optDouble("purityPercent"),
                    netPureWeightGrams = o.optDouble("netPureWeightGrams"), ratePerGram = o.optDouble("ratePerGram"),
                    deductionPercent = o.optDouble("deductionPercent"), deductionAmount = o.optDouble("deductionAmount"),
                    exchangeValue = o.optDouble("exchangeValue"), payableAdjustment = o.optDouble("payableAdjustment"),
                    notes = o.optString("notes"), createdAt = o.optLong("createdAt")
                )
            }
            val khata = root.optJSONArray("khataEntries").mapObjects { o ->
                KhataEntryEntity(
                    id = o.optLong("id"), partyType = o.optString("partyType", PartyType.CUSTOMER),
                    partyId = if (o.has("partyId")) o.optLong("partyId") else null,
                    partyName = o.optString("partyName"), entryType = o.optString("entryType", "JAMA"),
                    amount = o.optDouble("amount"), weightGrams = o.optDouble("weightGrams"),
                    metalType = o.optString("metalType"), description = o.optString("description"),
                    createdAt = o.optLong("createdAt")
                )
            }
            val expenses = root.optJSONArray("expenses").mapObjects { o ->
                ExpenseEntity(
                    id = o.optLong("id"), category = o.optString("category"),
                    description = o.optString("description"), amount = o.optDouble("amount"),
                    paymentMode = o.optString("paymentMode", PaymentMode.CASH), createdAt = o.optLong("createdAt")
                )
            }
            val suppliers = root.optJSONArray("suppliers").mapObjects { o ->
                SupplierEntity(
                    id = o.optLong("id"), name = o.optString("name"), phone = o.optString("phone"),
                    address = o.optString("address"), notes = o.optString("notes"), createdAt = o.optLong("createdAt")
                )
            }
            val karigars = root.optJSONArray("karigars").mapObjects { o ->
                KarigarEntity(
                    id = o.optLong("id"), name = o.optString("name"), phone = o.optString("phone"),
                    specialty = o.optString("specialty"), notes = o.optString("notes"), createdAt = o.optLong("createdAt")
                )
            }
            val staff = root.optJSONArray("staffAccounts").mapObjects { o ->
                StaffAccountEntity(
                    id = o.optLong("id"), name = o.optString("name"), role = o.optString("role", StaffRole.BILLING),
                    pinHash = o.optString("pinHash"), pinSalt = o.optString("pinSalt"),
                    permissionsMask = o.optInt("permissionsMask"), isActive = o.optBoolean("isActive", true),
                    createdAt = o.optLong("createdAt")
                )
            }
            val ratesObj = root.optJSONObject("dailyRates")

            database.withTransaction {
                dao.clearCustomers(); dao.clearInventory(); dao.clearStockMovements()
                dao.clearInvoices(); dao.clearInvoiceLines(); dao.clearPayments()
                dao.clearOldGoldExchanges(); dao.clearKhataEntries(); dao.clearExpenses()
                dao.clearSuppliers(); dao.clearKarigars()
                if (staff.isNotEmpty()) dao.clearStaffAccounts()

                dao.insertAllCustomers(customers)
                dao.insertAllInventory(inventory)
                dao.insertAllStockMovements(movements)
                dao.insertAllInvoices(invoices)
                dao.insertAllInvoiceLines(invoiceLines)
                dao.insertAllPayments(payments)
                dao.insertAllOldGoldExchanges(exchanges)
                dao.insertAllKhataEntries(khata)
                dao.insertAllExpenses(expenses)
                dao.insertAllSuppliers(suppliers)
                dao.insertAllKarigars(karigars)
                if (staff.isNotEmpty()) dao.insertAllStaffAccounts(staff)
                ratesObj?.let { r ->
                    dao.upsertDailyRates(
                        DailyRateEntity(
                            id = 1,
                            gold24kPerGram = r.optDouble("gold24kPerGram"),
                            gold22kPerGram = r.optDouble("gold22kPerGram"),
                            gold18kPerGram = r.optDouble("gold18kPerGram"),
                            silver999PerGram = r.optDouble("silver999PerGram"),
                            diamondPerCarat = r.optDouble("diamondPerCarat"),
                            updatedAt = r.optLong("updatedAt", System.currentTimeMillis())
                        )
                    )
                }
            }
            Result.success(Unit)
        } catch (e: Exception) {
            Result.failure(e)
        }
    }

    suspend fun saveLocalAutoBackup(): File = withContext(Dispatchers.IO) {
        val dir = File(context.filesDir, "backups").apply { mkdirs() }
        val file = File(dir, "ganpati_auto_backup.json")
        file.writeText(exportToJsonString())
        file
    }

    private fun <T> JSONArray?.mapObjects(transform: (JSONObject) -> T): List<T> {
        if (this == null) return emptyList()
        val result = ArrayList<T>(length())
        for (i in 0 until length()) {
            val obj = optJSONObject(i) ?: continue
            result.add(transform(obj))
        }
        return result
    }
}
