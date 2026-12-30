package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.local.*
import com.example.domain.AppStrings
import com.example.domain.Formatters
import com.example.ui.components.*
import com.example.ui.theme.*

@Composable
fun InventoryScreen(
    strings: AppStrings,
    inventory: List<InventoryItemEntity>,
    movements: List<StockMovementEntity>,
    onSaveItem: (InventoryItemEntity) -> Unit,
    onDeleteItem: (InventoryItemEntity) -> Unit,
    onAdjustStock: (InventoryItemEntity, String, Int, Double, String) -> Unit
) {
    var tab by remember { mutableIntStateOf(0) } // 0=Stock, 1=Movements
    var search by remember { mutableStateOf("") }
    var filterMetal by remember { mutableStateOf("ALL") }
    var showEditDialog by remember { mutableStateOf(false) }
    var editingItem by remember { mutableStateOf<InventoryItemEntity?>(null) }
    var barcodeItem by remember { mutableStateOf<InventoryItemEntity?>(null) }
    var adjustItem by remember { mutableStateOf<Pair<InventoryItemEntity, String>?>(null) }

    val filtered = remember(inventory, search, filterMetal) {
        inventory.filter { item ->
            val matchMetal = filterMetal == "ALL" || item.metalType == filterMetal
            val matchText = search.isBlank() || item.name.contains(search, true) || item.barcode.contains(search, true) || item.purity.contains(search, true)
            matchMetal && matchText
        }
    }
    val lowStockCount = inventory.count { it.quantity <= it.lowStockThreshold }
    val totalWeightGold = inventory.filter { it.metalType == MetalType.GOLD }.sumOf { it.weightGrams }
    val totalWeightSilver = inventory.filter { it.metalType == MetalType.SILVER }.sumOf { it.weightGrams }

    Scaffold(
        containerColor = ObsidianBlack,
        floatingActionButton = {
            FloatingActionButton(
                onClick = { editingItem = null; showEditDialog = true },
                containerColor = BurnishedGold,
                contentColor = ObsidianBlack,
                modifier = Modifier.testTag("add_inventory_fab")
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
            SectionHeader(title = strings.navInventory, subtitle = "Gold: ${Formatters.grams(totalWeightGold)} • Silver: ${Formatters.grams(totalWeightSilver)}")
            Spacer(Modifier.height(10.dp))

            if (lowStockCount > 0) {
                OfflineNoticeStrip("$lowStockCount item(s) at or below low stock alert level.")
                Spacer(Modifier.height(8.dp))
            }

            TabRow(selectedTabIndex = tab, containerColor = WarmCharcoal, contentColor = ChampagneGold) {
                Tab(selected = tab == 0, onClick = { tab = 0 }, text = { Text("Stock (${inventory.size})") })
                Tab(selected = tab == 1, onClick = { tab = 1 }, text = { Text("In/Out Log (${movements.size})") })
            }
            Spacer(Modifier.height(10.dp))

            if (tab == 0) {
                LuxuryTextField(search, { search = it }, "Search item name, purity or barcode...", leadingIcon = Icons.Outlined.QrCodeScanner)
                Spacer(Modifier.height(8.dp))
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    (listOf("ALL") + MetalType.all).forEach { m ->
                        FilterChip(selected = filterMetal == m, onClick = { filterMetal = m }, label = { Text(m, style = MaterialTheme.typography.labelSmall) })
                    }
                }
                Spacer(Modifier.height(8.dp))

                if (filtered.isEmpty()) {
                    EmptyLuxuryState(
                        icon = Icons.Outlined.Diamond,
                        title = "No Stock Items Yet",
                        message = "Add your gold, silver, and diamond jewellery inventory with barcodes and low-stock alerts.",
                        actionLabel = "+ Add Item",
                        onAction = { editingItem = null; showEditDialog = true }
                    )
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(10.dp), contentPadding = PaddingValues(bottom = 90.dp)) {
                        items(filtered, key = { it.id }) { item ->
                            val isLow = item.quantity <= item.lowStockThreshold
                            GoldLuxuryCard(
                                modifier = Modifier.fillMaxWidth(),
                                borderColor = if (isLow) AmberWarn else GoldHairline,
                                contentPadding = 14.dp
                            ) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Column(Modifier.weight(1f)) {
                                        Text(item.name, style = MaterialTheme.typography.titleMedium, color = IvoryText)
                                        Text("${item.metalType} • ${item.purity} • ${Formatters.grams(item.weightGrams)}", style = MaterialTheme.typography.bodySmall, color = ChampagneGold)
                                        Text("Code: ${item.barcode}  |  Sell: ${Formatters.inrShort(item.sellingPrice)}", style = MaterialTheme.typography.labelSmall, color = ChampagneMuted)
                                    }
                                    Column(horizontalAlignment = Alignment.End) {
                                        Text("Qty: ${item.quantity}", fontFamily = JetBrainsMonoFont, fontWeight = FontWeight.Bold, color = if (isLow) AmberWarn else EmeraldProfit)
                                        if (isLow) StatusBadge(strings.lowStock, AmberWarn, AmberSoft)
                                    }
                                }
                                Spacer(Modifier.height(8.dp))
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                                    Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                        AssistChip(onClick = { adjustItem = item to "IN" }, label = { Text("+ IN", color = EmeraldProfit) })
                                        AssistChip(onClick = { adjustItem = item to "OUT" }, label = { Text("- OUT", color = CrimsonDue) })
                                    }
                                    Row {
                                        IconButton(onClick = { barcodeItem = item }) {
                                            Icon(Icons.Outlined.QrCode2, contentDescription = "Barcode", tint = ChampagneGold, modifier = Modifier.size(20.dp))
                                        }
                                        IconButton(onClick = { editingItem = item; showEditDialog = true }) {
                                            Icon(Icons.Outlined.Edit, contentDescription = strings.edit, tint = ChampagneGold, modifier = Modifier.size(18.dp))
                                        }
                                        IconButton(onClick = { onDeleteItem(item) }) {
                                            Icon(Icons.Outlined.Delete, contentDescription = strings.delete, tint = CrimsonDue, modifier = Modifier.size(18.dp))
                                        }
                                    }
                                }
                            }
                        }
                    }
                }
            } else {
                if (movements.isEmpty()) {
                    EmptyLuxuryState(Icons.Outlined.SwapVert, "No Stock Movements", "Stock additions, deductions, and sales will appear here automatically.")
                } else {
                    LazyColumn(verticalArrangement = Arrangement.spacedBy(8.dp), contentPadding = PaddingValues(bottom = 90.dp)) {
                        items(movements, key = { it.id }) { m ->
                            val isIn = m.movementType == "IN"
                            GoldLuxuryCard(modifier = Modifier.fillMaxWidth(), contentPadding = 12.dp) {
                                Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                                    Column(Modifier.weight(1f)) {
                                        Text(m.itemName, style = MaterialTheme.typography.titleSmall, color = IvoryText)
                                        Text("${m.reason} • ${Formatters.dateTime(m.createdAt)}", style = MaterialTheme.typography.bodySmall, color = ChampagneMuted)
                                    }
                                    Text(
                                        text = "${if (isIn) "+" else "-"}${m.quantityDelta} (${Formatters.grams(m.weightDelta)})",
                                        fontFamily = JetBrainsMonoFont,
                                        color = if (isIn) EmeraldProfit else CrimsonDue,
                                        fontWeight = FontWeight.Bold
                                    )
                                }
                            }
                        }
                    }
                }
            }
        }
    }

    if (showEditDialog) {
        InventoryFormDialog(
            existing = editingItem,
            onDismiss = { showEditDialog = false },
            onSave = { onSaveItem(it); showEditDialog = false }
        )
    }

    barcodeItem?.let { item ->
        AlertDialog(
            onDismissRequest = { barcodeItem = null },
            containerColor = WarmCharcoal,
            title = { Text(item.name, color = ChampagneGold) },
            text = {
                Column(horizontalAlignment = Alignment.CenterHorizontally, modifier = Modifier.fillMaxWidth()) {
                    BarcodeVisual(code = item.barcode, modifier = Modifier.fillMaxWidth())
                    Spacer(Modifier.height(10.dp))
                    Text("${item.metalType} • ${item.purity} • ${Formatters.grams(item.weightGrams)}", color = IvoryText, style = MaterialTheme.typography.bodyMedium)
                }
            },
            confirmButton = { TextButton(onClick = { barcodeItem = null }) { Text("Close", color = BurnishedGold) } }
        )
    }

    adjustItem?.let { (item, type) ->
        var qty by remember { mutableStateOf("1") }
        var wt by remember { mutableStateOf("") }
        var reason by remember { mutableStateOf("") }
        AlertDialog(
            onDismissRequest = { adjustItem = null },
            containerColor = WarmCharcoal,
            title = { Text("Stock $type: ${item.name}", color = ChampagneGold) },
            text = {
                Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                    LuxuryTextField(qty, { qty = it }, "Quantity", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number))
                    LuxuryTextField(wt, { wt = it }, "Weight Change (g)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
                    LuxuryTextField(reason, { reason = it }, "Reason (e.g. Karigar delivery)")
                }
            },
            confirmButton = {
                GoldPrimaryButton(
                    text = "Confirm",
                    onClick = {
                        onAdjustStock(item, type, qty.toIntOrNull() ?: 0, wt.toDoubleOrNull() ?: 0.0, reason)
                        adjustItem = null
                    }
                )
            },
            dismissButton = { TextButton(onClick = { adjustItem = null }) { Text("Cancel", color = ChampagneMuted) } }
        )
    }
}

@Composable
private fun InventoryFormDialog(
    existing: InventoryItemEntity?,
    onDismiss: () -> Unit,
    onSave: (InventoryItemEntity) -> Unit
) {
    var name by remember { mutableStateOf(existing?.name ?: "") }
    var barcode by remember { mutableStateOf(existing?.barcode ?: "") }
    var metalType by remember { mutableStateOf(existing?.metalType ?: MetalType.GOLD) }
    var purity by remember { mutableStateOf(existing?.purity ?: "22K") }
    var weight by remember { mutableStateOf(if ((existing?.weightGrams ?: 0.0) > 0) existing!!.weightGrams.toString() else "") }
    var qty by remember { mutableStateOf((existing?.quantity ?: 1).toString()) }
    var lowThresh by remember { mutableStateOf((existing?.lowStockThreshold ?: 2).toString()) }
    var buyPrice by remember { mutableStateOf(if ((existing?.purchasePrice ?: 0.0) > 0) existing!!.purchasePrice.toString() else "") }
    var sellPrice by remember { mutableStateOf(if ((existing?.sellingPrice ?: 0.0) > 0) existing!!.sellingPrice.toString() else "") }
    var makingVal by remember { mutableStateOf(if ((existing?.defaultMakingValue ?: 0.0) > 0) existing!!.defaultMakingValue.toString() else "10") }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = WarmCharcoal,
        title = { Text(if (existing == null) "Add Jewellery Stock" else "Edit Stock Item", color = ChampagneGold, style = MaterialTheme.typography.headlineSmall) },
        text = {
            Column(modifier = Modifier.verticalScroll(rememberScrollState()), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                LuxuryTextField(name, { name = it }, "Item Name *")
                LuxuryTextField(barcode, { barcode = it }, "Barcode / SKU (auto if blank)", leadingIcon = Icons.Outlined.QrCode2)
                Row(horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                    MetalType.all.forEach { m ->
                        FilterChip(selected = metalType == m, onClick = { metalType = m }, label = { Text(m, style = MaterialTheme.typography.labelSmall) })
                    }
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LuxuryTextField(purity, { purity = it }, "Purity (22K/925)", modifier = Modifier.weight(1f))
                    LuxuryTextField(weight, { weight = it }, "Weight (g)", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LuxuryTextField(qty, { qty = it }, "Qty", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                    LuxuryTextField(lowThresh, { lowThresh = it }, "Low Alert Qty", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number), modifier = Modifier.weight(1f))
                }
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    LuxuryTextField(buyPrice, { buyPrice = it }, "Purchase ₹", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                    LuxuryTextField(sellPrice, { sellPrice = it }, "Selling ₹", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal), modifier = Modifier.weight(1f))
                }
                LuxuryTextField(makingVal, { makingVal = it }, "Default Making %", keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal))
            }
        },
        confirmButton = {
            GoldPrimaryButton(
                text = "Save",
                enabled = name.isNotBlank(),
                onClick = {
                    onSave(
                        InventoryItemEntity(
                            id = existing?.id ?: 0L,
                            name = name.trim(),
                            barcode = barcode.trim(),
                            metalType = metalType,
                            purity = purity.trim().ifBlank { "22K" },
                            weightGrams = weight.toDoubleOrNull() ?: 0.0,
                            quantity = qty.toIntOrNull() ?: 1,
                            lowStockThreshold = lowThresh.toIntOrNull() ?: 2,
                            purchasePrice = buyPrice.toDoubleOrNull() ?: 0.0,
                            sellingPrice = sellPrice.toDoubleOrNull() ?: 0.0,
                            defaultMakingType = existing?.defaultMakingType ?: MakingChargeType.PERCENT,
                            defaultMakingValue = makingVal.toDoubleOrNull() ?: 0.0
                        )
                    )
                }
            )
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Cancel", color = ChampagneMuted) } }
    )
}
