package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.*
import com.example.domain.AppStrings
import com.example.domain.Formatters
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.DashboardMetrics

@Composable
fun DashboardScreen(
    strings: AppStrings,
    settings: ShopSettings,
    metrics: DashboardMetrics,
    rates: DailyRateEntity,
    invoices: List<InvoiceEntity>,
    payments: List<PaymentEntity>,
    onUpdateRates: (Double, Double, Double, Double, Double) -> Unit,
    onNavigateBilling: () -> Unit,
    onNavigateCustomers: () -> Unit,
    onNavigateInventory: () -> Unit,
    onNavigateOldGold: () -> Unit,
    onNavigatePayments: () -> Unit,
    onNavigateReports: () -> Unit,
    onToggleLanguage: () -> Unit,
    onLockApp: () -> Unit
) {
    var showRateDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Luxury Hero Header Banner
        item {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .clip(RoundedCornerShape(20.dp))
                    .border(1.dp, GoldHairline, RoundedCornerShape(20.dp))
            ) {
                HeroBannerBackground(modifier = Modifier.matchParentSize())
                Box(
                    modifier = Modifier
                        .matchParentSize()
                        .background(
                            Brush.horizontalGradient(
                                listOf(ObsidianBlack.copy(alpha = 0.90f), ObsidianBlack.copy(alpha = 0.58f))
                            )
                        )
                )
                Column(modifier = Modifier.padding(18.dp)) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.weight(1f)) {
                            BrandLogoImage(size = 44.dp)
                            Spacer(Modifier.width(12.dp))
                            Column {
                                Text(
                                    text = settings.shopName.ifBlank { strings.appName },
                                    style = MaterialTheme.typography.headlineSmall,
                                    color = ChampagneGold,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = strings.tagline,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = ChampagneMuted
                                )
                            }
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            TextButton(
                                onClick = onToggleLanguage,
                                modifier = Modifier.testTag("dashboard_lang_toggle")
                            ) {
                                Text(strings.languageLabel, color = ChampagneGold, fontWeight = FontWeight.Bold)
                            }
                            IconButton(
                                onClick = onLockApp,
                                modifier = Modifier.testTag("dashboard_lock_button")
                            ) {
                                Icon(Icons.Outlined.Lock, contentDescription = strings.lockApp, tint = BurnishedGold)
                            }
                        }
                    }

                    Spacer(Modifier.height(16.dp))
                    Text(
                        text = strings.netProfit,
                        style = MaterialTheme.typography.labelMedium,
                        color = ChampagneMuted
                    )
                    Row(verticalAlignment = Alignment.Bottom) {
                        Text(
                            text = Formatters.inr(metrics.netProfit),
                            fontFamily = JetBrainsMonoFont,
                            fontSize = 26.sp,
                            fontWeight = FontWeight.Bold,
                            color = if (metrics.netProfit >= 0) ChampagneGold else CrimsonDue
                        )
                        Spacer(Modifier.width(10.dp))
                        StatusBadge(
                            text = if (metrics.lowStockCount > 0) "${metrics.lowStockCount} ${strings.lowStock}" else "ALL OK",
                            tint = if (metrics.lowStockCount > 0) AmberWarn else EmeraldProfit,
                            background = if (metrics.lowStockCount > 0) AmberSoft else EmeraldSoft
                        )
                    }
                    Spacer(Modifier.height(12.dp))
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(strings.todaysSales, style = MaterialTheme.typography.labelSmall, color = ChampagneMuted)
                            Text(Formatters.inr(metrics.todaysSales), fontFamily = JetBrainsMonoFont, color = IvoryText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(strings.monthlySales, style = MaterialTheme.typography.labelSmall, color = ChampagneMuted)
                            Text(Formatters.inr(metrics.monthlySales), fontFamily = JetBrainsMonoFont, color = IvoryText, fontWeight = FontWeight.SemiBold, fontSize = 13.sp)
                        }
                    }
                }
            }
        }

        // Live Gold / Silver / Diamond Rates Ticker
        item {
            GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), contentPadding = 14.dp) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.TrendingUp, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(18.dp))
                        Spacer(Modifier.width(8.dp))
                        Text(strings.liveRates, style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                    }
                    TextButton(
                        onClick = { showRateDialog = true },
                        modifier = Modifier.testTag("edit_rates_button")
                    ) {
                        Icon(Icons.Outlined.Edit, contentDescription = null, tint = BurnishedGold, modifier = Modifier.size(15.dp))
                        Spacer(Modifier.width(4.dp))
                        Text(strings.editRates, color = BurnishedGold, style = MaterialTheme.typography.labelMedium)
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    RateChip("24K / g", rates.gold24kPerGram, BurnishedGold, Modifier.weight(1f))
                    RateChip("22K / g", rates.gold22kPerGram, ChampagneGold, Modifier.weight(1f))
                    RateChip("Silver / g", rates.silver999PerGram, SilverTone, Modifier.weight(1f))
                }
                if (rates.gold22kPerGram <= 0.0 && rates.silver999PerGram <= 0.0) {
                    Spacer(Modifier.height(8.dp))
                    Text(
                        text = if (strings.isHindi) "बिलिंग में ऑटो-रेट के लिए आज का भाव अपडेट करें" else "Tap Edit Rates to set today's gold, silver & diamond bullion rates.",
                        style = MaterialTheme.typography.bodySmall,
                        color = AmberWarn
                    )
                }
            }
        }

        // KPI 2x2 Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiTile(strings.totalSales, Formatters.inrShort(metrics.totalSales), Icons.Outlined.ReceiptLong, ChampagneGold, Modifier.weight(1f))
                    KpiTile(strings.paymentsReceived, Formatters.inrShort(metrics.totalPaymentsReceived), Icons.Outlined.AccountBalanceWallet, EmeraldProfit, Modifier.weight(1f))
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    KpiTile(strings.outstandingDue, Formatters.inrShort(metrics.totalOutstanding), Icons.Outlined.PendingActions, CrimsonDue, Modifier.weight(1f))
                    KpiTile(strings.totalExpenses, Formatters.inrShort(metrics.totalExpenses), Icons.Outlined.TrendingDown, AmberWarn, Modifier.weight(1f))
                }
            }
        }

        // Quick Actions
        item {
            SectionHeader(title = strings.quickActions)
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickActionTile(strings.navBilling, Icons.Outlined.PointOfSale, Modifier.weight(1f).testTag("quick_new_bill"), onNavigateBilling)
                QuickActionTile(strings.customers, Icons.Outlined.People, Modifier.weight(1f).testTag("quick_customers"), onNavigateCustomers)
                QuickActionTile(strings.oldGoldExchange, Icons.Outlined.CurrencyExchange, Modifier.weight(1f).testTag("quick_old_gold"), onNavigateOldGold)
            }
            Spacer(Modifier.height(10.dp))
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                QuickActionTile(strings.navInventory, Icons.Outlined.Diamond, Modifier.weight(1f).testTag("quick_inventory"), onNavigateInventory)
                QuickActionTile(strings.payments, Icons.Outlined.Payments, Modifier.weight(1f).testTag("quick_payments"), onNavigatePayments)
                QuickActionTile(strings.reports, Icons.Outlined.Assessment, Modifier.weight(1f).testTag("quick_reports"), onNavigateReports)
            }
        }

        // Recent Transactions
        item {
            SectionHeader(
                title = strings.recentTransactions,
                subtitle = if (invoices.isEmpty() && payments.isEmpty()) null else "${invoices.size} invoices • ${payments.size} payments"
            )
        }

        if (invoices.isEmpty() && payments.isEmpty()) {
            item {
                GoldLuxuryCard(modifier = Modifier.fillMaxWidth()) {
                    EmptyLuxuryState(
                        icon = Icons.Outlined.AutoAwesome,
                        title = if (strings.isHindi) "कोई लेन-देन नहीं मिला" else "Ready for Your First Sale",
                        message = if (strings.isHindi) "कोई डमी डेटा नहीं जोड़ा गया है। पहला बिल बनाकर शुरुआत करें।" else "Clean production ledger — zero dummy entries. Create your first invoice or add inventory to begin.",
                        actionLabel = if (strings.isHindi) "+ नया बिल बनाएं" else "+ Create First Invoice",
                        onAction = onNavigateBilling
                    )
                }
            }
        } else {
            val recentCombined = (invoices.take(5).map { inv ->
                Triple(inv.createdAt, "${inv.invoiceNumber} • ${inv.customerName}", inv.grandTotal to (inv.balanceDue > 0))
            } + payments.take(5).map { p ->
                Triple(p.createdAt, "Receipt (${p.mode}) • ${p.customerName}", p.amount to false)
            }).sortedByDescending { it.first }.take(8)

            items(recentCombined) { (ts, label, amountPair) ->
                val (amt, isDue) = amountPair
                GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Text(label, style = MaterialTheme.typography.titleSmall, color = IvoryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
                            Text(Formatters.dateTime(ts), style = MaterialTheme.typography.bodySmall, color = ChampagneMuted)
                        }
                        Spacer(Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(Formatters.inr(amt), fontFamily = JetBrainsMonoFont, fontWeight = FontWeight.Bold, color = if (isDue) AmberWarn else EmeraldProfit, fontSize = 13.sp)
                            Text(if (isDue) "Partial / Due" else "Settled", style = MaterialTheme.typography.labelSmall, color = ChampagneMuted)
                        }
                    }
                }
            }
        }

        item { Spacer(Modifier.height(16.dp)) }
    }

    if (showRateDialog) {
        EditRatesDialog(
            rates = rates,
            strings = strings,
            onDismiss = { showRateDialog = false },
            onSave = { g24, g22, g18, ag, dia ->
                onUpdateRates(g24, g22, g18, ag, dia)
                showRateDialog = false
            }
        )
    }
}

@Composable
private fun RateChip(label: String, value: Double, tint: Color, modifier: Modifier = Modifier) {
    Column(
        modifier = modifier
            .clip(RoundedCornerShape(10.dp))
            .background(SmokedOnyx)
            .border(0.5.dp, tint.copy(alpha = 0.35f), RoundedCornerShape(10.dp))
            .padding(horizontal = 8.dp, vertical = 8.dp)
    ) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = ChampagneMuted)
        Spacer(Modifier.height(2.dp))
        Text(
            text = if (value > 0) Formatters.inrShort(value) else "Not Set",
            fontFamily = JetBrainsMonoFont,
            fontSize = 12.sp,
            fontWeight = FontWeight.Bold,
            color = tint,
            maxLines = 1
        )
    }
}

@Composable
private fun KpiTile(label: String, value: String, icon: ImageVector, tint: Color, modifier: Modifier = Modifier) {
    GoldLuxuryCard(modifier = modifier, contentPadding = 14.dp) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Box(
                modifier = Modifier
                    .size(32.dp)
                    .clip(CircleShape)
                    .background(tint.copy(alpha = 0.14f)),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = tint, modifier = Modifier.size(17.dp))
            }
            Spacer(Modifier.width(8.dp))
            Text(label, style = MaterialTheme.typography.labelSmall, color = ChampagneMuted, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
        Spacer(Modifier.height(10.dp))
        Text(
            text = value,
            fontFamily = JetBrainsMonoFont,
            fontSize = 18.sp,
            fontWeight = FontWeight.Bold,
            color = IvoryText,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickActionTile(label: String, icon: ImageVector, modifier: Modifier = Modifier, onClick: () -> Unit) {
    Column(
        modifier = modifier
            .heightIn(min = 76.dp)
            .clip(RoundedCornerShape(14.dp))
            .background(WarmCharcoal)
            .border(BorderStroke(0.75.dp, GoldHairline), RoundedCornerShape(14.dp))
            .clickable(onClick = onClick)
            .padding(horizontal = 8.dp, vertical = 12.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(icon, contentDescription = label, tint = BurnishedGold, modifier = Modifier.size(22.dp))
        Spacer(Modifier.height(6.dp))
        Text(label, style = MaterialTheme.typography.labelSmall, color = IvoryText, maxLines = 1, overflow = TextOverflow.Ellipsis)
    }
}

@Composable
fun EditRatesDialog(
    rates: DailyRateEntity,
    strings: AppStrings,
    onDismiss: () -> Unit,
    onSave: (Double, Double, Double, Double, Double) -> Unit
) {
    var g24 by remember { mutableStateOf(if (rates.gold24kPerGram > 0) rates.gold24kPerGram.toString() else "") }
    var g22 by remember { mutableStateOf(if (rates.gold22kPerGram > 0) rates.gold22kPerGram.toString() else "") }
    var g18 by remember { mutableStateOf(if (rates.gold18kPerGram > 0) rates.gold18kPerGram.toString() else "") }
    var silver by remember { mutableStateOf(if (rates.silver999PerGram > 0) rates.silver999PerGram.toString() else "") }
    var diamond by remember { mutableStateOf(if (rates.diamondPerCarat > 0) rates.diamondPerCarat.toString() else "") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmCharcoal,
        title = { Text(strings.liveRates, color = ChampagneGold, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LuxuryTextField(g24, { g24 = it }, "24K Gold (₹ per gram)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                LuxuryTextField(g22, { g22 = it }, "22K Gold (₹ per gram)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                LuxuryTextField(g18, { g18 = it }, "18K Gold (₹ per gram)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                LuxuryTextField(silver, { silver = it }, "Silver 999 (₹ per gram)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                LuxuryTextField(diamond, { diamond = it }, "Diamond (₹ per carat)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            }
        },
        confirmButton = {
            GoldPrimaryButton(
                text = strings.save,
                onClick = {
                    val v24 = g24.toDoubleOrNull() ?: 0.0
                    val v22 = g22.toDoubleOrNull() ?: if (v24 > 0) kotlin.math.round(v24 * 0.916) else 0.0
                    val v18 = g18.toDoubleOrNull() ?: if (v24 > 0) kotlin.math.round(v24 * 0.75) else 0.0
                    onSave(v24, v22, v18, silver.toDoubleOrNull() ?: 0.0, diamond.toDoubleOrNull() ?: 0.0)
                }
            )
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel, color = ChampagneMuted) }
        }
    )
}
