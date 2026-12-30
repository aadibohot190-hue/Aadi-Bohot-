package com.example.ui.screens

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.domain.AppStrings
import com.example.domain.ExportUtils
import com.example.domain.Formatters
import com.example.ui.components.*
import com.example.ui.theme.*
import com.example.viewmodel.DashboardMetrics
import java.util.Calendar

@Composable
fun ReportsScreen(
    strings: AppStrings,
    settings: ShopSettings,
    metrics: DashboardMetrics,
    invoices: List<InvoiceEntity>,
    expenses: List<ExpenseEntity>,
    inventory: List<InventoryItemEntity>,
    onBack: () -> Unit
) {
    val context = LocalContext.current
    var range by remember { mutableStateOf("MONTHLY") }

    val cutoff = remember(range) {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, 0); cal.set(Calendar.MINUTE, 0); cal.set(Calendar.SECOND, 0)
        when (range) {
            "DAILY" -> cal.timeInMillis
            "WEEKLY" -> cal.apply { add(Calendar.DAY_OF_YEAR, -7) }.timeInMillis
            "MONTHLY" -> cal.apply { set(Calendar.DAY_OF_MONTH, 1) }.timeInMillis
            else -> cal.apply { set(Calendar.DAY_OF_YEAR, 1) }.timeInMillis
        }
    }

    val rangeInvoices = remember(invoices, cutoff) { invoices.filter { it.createdAt >= cutoff } }
    val rangeExpenses = remember(expenses, cutoff) { expenses.filter { it.createdAt >= cutoff } }
    val rangeSales = rangeInvoices.sumOf { it.grandTotal }
    val rangeCollected = rangeInvoices.sumOf { it.amountPaid }
    val rangeGst = rangeInvoices.sumOf { it.gstAmount }
    val rangeExp = rangeExpenses.sumOf { it.amount }
    val rangeMaking = rangeInvoices.sumOf { it.makingChargesTotal }
    val rangeProfit = rangeMaking - rangeExp

    val stockValuePurchase = inventory.sumOf { it.purchasePrice * it.quantity }
    val stockValueSelling = inventory.sumOf { it.sellingPrice * it.quantity }

    val reportRows = listOf(
        "Report Period" to range,
        "Invoices Count" to rangeInvoices.size.toString(),
        "Gross Sales" to Formatters.inr(rangeSales),
        "Collected" to Formatters.inr(rangeCollected),
        "Total GST Collected" to Formatters.inr(rangeGst),
        "Making Charges Earned" to Formatters.inr(rangeMaking),
        "Expenses" to Formatters.inr(rangeExp),
        "Operating Profit (Making - Exp)" to Formatters.inr(rangeProfit),
        "Total Outstanding Dues" to Formatters.inr(metrics.totalOutstanding),
        "Stock Value (Purchase)" to Formatters.inr(stockValuePurchase),
        "Stock Value (Selling)" to Formatters.inr(stockValueSelling)
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .background(ObsidianBlack)
            .padding(horizontal = 16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp),
        contentPadding = PaddingValues(bottom = 32.dp)
    ) {
        item {
            Spacer(Modifier.height(10.dp))
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Filled.ArrowBack, contentDescription = "Back", tint = ChampagneGold)
                }
                SectionHeader(title = strings.reports, subtitle = "Sales • P&L • Outstanding • Stock Valuation", modifier = Modifier.weight(1f))
            }
        }

        item {
            Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                listOf("DAILY", "WEEKLY", "MONTHLY", "YEARLY").forEach { r ->
                    FilterChip(selected = range == r, onClick = { range = r }, label = { Text(r, style = MaterialTheme.typography.labelSmall) })
                }
            }
        }

        // Visual Financial Bar Chart (Compose Canvas)
        item {
            GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                Text("Financial Overview ($range)", style = MaterialTheme.typography.titleSmall, color = ChampagneGold)
                Spacer(Modifier.height(14.dp))
                val maxVal = maxOf(rangeSales, rangeCollected, rangeExp, metrics.totalOutstanding, 1.0)
                val barData = listOf(
                    Triple("Sales", rangeSales, ChampagneGold),
                    Triple("Paid", rangeCollected, EmeraldProfit),
                    Triple("Due", metrics.totalOutstanding, CrimsonDue),
                    Triple("Exp", rangeExp, AmberWarn)
                )
                Canvas(modifier = Modifier.fillMaxWidth().height(150.dp)) {
                    val slotW = size.width / barData.size
                    val barW = slotW * 0.48f
                    barData.forEachIndexed { i, (_, value, color) ->
                        val ratio = (value / maxVal).toFloat().coerceIn(0f, 1f)
                        val bh = maxOf(size.height * ratio * 0.85f, if (value > 0) 6f else 2f)
                        val x = i * slotW + (slotW - barW) / 2f
                        drawRoundRect(
                            color = color,
                            topLeft = Offset(x, size.height - bh),
                            size = Size(barW, bh),
                            cornerRadius = CornerRadius(10f, 10f)
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceAround) {
                    barData.forEach { (lbl, v, col) ->
                        Column(horizontalAlignment = Alignment.CenterHorizontally) {
                            Text(lbl, style = MaterialTheme.typography.labelSmall, color = ChampagneMuted)
                            Text(Formatters.inrShort(v), fontFamily = JetBrainsMonoFont, style = MaterialTheme.typography.labelSmall, color = col, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Export Actions
        item {
            Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                GoldPrimaryButton(
                    text = strings.exportPdf,
                    icon = Icons.Outlined.PictureAsPdf,
                    onClick = { ExportUtils.generateAndShareReportPdf(context, settings, "$range Business Report", reportRows) },
                    modifier = Modifier.weight(1f)
                )
                GoldOutlinedButton(
                    text = strings.exportExcel,
                    icon = Icons.Outlined.TableView,
                    onClick = {
                        val headers = listOf("Invoice No", "Date", "Customer", "Subtotal", "Making", "GST", "Old Gold", "Grand Total", "Paid", "Due")
                        val csvRows = rangeInvoices.map {
                            listOf(it.invoiceNumber, Formatters.date(it.createdAt), it.customerName, it.subtotal.toString(), it.makingChargesTotal.toString(), it.gstAmount.toString(), it.oldGoldDeduction.toString(), it.grandTotal.toString(), it.amountPaid.toString(), it.balanceDue.toString())
                        }
                        ExportUtils.exportAndShareCsv(context, "Ganpati_${range}_Sales", headers, csvRows)
                    },
                    modifier = Modifier.weight(1f)
                )
            }
        }

        // Summary Rows
        item {
            GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                reportRows.forEachIndexed { idx, (k, v) ->
                    Row(Modifier.fillMaxWidth().padding(vertical = 6.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(k, style = MaterialTheme.typography.bodySmall, color = ChampagneMuted)
                        Text(v, fontFamily = JetBrainsMonoFont, style = MaterialTheme.typography.bodySmall, color = IvoryText, fontWeight = FontWeight.Bold)
                    }
                    if (idx < reportRows.lastIndex) HorizontalDivider(color = WarmDivider)
                }
            }
        }
    }
}
