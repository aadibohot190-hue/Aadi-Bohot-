package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.domain.AppStrings
import com.example.domain.Formatters
import com.example.ui.components.*
import com.example.ui.theme.*
import java.util.Calendar

@Composable
fun KhataScreen(
    strings: AppStrings,
    khataEntries: List<KhataEntryEntity>,
    expenses: List<ExpenseEntity>,
    suppliers: List<SupplierEntity>,
    karigars: List<KarigarEntity>,
    onAddKhata: (KhataEntryEntity) -> Unit,
    onDeleteKhata: (KhataEntryEntity) -> Unit,
    onAddExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit,
    onAddSupplier: (SupplierEntity) -> Unit,
    onDeleteSupplier: (SupplierEntity) -> Unit,
    onAddKarigar: (KarigarEntity) -> Unit,
    onDeleteKarigar: (KarigarEntity) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) } // 0=Jama/Udhar, 1=CashBook/Expenses, 2=Suppliers, 3=Karigars
    var showKhataDialog by remember { mutableStateOf(false) }
    var showExpenseDialog by remember { mutableStateOf(false) }
    var showPartyDialog by remember { mutableStateOf<String?>(null) }

    val totalJama = khataEntries.filter { it.entryType == "JAMA" }.sumOf { it.amount }
    val totalUdhar = khataEntries.filter { it.entryType == "UDHAR" }.sumOf { it.amount }
    val startOfMonth = remember {
        Calendar.getInstance().apply {
            set(Calendar.DAY_OF_MONTH, 1); set(Calendar.HOUR_OF_DAY, 0)
            set(Calendar.MINUTE, 0); set(Calendar.SECOND, 0)
        }.timeInMillis
    }
    val monthlyExp = expenses.filter { it.createdAt >= startOfMonth }.sumOf { it.amount }
    val monthlyIncome = khataEntries.filter { it.entryType == "JAMA" && it.createdAt >= startOfMonth }.sumOf { it.amount }

    Scaffold(
        containerColor = ObsidianBlack,
        floatingActionButton = {
            FloatingActionButton(
                onClick = {
                    when (tab) {
                        0 -> showKhataDialog = true
                        1 -> showExpenseDialog = true
                        2 -> showPartyDialog = PartyType.SUPPLIER
                        3 -> showPartyDialog = PartyType.KARIGAR
                    }
                },
                containerColor = BurnishedGold,
                contentColor = ObsidianBlack
            ) {
                Icon(Icons.Outlined.Add, contentDescription = strings.add)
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
            SectionHeader(title = "${strings.navKhata} & Accounting", subtitle = "Jama/Udhar • Cash Book • Suppliers • Karigars")
            Spacer(Modifier.height(10.dp))

            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GoldLuxuryCard(modifier = Modifier.weight(1f), contentPadding = 12.dp) {
                    Text(strings.jama, style = MaterialTheme.typography.labelSmall, color = ChampagneMuted)
                    Text(Formatters.inrShort(totalJama), fontFamily = JetBrainsMonoFont, color = EmeraldProfit, fontWeight = FontWeight.Bold)
                }
                GoldLuxuryCard(modifier = Modifier.weight(1f), contentPadding = 12.dp) {
                    Text(strings.udhar, style = MaterialTheme.typography.labelSmall, color = ChampagneMuted)
                    Text(Formatters.inrShort(totalUdhar), fontFamily = JetBrainsMonoFont, color = CrimsonDue, fontWeight = FontWeight.Bold)
                }
            }
            Spacer(Modifier.height(10.dp))

            ScrollableTabRow(selectedTabIndex = tab, containerColor = WarmCharcoal, contentColor = ChampagneGold, edgePadding = 0.dp) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Jama/Udhar") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Expenses") })
                Tab(selected = tab == 2, onClick = { tab = 2 }, text = { Text("Suppliers") })
                Tab(selected = tab == 3, onClick = { tab = 3 }, text = { Text("Karigars") })
            }
            Spacer(Modifier.height(10.dp))

            when (tab) {
                0 -> {
                    if (khataEntries.isEmpty()) {
                        EmptyLuxuryState(Icons.Outlined.MenuBook, "Khata Register Empty", "Record Jama (received) and Udhar (given) entries for customers, suppliers, or karigars.", "+ Add Entry", onAction = { showKhataDialog = true })
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 90.dp)) {
                            items(khataEntries, key = { it.id }) { e ->
                                val isJama = e.entryType == "JAMA"
                                GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text(e.partyName, color = IvoryText, style = MaterialTheme.typography.titleSmall)
                                            Text("${e.partyType} • ${e.description.ifBlank { e.entryType }}", color = ChampagneMuted, style = MaterialTheme.typography.bodySmall)
                                            Text(Formatters.dateTime(e.createdAt), color = ChampagneMuted, style = MaterialTheme.typography.labelSmall)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Column(horizontalAlignment = Alignment.End) {
                                                Text(Formatters.inr(e.amount), fontFamily = JetBrainsMonoFont, color = if (isJama) EmeraldProfit else CrimsonDue, fontWeight = FontWeight.Bold)
                                                StatusBadge(e.entryType, if (isJama) EmeraldProfit else CrimsonDue, if (isJama) EmeraldSoft else CrimsonSoft)
                                            }
                                            IconButton(onClick = { onDeleteKhata(e) }) {
                                                Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = ChampagneMuted, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                1 -> {
                    GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                        Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                            Column {
                                Text("This Month Income (Jama)", style = MaterialTheme.typography.labelSmall, color = ChampagneMuted)
                                Text(Formatters.inrShort(monthlyIncome), fontFamily = JetBrainsMonoFont, color = EmeraldProfit, fontWeight = FontWeight.Bold)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text("This Month Expenses", style = MaterialTheme.typography.labelSmall, color = ChampagneMuted)
                                Text(Formatters.inrShort(monthlyExp), fontFamily = JetBrainsMonoFont, color = CrimsonDue, fontWeight = FontWeight.Bold)
                            }
                        }
                    }
                    Spacer(Modifier.height(10.dp))
                    if (expenses.isEmpty()) {
                        EmptyLuxuryState(Icons.Outlined.AccountBalanceWallet, "No Expenses Logged", "Track shop rent, electricity, staff salaries, polish/making costs & daily expenses.", "+ Add Expense", onAction = { showExpenseDialog = true })
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 90.dp)) {
                            items(expenses, key = { it.id }) { ex ->
                                GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text(ex.category, color = ChampagneGold, style = MaterialTheme.typography.titleSmall)
                                            Text("${ex.description} • ${ex.paymentMode}", color = ChampagneMuted, style = MaterialTheme.typography.bodySmall)
                                            Text(Formatters.dateTime(ex.createdAt), color = ChampagneMuted, style = MaterialTheme.typography.labelSmall)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(Formatters.inr(ex.amount), fontFamily = JetBrainsMonoFont, color = CrimsonDue, fontWeight = FontWeight.Bold)
                                            IconButton(onClick = { onDeleteExpense(ex) }) {
                                                Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = ChampagneMuted, modifier = Modifier.size(18.dp))
                                            }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                2 -> {
                    if (suppliers.isEmpty()) {
                        EmptyLuxuryState(Icons.Outlined.LocalShipping, "No Suppliers Added", "Maintain bullion and wholesale supplier accounts & ledgers.", "+ Add Supplier", onAction = { showPartyDialog = PartyType.SUPPLIER })
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 90.dp)) {
                            items(suppliers, key = { it.id }) { s ->
                                val entries = khataEntries.filter { it.partyType == PartyType.SUPPLIER && it.partyName.equals(s.name, true) }
                                val net = entries.filter { it.entryType == "UDHAR" }.sumOf { it.amount } - entries.filter { it.entryType == "JAMA" }.sumOf { it.amount }
                                GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text(s.name, color = IvoryText, style = MaterialTheme.typography.titleMedium)
                                            Text(s.phone.ifBlank { "No phone" }, color = ChampagneMuted, style = MaterialTheme.typography.bodySmall)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text(Formatters.inrShort(net), fontFamily = JetBrainsMonoFont, color = ChampagneGold, fontWeight = FontWeight.Bold)
                                            IconButton(onClick = { onDeleteSupplier(s) }) { Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = CrimsonDue, modifier = Modifier.size(18.dp)) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
                3 -> {
                    if (karigars.isEmpty()) {
                        EmptyLuxuryState(Icons.Outlined.Handyman, "No Karigars Added", "Track artisans, making specialties, and labour payment records.", "+ Add Karigar", onAction = { showPartyDialog = PartyType.KARIGAR })
                    } else {
                        LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 90.dp)) {
                            items(karigars, key = { it.id }) { k ->
                                val entries = khataEntries.filter { it.partyType == PartyType.KARIGAR && it.partyName.equals(k.name, true) }
                                val paid = entries.filter { it.entryType == "JAMA" }.sumOf { it.amount }
                                GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                        Column(Modifier.weight(1f)) {
                                            Text(k.name, color = IvoryText, style = MaterialTheme.typography.titleMedium)
                                            Text("${k.specialty.ifBlank { "Jewellery Artisan" }} • ${k.phone}", color = ChampagneMuted, style = MaterialTheme.typography.bodySmall)
                                        }
                                        Row(verticalAlignment = Alignment.CenterVertically) {
                                            Text("Paid ${Formatters.inrShort(paid)}", fontFamily = JetBrainsMonoFont, color = EmeraldProfit, fontWeight = FontWeight.Bold)
                                            IconButton(onClick = { onDeleteKarigar(k) }) { Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = CrimsonDue, modifier = Modifier.size(18.dp)) }
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showKhataDialog) {
        var partyType by remember { mutableStateOf(PartyType.CUSTOMER) }
        var partyName by remember { mutableStateOf("") }
        var entryType by remember { mutableStateOf("JAMA") }
        var amt by remember { mutableStateOf("") }
        var wt by remember { mutableStateOf("") }
        var desc by remember { mutableStateOf("") }

        AlertDialog(
            onDismissRequest = { showKhataDialog = false },
            containerColor = WarmCharcoal,
            title = { Text("Add Khata Entry", color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        listOf(PartyType.CUSTOMER, PartyType.SUPPLIER, PartyType.KARIGAR).forEach { pt ->
                            FilterChip(selected = partyType == pt, onClick = { partyType = pt }, label = { Text(pt, style = MaterialTheme.typography.labelSmall) })
                        }
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        FilterChip(selected = entryType == "JAMA", onClick = { entryType = "JAMA" }, label = { Text("JAMA (In)") })
                        FilterChip(selected = entryType == "UDHAR", onClick = { entryType = "UDHAR" }, label = { Text("UDHAR (Out)") })
                    }
                    LuxuryTextField(partyName, { partyName = it }, "Party Name *")
                    LuxuryTextField(amt, { amt = it }, "Amount (₹) *", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    LuxuryTextField(wt, { wt = it }, "Gold/Silver Weight (g, optional)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    LuxuryTextField(desc, { desc = it }, "Description / Note")
                }
            },
            confirmButton = {
                GoldPrimaryButton(
                    text = "Save",
                    enabled = partyName.isNotBlank() && (amt.toDoubleOrNull() ?: 0.0) > 0,
                    onClick = {
                        onAddKhata(
                            KhataEntryEntity(
                                partyType = partyType,
                                partyName = partyName.trim(),
                                entryType = entryType,
                                amount = amt.toDoubleOrNull() ?: 0.0,
                                weightGrams = wt.toDoubleOrNull() ?: 0.0,
                                description = desc.trim()
                            )
                        )
                        showKhataDialog = false
                    }
                )
            },
            dismissButton = { TextButton(onClick = { showKhataDialog = false }) { Text("Cancel", color = ChampagneMuted) } }
        )
    }

    if (showExpenseDialog) {
        var cat by remember { mutableStateOf("Shop Expense") }
        var desc by remember { mutableStateOf("") }
        var amt by remember { mutableStateOf("") }
        var mode by remember { mutableStateOf(PaymentMode.CASH) }
        AlertDialog(
            onDismissRequest = { showExpenseDialog = false },
            containerColor = WarmCharcoal,
            title = { Text("Log Daily Expense", color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LuxuryTextField(cat, { cat = it }, "Category (Rent, Salary, Tea, etc.)")
                    LuxuryTextField(desc, { desc = it }, "Description")
                    LuxuryTextField(amt, { amt = it }, "Amount (₹) *", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PaymentMode.all.forEach { m ->
                            FilterChip(selected = mode == m, onClick = { mode = m }, label = { Text(m, style = MaterialTheme.typography.labelSmall) })
                        }
                    }
                }
            },
            confirmButton = {
                GoldPrimaryButton(
                    text = "Save",
                    enabled = (amt.toDoubleOrNull() ?: 0.0) > 0,
                    onClick = {
                        onAddExpense(ExpenseEntity(category = cat.ifBlank { "General" }, description = desc.trim(), amount = amt.toDoubleOrNull() ?: 0.0, paymentMode = mode))
                        showExpenseDialog = false
                    }
                )
            },
            dismissButton = { TextButton(onClick = { showExpenseDialog = false }) { Text("Cancel", color = ChampagneMuted) } }
        )
    }

    showPartyDialog?.let { pType ->
        var name by remember { mutableStateOf("") }
        var phone by remember { mutableStateOf("") }
        var extra by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { showPartyDialog = null },
            containerColor = WarmCharcoal,
            title = { Text("Add $pType", color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    LuxuryTextField(name, { name = it }, "Name *")
                    LuxuryTextField(phone, { phone = it }, "Phone", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                    LuxuryTextField(extra, { extra = it }, if (pType == PartyType.SUPPLIER) "Address" else "Specialty")
                }
            },
            confirmButton = {
                GoldPrimaryButton(
                    text = "Save",
                    enabled = name.isNotBlank(),
                    onClick = {
                        if (pType == PartyType.SUPPLIER) onAddSupplier(SupplierEntity(name = name.trim(), phone = phone.trim(), address = extra.trim()))
                        else onAddKarigar(KarigarEntity(name = name.trim(), phone = phone.trim(), specialty = extra.trim()))
                        showPartyDialog = null
                    }
                )
            },
            dismissButton = { TextButton(onClick = { showPartyDialog = null }) { Text("Cancel", color = ChampagneMuted) } }
        )
    }
}
