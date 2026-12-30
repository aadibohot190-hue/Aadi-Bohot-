package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.*
import com.example.domain.*
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun BillingScreen(
    strings: AppStrings,
    settings: ShopSettings,
    rates: DailyRateEntity,
    customers: List<CustomerEntity>,
    inventory: List<InventoryItemEntity>,
    invoices: List<InvoiceEntity>,
    invoiceLines: List<InvoiceLineEntity>,
    oldGoldDraftValue: Double?,
    onQuickAddCustomer: (CustomerEntity) -> Unit,
    onCreateInvoice: (
        CustomerEntity,
        List<DraftInvoiceLine>,
        Double,
        Double,
        OldGoldExchangeEntity?,
        Double,
        Double,
        String,
        String,
        (InvoiceEntity, List<InvoiceLineEntity>) -> Unit
    ) -> Unit,
    onDeleteInvoice: (InvoiceEntity) -> Unit
) {
    val context = LocalContext.current
    var tabIndex by remember { mutableIntStateOf(0) } // 0 = New Invoice, 1 = History

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        SectionHeader(title = strings.navBilling, subtitle = "GST Invoice • PDF • WhatsApp Share")
        Spacer(Modifier.height(10.dp))
        TabRow(
            selectedTabIndex = tabIndex,
            containerColor = WarmCharcoal,
            contentColor = ChampagneGold
        ) {
            Tab(selected = tabIndex == 0, onClick = { tabIndex = 0 }, text = { Text("New Invoice") })
            Tab(selected = tabIndex == 1, onClick = { tabIndex = 1 }, text = { Text("Invoices (${invoices.size})") })
        }
        Spacer(Modifier.height(12.dp))

        if (tabIndex == 0) {
            NewInvoiceBuilder(
                strings = strings,
                settings = settings,
                rates = rates,
                customers = customers,
                inventory = inventory,
                initialOldGoldDeduction = oldGoldDraftValue,
                onQuickAddCustomer = onQuickAddCustomer,
                onCreateInvoice = { c, lines, disc, og, ogRec, gst, paid, mode, notes ->
                    onCreateInvoice(c, lines, disc, og, ogRec, gst, paid, mode, notes) { savedInv, savedLines ->
                        ExportUtils.generateAndShareInvoicePdf(context, settings, savedInv, savedLines, shareViaWhatsApp = false)
                        tabIndex = 1
                    }
                }
            )
        } else {
            if (invoices.isEmpty()) {
                EmptyLuxuryState(
                    icon = Icons.Outlined.ReceiptLong,
                    title = "No Invoices Created Yet",
                    message = "Create your first GST jewellery invoice to generate downloadable PDFs and share via WhatsApp.",
                    actionLabel = "+ New Invoice",
                    onAction = { tabIndex = 0 }
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(invoices, key = { it.id }) { inv ->
                        val lines = invoiceLines.filter { it.invoiceId == inv.id }
                        GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(inv.invoiceNumber, color = ChampagneGold, fontFamily = JetBrainsMonoFont, fontWeight = FontWeight.Bold)
                                    Text(inv.customerName, color = IvoryText, style = MaterialTheme.typography.titleMedium)
                                    Text(Formatters.dateTime(inv.createdAt), color = ChampagneMuted, style = MaterialTheme.typography.bodySmall)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(Formatters.inr(inv.grandTotal), fontFamily = JetBrainsMonoFont, color = IvoryText, fontWeight = FontWeight.Bold)
                                    StatusBadge(
                                        text = if (inv.balanceDue <= 0) "PAID" else "DUE ${Formatters.inrShort(inv.balanceDue)}",
                                        tint = if (inv.balanceDue <= 0) EmeraldProfit else CrimsonDue,
                                        background = if (inv.balanceDue <= 0) EmeraldSoft else CrimsonSoft
                                    )
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GoldOutlinedButton(
                                    text = "PDF",
                                    icon = Icons.Outlined.PictureAsPdf,
                                    onClick = { ExportUtils.generateAndShareInvoicePdf(context, settings, inv, lines, false) },
                                    modifier = Modifier.weight(1f)
                                )
                                GoldPrimaryButton(
                                    text = "WhatsApp",
                                    icon = Icons.Outlined.Share,
                                    onClick = { ExportUtils.generateAndShareInvoicePdf(context, settings, inv, lines, true) },
                                    modifier = Modifier.weight(1f)
                                )
                                IconButton(onClick = { onDeleteInvoice(inv) }) {
                                    Icon(Icons.Outlined.Delete, contentDescription = strings.delete, tint = CrimsonDue)
                                }
                            }
                        }
                    }
                }
            }
        }
    }
}

@Composable
private fun NewInvoiceBuilder(
    strings: AppStrings,
    settings: ShopSettings,
    rates: DailyRateEntity,
    customers: List<CustomerEntity>,
    inventory: List<InventoryItemEntity>,
    initialOldGoldDeduction: Double?,
    onQuickAddCustomer: (CustomerEntity) -> Unit,
    onCreateInvoice: (
        CustomerEntity,
        List<DraftInvoiceLine>,
        Double,
        Double,
        OldGoldExchangeEntity?,
        Double,
        Double,
        String,
        String
    ) -> Unit
) {
    var selectedCustomer by remember(customers) { mutableStateOf(customers.firstOrNull()) }
    var showCustomerPicker by remember { mutableStateOf(false) }
    var showQuickCustDialog by remember { mutableStateOf(false) }
    var showAddLineDialog by remember { mutableStateOf(false) }
    var lines by remember { mutableStateOf<List<DraftInvoiceLine>>(emptyList()) }
    var discountStr by remember { mutableStateOf("") }
    var oldGoldStr by remember(initialOldGoldDeduction) {
        mutableStateOf(if ((initialOldGoldDeduction ?: 0.0) > 0) initialOldGoldDeduction.toString() else "")
    }
    var gstStr by remember(settings.defaultGstPercent) { mutableStateOf(settings.defaultGstPercent.toString()) }
    var paidStr by remember { mutableStateOf("") }
    var paymentMode by remember { mutableStateOf(PaymentMode.CASH) }
    var notes by remember { mutableStateOf("") }

    val totals = remember(lines, discountStr, oldGoldStr, gstStr, paidStr) {
        val disc = discountStr.toDoubleOrNull() ?: 0.0
        val og = oldGoldStr.toDoubleOrNull() ?: 0.0
        val gst = gstStr.toDoubleOrNull() ?: 3.0
        val paidInput = if (paidStr.isBlank()) Double.MAX_VALUE else (paidStr.toDoubleOrNull() ?: 0.0)
        val preview = BillingCalculator.calculateInvoiceTotals(lines, disc, og, gst, 0.0)
        val finalPaid = if (paidStr.isBlank()) preview.grandTotal else paidInput
        BillingCalculator.calculateInvoiceTotals(lines, disc, og, gst, finalPaid)
    }

    LazyColumn(verticalArrangement = Arrangement.spacedBy(12.dp), contentPadding = PaddingValues(bottom = 32.dp)) {
        // Customer Selector
        item {
            GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Text("Customer", style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                    Row {
                        TextButton(onClick = { showQuickCustDialog = true }) { Text("+ New", color = BurnishedGold) }
                        if (customers.isNotEmpty()) {
                            TextButton(onClick = { showCustomerPicker = true }) { Text("Select", color = ChampagneGold) }
                        }
                    }
                }
                if (selectedCustomer != null) {
                    Text(selectedCustomer!!.name, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                    Text(selectedCustomer!!.phone.ifBlank { "No phone number" }, style = MaterialTheme.typography.bodySmall, color = ChampagneMuted)
                } else {
                    Text("No customer selected. Tap + New to add a customer.", style = MaterialTheme.typography.bodySmall, color = AmberWarn)
                }
            }
        }

        // Line Items
        item {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                Text("Jewellery Items (${lines.size})", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                GoldOutlinedButton(
                    text = "Add Item",
                    icon = Icons.Outlined.Add,
                    onClick = { showAddLineDialog = true },
                    modifier = Modifier.testTag("add_invoice_item_button")
                )
            }
        }

        items(lines, key = { it.localId }) { line ->
            GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column(Modifier.weight(1f)) {
                        Text("${line.itemName} (${line.metalType} • ${line.purity})", color = IvoryText, style = MaterialTheme.typography.titleSmall)
                        Text(
                            "Wt: ${Formatters.grams(line.weightGrams)} × ${Formatters.inrShort(line.ratePerGram)} | Making: ${Formatters.inrShort(line.makingChargeAmount)}",
                            style = MaterialTheme.typography.bodySmall,
                            color = ChampagneMuted
                        )
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text(Formatters.inr(line.lineTotal), fontFamily = JetBrainsMonoFont, color = ChampagneGold, fontWeight = FontWeight.Bold, fontSize = 13.sp)
                        IconButton(onClick = { lines = lines.filterNot { it.localId == line.localId } }) {
                            Icon(Icons.Outlined.Close, contentDescription = "Remove", tint = CrimsonDue, modifier = Modifier.size(18.dp))
                        }
                    }
                }
            }
        }

        // Adjustments
        item {
            GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                Text("Adjustments & Taxes", style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    LuxuryTextField(discountStr, { discountStr = it }, "Discount (₹)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    LuxuryTextField(gstStr, { gstStr = it }, "GST (%)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                Spacer(Modifier.height(10.dp))
                LuxuryTextField(oldGoldStr, { oldGoldStr = it }, "Old Gold Exchange Deduction (₹)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                Spacer(Modifier.height(10.dp))
                LuxuryTextField(paidStr, { paidStr = it }, "Amount Paid (blank = full bill)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                Spacer(Modifier.height(10.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PaymentMode.all.forEach { m ->
                        FilterChip(selected = paymentMode == m, onClick = { paymentMode = m }, label = { Text(m, style = MaterialTheme.typography.labelSmall) })
                    }
                }
                Spacer(Modifier.height(8.dp))
                LuxuryTextField(notes, { notes = it }, "Invoice Notes (optional)")
            }
        }

        // Live Totals Card
        item {
            GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), borderColor = BurnishedGold, contentPadding = 16.dp) {
                SummaryLine("Metal + Stone Subtotal", Formatters.inr(totals.metalSubtotal + totals.stoneTotal))
                SummaryLine("Making Charges", Formatters.inr(totals.makingTotal))
                if (totals.discountAmount > 0) SummaryLine("Discount", "-${Formatters.inr(totals.discountAmount)}", EmeraldProfit)
                SummaryLine("Taxable Value", Formatters.inr(totals.taxableAmount))
                SummaryLine("CGST + SGST (${totals.gstPercent}%)", Formatters.inr(totals.gstTotal))
                if (totals.oldGoldDeduction > 0) SummaryLine("Old Gold Exchange", "-${Formatters.inr(totals.oldGoldDeduction)}", ChampagneGold)
                HorizontalDivider(color = GoldHairline, modifier = Modifier.padding(vertical = 8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("GRAND TOTAL", style = MaterialTheme.typography.titleMedium, color = ChampagneGold)
                    Text(Formatters.inr(totals.grandTotal), fontFamily = JetBrainsMonoFont, fontSize = 20.sp, fontWeight = FontWeight.Bold, color = ChampagneGold)
                }
                Spacer(Modifier.height(6.dp))
                SummaryLine("Amount Paid", Formatters.inr(totals.amountPaid), EmeraldProfit)
                SummaryLine("Balance Due", Formatters.inr(totals.balanceDue), if (totals.balanceDue > 0) CrimsonDue else EmeraldProfit)
                Spacer(Modifier.height(14.dp))
                GoldPrimaryButton(
                    text = "Generate Invoice & PDF",
                    icon = Icons.Outlined.PictureAsPdf,
                    enabled = selectedCustomer != null && lines.isNotEmpty(),
                    onClick = {
                        val c = selectedCustomer ?: return@GoldPrimaryButton
                        onCreateInvoice(
                            c,
                            lines,
                            discountStr.toDoubleOrNull() ?: 0.0,
                            oldGoldStr.toDoubleOrNull() ?: 0.0,
                            null,
                            gstStr.toDoubleOrNull() ?: 3.0,
                            totals.amountPaid,
                            paymentMode,
                            notes.trim()
                        )
                        lines = emptyList()
                        discountStr = ""
                        oldGoldStr = ""
                        paidStr = ""
                        notes = ""
                    },
                    modifier = Modifier.fillMaxWidth().testTag("generate_invoice_button")
                )
            }
        }
    }

    if (showCustomerPicker) {
        AlertDialog(
            onDismissRequest = { showCustomerPicker = false },
            containerColor = WarmCharcoal,
            title = { Text("Select Customer", color = ChampagneGold) },
            text = {
                LazyColumn(modifier = Modifier.heightIn(max = 320.dp)) {
                    items(customers) { c ->
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clickable { selectedCustomer = c; showCustomerPicker = false }
                                .padding(vertical = 12.dp, horizontal = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(c.name, color = IvoryText)
                            Text(c.phone, color = ChampagneMuted, style = MaterialTheme.typography.bodySmall)
                        }
                        HorizontalDivider(color = WarmDivider)
                    }
                }
            },
            confirmButton = { TextButton(onClick = { showCustomerPicker = false }) { Text("Close", color = ChampagneGold) } }
        )
    }

    if (showQuickCustDialog) {
        var cName by remember { mutableStateOf("") }
        var cPhone by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showQuickCustDialog = false },
            containerColor = WarmCharcoal,
            title = { Text("Quick Add Customer", color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LuxuryTextField(cName, { cName = it }, "Name *")
                    LuxuryTextField(cPhone, { cPhone = it }, "Mobile Number", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                }
            },
            confirmButton = {
                GoldPrimaryButton(
                    text = strings.save,
                    enabled = cName.isNotBlank(),
                    onClick = {
                        onQuickAddCustomer(CustomerEntity(name = cName.trim(), phone = cPhone.trim()))
                        showQuickCustDialog = false
                    }
                )
            },
            dismissButton = { TextButton(onClick = { showQuickCustDialog = false }) { Text(strings.cancel, color = ChampagneMuted) } }
        )
    }

    if (showAddLineDialog) {
        AddInvoiceLineDialog(
            rates = rates,
            inventory = inventory,
            onDismiss = { showAddLineDialog = false },
            onAdd = { line ->
                lines = lines + line
                showAddLineDialog = false
            }
        )
    }
}

@Composable
private fun SummaryLine(label: String, value: String, valueColor: androidx.compose.ui.graphics.Color = IvoryText) {
    Row(Modifier.fillMaxWidth().padding(vertical = 2.dp), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall, color = ChampagneMuted)
        Text(value, fontFamily = JetBrainsMonoFont, style = MaterialTheme.typography.bodySmall, color = valueColor, fontWeight = FontWeight.SemiBold)
    }
}

@Composable
private fun AddInvoiceLineDialog(
    rates: DailyRateEntity,
    inventory: List<InventoryItemEntity>,
    onDismiss: () -> Unit,
    onAdd: (DraftInvoiceLine) -> Unit
) {
    var pickedInventory by remember { mutableStateOf<InventoryItemEntity?>(null) }
    var itemName by remember { mutableStateOf("") }
    var metalType by remember { mutableStateOf(MetalType.GOLD) }
    var purity by remember { mutableStateOf("22K") }
    var weightStr by remember { mutableStateOf("") }
    var qtyStr by remember { mutableStateOf("1") }
    var rateStr by remember { mutableStateOf(if (rates.gold22kPerGram > 0) rates.gold22kPerGram.toString() else "") }
    var makingType by remember { mutableStateOf(MakingChargeType.PERCENT) }
    var makingValStr by remember { mutableStateOf("10") }
    var stoneAmtStr by remember { mutableStateOf("") }

    fun autoRate(metal: String, pur: String): Double = when (metal) {
        MetalType.SILVER -> rates.silver999PerGram
        MetalType.DIAMOND -> rates.diamondPerCarat
        else -> when (pur) {
            "24K" -> rates.gold24kPerGram
            "18K" -> rates.gold18kPerGram
            else -> rates.gold22kPerGram
        }
    }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmCharcoal,
        title = { Text("Add Jewellery Item", color = ChampagneGold, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (inventory.isNotEmpty()) {
                    Text("Quick Pick from Stock:", style = MaterialTheme.typography.labelSmall, color = ChampagneMuted)
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp), modifier = Modifier.fillMaxWidth()) {
                        inventory.take(3).forEach { inv ->
                            FilterChip(
                                selected = pickedInventory?.id == inv.id,
                                onClick = {
                                    pickedInventory = inv
                                    itemName = inv.name
                                    metalType = inv.metalType
                                    purity = inv.purity
                                    weightStr = inv.weightGrams.toString()
                                    val r = autoRate(inv.metalType, inv.purity)
                                    if (r > 0) rateStr = r.toString()
                                    makingType = inv.defaultMakingType
                                    makingValStr = inv.defaultMakingValue.toString()
                                },
                                label = { Text(inv.name.take(10), style = MaterialTheme.typography.labelSmall) }
                            )
                        }
                    }
                }
                LuxuryTextField(itemName, { itemName = it }, "Item Name (e.g. Gold Ring) *")
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MetalType.all.forEach { m ->
                        FilterChip(
                            selected = metalType == m,
                            onClick = {
                                metalType = m
                                purity = when (m) {
                                    MetalType.SILVER -> "925"
                                    MetalType.DIAMOND -> "VVS"
                                    else -> "22K"
                                }
                                val r = autoRate(m, purity)
                                if (r > 0) rateStr = r.toString()
                            },
                            label = { Text(m, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LuxuryTextField(purity, { purity = it }, "Purity", modifier = Modifier.weight(1f))
                    LuxuryTextField(qtyStr, { qtyStr = it }, "Qty", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LuxuryTextField(weightStr, { weightStr = it }, "Weight (g / ct)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    LuxuryTextField(rateStr, { rateStr = it }, "Rate (₹)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MakingChargeType.all.forEach { mt ->
                        FilterChip(
                            selected = makingType == mt,
                            onClick = { makingType = mt },
                            label = { Text(if (mt == "PERCENT") "%" else if (mt == "PER_GRAM") "₹/g" else "Fixed", style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LuxuryTextField(makingValStr, { makingValStr = it }, "Making Charge", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    LuxuryTextField(stoneAmtStr, { stoneAmtStr = it }, "Stone Amt (₹)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
            }
        },
        confirmButton = {
            GoldPrimaryButton(
                text = "Add Line",
                enabled = itemName.isNotBlank() && (weightStr.toDoubleOrNull() ?: 0.0) > 0 && (rateStr.toDoubleOrNull() ?: 0.0) > 0,
                onClick = {
                    onAdd(
                        DraftInvoiceLine(
                            inventoryItemId = pickedInventory?.id,
                            itemName = itemName.trim(),
                            metalType = metalType,
                            purity = purity.trim(),
                            weightGrams = weightStr.toDoubleOrNull() ?: 0.0,
                            quantity = qtyStr.toIntOrNull()?.coerceAtLeast(1) ?: 1,
                            ratePerGram = rateStr.toDoubleOrNull() ?: 0.0,
                            makingType = makingType,
                            makingValue = makingValStr.toDoubleOrNull() ?: 0.0,
                            stoneAmount = stoneAmtStr.toDoubleOrNull() ?: 0.0
                        )
                    )
                }
            )
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = ChampagneMuted) } }
    )
}
