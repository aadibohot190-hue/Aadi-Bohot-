package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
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
import com.example.data.local.*
import com.example.domain.AppStrings
import com.example.domain.BillingCalculator
import com.example.domain.ExportUtils
import com.example.domain.Formatters
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun CustomersScreen(
    strings: AppStrings,
    settings: ShopSettings,
    customers: List<CustomerEntity>,
    invoices: List<InvoiceEntity>,
    payments: List<PaymentEntity>,
    khataEntries: List<KhataEntryEntity>,
    onSaveCustomer: (CustomerEntity) -> Unit,
    onDeleteCustomer: (CustomerEntity) -> Unit,
    onRecordPayment: (Long, String, InvoiceEntity?, Double, String, String) -> Unit,
    onBack: (() -> Unit)? = null
) {
    val context = LocalContext.current
    var search by remember { mutableStateOf("") }
    var editingCustomer by remember { mutableStateOf<CustomerEntity?>(null) }
    var showAddDialog by remember { mutableStateOf(false) }
    var selectedCustomer by remember { mutableStateOf<CustomerEntity?>(null) }

    val filtered = remember(customers, search) {
        if (search.isBlank()) customers
        else customers.filter {
            it.name.contains(search, true) || it.phone.contains(search, true) || it.address.contains(search, true)
        }
    }

    Scaffold(
        containerColor = ObsidianBlack,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editingCustomer = null; showAddDialog = true },
                containerColor = BurnishedGold,
                contentColor = ObsidianBlack,
                modifier = Modifier.testTag("add_customer_fab")
            ) {
                Icon(Icons.Outlined.PersonAdd, contentDescription = strings.add)
            }
        }
    ) { pad ->
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(pad)
                .padding(horizontal = 16.dp)
        ) {
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                if (onBack != null) {
                    IconButton(onClick = onBack) {
                        Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChampagneGold)
                    }
                }
                SectionHeader(
                    title = strings.customers,
                    subtitle = "${customers.size} registered",
                    modifier = Modifier.weight(1f)
                )
            }
            Spacer(Modifier.height(12.dp))
            LuxuryTextField(
                value = search,
                onValueChange = { search = it },
                label = strings.search,
                leadingIcon = Icons.Outlined.Search,
                modifier = Modifier.testTag("customer_search_input")
            )
            Spacer(Modifier.height(12.dp))

            if (filtered.isEmpty()) {
                EmptyLuxuryState(
                    icon = Icons.Outlined.People,
                    title = if (search.isBlank()) "No Customers Yet" else "No Matches Found",
                    message = "Add customers to track purchases, payments, outstanding balances, and WhatsApp reminders.",
                    actionLabel = "+ Add Customer",
                    onAction = { editingCustomer = null; showAddDialog = true }
                )
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 90.dp)) {
                    items(filtered, key = { it.id }) { cust ->
                        val custKhata = khataEntries.filter { it.partyType == PartyType.CUSTOMER && it.partyId == cust.id }
                        val udhar = custKhata.filter { it.entryType == "UDHAR" }.sumOf { it.amount }
                        val jama = custKhata.filter { it.entryType == "JAMA" }.sumOf { it.amount }
                        val balance = BillingCalculator.round2(cust.openingBalance + udhar - jama)
                        val purchaseTotal = invoices.filter { it.customerId == cust.id }.sumOf { it.grandTotal }

                        GoldLuxuryCard(
                            modifier = Modifier.fillMaxWidth().testTag("customer_card_${cust.id}"),
                            onClick = { selectedCustomer = cust },
                            contentPadding = 14.dp
                        ) {
                            Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                                Box(
                                    modifier = Modifier.size(44.dp).clip(CircleShape).background(GoldSoftTint),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Text(cust.name.take(1).uppercase(), color = ChampagneGold, fontWeight = FontWeight.Bold)
                                }
                                Spacer(Modifier.width(12.dp))
                                Column(modifier = Modifier.weight(1f)) {
                                    Text(cust.name, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                                    Text(cust.phone.ifBlank { "No phone" }, style = MaterialTheme.typography.bodySmall, color = ChampagneMuted)
                                    if (cust.address.isNotBlank()) {
                                        Text(cust.address, style = MaterialTheme.typography.labelSmall, color = ChampagneMuted, maxLines = 1)
                                    }
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(
                                        text = Formatters.inrShort(balance),
                                        fontFamily = JetBrainsMonoFont,
                                        color = if (balance > 0) CrimsonDue else EmeraldProfit,
                                        fontWeight = FontWeight.Bold
                                    )
                                    Text(
                                        text = if (balance > 0) "Due" else "Clear",
                                        style = MaterialTheme.typography.labelSmall,
                                        color = ChampagneMuted
                                    )
                                }
                            }
                            Spacer(Modifier.height(8.dp))
                            Row(
                                modifier = Modifier.fillMaxWidth(),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Text("Total Purchases: ${Formatters.inrShort(purchaseTotal)}", style = MaterialTheme.typography.labelSmall, color = ChampagneGold)
                                Row {
                                    IconButton(onClick = {
                                        val msg = "Namaste ${cust.name}, friendly reminder from ${settings.shopName}. Your pending balance is ${Formatters.inr(balance.coerceAtLeast(0.0))}. Thank you!"
                                        ExportUtils.openWhatsAppReminder(context, cust.phone, msg)
                                    }) {
                                        Icon(Icons.Outlined.Share, contentDescription = "Remind on WhatsApp", tint = EmeraldProfit, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { editingCustomer = cust; showAddDialog = true }) {
                                        Icon(Icons.Outlined.Edit, contentDescription = strings.edit, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                                    }
                                    IconButton(onClick = { onDeleteCustomer(cust) }) {
                                        Icon(Icons.Outlined.Delete, contentDescription = strings.delete, tint = CrimsonDue, modifier = Modifier.size(18.dp))
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showAddDialog) {
        CustomerFormDialog(
            existing = editingCustomer,
            strings = strings,
            onDismiss = { showAddDialog = false },
            onSave = {
                onSaveCustomer(it)
                showAddDialog = false
            }
        )
    }

    selectedCustomer?.let { cust ->
        CustomerDetailDialog(
            customer = cust,
            settings = settings,
            invoices = invoices.filter { it.customerId == cust.id },
            payments = payments.filter { it.customerId == cust.id },
            khata = khataEntries.filter { it.partyType == PartyType.CUSTOMER && it.partyId == cust.id },
            onDismiss = { selectedCustomer = null },
            onAddPayment = { amt, mode, note ->
                onRecordPayment(cust.id, cust.name, null, amt, mode, note)
            }
        )
    }
}

@Composable
private fun CustomerFormDialog(
    existing: CustomerEntity?,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (CustomerEntity) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var phone by remember { mutableStateOf(existing?.phone ?: "") }
    var address by remember { mutableStateOf(existing?.address ?: "") }
    var opening by remember { mutableStateOf(if ((existing?.openingBalance ?: 0.0) != 0.0) existing!!.openingBalance.toString() else "") }
    var notes by remember { mutableStateOf(existing?.notes ?: "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmCharcoal,
        title = { Text(if (existing == null) "Add Customer" else "Edit Customer", color = ChampagneGold, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp), modifier = Modifier.verticalScroll(rememberScrollState())) {
                LuxuryTextField(name, { name = it }, "Customer Name *", modifier = Modifier.testTag("cust_name_input"))
                LuxuryTextField(phone, { phone = it }, "Mobile Number", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone), modifier = Modifier.testTag("cust_phone_input"))
                LuxuryTextField(address, { address = it }, "Address", singleLine = false)
                LuxuryTextField(opening, { opening = it }, "Opening Balance (₹ Udhar)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                LuxuryTextField(notes, { notes = it }, "Notes")
            }
        },
        confirmButton = {
            GoldPrimaryButton(
                text = strings.save,
                enabled = name.isNotBlank(),
                onClick = {
                    onSave(
                        CustomerEntity(
                            id = existing?.id ?: 0L,
                            name = name.trim(),
                            phone = phone.trim(),
                            address = address.trim(),
                            notes = notes.trim(),
                            openingBalance = opening.toDoubleOrNull() ?: 0.0,
                            createdAt = existing?.createdAt ?: System.currentTimeMillis()
                        )
                    )
                },
                modifier = Modifier.testTag("save_customer_button")
            )
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel, color = ChampagneMuted) } }
    )
}

@Composable
private fun CustomerDetailDialog(
    customer: CustomerEntity,
    settings: ShopSettings,
    invoices: List<InvoiceEntity>,
    payments: List<PaymentEntity>,
    khata: List<KhataEntryEntity>,
    onDismiss: () -> Unit,
    onAddPayment: (Double, String, String) -> Unit
) {
    val context = LocalContext.current
    val udhar = khata.filter { it.entryType == "UDHAR" }.sumOf { it.amount }
    val jama = khata.filter { it.entryType == "JAMA" }.sumOf { it.amount }
    val balance = BillingCalculator.round2(customer.openingBalance + udhar - jama)
    var payAmt by remember { mutableStateOf("") }
    var payMode by remember { mutableStateOf(PaymentMode.CASH) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmCharcoal,
        title = {
            Column {
                Text(customer.name, color = ChampagneGold, style = MaterialTheme.typography.headlineSmall)
                Text("${customer.phone} • Balance: ${Formatters.inr(balance)}", style = MaterialTheme.typography.bodySmall, color = if (balance > 0) CrimsonDue else EmeraldProfit)
            }
        },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (customer.address.isNotBlank()) Text(customer.address, style = MaterialTheme.typography.bodySmall, color = ChampagneMuted)

                GoldOutlinedButton(
                    text = "Send WhatsApp Reminder",
                    icon = Icons.Outlined.Share,
                    onClick = {
                        val msg = "Namaste ${customer.name}, your current outstanding balance at ${settings.shopName} is ${Formatters.inr(balance.coerceAtLeast(0.0))}. Kindly clear at your convenience."
                        ExportUtils.openWhatsAppReminder(context, customer.phone, msg)
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = WarmDivider)
                Text("Quick Collect Payment", style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                LuxuryTextField(payAmt, { payAmt = it }, "Amount (₹)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    PaymentMode.all.forEach { m ->
                        FilterChip(
                            selected = payMode == m,
                            onClick = { payMode = m },
                            label = { Text(m, style = MaterialTheme.typography.labelSmall) }
                        )
                    }
                }
                GoldPrimaryButton(
                    text = "Record Payment",
                    onClick = {
                        val v = payAmt.toDoubleOrNull() ?: 0.0
                        if (v > 0) {
                            onAddPayment(v, payMode, "Direct collection")
                            payAmt = ""
                        }
                    },
                    modifier = Modifier.fillMaxWidth()
                )

                HorizontalDivider(color = WarmDivider)
                Text("Purchase History (${invoices.size})", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                if (invoices.isEmpty()) Text("No invoices yet", style = MaterialTheme.typography.bodySmall, color = ChampagneMuted)
                invoices.take(6).forEach { inv ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${inv.invoiceNumber} • ${Formatters.date(inv.createdAt)}", style = MaterialTheme.typography.bodySmall, color = ChampagneMuted)
                        Text(Formatters.inrShort(inv.grandTotal), fontFamily = JetBrainsMonoFont, style = MaterialTheme.typography.bodySmall, color = IvoryText)
                    }
                }

                HorizontalDivider(color = WarmDivider)
                Text("Payment History (${payments.size})", style = MaterialTheme.typography.titleSmall, color = IvoryText)
                if (payments.isEmpty()) Text("No payments yet", style = MaterialTheme.typography.bodySmall, color = ChampagneMuted)
                payments.take(6).forEach { p ->
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${p.mode} • ${Formatters.date(p.createdAt)}", style = MaterialTheme.typography.bodySmall, color = ChampagneMuted)
                        Text(Formatters.inrShort(p.amount), fontFamily = JetBrainsMonoFont, style = MaterialTheme.typography.bodySmall, color = EmeraldProfit)
                    }
                }
            }
        },
        confirmButton = { TextButton(onClick = onDismiss) { Text("Close", color = BurnishedGold) } }
    )
}
