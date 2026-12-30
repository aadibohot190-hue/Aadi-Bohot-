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
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.local.*
import com.example.domain.AppStrings
import com.example.domain.BillingCalculator
import com.example.domain.Formatters
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun OldGoldExchangeScreen(
    strings: AppStrings,
    rates: DailyRateEntity,
    exchanges: List<OldGoldExchangeEntity>,
    onSaveExchange: (OldGoldExchangeEntity) -> Unit,
    onDeleteExchange: (OldGoldExchangeEntity) -> Unit,
    onApplyToBilling: (Double) -> Unit,
    onBack: () -> Unit
) {
    var customerName by remember { mutableStateOf("") }
    var customerPhone by remember { mutableStateOf("") }
    var grossWtStr by remember { mutableStateOf("") }
    var purityStr by remember { mutableStateOf("91.6") }
    var rateStr by remember(rates.gold24kPerGram) { mutableStateOf(if (rates.gold24kPerGram > 0) rates.gold24kPerGram.toString() else "") }
    var dedStr by remember { mutableStateOf("2") }
    var newBillStr by remember { mutableStateOf("") }
    var notes by remember { mutableStateOf("") }

    val calc = remember(grossWtStr, purityStr, rateStr, dedStr) {
        BillingCalculator.calculateOldGoldExchange(
            grossWeightGrams = grossWtStr.toDoubleOrNull() ?: 0.0,
            purityPercent = purityStr.toDoubleOrNull() ?: 0.0,
            ratePerGram = rateStr.toDoubleOrNull() ?: 0.0,
            deductionPercent = dedStr.toDoubleOrNull() ?: 0.0
        )
    }
    val newBill = newBillStr.toDoubleOrNull() ?: 0.0
    val finalPayable = BillingCalculator.round2((newBill - calc.exchangeValue).coerceAtLeast(0.0))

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
                SectionHeader(title = strings.oldGoldExchange, subtitle = "Accurate Purity & Melting Deduction Calculator", modifier = Modifier.weight(1f))
            }
        }

        item {
            GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), contentPadding = 16.dp) {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LuxuryTextField(customerName, { customerName = it }, "Customer Name")
                    LuxuryTextField(customerPhone, { customerPhone = it }, "Mobile Number", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Phone))
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LuxuryTextField(grossWtStr, { grossWtStr = it }, "Gross Wt (g)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        LuxuryTextField(purityStr, { purityStr = it }, "Purity (%)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    }
                    Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        LuxuryTextField(rateStr, { rateStr = it }, "Rate/g (₹)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                        LuxuryTextField(dedStr, { dedStr = it }, "Deduction (%)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    }
                    LuxuryTextField(newBillStr, { newBillStr = it }, "New Purchase Bill (₹, optional)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    LuxuryTextField(notes, { notes = it }, "Notes (e.g. Old bangle, chain)")
                }
            }
        }

        item {
            GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), borderColor = BurnishedGold, contentPadding = 16.dp) {
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Net Pure Weight", color = ChampagneMuted, style = MaterialTheme.typography.bodySmall)
                    Text(Formatters.grams(calc.netPureWeightGrams), fontFamily = JetBrainsMonoFont, color = IvoryText, fontWeight = FontWeight.Bold)
                }
                Spacer(Modifier.height(4.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Gross Value", color = ChampagneMuted, style = MaterialTheme.typography.bodySmall)
                    Text(Formatters.inr(calc.grossValue), fontFamily = JetBrainsMonoFont, color = IvoryText)
                }
                Spacer(Modifier.height(4.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("Deduction (${calc.deductionPercent}%)", color = ChampagneMuted, style = MaterialTheme.typography.bodySmall)
                    Text("-${Formatters.inr(calc.deductionAmount)}", fontFamily = JetBrainsMonoFont, color = CrimsonDue)
                }
                HorizontalDivider(color = GoldHairline, modifier = Modifier.padding(vertical = 8.dp))
                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("EXCHANGE VALUE", color = ChampagneGold, style = MaterialTheme.typography.titleMedium)
                    Text(Formatters.inr(calc.exchangeValue), fontFamily = JetBrainsMonoFont, fontSize = 20.sp, color = ChampagneGold, fontWeight = FontWeight.Bold)
                }
                if (newBill > 0) {
                    Spacer(Modifier.height(6.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("Final Payable Amount", color = IvoryText, style = MaterialTheme.typography.titleSmall)
                        Text(Formatters.inr(finalPayable), fontFamily = JetBrainsMonoFont, color = EmeraldProfit, fontWeight = FontWeight.Bold)
                    }
                }
                Spacer(Modifier.height(14.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    GoldPrimaryButton(
                        text = "Save Record",
                        enabled = calc.exchangeValue > 0,
                        onClick = {
                            onSaveExchange(
                                OldGoldExchangeEntity(
                                    customerName = customerName.ifBlank { "Walk-in Customer" },
                                    customerPhone = customerPhone.trim(),
                                    grossWeightGrams = calc.grossWeightGrams,
                                    purityPercent = calc.purityPercent,
                                    netPureWeightGrams = calc.netPureWeightGrams,
                                    ratePerGram = calc.ratePerGram,
                                    deductionPercent = calc.deductionPercent,
                                    deductionAmount = calc.deductionAmount,
                                    exchangeValue = calc.exchangeValue,
                                    payableAdjustment = finalPayable,
                                    notes = notes.trim()
                                )
                            )
                            grossWtStr = ""; newBillStr = ""; notes = ""
                        },
                        modifier = Modifier.weight(1f)
                    )
                    GoldOutlinedButton(
                        text = "Use in Bill",
                        onClick = { if (calc.exchangeValue > 0) onApplyToBilling(calc.exchangeValue) },
                        modifier = Modifier.weight(1f)
                    )
                }
            }
        }

        item { SectionHeader("Exchange History (${exchanges.size})") }
        if (exchanges.isEmpty()) {
            item {
                EmptyLuxuryState(Icons.Outlined.CurrencyExchange, "No Exchanges Recorded", "Calculated old gold exchanges saved here will appear for audit.")
            }
        } else {
            items(exchanges, key = { it.id }) { ex ->
                GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                        Column(Modifier.weight(1f)) {
                            Text(ex.customerName, color = IvoryText, style = MaterialTheme.typography.titleSmall)
                            Text("${Formatters.grams(ex.grossWeightGrams)} @ ${ex.purityPercent}% → ${Formatters.grams(ex.netPureWeightGrams)} pure", color = ChampagneMuted, style = MaterialTheme.typography.bodySmall)
                            Text(Formatters.dateTime(ex.createdAt), color = ChampagneMuted, style = MaterialTheme.typography.labelSmall)
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Text(Formatters.inr(ex.exchangeValue), fontFamily = JetBrainsMonoFont, color = ChampagneGold, fontWeight = FontWeight.Bold)
                            IconButton(onClick = { onDeleteExchange(ex) }) { Icon(Icons.Outlined.Delete, contentDescription = "Delete", tint = CrimsonDue, modifier = Modifier.size(18.dp)) }
                        }
                    }
                }
            }
        }
    }
}
