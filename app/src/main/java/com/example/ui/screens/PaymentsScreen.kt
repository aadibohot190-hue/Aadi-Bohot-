package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.domain.AppStrings
import com.example.domain.ExportUtils
import com.example.domain.Formatters
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun PaymentsScreen(
    strings: AppStrings,
    settings: ShopSettings,
    customers: List<CustomerEntity>,
    invoices: List<InvoiceEntity>,
    payments: List<PaymentEntity>,
    onRecordPayment: (Long, String, InvoiceEntity?, Double, String, String) -> Unit,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var tab by remember { mutableIntStateOf(0) } // 0=Pending, 1=Receipts
    var payInvoice by remember { mutableStateOf<InvoiceEntity?>(null) }
    val pendingInvoices = invoices.filter { it.balanceDue > 0.0 }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(horizontal = 16.dp)
    ) {
        Spacer(Modifier.height(10.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconButton(onClick = onBack) {
                Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChampagneGold)
            }
            SectionHeader(title = strings.payments, subtitle = "Pending Dues • Receipts • Reminders", modifier = Modifier.weight(1f))
        }
        Spacer(Modifier.height(10.dp))
        TabRow(selectedTabIndex = tab, containerColor = WarmCharcoal, contentColor = ChampagneGold) {
            Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Pending (${pendingInvoices.size})") })
            Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("Receipts (${payments.size})") })
        }
        Spacer(Modifier.height(12.dp))

        if (tab == 0) {
            if (pendingInvoices.isEmpty()) {
                EmptyLuxuryState(Icons.Outlined.CheckCircle, "All Invoices Settled", "No pending dues right now. Partial payments appear here for follow-up.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(pendingInvoices, key = { it.id }) { inv ->
                        GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), borderColor = CrimsonDue.copy(alpha = 0.45f), contentPadding = 14.dp) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                Column(Modifier.weight(1f)) {
                                    Text(inv.customerName, color = IvoryText, style = MaterialTheme.typography.titleMedium)
                                    Text("${inv.invoiceNumber} • ${Formatters.date(inv.createdAt)}", color = ChampagneMuted, style = MaterialTheme.typography.bodySmall)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(Formatters.inr(inv.balanceDue), fontFamily = JetBrainsMonoFont, color = CrimsonDue, fontWeight = FontWeight.Bold)
                                    Text("of ${Formatters.inrShort(inv.grandTotal)}", color = ChampagneMuted, style = MaterialTheme.typography.labelSmall)
                                }
                            }
                            Spacer(Modifier.height(10.dp))
                            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                GoldPrimaryButton(
                                    text = "Collect",
                                    icon = Icons.Outlined.Payments,
                                    onClick = { payInvoice = inv },
                                    modifier = Modifier.weight(1f)
                                )
                                GoldOutlinedButton(
                                    text = "Remind",
                                    icon = Icons.Outlined.Share,
                                    onClick = {
                                        val msg = "Namaste ${inv.customerName}, gentle reminder from ${settings.shopName} regarding Invoice ${inv.invoiceNumber}. Pending balance: ${Formatters.inr(inv.balanceDue)}."
                                        ExportUtils.openWhatsAppReminder(context, inv.customerPhone, msg)
                                    },
                                    modifier = Modifier.weight(1f)
                                )
                            }
                        }
                    }
                }
            }
        } else {
            if (payments.isEmpty()) {
                EmptyLuxuryState(Icons.Outlined.Receipt, "No Receipts Yet", "Recorded Cash, UPI, Card, and Bank payments will appear here with printable PDF receipts.")
            } else {
                LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 24.dp)) {
                    items(payments, key = { it.id }) { p ->
                        GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                Column(Modifier.weight(1f)) {
                                    Text(p.customerName, color = IvoryText, style = MaterialTheme.typography.titleMedium)
                                    Text("${p.mode} ${if (p.invoiceNumber.isNotBlank()) "• ${p.invoiceNumber}" else ""}", color = ChampagneGold, style = MaterialTheme.typography.bodySmall)
                                    Text(Formatters.dateTime(p.createdAt), color = ChampagneMuted, style = MaterialTheme.typography.labelSmall)
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    Text(Formatters.inr(p.amount), fontFamily = JetBrainsMonoFont, color = EmeraldProfit, fontWeight = FontWeight.Bold)
                                    IconButton(onClick = { ExportUtils.generateAndShareReceiptPdf(context, settings, p) }) {
                                        Icon(Icons.Outlined.PictureAsPdf, contentDescription = "Share Receipt PDF", tint = ChampagneGold)
                                    }
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    payInvoice?.let { inv ->
        var amt by remember { mutableStateOf(inv.balanceDue.toString()) }
        var mode by remember { mutableStateOf(PaymentMode.UPI) }
        var note by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { payInvoice = null },
            containerColor = WarmCharcoal,
            title = { Text("Collect for ${inv.invoiceNumber}", color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    Text("${inv.customerName} • Due: ${Formatters.inr(inv.balanceDue)}", color = ChampagneMuted, style = MaterialTheme.typography.bodySmall)
                    LuxuryTextField(amt, { amt = it }, "Amount (₹)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        PaymentMode.all.forEach { m ->
                            FilterChip(selected = mode == m, onClick = { mode = m }, label = { Text(m, style = MaterialTheme.typography.labelSmall) })
                        }
                    }
                    LuxuryTextField(note, { note = it }, "Reference / UTR Note")
                }
            },
            confirmButton = {
                GoldPrimaryButton(
                    text = "Save Receipt",
                    onClick = {
                        onRecordPayment(inv.customerId, inv.customerName, inv, amt.toDoubleOrNull() ?: 0.0, mode, note)
                        payInvoice = null
                    }
                )
            },
            dismissButton = { TextButton(onClick = { payInvoice = null }) { Text("Cancel", color = ChampagneMuted) } }
        )
    }
}
